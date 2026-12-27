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

        // Location principale (rétrocompatibilité)
        Long locationId,
        String codeLocation,
        String siteLocation,

        // Infos légales client
        Long clientId,
        String clientNom,
        String clientAdresse,
        String clientRccm,
        String clientIfu,
        String clientRegimeFiscal,
        String clientTel,
        String clientEmail,

        // Calculs
        Double montantHT,
        Double montantTTC,

        // Locations avec détail engin
        List<LocationFactureeDTO> locations,

        // Relations
        List<MissionFactureeDTO> missionsFacturees,
        List<ReglementDTO> reglements
) {

    public record LocationFactureeDTO(
            Long id,
            String codeLocation,
            String siteLocation,
            String codeEngin,
            String enginMarque,
            String enginModel,
            String enginImmatriculation
    ) {}

    public record MissionFactureeDTO(
            Long id,
            Long locationId,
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
