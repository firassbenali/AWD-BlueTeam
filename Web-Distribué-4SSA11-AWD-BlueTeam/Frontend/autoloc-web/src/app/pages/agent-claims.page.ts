import { Component, computed, inject, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService, errorMessage } from '../core/api.service';
import { Claim, ClaimStatus } from '../core/models';
import { CLAIM_LABEL, NEXT_CLAIM_STATUS } from './labels';

/**
 * Vue agent : faire avancer un sinistre DECLARE → EN_EXPERTISE → ACCEPTE | REFUSE → CLOTURE.
 * PATCH /api/claims/{id}/status : la Gateway le réserve aux rôles AGENT et ADMIN (403 pour un client).
 */
@Component({
  selector: 'app-agent-claims',
  imports: [FormsModule, DecimalPipe, DatePipe],
  template: `
    <h1>Sinistres à traiter</h1>
    <p class="lead">Insurance Service. Seules les transitions autorisées par le cycle de vie sont proposées.</p>
    @if (error()) { <div class="alert error">{{ error() }}</div> }
    <div class="row" style="margin-bottom:16px">
      <label>Statut
        <select [ngModel]="filter()" (ngModelChange)="filter.set($event)">
          <option value="">Tous</option>
          @for (s of statuses; track s) { <option [value]="s">{{ label[s].text }}</option> }
        </select>
      </label>
    </div>
    @if (shown().length === 0) { <div class="card empty">Aucun sinistre.</div> }
    @else {
      <div class="table-wrap">
        <table>
          <thead><tr><th>N°</th><th>Client</th><th>Réservation</th><th>Type</th><th>Date</th><th>Estimé</th><th>À charge</th><th>Formule</th><th>Statut</th><th>Action</th></tr></thead>
          <tbody>
            @for (c of shown(); track c.id) {
              <tr>
                <td>{{ c.id }}</td><td>{{ c.clientId }}</td><td>{{ c.reservationId }}</td><td>{{ c.type }}</td>
                <td>{{ c.dateSinistre | date: 'dd/MM/yyyy' }}</td>
                <td>{{ c.montantEstime | number: '1.2-2' }}</td><td>{{ c.montantACharge | number: '1.2-2' }}</td>
                <td>{{ c.assuranceNom }}</td>
                <td><span class="badge {{ label[c.statut].tone }}">{{ label[c.statut].text }}</span></td>
                <td class="actions">
                  @for (next of nextStatus[c.statut]; track next) {
                    <button type="button" [class.danger]="next === 'REFUSE'" [class.ghost]="next === 'CLOTURE'" (click)="move(c, next)">{{ label[next].text }}</button>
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
export class AgentClaimsPage {
  private readonly api = inject(ApiService);
  protected readonly label = CLAIM_LABEL;
  protected readonly nextStatus = NEXT_CLAIM_STATUS;
  protected readonly statuses = Object.keys(CLAIM_LABEL) as ClaimStatus[];
  protected readonly claims = signal<Claim[]>([]);
  protected readonly filter = signal<string>('');
  protected readonly error = signal('');
  protected readonly shown = computed(() =>
    this.claims().filter((c) => !this.filter() || c.statut === this.filter()).sort((a, b) => b.id - a.id));

  constructor() {
    this.api.claims().subscribe({ next: (c) => this.claims.set(c), error: (e) => this.error.set(errorMessage(e)) });
  }

  protected move(c: Claim, statut: ClaimStatus): void {
    this.error.set('');
    this.api.changeClaimStatus(c.id, statut).subscribe({
      next: (u) => this.claims.update((l) => l.map((x) => (x.id === u.id ? u : x))),
      error: (e) => this.error.set(errorMessage(e)),
    });
  }
}
