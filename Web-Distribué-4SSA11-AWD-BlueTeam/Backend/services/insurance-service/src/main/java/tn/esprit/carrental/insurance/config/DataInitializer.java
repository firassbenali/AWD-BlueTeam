package tn.esprit.carrental.insurance.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import tn.esprit.carrental.insurance.entity.Assurance;
import tn.esprit.carrental.insurance.entity.TypeCouverture;
import tn.esprit.carrental.insurance.repository.AssuranceRepository;

import java.math.BigDecimal;

/** Insère les 3 formules de base au premier démarrage (base vide), pour pouvoir tester tout de suite. */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final AssuranceRepository assuranceRepository;

    public DataInitializer(AssuranceRepository assuranceRepository) {
        this.assuranceRepository = assuranceRepository;
    }

    @Override
    public void run(String... args) {
        if (assuranceRepository.count() > 0) {
            return;
        }
        assuranceRepository.save(formule("Basique", TypeCouverture.BASIQUE,
                "Responsabilité civile uniquement", "10.00", "1500.00", "20000.00"));
        assuranceRepository.save(formule("Confort", TypeCouverture.CONFORT,
                "Responsabilité civile + bris de glace + vol", "20.00", "800.00", "50000.00"));
        assuranceRepository.save(formule("Tous risques", TypeCouverture.TOUS_RISQUES,
                "Couverture complète, franchise réduite", "35.00", "300.00", "100000.00"));
        log.info("3 formules d'assurance de base insérées");
    }

    private Assurance formule(String nom, TypeCouverture type, String description,
                              String prix, String franchise, String plafond) {
        Assurance a = new Assurance();
        a.setNom(nom);
        a.setType(type);
        a.setDescription(description);
        a.setPrixParJour(new BigDecimal(prix));
        a.setFranchise(new BigDecimal(franchise));
        a.setPlafondCouverture(new BigDecimal(plafond));
        a.setActive(true);
        return a;
    }
}
