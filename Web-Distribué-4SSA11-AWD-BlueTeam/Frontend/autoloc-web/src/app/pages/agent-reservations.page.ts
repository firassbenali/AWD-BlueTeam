import { Component, computed, inject, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { ApiService, errorMessage } from '../core/api.service';
import { Reservation, ReservationStatus, Vehicle } from '../core/models';
import { RESERVATION_LABEL } from './labels';

/** Vue agent : confirmer ou annuler les réservations (chaque action publie un événement RabbitMQ). */
@Component({
  selector: 'app-agent-reservations',
  imports: [FormsModule, DecimalPipe, DatePipe],
  template: `
    <h1>Réservations</h1>
    <p class="lead">Vue agent : confirmez les réservations en attente. Payment reçoit reservation.confirmed par RabbitMQ.</p>
    @if (error()) { <div class="alert error">{{ error() }}</div> }
    <div class="row" style="margin-bottom:16px">
      <label>Statut
        <select [ngModel]="filter()" (ngModelChange)="filter.set($event)">
          <option value="">Tous</option>
          @for (s of statuses; track s) { <option [value]="s">{{ label[s].text }}</option> }
        </select>
      </label>
    </div>
    @if (shown().length === 0) { <div class="card empty">Aucune réservation.</div> }
    @else {
      <div class="table-wrap">
        <table>
          <thead><tr><th>N°</th><th>Client</th><th>Véhicule</th><th>Dates</th><th>Montant</th><th>Statut</th><th>Payée</th><th></th></tr></thead>
          <tbody>
            @for (r of shown(); track r.id) {
              <tr>
                <td>{{ r.id }}</td><td>Client {{ r.clientId }}</td><td>{{ vehicleName(r.vehicleId) }}</td>
                <td>{{ r.dateDebut | date: 'dd/MM/yyyy' }} → {{ r.dateFin | date: 'dd/MM/yyyy' }}</td>
                <td>{{ r.montant | number: '1.2-2' }} DT</td>
                <td><span class="badge {{ label[r.statut].tone }}">{{ label[r.statut].text }}</span></td>
                <td>@if (r.paye) { <span class="badge good">Oui</span> } @else { <span class="muted">Non</span> }</td>
                <td class="actions">
                  @if (r.statut === 'EN_ATTENTE') {
                    <button type="button" (click)="act(r, 'confirm')">Confirmer</button>
                    <button class="danger" type="button" (click)="act(r, 'cancel')">Annuler</button>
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
export class AgentReservationsPage {
  private readonly api = inject(ApiService);
  protected readonly label = RESERVATION_LABEL;
  protected readonly statuses = Object.keys(RESERVATION_LABEL) as ReservationStatus[];
  protected readonly reservations = signal<Reservation[]>([]);
  private readonly vehicles = signal<Vehicle[]>([]);
  protected readonly filter = signal<string>('EN_ATTENTE');
  protected readonly error = signal('');
  protected readonly shown = computed(() =>
    this.reservations().filter((r) => !this.filter() || r.statut === this.filter()).sort((a, b) => b.id - a.id));

  constructor() {
    forkJoin({ r: this.api.reservations(), v: this.api.vehicles() }).subscribe({
      next: ({ r, v }) => { this.reservations.set(r); this.vehicles.set(v); },
      error: (e) => this.error.set(errorMessage(e)),
    });
  }

  protected vehicleName(id: number): string {
    const v = this.vehicles().find((x) => x.id === id);
    return v ? `${v.brand} ${v.model}` : `Véhicule ${id}`;
  }

  protected act(r: Reservation, action: 'confirm' | 'cancel'): void {
    const call = action === 'confirm' ? this.api.confirmReservation(r.id) : this.api.cancelReservation(r.id);
    call.subscribe({
      next: (u) => this.reservations.update((l) => l.map((x) => (x.id === u.id ? u : x))),
      error: (e) => this.error.set(errorMessage(e)),
    });
  }
}
