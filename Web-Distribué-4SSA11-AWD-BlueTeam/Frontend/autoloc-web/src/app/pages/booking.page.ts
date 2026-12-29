import { Component, computed, inject, input, signal } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ApiService, errorMessage, rentalDays } from '../core/api.service';
import { ProfileService } from '../core/profile.service';
import { AGENCIES, Insurance, InsurancePrice, Vehicle } from '../core/models';

/**
 * Réservation : Vehicle (prix par jour) + Insurance (GET /api/insurances/{id}/prix) + Reservation.
 * Le montant envoyé = location + assurance ; Reservation vérifie ensuite le permis (User) et la dispo (Vehicle).
 */
@Component({
  selector: 'app-booking',
  imports: [FormsModule, RouterLink, DecimalPipe],
  template: `
    <a routerLink="/vehicules" class="muted">← Véhicules</a>
    @if (vehicle(); as v) {
      <h1>Réserver la {{ v.brand }} {{ v.model }}</h1>
      <p class="lead">{{ v.categoryLabel }} · {{ v.seats }} places · {{ v.dailyRate | number: '1.0-2' }} DT / jour</p>

      @if (error()) { <div class="alert error">{{ error() }}</div> }

      <div class="layout">
        <section class="card stack">
          <h2>Dates et agences</h2>
          <div class="row">
            <label>Début <input type="date" [min]="today" [ngModel]="start()" (ngModelChange)="start.set($event); refreshInsurancePrice()" /></label>
            <label>Fin <input type="date" [min]="start() || today" [ngModel]="end()" (ngModelChange)="end.set($event); refreshInsurancePrice()" /></label>
          </div>
          <div class="row">
            <label>Agence de départ
              <select [(ngModel)]="agencyFrom">@for (a of agencies; track a.id) { <option [ngValue]="a.id">{{ a.name }}</option> }</select>
            </label>
            <label>Agence de retour
              <select [(ngModel)]="agencyTo">@for (a of agencies; track a.id) { <option [ngValue]="a.id">{{ a.name }}</option> }</select>
            </label>
          </div>

          <h2 style="margin-top:8px">Assurance</h2>
          <div class="insurances">
            <label class="option" [class.selected]="insuranceId() === 0">
              <input type="radio" name="ins" [ngModel]="insuranceId()" (ngModelChange)="insuranceId.set($event); refreshInsurancePrice()" [value]="0" />
              <span><strong>Sans assurance</strong><br /><span class="muted">Vous payez tous les dégâts.</span></span>
            </label>
            @for (i of insurances(); track i.id) {
              <label class="option" [class.selected]="insuranceId() === i.id">
                <input type="radio" name="ins" [ngModel]="insuranceId()" (ngModelChange)="insuranceId.set($event); refreshInsurancePrice()" [value]="i.id" />
                <span><strong>{{ i.nom }}</strong> · {{ i.prixParJour | number: '1.0-2' }} DT / jour<br />
                  <span class="muted">{{ i.description }} · franchise {{ i.franchise | number: '1.0-0' }} DT</span></span>
              </label>
            }
          </div>
        </section>

        <aside class="card stack summary">
          <h2>Récapitulatif</h2>
          <div class="line"><span>Location ({{ days() }} j × {{ v.dailyRate | number: '1.0-2' }})</span><span>{{ carTotal() | number: '1.2-2' }} DT</span></div>
          <div class="line"><span>Assurance{{ insurancePrice() ? ' ' + insurancePrice()!.nom : '' }}</span>
            <span>{{ (insurancePrice()?.prixTotal ?? 0) | number: '1.2-2' }} DT</span></div>
          <div class="line total"><span>Total</span><span>{{ total() | number: '1.2-2' }} DT</span></div>
          <p class="muted small">Jours comptés bornes incluses, comme Reservation Service. Prix de l'assurance calculé par Insurance Service.</p>
          <button type="button" [disabled]="!canBook() || saving()" (click)="book(v)">
            {{ saving() ? 'Réservation…' : 'Confirmer la réservation' }}
          </button>
        </aside>
      </div>
    } @else if (error()) {
      <div class="alert error">{{ error() }}</div>
    } @else {
      <p class="muted">Chargement…</p>
    }
  `,
  styles: `
    .layout { display: grid; grid-template-columns: minmax(0, 2fr) minmax(260px, 1fr); gap: 16px; align-items: start; }
    @media (max-width: 800px) { .layout { grid-template-columns: 1fr; } }
    .insurances { display: flex; flex-direction: column; gap: 8px; }
    .option { flex-direction: row; align-items: flex-start; gap: 12px; padding: 12px; border: 1px solid var(--line); border-radius: 8px; color: var(--ink); font-weight: 400; font-size: 14px; cursor: pointer; }
    .option.selected { border-color: var(--accent); background: var(--accent-soft); }
    .option input { min-width: 0; margin-top: 3px; }
    .line { display: flex; justify-content: space-between; gap: 12px; font-size: 14px; }
    .line.total { font-size: 18px; font-weight: 700; border-top: 1px solid var(--line); padding-top: 12px; }
    .small { font-size: 12px; margin: 0; }
    .summary { position: sticky; top: 80px; }
  `,
})
export class BookingPage {
  readonly id = input.required<string>();

  private readonly api = inject(ApiService);
  private readonly profiles = inject(ProfileService);
  private readonly router = inject(Router);

  protected readonly agencies = AGENCIES;
  protected readonly today = new Date().toISOString().slice(0, 10);
  protected agencyFrom = 1;
  protected agencyTo = 1;

  protected readonly vehicle = signal<Vehicle | null>(null);
  protected readonly insurances = signal<Insurance[]>([]);
  protected readonly start = signal('');
  protected readonly end = signal('');
  protected readonly insuranceId = signal(0);
  protected readonly insurancePrice = signal<InsurancePrice | null>(null);
  protected readonly error = signal('');
  protected readonly saving = signal(false);

  protected readonly days = computed(() => rentalDays(this.start(), this.end()));
  protected readonly carTotal = computed(() => this.days() * (this.vehicle()?.dailyRate ?? 0));
  protected readonly total = computed(() => this.carTotal() + (this.insurancePrice()?.prixTotal ?? 0));
  protected readonly canBook = computed(() => this.days() > 0 && (this.insuranceId() === 0 || !!this.insurancePrice()));

  ngOnInit(): void {
    this.api.vehicle(Number(this.id())).subscribe({ next: (v) => this.vehicle.set(v), error: (e) => this.error.set(errorMessage(e)) });
    this.api.insurances().subscribe({ next: (list) => this.insurances.set(list), error: (e) => this.error.set(errorMessage(e)) });
  }

  protected refreshInsurancePrice(): void {
    this.insurancePrice.set(null);
    const id = this.insuranceId();
    if (id && this.days() > 0) {
      this.api.insurancePrice(id, this.days()).subscribe({
        next: (p) => this.insurancePrice.set(p),
        error: (e) => this.error.set(errorMessage(e)),
      });
    }
  }

  protected book(v: Vehicle): void {
    const client = this.profiles.profile();
    if (!client) return;
    this.saving.set(true);
    this.error.set('');
    this.api.book({
      clientId: client.id, vehicleId: v.id, dateDebut: this.start(), dateFin: this.end(),
      agenceDepartId: this.agencyFrom, agenceRetourId: this.agencyTo,
      assuranceId: this.insuranceId() || undefined, montant: this.total(),
    }).subscribe({
      next: (r) => this.router.navigate(['/reservations'], { queryParams: { nouvelle: r.id } }),
      error: (e) => { this.error.set(errorMessage(e)); this.saving.set(false); },
    });
  }
}
