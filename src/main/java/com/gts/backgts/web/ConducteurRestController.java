package com.gts.backgts.web;

import com.gts.backgts.dto.*;
import com.gts.backgts.services.ConducteurService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.awt.print.Pageable;
import java.io.IOException;
import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/gts/conducteurs")
public class ConducteurRestController {

    private final ConducteurService conducteurService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATEUR')")
    public ResponseEntity<ConducteurResponse> create(@ModelAttribute ConducteurRequest conducteurRequest) throws IOException {
        return ResponseEntity.ok(conducteurService.createConducteur(conducteurRequest));
    }

    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATEUR','COMPTABLE')")
    public ResponseEntity<List<ConducteurResponse>> getAll() {
        return ResponseEntity.ok(conducteurService.getAllConducteurs());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATEUR','COMPTABLE')")
    public ResponseEntity<ConducteurDetailResponse> getById(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.max(size, 1);
        System.out.println("conducteurService.getConducteurDetailWithMissionByID(id, PageRequest.of(page, size) : " + conducteurService.getConducteurDetailWithMissionByID(id, PageRequest.of(page, size)));
        return ResponseEntity.ok(conducteurService.getConducteurDetailWithMissionByID(id, PageRequest.of(page, size)));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATEUR')")
    public ResponseEntity<ConducteurResponse> update(
            @PathVariable Long id,
            @ModelAttribute ConducteurRequest request) throws IOException {
        return ResponseEntity.ok(conducteurService.updateConducteur(id, request));
    }

    @PatchMapping("/{id}/desactiver")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ConducteurResponse> desactiver(@PathVariable Long id) {
        return ResponseEntity.ok(conducteurService.desactiverConducteur(id));
    }

    @GetMapping("/inactifs")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ConducteurResponse>> getConducteursInactifs() {
        return ResponseEntity.ok(conducteurService.getAllConducteursInactifs());
    }

    @PatchMapping("/{id}/reactiver")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ConducteurResponse> reactiverConducteur(@PathVariable Long id) {
        return ResponseEntity.ok(conducteurService.reactiverConducteur(id));
    }

    @GetMapping("/{id}/images")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATEUR')")
    public ResponseEntity<ConducteurImagesResponse> getImages(@PathVariable Long id) {
        return ResponseEntity.ok(conducteurService.getConducteurImages(id));
    }
}
