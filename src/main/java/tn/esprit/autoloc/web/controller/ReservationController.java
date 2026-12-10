package tn.esprit.autoloc.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.service.IReservationService;
import tn.esprit.autoloc.web.dto.ReservationRequestDto;
import tn.esprit.autoloc.web.dto.ReservationResponseDto;
import tn.esprit.autoloc.web.mapper.ReservationMapper;
import tn.esprit.autoloc.web.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.repository.ClientReservationCountProjection;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
public class ReservationController {
    private final IReservationService reservationService;
    private final ReservationMapper reservationMapper;

    @PostMapping
    public ResponseEntity<ReservationResponseDto> create(@Valid @RequestBody ReservationRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reservationMapper.toDto(reservationService.create(reservationMapper.toEntity(dto))));
    }

    @PutMapping("/{id}/client")
    public ReservationResponseDto affecterReservationAClient(
            @PathVariable Long id,
            @RequestParam String nom,
            @RequestParam String prenom) {
        return reservationService.affecterReservationAClient(id, nom, prenom);
    }

    @PostMapping("/avec-contrat")
    public ResponseEntity<ReservationResponseDto> creerReservationEtContratAssocie(
            @Valid @RequestBody ReservationWithContratRequestDTO requestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reservationService.creerReservationEtContratAssocie(requestDTO));
    }

    @GetMapping("/{id}")
    public ReservationResponseDto findById(@PathVariable Long id) {
        return reservationMapper.toDto(reservationService.findById(id));
    }

    @GetMapping
    public List<ReservationResponseDto> findAll() {
        return reservationService.findAll().stream().map(reservationMapper::toDto).toList();
    }

    @GetMapping("/client/{clientId}/vehicule/{vehiculeId}/entre-dates")
    @Operation(summary = "Réservations d'un client pour un véhicule", description = "Filtre par client, véhicule et date de fin comprise dans la période, avec un tri décroissant par date de fin.")
    @ApiResponse(responseCode = "200", description = "Liste des réservations filtrées.")
    @ApiResponse(responseCode = "400", description = "Paramètres ou période de dates invalides.")
    public List<ReservationResponseDto> findByClientVehiculeAndPeriod(
            @Parameter(description = "Identifiant du client", example = "1")
            @PathVariable Long clientId,
            @Parameter(description = "Identifiant du véhicule", example = "2")
            @PathVariable Long vehiculeId,
            @Parameter(description = "Borne inférieure inclusive (ISO yyyy-MM-dd)", example = "2026-06-01")
            @RequestParam LocalDate dateDebut,
            @Parameter(description = "Borne supérieure inclusive (ISO yyyy-MM-dd)", example = "2026-06-30")
            @RequestParam LocalDate dateFin) {
        return reservationService.findByClientVehiculeAndDateFinBetween(
                        clientId, vehiculeId, dateDebut, dateFin)
                .stream().map(reservationMapper::toDto).toList();
    }

    @GetMapping("/top-clients")
    @Operation(summary = "Top 5 des clients", description = "Classe les clients par nombre de réservations décroissant.")
    @ApiResponse(responseCode = "200", description = "Au plus cinq clients et leur nombre de réservations.")
    public List<ClientReservationCountProjection> topCinqClients() {
        return reservationService.trouverTopCinqClients();
    }

    @PutMapping("/{id}")
    public ReservationResponseDto update(@PathVariable Long id, @Valid @RequestBody ReservationRequestDto dto) {
        return reservationMapper.toDto(reservationService.update(id, reservationMapper.toEntity(dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        reservationService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
