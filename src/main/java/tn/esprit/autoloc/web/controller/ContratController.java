package tn.esprit.autoloc.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.repository.AgenceChiffreAffairesProjection;
import tn.esprit.autoloc.web.dto.ContratRequestDto;
import tn.esprit.autoloc.web.dto.ContratResponseDto;
import tn.esprit.autoloc.web.mapper.ContratMapper;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/contrats")
@RequiredArgsConstructor
public class ContratController {
    private final IContratService contratService;
    private final ContratMapper contratMapper;

    @PostMapping
    public ResponseEntity<ContratResponseDto> create(@Valid @RequestBody ContratRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(contratMapper.toDto(contratService.create(contratMapper.toEntity(dto))));
    }

    @PostMapping("/affecter-reservation")
    public ContratResponseDto affecterContratAReservation(
            @RequestParam LocalDate dateSignature,
            @RequestParam LocalDate dateDebut,
            @RequestParam LocalDate dateFin) {
        return contratService.affecterContratAReservation(dateSignature, dateDebut, dateFin);
    }

    @GetMapping("/{id}")
    public ContratResponseDto findById(@PathVariable Long id) {
        return contratMapper.toDto(contratService.findById(id));
    }

    @GetMapping
    public List<ContratResponseDto> findAll() {
        return contratService.findAll().stream().map(contratMapper::toDto).toList();
    }

    @GetMapping("/client")
    @Operation(summary = "Contrats d'un client", description = "Recherche les contrats à partir du nom et du prénom du client.")
    @ApiResponse(responseCode = "200", description = "Liste des contrats correspondant au client.")
    @ApiResponse(responseCode = "400", description = "Paramètres manquants ou invalides.")
    public List<ContratResponseDto> findByClient(
            @Parameter(description = "Nom du client", example = "Ben Ali")
            @RequestParam String nom,
            @Parameter(description = "Prénom du client", example = "Amine")
            @RequestParam String prenom) {
        return contratService.findByClientNomAndPrenom(nom, prenom)
                .stream().map(contratMapper::toDto).toList();
    }

    @GetMapping("/chiffre-affaires-par-agence")
    @Operation(summary = "Chiffre d'affaires par agence", description = "Somme les montants des contrats et les regroupe par agence.")
    @ApiResponse(responseCode = "200", description = "Identifiant, nom, ville et chiffre d'affaires de chaque agence ayant des contrats.")
    public List<AgenceChiffreAffairesProjection> chiffreAffairesParAgence() {
        return contratService.calculerChiffreAffairesParAgence();
    }

    @GetMapping("/echeance")
    @Operation(
            summary = "Contrats arrivant à échéance",
            description = "Recherche les contrats dont la date de fin de réservation est dans la fenêtre demandée. La date de fin stockée est un LocalDate : le résultat a une précision en jours, pas en heures.")
    @ApiResponse(responseCode = "200", description = "Liste des contrats dans la fenêtre date-based.")
    @ApiResponse(responseCode = "400", description = "Nombre d'heures manquant, invalide ou non positif.")
    public List<ContratResponseDto> findArrivantAEcheance(
            @Parameter(description = "Nombre d'heures à partir de maintenant (la donnée stockée reste à la journée)", example = "48")
            @RequestParam long heures) {
        return contratService.findArrivantAEcheanceDansHeures(heures)
                .stream().map(contratMapper::toDto).toList();
    }

    @PutMapping("/{id}")
    public ContratResponseDto update(@PathVariable Long id, @Valid @RequestBody ContratRequestDto dto) {
        return contratMapper.toDto(contratService.update(id, contratMapper.toEntity(dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        contratService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
