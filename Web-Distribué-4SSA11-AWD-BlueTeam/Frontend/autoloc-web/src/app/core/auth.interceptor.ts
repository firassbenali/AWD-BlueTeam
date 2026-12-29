import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { from, switchMap } from 'rxjs';
import { AuthService } from './auth.service';
import { config } from './config';

/** Ajoute "Authorization: Bearer <token Keycloak>" à chaque appel vers la Gateway. */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  if (!req.url.startsWith(config.api)) {
    return next(req);
  }
  const auth = inject(AuthService);
  return from(auth.freshToken()).pipe(
    switchMap((token) => next(token ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : req)),
  );
};
