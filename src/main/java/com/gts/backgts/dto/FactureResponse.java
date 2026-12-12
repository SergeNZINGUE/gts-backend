package com.gts.backgts.dto;

import com.gts.backgts.enums.StatutMission;

import java.time.LocalDate;
import java.util.List;

public record FactureResponse(
        Long id,
        LocalDate dateEmission,
        Double tauxTVA,
        String etatPaiement,
        LocalDate dateCreation,
        LocalDate dateModification,

        // Locations (une ou plusieurs)
        List<LocationSummaryDTO> locations,

        // Client (déduit de la première location)
        Long clientId,
        String clientNom,

        // Calculs
        Double montantHT,
        Double montantTTC,

        // Relations
        List<MissionFactureeDTO> missionsFacturees,
        List<ReglementDTO> reglements
) {

    public record LocationSummaryDTO(
            Long id,
            String codeLocation,
            String siteLocation,
            String codeEngin
    ) {}

    public record MissionFactureeDTO(
            Long id,
            String codeMission,
            String lieuMission,
            Double nbHeures,
            Double tarifHoraireApplique,
            Double sousTotal,
            StatutMission statutMission
    ) {}

    public record ReglementDTO(
            Long id,
            LocalDate dateReglement,
            Double montantVerse,
            String modePaiement
    ) {}
}
