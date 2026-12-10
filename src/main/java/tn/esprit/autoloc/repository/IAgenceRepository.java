package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Agence;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {
    List<Agence> findDistinctByVehicules_Reservations_Contrat_MontantTotalGreaterThan(
            BigDecimal montant);

    Optional<Agence> findFirstByNomAndVille(String nom, String ville);
}