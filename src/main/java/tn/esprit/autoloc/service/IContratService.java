package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.repository.AgenceChiffreAffairesProjection;
import tn.esprit.autoloc.web.dto.ContratResponseDto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface IContratService {
    Contrat create(Contrat contrat);

    Contrat findById(Long id);

    List<Contrat> findAll();

    Contrat update(Long id, Contrat contrat);

    void deleteById(Long id);

    ContratResponseDto affecterContratAReservation(
            LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin);

    List<Contrat> findByClientNomAndPrenom(String nom, String prenom);

    List<AgenceChiffreAffairesProjection> calculerChiffreAffairesParAgence();

    List<Contrat> findArrivantAEcheanceDansHeures(long heures);
}
