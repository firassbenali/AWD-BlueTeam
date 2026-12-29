import { Component, computed, inject, input, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { concatMap, forkJoin } from 'rxjs';
import { ApiService, errorMessage } from '../core/api.service';
import { ProfileService } from '../core/profile.service';
import { Insurance, PaymentMode, Reservation, Vehicle } from '../core/models';
import { PAYMENT_MODES, RESERVATION_LABEL } from './labels';

@Component({
  selector: 'app-my-reservations',
  imports: [RouterLink, FormsModule, DecimalPipe, DatePipe],
  template: `
    <h1>Mes réservations</h1>
    <p class="lead">Reservation Service (PostgreSQL). Chaque création envoie un message RabbitMQ à Payment.</p>
    @if (nouvelle()) { <div class="alert ok">Réservation n° {{ nouvelle() }} enregistrée. Un agent va la confirmer.</div> }
    @if (error()) { <div class="alert error">{{ error() }}</div> }
    @if (paid()) { <div class="alert ok">{{ paid() }}</div> }

    @if (loading()) { <p class="muted">Chargement…</p> }
    @else if (rows().length === 0) {
      <div class="card empty">Aucune réservation. <a routerLink="/vehicules">Choisir un véhicule</a></div>
    } @else {
      <div class="table-wrap">
        <table>
          <thead><tr><th>N°</th><th>Véhicule</th><th>Dates</th><th>Assurance</th><th>Montant</th><th>Statut</th><th>Paiement</th><th></th></tr></thead>
          <tbody>
            @for (r of rows(); track r.id) {
              <tr>
                <td>{{ r.id }}</td>
                <td>{{ vehicleName(r.vehicleId) }}</td>
                <td>{{ r.dateDebut | date: 'dd/MM/yyyy' }} → {{ r.dateFin | date: 'dd/MM/yyyy' }}</td>
                <td>{{ insuranceName(r.assuranceId) }}</td>
                <td>{{ r.montant | number: '1.2-2' }} DT</td>
                <td><span class="badge {{ label[r.statut].tone }}">{{ label[r.statut].text }}</span></td>
                <td>
                  @if (r.paye) { <span class="badge good">Payée</span> }
                  @else if (r.statut !== 'ANNULEE' && r.statut !== 'TERMINEE') {
                    <div class="actions">
                      <select [(ngModel)]="mode" aria-label="Mode de paiement">@for (m of modes; track m.value) { <option [ngValue]="m.value">{{ m.text }}</option> }</select>
                      <button type="button" [disabled]="paying() === r.id" (click)="pay(r)">{{ paying() === r.id ? 'Paiement…' : 'Payer' }}</button>
                    </div>
                  } @else { <span class="muted">—</span> }
                </td>
                <td class="actions">
                  @if (r.statut === 'EN_ATTENTE') { <button class="danger" type="button" (click)="cancel(r)">Annuler</button> }
                  @if (r.assuranceId && r.statut !== 'ANNULEE') {
                    <a [routerLink]="['/sinistres']" [queryParams]="{ reservation: r.id }">Déclarer un sinistre</a>
                  }
                </td>
              </tr>
            }
          </tbody>
        </table>
      </div>
    }
  `,
})
export class MyReservationsPage {
  readonly nouvelle = input<string>();

  private readonly api = inject(ApiService);
  private readonly profiles = inject(ProfileService);
  protected readonly label = RESERVATION_LABEL;
  protected readonly modes = PAYMENT_MODES;
  protected mode: PaymentMode = 'CARTE';
  protected readonly paying = signal<number | null>(null);
  protected readonly paid = signal('');

  protected readonly reservations = signal<Reservation[]>([]);
  private readonly vehicles = signal<Vehicle[]>([]);
  private readonly insurances = signal<Insurance[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal('');
  protected readonly rows = computed(() => [...this.reservations()].sort((a, b) => b.id - a.id));

  constructor() {
    const id = this.profiles.profile()!.id;
    forkJoin({ r: this.api.reservations(id), v: this.api.vehicles(), i: this.api.insurances() }).subscribe({
      next: ({ r, v, i }) => { this.reservations.set(r); this.vehicles.set(v); this.insurances.set(i); this.loading.set(false); },
      error: (e) => { this.error.set(errorMessage(e)); this.loading.set(false); },
    });
  }

  protected vehicleName(id: number): string {
    const v = this.vehicles().find((x) => x.id === id);
    return v ? `${v.brand} ${v.model}` : `Véhicule ${id}`;
  }

  protected insuranceName(id: number | null): string {
    return id ? (this.insurances().find((i) => i.id === id)?.nom ?? `Formule ${id}`) : 'Aucune';
  }

  /**
   * Paiement en 3 appels, tous par la Gateway :
   * 1. Payment crée le paiement (MongoDB, EN_ATTENTE)  2. Payment le valide (VALIDE)
   * 3. Reservation passe paye=true (et CONFIRMEE si elle attendait) -> événement RabbitMQ reservation.confirmed.
   */
  protected pay(r: Reservation): void {
    this.paying.set(r.id);
    this.error.set('');
    this.paid.set('');
    this.api.createPayment(r.id, r.montant, this.mode).pipe(
      concatMap((p) => this.api.paymentAction(p.id, 'validation')),
      concatMap((p) => { this.paid.set(`Paiement ${p.reference} validé : ${p.montant} DT par ${p.mode.toLowerCase()}.`); return this.api.markReservationPaid(r.id); }),
    ).subscribe({
      next: (updated) => { this.reservations.update((l) => l.map((x) => (x.id === updated.id ? updated : x))); this.paying.set(null); },
      error: (e) => { this.error.set(errorMessage(e)); this.paying.set(null); },
    });
  }

  protected cancel(r: Reservation): void {
    this.api.cancelReservation(r.id).subscribe({
      next: (updated) => this.reservations.update((list) => list.map((x) => (x.id === updated.id ? updated : x))),
      error: (e) => this.error.set(errorMessage(e)),
    });
  }
}
