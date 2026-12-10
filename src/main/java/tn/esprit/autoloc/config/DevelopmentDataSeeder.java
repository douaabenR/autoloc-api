package tn.esprit.autoloc.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Component
@Profile("dev & !prod")
@ConditionalOnProperty(prefix = "app.seed", name = "enabled", havingValue = "true")
@RequiredArgsConstructor
@Slf4j
public class DevelopmentDataSeeder implements ApplicationRunner {

    private static final List<AgencySeed> AGENCIES = List.of(
            new AgencySeed("TUNIS", "AutoLoc Test Tunis", "Tunis",
                    "10 avenue Habib Bourguiba", "71000001"),
            new AgencySeed("SOUSSE", "AutoLoc Test Sousse", "Sousse",
                    "20 avenue de la République", "73000002"),
            new AgencySeed("SFAX", "AutoLoc Test Sfax", "Sfax",
                    "30 route de Tunis", "74000003"));

    private static final List<ClientSeed> CLIENTS = List.of(
            new ClientSeed("seed.amine.benali@autoloc.test", "Ben Ali", "Amine",
                    "20000001", "SEED-PERMIS-001"),
            new ClientSeed("seed.client02@autoloc.test", "Test Client 02", "Nadia",
                    "20000002", "SEED-PERMIS-002"),
            new ClientSeed("seed.client03@autoloc.test", "Test Client 03", "Yassine",
                    "20000003", "SEED-PERMIS-003"),
            new ClientSeed("seed.client04@autoloc.test", "Test Client 04", "Salma",
                    "20000004", "SEED-PERMIS-004"),
            new ClientSeed("seed.client05@autoloc.test", "Test Client 05", "Karim",
                    "20000005", "SEED-PERMIS-005"),
            new ClientSeed("seed.client06@autoloc.test", "Test Client 06", "Meriem",
                    "20000006", "SEED-PERMIS-006"));

    private static final List<VehicleSeed> VEHICLES = List.of(
            new VehicleSeed("SEED-TN-SUV-01", "TUNIS", "Toyota", "RAV4",
                    CategorieVehicule.SUV, "95.00"),
            new VehicleSeed("SEED-TN-SUV-02", "TUNIS", "Hyundai", "Tucson",
                    CategorieVehicule.SUV, "90.00"),
            new VehicleSeed("SEED-TN-BER-01", "TUNIS", "Peugeot", "508",
                    CategorieVehicule.BERLINE, "75.00"),
            new VehicleSeed("SEED-SO-SUV-01", "SOUSSE", "Kia", "Sportage",
                    CategorieVehicule.SUV, "88.00"),
            new VehicleSeed("SEED-SF-CIT-01", "SFAX", "Renault", "Clio",
                    CategorieVehicule.CITADINE, "55.00"),
            new VehicleSeed("SEED-SO-UTL-01", "SOUSSE", "Fiat", "Doblo",
                    CategorieVehicule.UTILITAIRE, "70.00"),
            new VehicleSeed("SEED-TN-BER-02", "TUNIS", "Volkswagen", "Passat",
                    CategorieVehicule.BERLINE, "82.00"));

    private static final List<ReservationSeed> RESERVATIONS = List.of(
            new ReservationSeed(0, 0, 9, 2, "1250.00"),
            new ReservationSeed(0, 0, 12, 2, "450.00"),
            new ReservationSeed(0, 2, 2, 2, "900.00"),
            new ReservationSeed(0, 3, 17, 2, "1800.00"),
            new ReservationSeed(0, 4, -5, 2, "650.00"),
            new ReservationSeed(0, 5, 22, 2, "1200.00"),
            new ReservationSeed(1, 0, 0, 2, "700.00"),
            new ReservationSeed(1, 2, 30, 2, "1100.00"),
            new ReservationSeed(1, 3, 30, 2, "800.00"),
            new ReservationSeed(1, 4, 30, 2, "500.00"),
            new ReservationSeed(1, 5, 30, 2, "1300.00"),
            new ReservationSeed(2, 0, 40, 2, "500.00"),
            new ReservationSeed(2, 2, 40, 2, "1250.00"),
            new ReservationSeed(2, 3, 40, 2, "600.00"),
            new ReservationSeed(2, 6, 40, 2, "700.00"),
            new ReservationSeed(3, 0, 50, 2, "900.00"),
            new ReservationSeed(3, 2, 50, 2, "400.00"),
            new ReservationSeed(3, 6, 50, 2, "1050.00"),
            new ReservationSeed(4, 3, 60, 2, "850.00"),
            new ReservationSeed(4, 5, 60, 2, "450.00"),
            new ReservationSeed(5, 4, 70, 2, "750.00"));

    private final IAgenceRepository agenceRepository;
    private final IClientRepository clientRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final IReservationRepository reservationRepository;
    private final IContratRepository contratRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        LocalDate today = LocalDate.now();
        Map<String, Agence> agencies = seedAgencies();
        List<Client> clients = seedClients(today);
        List<Vehicule> vehicles = seedVehicles(agencies);
        seedReservationsAndContracts(today, clients, vehicles);
        log.info("Seed de développement idempotent terminé : {} clients, {} agences, {} véhicules, {} réservations.",
                clients.size(), agencies.size(), vehicles.size(), RESERVATIONS.size());
    }

    private Map<String, Agence> seedAgencies() {
        Map<String, Agence> agencies = new HashMap<>();
        for (AgencySeed seed : AGENCIES) {
            Agence agence = agenceRepository.findFirstByNomAndVille(seed.nom(), seed.ville())
                    .orElseGet(Agence::new);
            agence.setNom(seed.nom());
            agence.setVille(seed.ville());
            agence.setAdresse(seed.adresse());
            agence.setTelephone(seed.telephone());
            agencies.put(seed.key(), agenceRepository.save(agence));
        }
        return agencies;
    }

    private List<Client> seedClients(LocalDate today) {
        List<Client> clients = new ArrayList<>();
        for (int i = 0; i < CLIENTS.size(); i++) {
            ClientSeed seed = CLIENTS.get(i);
            Client client = clientRepository.findByEmail(seed.email()).orElseGet(Client::new);
            client.setNom(seed.nom());
            client.setPrenom(seed.prenom());
            client.setEmail(seed.email());
            client.setTelephone(seed.telephone());
            client.setNumPermis(seed.numPermis());
            if (client.getDateInscription() == null) {
                client.setDateInscription(today.minusMonths(6).minusDays(i));
            }
            clients.add(clientRepository.save(client));
        }
        return clients;
    }

    private List<Vehicule> seedVehicles(Map<String, Agence> agencies) {
        List<Vehicule> vehicles = new ArrayList<>();
        for (VehicleSeed seed : VEHICLES) {
            Vehicule vehicule = vehiculeRepository.findByImmatriculation(seed.immatriculation())
                    .orElseGet(Vehicule::new);
            vehicule.setImmatriculation(seed.immatriculation());
            vehicule.setMarque(seed.marque());
            vehicule.setModele(seed.modele());
            vehicule.setCategorie(seed.categorie());
            vehicule.setTarifJournalier(new BigDecimal(seed.tarifJournalier()));
            vehicule.setStatut(StatutVehicule.DISPONIBLE);
            vehicule.setAgence(agencies.get(seed.agencyKey()));
            vehicles.add(vehiculeRepository.save(vehicule));
        }
        return vehicles;
    }

    private void seedReservationsAndContracts(
            LocalDate today, List<Client> clients, List<Vehicule> vehicles) {
        List<Reservation> allReservations = new ArrayList<>(reservationRepository.findAll());
        Map<String, Integer> pairOccurrences = new HashMap<>();

        for (ReservationSeed seed : RESERVATIONS) {
            Client client = clients.get(seed.clientIndex());
            Vehicule vehicle = vehicles.get(seed.vehicleIndex());
            String pairKey = client.getIdClient() + ":" + vehicle.getIdVehicule();
            int occurrence = pairOccurrences.merge(pairKey, 1, Integer::sum) - 1;

            List<Reservation> pairReservations = allReservations.stream()
                    .filter(existing -> Objects.equals(existing.getClient().getIdClient(), client.getIdClient())
                            && Objects.equals(existing.getVehicule().getIdVehicule(), vehicle.getIdVehicule()))
                    .sorted(Comparator.comparing(Reservation::getIdReservation))
                    .toList();

            Reservation reservation = occurrence < pairReservations.size()
                    ? pairReservations.get(occurrence)
                    : new Reservation();
            LocalDate dateDebut = today.plusDays(seed.startOffsetDays());
            LocalDate dateFin = dateDebut.plusDays(seed.durationDays());
            reservation.setDateDebut(dateDebut);
            reservation.setDateFin(dateFin);
            reservation.setStatut(dateFin.isBefore(today)
                    ? StatutReservation.TERMINEE : StatutReservation.CONFIRMEE);
            reservation.setClient(client);
            reservation.setVehicule(vehicle);
            reservation = reservationRepository.save(reservation);
            if (occurrence >= pairReservations.size()) {
                allReservations.add(reservation);
            }

            Contrat contrat = contratRepository.findByReservation_IdReservation(
                            reservation.getIdReservation())
                    .orElseGet(Contrat::new);
            contrat.setDateSignature(today.minusDays(30));
            contrat.setMontantTotal(new BigDecimal(seed.montantTotal()));
            contrat.setValide(true);
            contrat.setReservation(reservation);
            contratRepository.save(contrat);
        }
    }

    private record AgencySeed(
            String key, String nom, String ville, String adresse, String telephone) {
    }

    private record ClientSeed(
            String email, String nom, String prenom, String telephone, String numPermis) {
    }

    private record VehicleSeed(
            String immatriculation, String agencyKey, String marque, String modele,
            CategorieVehicule categorie, String tarifJournalier) {
    }

    private record ReservationSeed(
            int clientIndex, int vehicleIndex, int startOffsetDays,
            int durationDays, String montantTotal) {
    }
}
