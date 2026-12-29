import { Component, computed, inject, input, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { ApiService, errorMessage } from '../core/api.service';
import { ProfileService } from '../core/profile.service';
import { Claim, ClaimType, Reservation } from '../core/models';
import { CLAIM_LABEL, CLAIM_TYPES } from './labels';

/** Sinistres (Insurance Service) : montant à charge = min(montant estimé, franchise de la formule). */
@Component({
  selector: 'app-my-claims',
  imports: [FormsModule, DecimalPipe, DatePipe],
  template: `
    <h1>Mes sinistres</h1>
    <p class="lead">Insurance Service (MySQL). Vous payez au plus la franchise de votre formule.</p>
    @if (error()) { <div class="alert error">{{ error() }}</div> }
    @if (declared(); as d) {
      <div class="alert ok">Sinistre n° {{ d.id }} déclaré : montant à votre charge {{ d.montantACharge | number: '1.2-2' }} DT
        (estimé {{ d.montantEstime | number: '1.2-2' }} DT, formule {{ d.assuranceNom }}).</div>
    }

    <section class="card stack" style="margin-bottom:24px">
      <h2>Déclarer un sinistre</h2>
      @if (insuredReservations().length === 0) {
        <p class="muted">Il faut une réservation avec assurance pour déclarer un sinistre.</p>
      } @else {
        <div class="row">
          <label>Réservation
            <select [ngModel]="reservationId()" (ngModelChange)="reservationId.set($event)">
              @for (r of insuredReservations(); track r.id) { <option [ngValue]="r.id">N° {{ r.id }} · {{ r.dateDebut }} → {{ r.dateFin }}</option> }
            </select>
          </label>
          <label>Type
            <select [(ngModel)]="type">@for (t of types; track t.value) { <option [ngValue]="t.value">{{ t.text }}</option> }</select>
          </label>
          <label>Date <input type="date" [max]="today" [(ngModel)]="date" /></label>
          <label>Montant estimé (DT) <input type="number" min="0" [(ngModel)]="amount" /></label>
        </div>
        <label>Description <textarea rows="3" [(ngModel)]="description" placeholder="Ce qui s'est passé"></textarea></label>
        <div><button type="button" [disabled]="!reservationId() || !date || amount === null || saving()" (click)="declare()">Déclarer</button></div>
      }
    </section>

    <h2>Historique</h2>
    @if (claims().length === 0) { <div class="card empty">Aucun sinistre déclaré.</div> }
    @else {
      <div class="table-wrap">
        <table>
          <thead><tr><th>N°</th><th>Réservation</th><th>Type</th><th>Date</th><th>Estimé</th><th>À votre charge</th><th>Statut</th></tr></thead>
          <tbody>
            @for (c of claims(); track c.id) {
              <tr>
                <td>{{ c.id }}</td><td>{{ c.reservationId }}</td><td>{{ c.type }}</td>
                <td>{{ c.dateSinistre | date: 'dd/MM/yyyy' }}</td>
                <td>{{ c.montantEstime | number: '1.2-2' }} DT</td>
                <td><strong>{{ c.montantACharge | number: '1.2-2' }} DT</strong></td>
                <td><span class="badge {{ label[c.statut].tone }}">{{ label[c.statut].text }}</span></td>
              </tr>
            }
          </tbody>
        </table>
      </div>
    }
  `,
})
export class MyClaimsPage {
  readonly reservation = input<string>();

  private readonly api = inject(ApiService);
  private readonly profiles = inject(ProfileService);
  protected readonly label = CLAIM_LABEL;
  protected readonly types = CLAIM_TYPES;
  protected readonly today = new Date().toISOString().slice(0, 10);

  protected readonly claims = signal<Claim[]>([]);
  private readonly reservations = signal<Reservation[]>([]);
  protected readonly insuredReservations = computed(() =>
    this.reservations().filter((r) => r.assuranceId && r.statut !== 'ANNULEE'));
  protected readonly reservationId = signal<number | null>(null);
  protected readonly declared = signal<Claim | null>(null);
  protected readonly error = signal('');
  protected readonly saving = signal(false);

  protected type: ClaimType = 'ACCIDENT';
  protected date = this.today;
  protected amount: number | null = null;
  protected description = '';

  ngOnInit(): void {
    const clientId = this.profiles.profile()!.id;
    forkJoin({ c: this.api.claims({ clientId }), r: this.api.reservations(clientId) }).subscribe({
      next: ({ c, r }) => {
        this.claims.set([...c].sort((a, b) => b.id - a.id));
        this.reservations.set(r);
        const wanted = Number(this.reservation());
        const first = this.insuredReservations().find((x) => x.id === wanted) ?? this.insuredReservations()[0];
        this.reservationId.set(first?.id ?? null);
      },
      error: (e) => this.error.set(errorMessage(e)),
    });
  }

  protected declare(): void {
    const r = this.reservations().find((x) => x.id === this.reservationId());
    if (!r || !r.assuranceId || this.amount === null) return;
    this.saving.set(true);
    this.error.set('');
    this.api.declareClaim({
      reservationId: r.id, vehiculeId: r.vehicleId, clientId: r.clientId, assuranceId: r.assuranceId,
      dateSinistre: this.date, type: this.type, description: this.description, montantEstime: Number(this.amount),
    }).subscribe({
      next: (c) => { this.declared.set(c); this.claims.update((l) => [c, ...l]); this.saving.set(false); this.amount = null; this.description = ''; },
      error: (e) => { this.error.set(errorMessage(e)); this.saving.set(false); },
    });
  }
}
