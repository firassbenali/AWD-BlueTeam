package tn.esprit.carrental.insurance.health;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;
import tn.esprit.carrental.insurance.repository.AssuranceRepository;

/**
 * HealthIndicator personnalisé (atelier Actuator) : apparaît dans /actuator/health
 * sous le nom "insuranceCatalog".
 * - UP avec le nombre de formules actives
 * - DOWN si le catalogue ne peut pas être lu (base indisponible)
 */
@Component("insuranceCatalog")
public class InsuranceCatalogHealthIndicator implements HealthIndicator {

    private final AssuranceRepository assuranceRepository;

    public InsuranceCatalogHealthIndicator(AssuranceRepository assuranceRepository) {
        this.assuranceRepository = assuranceRepository;
    }

    @Override
    public Health health() {
        try {
            long actives = assuranceRepository.countByActiveTrue();
            Health.Builder builder = Health.up().withDetail("formulesActives", actives);
            if (actives == 0) {
                builder.withDetail("avertissement",
                        "aucune formule active : les clients ne peuvent pas choisir d'assurance");
            }
            return builder.build();
        } catch (Exception e) {
            return Health.down().withDetail("erreur", "catalogue des formules illisible")
                    .withException(e).build();
        }
    }
}
