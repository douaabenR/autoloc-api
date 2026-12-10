package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {

    Optional<Vehicule> findByImmatriculation(String immatriculation);

    @Query("""
            select v
            from Vehicule v
            where v.agence.ville = :ville
              and v.categorie = :categorie
              and v.statut = :statut
              and not exists (
                  select r.idReservation
                  from Reservation r
                  where r.vehicule = v
                    and r.dateDebut < :dateFin
                    and r.dateFin > :dateDebut
              )
            """)
    List<Vehicule> trouverVehiculesDisponibles(
            @Param("ville") String ville,
            @Param("categorie") CategorieVehicule categorie,
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin,
            @Param("statut") StatutVehicule statut);
}