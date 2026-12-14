package com.gts.backgts.services;

import com.gts.backgts.dto.FactureMissionsRequest;
import com.gts.backgts.dto.FactureRequest;
import com.gts.backgts.dto.FactureResponse;
import com.gts.backgts.entites.Facture;
import com.gts.backgts.entites.Locations;
import com.gts.backgts.entites.Missions;
import com.gts.backgts.repository.FactureRepository;
import com.gts.backgts.repository.LocationsRepository;
import com.gts.backgts.repository.MissionsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class FactureService {

    private final FactureRepository factureRepository;
    private final LocationsRepository locationsRepository;
    private final MissionsRepository missionsRepository;

    public FactureResponse createFacture(FactureRequest request) {
        List<Locations> locations = locationsRepository.findAllById(request.locationIds());
        if (locations.size() != request.locationIds().size()) {
            throw new IllegalArgumentException("Une ou plusieurs locations sont introuvables");
        }

        Facture facture = new Facture();
        facture.setDateEmission(request.dateEmission());
        facture.setTauxTVA(request.tauxTVA() != null ? request.tauxTVA() : 18.0);
        facture.setEtatPaiement(request.etatPaiement());
        facture.setLocations(locations);
        facture.setDateCreation(LocalDate.now());

        Facture saved = factureRepository.save(facture);

        // Auto-lier toutes les missions non-facturées de chaque location
        List<Missions> missionsALier = locations.stream()
                .flatMap(loc -> loc.getMissions().stream())
                .filter(m -> m.getFacture() == null)
                .collect(Collectors.toList());
        missionsALier.forEach(m -> m.setFacture(saved));
        missionsRepository.saveAll(missionsALier);

        return toResponse(factureRepository.findById(saved.getId()).orElseThrow());
    }

    @Transactional(readOnly = true)
    public List<FactureResponse> getAllFactures() {
        return factureRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public FactureResponse getFactureById(Long id) {
        Facture facture = factureRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Facture introuvable avec id: " + id));
        return toResponse(facture);
    }

    public FactureResponse updateFacture(Long id, FactureRequest request) {
        Facture facture = factureRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Facture introuvable avec id: " + id));

        List<Locations> locations = locationsRepository.findAllById(request.locationIds());
        if (locations.size() != request.locationIds().size()) {
            throw new IllegalArgumentException("Une ou plusieurs locations sont introuvables");
        }

        facture.setDateEmission(request.dateEmission());
        facture.setTauxTVA(request.tauxTVA() != null ? request.tauxTVA() : 18.0);
        facture.setEtatPaiement(request.etatPaiement());
        facture.setLocations(locations);
        facture.setDateModification(LocalDate.now());

        return toResponse(factureRepository.save(facture));
    }

    public FactureResponse updateEtatFacture(Long id, FactureRequest request) {
        Facture facture = factureRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Facture introuvable avec id: " + id));
        facture.setEtatPaiement(request.etatPaiement());
        return toResponse(factureRepository.save(facture));
    }

    public void deleteFacture(Long id) {
        if (!factureRepository.existsById(id)) {
            throw new IllegalArgumentException("Facture introuvable avec id: " + id);
        }
        factureRepository.deleteById(id);
    }

    FactureResponse toResponse(Facture facture) {
        List<Locations> locations = facture.getLocations();
        Locations firstLocation = (locations != null && !locations.isEmpty()) ? locations.get(0) : null;
        var client = (firstLocation != null) ? firstLocation.getClient() : null;

        // Regrouper les missions de la facture par locationId pour les annexes
        Map<Long, List<FactureResponse.MissionAnnexeDTO>> missionsByLoc = facture.getMissionsFacturees().stream()
                .filter(m -> m.getLocation() != null)
                .collect(Collectors.groupingBy(
                        m -> m.getLocation().getId(),
                        Collectors.mapping(m -> new FactureResponse.MissionAnnexeDTO(
                                m.getId(), m.getCodeMission(), m.getLieuMission(),
                                m.getNbHeures(), m.getTarifHoraireApplique(), m.getSousTotal(), m.getStatutMission()
                        ), Collectors.toList())
                ));

        List<FactureResponse.LocationLigneDTO> locationDTOs = (locations != null)
                ? locations.stream().map(loc -> {
                    var engin = loc.getEngins();
                    boolean parJour = loc.getCoutJournalierLocation() != null
                            && loc.getNbJoursLocation() != null && loc.getNbJoursLocation() > 0;
                    Long coutUnit = parJour ? loc.getCoutJournalierLocation() : loc.getCoutHoraireLocation();
                    Integer qte = parJour ? loc.getNbJoursLocation() : loc.getNbHeureLocation();
                    String unite = parJour ? "Jour" : "Heure";
                    Double coutTotal = (coutUnit != null && qte != null) ? coutUnit.doubleValue() * qte : 0.0;

                    String designation = "";
                    if (engin != null) {
                        if (engin.getTypeEngin() != null) designation = engin.getTypeEngin().getLibelle();
                        if (engin.getMarqueEngin() != null) designation += " " + engin.getMarqueEngin();
                        if (engin.getModelEngin() != null) designation += " " + engin.getModelEngin();
                        designation = designation.trim();
                    }

                    return new FactureResponse.LocationLigneDTO(
                            loc.getId(),
                            loc.getCodeLocation(),
                            loc.getSiteLocation(),
                            designation,
                            engin != null ? engin.getImmatriculationEngin() : null,
                            coutUnit,
                            unite,
                            qte,
                            coutTotal,
                            missionsByLoc.getOrDefault(loc.getId(), List.of())
                    );
                }).toList()
                : List.of();

        return new FactureResponse(
                facture.getId(),
                facture.getDateEmission(),
                facture.getTauxTVA(),
                facture.getEtatPaiement(),
                facture.getDateCreation(),
                facture.getDateModification(),
                locationDTOs,
                client != null ? client.getId() : null,
                client != null ? client.getDesignationEntreprise() : null,
                facture.getMontantHT(),
                facture.getMontantTTC(),
                facture.getReglements().stream()
                        .map(r -> new FactureResponse.ReglementDTO(
                                r.getId(), r.getDateReglement(), r.getMontantVerse(), r.getModePaiement()
                        )).toList()
        );
    }

    public FactureResponse affecterMissionsAFacture(Long factureId, FactureMissionsRequest request) {
        Facture facture = factureRepository.findById(factureId)
                .orElseThrow(() -> new IllegalArgumentException("Facture introuvable avec id: " + factureId));

        List<Missions> missions = missionsRepository.findAllById(request.missionIds());
        if (missions.size() != request.missionIds().size()) {
            throw new IllegalArgumentException("Une ou plusieurs missions sont introuvables");
        }

        missions.forEach(m -> m.setFacture(facture));
        missionsRepository.saveAll(missions);
        facture.setDateModification(LocalDate.now());

        return toResponse(factureRepository.save(facture));
    }
}
