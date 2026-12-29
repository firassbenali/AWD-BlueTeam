import { Component, computed, inject, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService, errorMessage } from '../core/api.service';
import { Payment, PaymentStatus } from '../core/models';
import { PAYMENT_LABEL } from './labels';

/** Vue agent : les paiements de Payment Service (MongoDB, collection paiements). */
@Component({
  selector: 'app-agent-payments',
  imports: [FormsModule, DecimalPipe, DatePipe],
  template: `
    <h1>Paiements</h1>
    <p class="lead">Payment Service (MongoDB). Un paiement en attente peut être validé ou marqué échoué ; un paiement validé peut être remboursé.</p>
    @if (error()) { <div class="alert error">{{ error() }}</div> }
    <div class="row card" style="margin-bottom:16px">
      <label>Statut
        <select [ngModel]="filter()" (ngModelChange)="filter.set($event)">
          <option value="">Tous</option>
          @for (s of statuses; track s) { <option [value]="s">{{ label[s].text }}</option> }
        </select>
      </label>
      <div class="kpi"><span class="muted">Encaissé (validé)</span><span class="price">{{ cashed() | number: '1.2-2' }} DT</span></div>
      <div class="kpi"><span class="muted">Paiements affichés</span><span class="price">{{ shown().length }}</span></div>
    </div>
    @if (shown().length === 0) { <div class="card empty">Aucun paiement.</div> }
    @else {
      <div class="table-wrap">
        <table>
          <thead><tr><th>Référence</th><th>Réservation</th><th>Montant</th><th>Mode</th><th>Date</th><th>Statut</th><th></th></tr></thead>
          <tbody>
            @for (p of shown(); track p.id) {
              <tr>
                <td>{{ p.reference }}</td><td>{{ p.reservationId }}</td>
                <td>{{ p.montant | number: '1.2-2' }} DT</td><td>{{ p.mode }}</td>
                <td>{{ p.datePaiement | date: 'dd/MM/yyyy HH:mm' }}</td>
                <td><span class="badge {{ label[p.statut].tone }}">{{ label[p.statut].text }}</span></td>
                <td class="actions">
                  @if (p.statut === 'EN_ATTENTE') {
                    <button type="button" (click)="act(p, 'validation')">Valider</button>
                    <button class="danger" type="button" (click)="act(p, 'echec')">Échec</button>
                  }
                  @if (p.statut === 'VALIDE') { <button class="ghost" type="button" (click)="act(p, 'remboursement')">Rembourser</button> }
                </td>
              </tr>
            }
          </tbody>
        </table>
      </div>
    }
  `,
  styles: `.kpi { display: flex; flex-direction: column; gap: 4px; margin-left: 24px; }`,
})
export class AgentPaymentsPage {
  private readonly api = inject(ApiService);
  protected readonly label = PAYMENT_LABEL;
  protected readonly statuses = Object.keys(PAYMENT_LABEL) as PaymentStatus[];
  protected readonly payments = signal<Payment[]>([]);
  protected readonly filter = signal('');
  protected readonly error = signal('');
  protected readonly shown = computed(() =>
    this.payments().filter((p) => !this.filter() || p.statut === this.filter())
      .sort((a, b) => (b.datePaiement ?? '').localeCompare(a.datePaiement ?? '')));
  protected readonly cashed = computed(() =>
    this.payments().filter((p) => p.statut === 'VALIDE').reduce((sum, p) => sum + Number(p.montant), 0));

  constructor() {
    this.api.payments().subscribe({ next: (p) => this.payments.set(p), error: (e) => this.error.set(errorMessage(e)) });
  }

  protected act(p: Payment, action: 'validation' | 'remboursement' | 'echec'): void {
    this.error.set('');
    this.api.paymentAction(p.id, action).subscribe({
      next: (u) => this.payments.update((l) => l.map((x) => (x.id === u.id ? u : x))),
      error: (e) => this.error.set(errorMessage(e)),
    });
  }
}
