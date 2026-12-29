import { Injectable, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';
import { ApiService } from './api.service';
import { UserProfile } from './models';

/**
 * Lien entre le compte Keycloak (email) et le profil du User Service (numéro, permis).
 * Un client Keycloak sans profil doit compléter son inscription une fois.
 */
@Injectable({ providedIn: 'root' })
export class ProfileService {
  private readonly api = inject(ApiService);
  readonly profile = signal<UserProfile | null>(null);
  readonly loaded = signal(false);

  async load(): Promise<UserProfile | null> {
    try {
      this.profile.set(await firstValueFrom(this.api.me()));
    } catch (e) {
      if (!(e instanceof HttpErrorResponse && e.status === 404)) throw e;
      this.profile.set(null);
    } finally {
      this.loaded.set(true);
    }
    return this.profile();
  }
}
