import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiService, errorMessage } from '../core/api.service';
import { AuthService } from '../core/auth.service';
import { ProfileService } from '../core/profile.service';

/**
 * Le compte (email, mot de passe, rôle) est dans Keycloak ; le profil métier (permis, CIN) est dans User Service.
 * À la première connexion d'un client, on crée ce profil avec l'email du token Keycloak.
 */
@Component({
  selector: 'app-profile',
  imports: [FormsModule],
  template: `
    <h1>Mon profil</h1>
    <p class="lead">Compte Keycloak : {{ auth.email() }} · rôle {{ auth.mainRole() }}</p>
    @if (error()) { <div class="alert error">{{ error() }}</div> }

    @if (!profiles.loaded()) {
      <p class="muted">Chargement…</p>
    } @else if (profiles.profile(); as p) {
      <section class="card stack">
        <h2>Profil User Service n° {{ p.id }}</h2>
        <dl>
          <dt>Nom</dt><dd>{{ p.prenom }} {{ p.nom }}</dd>
          <dt>Email</dt><dd>{{ p.email }}</dd>
          @if (p.numeroPermis) { <dt>Permis</dt><dd>{{ p.numeroPermis }}, valable jusqu'au {{ p.dateExpirationPermis }}</dd> }
          @if (p.numeroCIN) { <dt>CIN</dt><dd>{{ p.numeroCIN }}</dd> }
        </dl>
      </section>
    } @else if (auth.isStaff()) {
      <div class="card">Les agents et administrateurs n'ont pas besoin de profil client.</div>
    } @else {
      <section class="card stack">
        <h2>Complétez votre inscription</h2>
        <p class="muted">Ces informations sont nécessaires pour louer : Reservation vérifie la validité du permis auprès de User Service.</p>
        <div class="row">
          <label>Prénom <input [(ngModel)]="form.prenom" required /></label>
          <label>Nom <input [(ngModel)]="form.nom" required /></label>
          <label>Téléphone <input [(ngModel)]="form.telephone" placeholder="22123456" /></label>
        </div>
        <div class="row">
          <label>N° de permis <input [(ngModel)]="form.numeroPermis" required /></label>
          <label>Permis valable jusqu'au <input type="date" [(ngModel)]="form.dateExpirationPermis" required /></label>
          <label>N° CIN (8 chiffres) <input [(ngModel)]="form.numeroCIN" maxlength="8" required /></label>
        </div>
        <div><button type="button" [disabled]="saving()" (click)="save()">{{ saving() ? 'Enregistrement…' : 'Enregistrer mon profil' }}</button></div>
      </section>
    }
  `,
  styles: `
    dl { display: grid; grid-template-columns: max-content 1fr; gap: 8px 24px; margin: 0; }
    dt { color: var(--muted); font-size: 13px; }
    dd { margin: 0; }
  `,
})
export class ProfilePage {
  private readonly api = inject(ApiService);
  private readonly router = inject(Router);
  protected readonly auth = inject(AuthService);
  protected readonly profiles = inject(ProfileService);
  protected readonly error = signal('');
  protected readonly saving = signal(false);

  protected form = { prenom: '', nom: '', telephone: '', numeroPermis: '', dateExpirationPermis: '', numeroCIN: '' };

  constructor() {
    const [prenom = '', ...rest] = this.auth.name().split(' ');
    this.form.prenom = prenom;
    this.form.nom = rest.join(' ');
    this.profiles.load().catch((e) => this.error.set(errorMessage(e)));
  }

  protected save(): void {
    this.saving.set(true);
    this.error.set('');
    // Le vrai mot de passe est géré par Keycloak : User Service en exige un, on lui en donne un aléatoire.
    const password = crypto.randomUUID();
    this.api.register({
      ...this.form, telephone: this.form.telephone || undefined,
      email: this.auth.email(), password, role: 'CLIENT',
    }).subscribe({
      next: async () => { await this.profiles.load(); this.router.navigate(['/vehicules']); },
      error: (e) => { this.error.set(errorMessage(e)); this.saving.set(false); },
    });
  }
}
