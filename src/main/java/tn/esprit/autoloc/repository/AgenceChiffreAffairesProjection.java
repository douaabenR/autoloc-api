package tn.esprit.autoloc.repository;

import java.math.BigDecimal;

public interface AgenceChiffreAffairesProjection {
    Long getIdAgence();

    String getNom();

    String getVille();

    BigDecimal getChiffreAffaires();
}
