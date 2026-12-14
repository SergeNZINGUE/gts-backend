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

        // Corps de la facture : lignes de location
        List<LocationLigneDTO> locations,

        // Client (déduit de la première location)
        Long clientId,
        String clientNom,

        // Totaux
        Double montantHT,
        Double montantTTC,

        // Paiements
        List<ReglementDTO> reglements
) {

    public record LocationLigneDTO(
            Long id,
            String codeLocation,
            String siteLocation,
            String designationEngin,
            String immatriculationEngin,
            Long coutUnitaire,
            String uniteFacturation,   // "Jour" | "Heure"
            Integer quantite,
            Double coutTotal,
            // Annexe : missions de cette location sur cette facture
            List<MissionAnnexeDTO> missions
    ) {}

    public record MissionAnnexeDTO(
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
