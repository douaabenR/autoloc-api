package tn.esprit.autoloc.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Contrat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IContratRepository extends JpaRepository<Contrat, Long> {

    @EntityGraph(attributePaths = "reservation")
    List<Contrat> findByReservation_DateFinBetween(LocalDate dateDebut, LocalDate dateFin);

    List<Contrat> findByReservation_Client_NomAndReservation_Client_Prenom(
            String nom, String prenom);

    @Query("""
            select a.idAgence as idAgence, a.nom as nom, a.ville as ville,
                   sum(c.montantTotal) as chiffreAffaires
            from Contrat c
            join c.reservation r
            join r.vehicule v
            join v.agence a
            group by a.idAgence, a.nom, a.ville
            order by a.nom
            """)
    List<AgenceChiffreAffairesProjection> calculerChiffreAffairesParAgence();

    @Query("""
            select c
            from Contrat c
            where c.reservation.dateFin between :dateDebut and :dateFin
            """)
    List<Contrat> findByReservationDateFinBetween(
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin);

    Optional<Contrat> findByReservation_IdReservation(Long reservationId);
}
