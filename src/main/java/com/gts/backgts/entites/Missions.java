package com.gts.backgts.entites;

import com.gts.backgts.enums.ModeCloture;
import com.gts.backgts.enums.StatutMission;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"location", "conducteurMissions", "facture"})
public class Missions implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate dateTravail;
    private Double nbHeures;
    private Double tarifHoraireApplique;
    LocalDate dateCreation;
    LocalDate dateModification;

    @ManyToOne
    @JoinColumn(name = "LOCATION_ID")
    private Locations location;

    @OneToMany(mappedBy = "mission", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ConducteurMission> conducteurMissions = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "FACTURE_ID") // Permet de savoir si la mission est facturée
    private Facture facture;

    private Boolean actif = true;

    public Double getSousTotal() {
        if (nbHeures == null || tarifHoraireApplique == null) return 0.0;
        double heuresArrondies = Math.round(nbHeures * 10.0) / 10.0;
        return heuresArrondies * tarifHoraireApplique;
    }
    private String codeMission;
    private LocalDate dateDebutMission;
    private LocalDate dateFinMission;
    private LocalTime heureDebutMission;
    private LocalTime heureFinMission;
    private Long kmDbtMission;
    private Long kmFinMission;

    private Long compteurDbtMission;
    private Long compteurFinMission;


    private Double carbtDbtMission;   // litres réservoir au départ
    private Double carbtFinMission;   // litres réservoir à l'arrivée
    private String materiauxMission;
    private Long qteMateriauxMission;
    //  private String statutMission;
    @Enumerated(EnumType.STRING)
    private StatutMission statutMission;

    private String observationMission;

    private String prioriteMission;
    private String responsableMission;
    private String lieuMission;
    private String descriptionMission;

    // Nouveaux champs 16052026
    @Enumerated(EnumType.STRING)
    private ModeCloture modeCloture;

    private LocalDateTime dateCloture;

}








