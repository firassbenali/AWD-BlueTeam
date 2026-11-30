package tn.esprit.carrental.insurance.entity;

import java.util.Set;

/**
 * Cycle de vie d'un sinistre :
 * DECLARE -> EN_EXPERTISE -> ACCEPTE | REFUSE -> CLOTURE
 */
public enum StatutSinistre {
    DECLARE,
    EN_EXPERTISE,
    ACCEPTE,
    REFUSE,
    CLOTURE;

    /** Indique si on peut passer de ce statut au statut cible (sinon : 409 Conflict). */
    public boolean peutPasserA(StatutSinistre cible) {
        return switch (this) {
            case DECLARE -> cible == EN_EXPERTISE;
            case EN_EXPERTISE -> Set.of(ACCEPTE, REFUSE).contains(cible);
            case ACCEPTE, REFUSE -> cible == CLOTURE;
            case CLOTURE -> false;
        };
    }
}
