import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { ProfileService } from './profile.service';

/** Pages client : il faut un profil (permis, CIN) dans le User Service. */
export const profileGuard: CanActivateFn = async () => {
  const profiles = inject(ProfileService);
  const profile = profiles.loaded() ? profiles.profile() : await profiles.load();
  return profile ? true : inject(Router).createUrlTree(['/profil']);
};
