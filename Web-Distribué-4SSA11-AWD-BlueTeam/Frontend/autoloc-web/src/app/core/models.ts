export type VehicleStatus = 'DISPONIBLE' | 'LOUE' | 'EN_MAINTENANCE' | string;
export type ReservationStatus = 'EN_ATTENTE' | 'CONFIRMEE' | 'EN_COURS' | 'TERMINEE' | 'ANNULEE';
export type ClaimStatus = 'DECLARE' | 'EN_EXPERTISE' | 'ACCEPTE' | 'REFUSE' | 'CLOTURE';
export type ClaimType = 'ACCIDENT' | 'VOL' | 'BRIS_DE_GLACE' | 'VANDALISME' | 'AUTRE';

export interface Category { id: number; label: string; description?: string; }

export interface Vehicle {
  id: number; plate: string; brand: string; model: string; dailyRate: number;
  status: VehicleStatus; seats: number; categoryId: number; categoryLabel: string;
}

export interface Insurance {
  id: number; nom: string; type: string; description: string;
  prixParJour: number; franchise: number; plafondCouverture: number; active: boolean;
}

export interface InsurancePrice {
  assuranceId: number; nom: string; prixParJour: number; nbJours: number; prixTotal: number; franchise: number;
}

export interface Reservation {
  id: number; clientId: number; vehicleId: number; dateDebut: string; dateFin: string;
  agenceDepartId: number; agenceRetourId: number; montant: number; statut: ReservationStatus;
  assuranceId: number | null; paye: boolean; createdAt: string;
}

export interface ReservationRequest {
  clientId: number; vehicleId: number; dateDebut: string; dateFin: string;
  agenceDepartId: number; agenceRetourId: number; assuranceId?: number; montant?: number;
}

export interface Claim {
  id: number; reservationId: number; vehiculeId: number; clientId: number; assuranceId: number;
  assuranceNom: string; dateSinistre: string; type: ClaimType; description: string;
  montantEstime: number; montantACharge: number; statut: ClaimStatus; dateDeclaration: string;
}

export interface ClaimRequest {
  reservationId: number; vehiculeId: number; clientId: number; assuranceId: number;
  dateSinistre: string; type: ClaimType; description: string; montantEstime: number;
}

export interface UserProfile {
  id: number; email: string; nom: string; prenom: string; telephone?: string; role: string;
  numeroPermis?: string; dateExpirationPermis?: string; numeroCIN?: string;
}

export interface RegisterRequest {
  email: string; password: string; nom: string; prenom: string; telephone?: string; role: 'CLIENT';
  numeroPermis: string; dateExpirationPermis: string; numeroCIN: string;
}

export type PaymentMode = 'CARTE' | 'ESPECES' | 'VIREMENT';
export type PaymentStatus = 'EN_ATTENTE' | 'VALIDE' | 'ECHOUE' | 'REMBOURSE';

/** Paiement (Payment Service, MongoDB : l'identifiant est une chaîne). */
export interface Payment {
  id: string; reference: string; reservationId: number; montant: number;
  mode: PaymentMode; statut: PaymentStatus; datePaiement: string;
}

/** Agences de départ et de retour : de simples numéros côté serveur. */
export const AGENCIES = [
  { id: 1, name: 'Tunis Centre' },
  { id: 2, name: 'Aéroport Tunis-Carthage' },
  { id: 3, name: 'Sousse' },
];
