import { ClaimStatus, ClaimType, PaymentMode, PaymentStatus, ReservationStatus } from '../core/models';

export const RESERVATION_LABEL: Record<ReservationStatus, { text: string; tone: string }> = {
  EN_ATTENTE: { text: 'En attente', tone: 'warn' },
  CONFIRMEE: { text: 'Confirmée', tone: 'good' },
  EN_COURS: { text: 'En cours', tone: 'info' },
  TERMINEE: { text: 'Terminée', tone: '' },
  ANNULEE: { text: 'Annulée', tone: 'bad' },
};

export const CLAIM_LABEL: Record<ClaimStatus, { text: string; tone: string }> = {
  DECLARE: { text: 'Déclaré', tone: 'warn' },
  EN_EXPERTISE: { text: 'En expertise', tone: 'info' },
  ACCEPTE: { text: 'Accepté', tone: 'good' },
  REFUSE: { text: 'Refusé', tone: 'bad' },
  CLOTURE: { text: 'Clôturé', tone: '' },
};

export const PAYMENT_LABEL: Record<PaymentStatus, { text: string; tone: string }> = {
  EN_ATTENTE: { text: 'En attente', tone: 'warn' },
  VALIDE: { text: 'Validé', tone: 'good' },
  ECHOUE: { text: 'Échoué', tone: 'bad' },
  REMBOURSE: { text: 'Remboursé', tone: '' },
};

export const PAYMENT_MODES: { value: PaymentMode; text: string }[] = [
  { value: 'CARTE', text: 'Carte' },
  { value: 'ESPECES', text: 'Espèces' },
  { value: 'VIREMENT', text: 'Virement' },
];

export const CLAIM_TYPES: { value: ClaimType; text: string }[] = [
  { value: 'ACCIDENT', text: 'Accident' },
  { value: 'VOL', text: 'Vol' },
  { value: 'BRIS_DE_GLACE', text: 'Bris de glace' },
  { value: 'VANDALISME', text: 'Vandalisme' },
  { value: 'AUTRE', text: 'Autre' },
];

/** Transitions autorisées par StatutSinistre.peutPasserA() dans Insurance Service. */
export const NEXT_CLAIM_STATUS: Record<ClaimStatus, ClaimStatus[]> = {
  DECLARE: ['EN_EXPERTISE'],
  EN_EXPERTISE: ['ACCEPTE', 'REFUSE'],
  ACCEPTE: ['CLOTURE'],
  REFUSE: ['CLOTURE'],
  CLOTURE: [],
};
