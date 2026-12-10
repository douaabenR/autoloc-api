package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {

    Optional<Reservation> findFirstByDateDebutAndDateFin(
            LocalDate dateDebut, LocalDate dateFin);

    List<Reservation> findByDateFinLessThanEqualAndStatutNot(
            LocalDate dateFin, StatutReservation statut);

    boolean existsByVehicule_IdVehiculeAndIdReservationNotAndStatutAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
            Long vehiculeId,
            Long reservationId,
            StatutReservation statut,
            LocalDate dateDebut,
            LocalDate dateFin);

    List<Reservation> findByClient_IdClientAndVehicule_IdVehiculeAndDateFinBetweenOrderByDateFinDesc(
            Long clientId, Long vehiculeId, LocalDate dateDebut, LocalDate dateFin);

    @Query("""
            select c.idClient as idClient, c.nom as nom, c.prenom as prenom,
                   count(r) as nombreReservations
            from Client c
            left join c.reservations r
            group by c.idClient, c.nom, c.prenom
            order by count(r) desc
            """)
    List<ClientReservationCountProjection> trouverTopClientsParReservations(Pageable pageable);
}
