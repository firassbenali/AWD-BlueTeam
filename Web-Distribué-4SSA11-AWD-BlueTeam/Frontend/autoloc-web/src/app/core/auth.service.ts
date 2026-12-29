import { Injectable, computed, signal } from '@angular/core';
import Keycloak from 'keycloak-js';
import { config } from './config';

export type Role = 'CLIENT' | 'AGENT' | 'ADMIN';

/**
 * Connexion par Keycloak (chapitre 8) : OpenID Connect, flux "authorization code" + PKCE.
 * Au démarrage, l'application renvoie vers la page de connexion de Keycloak,
 * puis Keycloak revient ici avec un token JWT signé (RS256).
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly keycloak = new Keycloak(config.keycloak);

  readonly name = signal('');
  readonly email = signal('');
  readonly roles = signal<Role[]>([]);
  readonly isStaff = computed(() => this.roles().some((r) => r === 'AGENT' || r === 'ADMIN'));
  readonly mainRole = computed<Role>(() =>
    this.roles().includes('ADMIN') ? 'ADMIN' : this.roles().includes('AGENT') ? 'AGENT' : 'CLIENT');

  async init(): Promise<void> {
    await this.keycloak.init({ onLoad: 'login-required', pkceMethod: 'S256', checkLoginIframe: false });
    this.readProfile();
    this.keycloak.onAuthRefreshSuccess = () => this.readProfile();
  }

  /** Token valide au moins 30 s ; Keycloak le renouvelle s'il expire bientôt. */
  async freshToken(): Promise<string | undefined> {
    try {
      await this.keycloak.updateToken(30);
    } catch {
      await this.keycloak.login();
    }
    return this.keycloak.token;
  }

  hasRole(...roles: Role[]): boolean {
    return roles.some((r) => this.roles().includes(r));
  }

  logout(): void {
    this.keycloak.logout({ redirectUri: window.location.origin });
  }

  private readProfile(): void {
    const t = this.keycloak.tokenParsed as Record<string, unknown> | undefined;
    this.name.set(String(t?.['name'] ?? t?.['preferred_username'] ?? ''));
    this.email.set(String(t?.['email'] ?? ''));
    const roles = (this.keycloak.realmAccess?.roles ?? []).filter(
      (r): r is Role => r === 'CLIENT' || r === 'AGENT' || r === 'ADMIN');
    this.roles.set(roles);
  }
}
