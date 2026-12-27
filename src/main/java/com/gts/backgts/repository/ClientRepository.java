package com.gts.backgts.repository;

import com.gts.backgts.entites.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {

    Optional<Client> findById(Long id);
    Client findByDescriptionEntreprise(String descriptionEntreprise);
    List<Client> findByDescriptionEntrepriseContaining(String descriptionEntreprise);
    List<Client> findByActiviteClient_CodeActClt(String codeActivite);

    @Query("SELECT c FROM Client c WHERE c.actif IS NULL OR c.actif = true")
    List<Client> findAllActifs();

    @Query("SELECT c FROM Client c WHERE c.actif = false")
    List<Client> findAllInactifs();
}
