import { Component, computed, inject, signal } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { ApiService, errorMessage } from '../core/api.service';
import { AuthService } from '../core/auth.service';
import { Category, Vehicle } from '../core/models';

@Component({
  selector: 'app-vehicles',
  imports: [FormsModule, RouterLink, DecimalPipe],
  template: `
    <h1>Nos véhicules</h1>
    <p class="lead">Données de Vehicle Service (MySQL), lues à travers la Gateway.</p>

    <div class="row card" style="margin-bottom:24px">
      <label>Catégorie
        <select [ngModel]="category()" (ngModelChange)="category.set($event)">
          <option [ngValue]="0">Toutes</option>
          @for (c of categories(); track c.id) { <option [ngValue]="c.id">{{ c.label }}</option> }
        </select>
      </label>
      <label>Prix max par jour (DT)
        <input type="number" min="0" [ngModel]="maxRate()" (ngModelChange)="maxRate.set($event)" placeholder="sans limite" />
      </label>
      <label class="check"><span>Disponibles seulement</span>
        <input type="checkbox" [ngModel]="onlyFree()" (ngModelChange)="onlyFree.set($event)" />
      </label>
    </div>

    @if (error()) { <div class="alert error">{{ error() }}</div> }
    @if (loading()) { <p class="muted">Chargement…</p> }
    @else if (shown().length === 0) { <div class="card empty">Aucun véhicule ne correspond.</div> }

    <div class="grid">
      @for (v of shown(); track v.id) {
        <article class="card vehicle">
          <div class="top">
            <span class="badge info">{{ v.categoryLabel }}</span>
            <span class="badge" [class.good]="v.status === 'DISPONIBLE'" [class.warn]="v.status !== 'DISPONIBLE'">{{ v.status }}</span>
          </div>
          <h2>{{ v.brand }} {{ v.model }}</h2>
          <p class="muted">{{ v.seats }} places · {{ v.plate }}</p>
          <p class="price">{{ v.dailyRate | number: '1.0-2' }} DT <span class="muted per">/ jour</span></p>
          @if (auth.hasRole('CLIENT')) {
            @if (v.status === 'DISPONIBLE') { <a class="btn" [routerLink]="['/reserver', v.id]">Réserver</a> }
            @else { <button type="button" disabled>Indisponible</button> }
          }
        </article>
      }
    </div>
  `,
  styles: `
    .vehicle { display: flex; flex-direction: column; gap: 8px; }
    .vehicle h2 { margin: 8px 0 0; }
    .vehicle p { margin: 0; }
    .top { display: flex; justify-content: space-between; }
    .per { font-size: 14px; font-weight: 400; }
    .btn { margin-top: 8px; text-align: center; padding: 9px 16px; border-radius: 8px; background: var(--accent); color: #fff; font-weight: 600; }
    .check { flex-direction: row; align-items: center; gap: 8px; }
    .check input { min-width: 0; }
  `,
})
export class VehiclesPage {
  private readonly api = inject(ApiService);
  protected readonly auth = inject(AuthService);

  protected readonly vehicles = signal<Vehicle[]>([]);
  protected readonly categories = signal<Category[]>([]);
  protected readonly category = signal(0);
  protected readonly maxRate = signal<number | null>(null);
  protected readonly onlyFree = signal(true);
  protected readonly loading = signal(true);
  protected readonly error = signal('');

  protected readonly shown = computed(() => this.vehicles().filter((v) =>
    (!this.category() || v.categoryId === this.category()) &&
    (!this.maxRate() || v.dailyRate <= Number(this.maxRate())) &&
    (!this.onlyFree() || v.status === 'DISPONIBLE')));

  constructor() {
    forkJoin({ vehicles: this.api.vehicles(), categories: this.api.categories() }).subscribe({
      next: ({ vehicles, categories }) => { this.vehicles.set(vehicles); this.categories.set(categories); this.loading.set(false); },
      error: (e) => { this.error.set(errorMessage(e)); this.loading.set(false); },
    });
  }
}
