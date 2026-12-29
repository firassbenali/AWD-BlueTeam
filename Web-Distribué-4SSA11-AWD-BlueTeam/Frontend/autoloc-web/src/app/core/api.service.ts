import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { config } from './config';
import {
  Category, Claim, ClaimRequest, ClaimStatus, Insurance, InsurancePrice, Payment, PaymentMode, PaymentStatus, RegisterRequest,
  Reservation, ReservationRequest, UserProfile, Vehicle,
} from './models';

/** Tous les appels passent par la Gateway (/api/...), qui route vers le bon microservice via Eureka. */
@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);
  private readonly api = config.api;

  // User
  me() { return this.http.get<UserProfile>(`${this.api}/users/me`); }
  register(body: RegisterRequest) { return this.http.post<UserProfile>(`${this.api}/users/register`, body); }

  // Vehicle
  vehicles(status?: string) {
    return this.http.get<Vehicle[]>(`${this.api}/vehicles`, { params: status ? { status } : {} });
  }
  vehicle(id: number) { return this.http.get<Vehicle>(`${this.api}/vehicles/${id}`); }
  categories() { return this.http.get<Category[]>(`${this.api}/categories`); }

  // Insurance
  insurances() { return this.http.get<Insurance[]>(`${this.api}/insurances`); }
  insurancePrice(id: number, nbJours: number) {
    return this.http.get<InsurancePrice>(`${this.api}/insurances/${id}/prix`, { params: { nbJours } });
  }
  claims(filter: { clientId?: number; statut?: ClaimStatus } = {}) {
    return this.http.get<Claim[]>(`${this.api}/claims`, { params: { ...filter } as Record<string, string | number> });
  }
  declareClaim(body: ClaimRequest) { return this.http.post<Claim>(`${this.api}/claims`, body); }
  changeClaimStatus(id: number, statut: ClaimStatus) {
    return this.http.patch<Claim>(`${this.api}/claims/${id}/status`, { statut });
  }

  // Reservation
  reservations(clientId?: number) {
    return this.http.get<Reservation[]>(`${this.api}/reservations`, { params: clientId ? { clientId } : {} });
  }
  book(body: ReservationRequest) { return this.http.post<Reservation>(`${this.api}/reservations`, body); }
  confirmReservation(id: number) { return this.http.patch<Reservation>(`${this.api}/reservations/${id}/confirm`, {}); }
  cancelReservation(id: number) { return this.http.patch<Reservation>(`${this.api}/reservations/${id}/cancel`, {}); }
  markReservationPaid(id: number) { return this.http.patch<Reservation>(`${this.api}/reservations/${id}/pay`, {}); }

  // Payment
  payments(filter: { reservationId?: number; statut?: PaymentStatus } = {}) {
    return this.http.get<Payment[]>(`${this.api}/paiements`, { params: { ...filter } as Record<string, string | number> });
  }
  createPayment(reservationId: number, montant: number, mode: PaymentMode) {
    return this.http.post<Payment>(`${this.api}/paiements`, { reservationId, montant, mode });
  }
  paymentAction(id: string, action: 'validation' | 'remboursement' | 'echec') {
    return this.http.post<Payment>(`${this.api}/paiements/${id}/${action}`, {});
  }
}

/** Message lisible à partir d'une erreur du serveur (ProblemDetail ou ApiError). */
export function errorMessage(err: unknown): string {
  if (err instanceof HttpErrorResponse) {
    const body = err.error as { detail?: string; message?: string; errors?: Record<string, string> } | null;
    const fields = body?.errors ? Object.values(body.errors).join(' · ') : '';
    if (err.status === 0) return 'Serveur injoignable : la Gateway (port 8090) est-elle démarrée ?';
    if (err.status === 401) return 'Session expirée : reconnectez-vous.';
    if (err.status === 403) return 'Action réservée à un autre rôle (403).';
    return [body?.detail ?? body?.message ?? `Erreur ${err.status}`, fields].filter(Boolean).join(' — ');
  }
  return 'Erreur inattendue.';
}

/** Nombre de jours de location, bornes incluses (même règle que Reservation Service). */
export function rentalDays(start: string, end: string): number {
  if (!start || !end) return 0;
  const days = (Date.parse(end) - Date.parse(start)) / 86_400_000 + 1;
  return Number.isFinite(days) && days > 0 ? Math.round(days) : 0;
}
