package tn.esprit.autoloc.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.VehiculeRequestDto;
import tn.esprit.autoloc.web.dto.VehiculeResponseDto;
import tn.esprit.autoloc.web.mapper.VehiculeMapper;
import tn.esprit.autoloc.domain.CategorieVehicule;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
public class VehiculeController {
    private final IVehiculeService vehiculeService;
    private final VehiculeMapper vehiculeMapper;

    @PostMapping
    public ResponseEntity<VehiculeResponseDto> create(@Valid @RequestBody VehiculeRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vehiculeMapper.toDto(vehiculeService.create(vehiculeMapper.toEntity(dto))));
    }

    @PutMapping("/{idVehicule}/equipements/{idEquipement}")
    public VehiculeResponseDto affecterVehiculeAEquipement(
            @PathVariable Long idVehicule,
            @PathVariable Long idEquipement) {
        return vehiculeService.affecterVehiculeAEquipement(idVehicule, idEquipement);
    }

    @PostMapping("/{immatriculation}/maintenance")
    public VehiculeResponseDto affecterMaintenanceAvehicule(
            @PathVariable String immatriculation,
            @RequestParam String description) {
        return vehiculeService.affecterMaintenanceAvehicule(description, immatriculation);
    }

    @GetMapping("/{id}")
    public VehiculeResponseDto findById(@PathVariable Long id) {
        return vehiculeMapper.toDto(vehiculeService.findById(id));
    }

    @GetMapping
    public List<VehiculeResponseDto> findAll() {
        return vehiculeService.findAll().stream().map(vehiculeMapper::toDto).toList();
    }

    @GetMapping("/disponibles")
    @Operation(summary = "Véhicules disponibles", description = "Recherche les véhicules disponibles dans une ville et une catégorie, sans réservation chevauchant la période. Les bornes sont interprétées selon dateDébut < fin demandée et dateFin > début demandé.")
    @ApiResponse(responseCode = "200", description = "Liste des véhicules disponibles pour la période.")
    @ApiResponse(responseCode = "400", description = "Ville, catégorie ou période invalide.")
    public List<VehiculeResponseDto> findDisponibles(
            @Parameter(description = "Ville de l'agence", example = "Tunis")
            @RequestParam String ville,
            @Parameter(description = "Catégorie du véhicule", example = "SUV")
            @RequestParam CategorieVehicule categorie,
            @Parameter(description = "Début de la période (ISO yyyy-MM-dd)", example = "2026-07-01")
            @RequestParam LocalDate dateDebut,
            @Parameter(description = "Fin de la période (ISO yyyy-MM-dd)", example = "2026-07-10")
            @RequestParam LocalDate dateFin) {
        return vehiculeService.trouverVehiculesDisponibles(
                        ville, categorie, dateDebut, dateFin)
                .stream().map(vehiculeMapper::toDto).toList();
    }

    @PutMapping("/{id}")
    public VehiculeResponseDto update(@PathVariable Long id, @Valid @RequestBody VehiculeRequestDto dto) {
        return vehiculeMapper.toDto(vehiculeService.update(id, vehiculeMapper.toEntity(dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        vehiculeService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
