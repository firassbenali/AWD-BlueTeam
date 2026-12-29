import { Routes } from '@angular/router';
import { profileGuard } from './core/profile.guard';
import { roleGuard } from './core/role.guard';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'vehicules' },
  { path: 'vehicules', title: 'Véhicules · AutoLoc', loadComponent: () => import('./pages/vehicles.page').then((m) => m.VehiclesPage) },
  { path: 'profil', title: 'Mon profil · AutoLoc', loadComponent: () => import('./pages/profile.page').then((m) => m.ProfilePage) },
  { path: 'reserver/:id', title: 'Réserver · AutoLoc', canActivate: [roleGuard('CLIENT'), profileGuard],
    loadComponent: () => import('./pages/booking.page').then((m) => m.BookingPage) },
  { path: 'reservations', title: 'Mes réservations · AutoLoc', canActivate: [roleGuard('CLIENT'), profileGuard],
    loadComponent: () => import('./pages/my-reservations.page').then((m) => m.MyReservationsPage) },
  { path: 'sinistres', title: 'Mes sinistres · AutoLoc', canActivate: [roleGuard('CLIENT'), profileGuard],
    loadComponent: () => import('./pages/my-claims.page').then((m) => m.MyClaimsPage) },
  { path: 'agent/reservations', title: 'Réservations · AutoLoc', canActivate: [roleGuard('AGENT', 'ADMIN')],
    loadComponent: () => import('./pages/agent-reservations.page').then((m) => m.AgentReservationsPage) },
  { path: 'agent/sinistres', title: 'Sinistres · AutoLoc', canActivate: [roleGuard('AGENT', 'ADMIN')],
    loadComponent: () => import('./pages/agent-claims.page').then((m) => m.AgentClaimsPage) },
  { path: 'agent/paiements', title: 'Paiements · AutoLoc', canActivate: [roleGuard('AGENT', 'ADMIN')],
    loadComponent: () => import('./pages/agent-payments.page').then((m) => m.AgentPaymentsPage) },
  { path: '**', redirectTo: 'vehicules' },
];
