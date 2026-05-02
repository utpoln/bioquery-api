package com.kallol.bioquery.controller;

import com.kallol.bioquery.dto.DiseaseAssociationDTO;
import com.kallol.bioquery.dto.ProteinDTO;
import com.kallol.bioquery.service.ProteinService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/proteins")
@RequiredArgsConstructor
@Tag(name = "Proteins", description = "Protein-disease association query API")
public class ProteinController {

    private final ProteinService proteinService;

    @GetMapping
    @Operation(summary = "List all proteins (paginated)")
    public ResponseEntity<Page<ProteinDTO.Response>> getAllProteins(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "geneName") String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
        return ResponseEntity.ok(proteinService.getAllProteins(pageable));
    }

    @GetMapping("/{uniprotId}")
    @Operation(summary = "Get protein by UniProt ID with full disease associations")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Protein found"),
        @ApiResponse(responseCode = "404", description = "Protein not found")
    })
    public ResponseEntity<ProteinDTO.DetailResponse> getProtein(
            @PathVariable String uniprotId) {
        return ResponseEntity.ok(proteinService.getProteinByUniprotId(uniprotId));
    }

    @GetMapping("/search")
    @Operation(summary = "Search proteins by gene name, protein name, or UniProt ID")
    public ResponseEntity<Page<ProteinDTO.Response>> searchProteins(
            @Parameter(description = "Search query") @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(proteinService.searchProteins(q, pageable));
    }

    @GetMapping("/by-disease")
    @Operation(summary = "Find proteins associated with a disease name")
    public ResponseEntity<Page<ProteinDTO.Response>> findByDisease(
            @RequestParam String disease,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(proteinService.findByDisease(disease, pageable));
    }

    @PostMapping
    @Operation(summary = "Create a new protein record")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Protein created"),
        @ApiResponse(responseCode = "409", description = "Protein already exists")
    })
    public ResponseEntity<ProteinDTO.Response> createProtein(
            @Valid @RequestBody ProteinDTO.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(proteinService.createProtein(request));
    }

    @PutMapping("/{uniprotId}")
    @Operation(summary = "Update an existing protein")
    public ResponseEntity<ProteinDTO.Response> updateProtein(
            @PathVariable String uniprotId,
            @Valid @RequestBody ProteinDTO.Request request) {
        return ResponseEntity.ok(proteinService.updateProtein(uniprotId, request));
    }

    @DeleteMapping("/{uniprotId}")
    @Operation(summary = "Delete a protein and its associations")
    @ApiResponse(responseCode = "204", description = "Protein deleted")
    public ResponseEntity<Void> deleteProtein(@PathVariable String uniprotId) {
        proteinService.deleteProtein(uniprotId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{uniprotId}/diseases")
    @Operation(summary = "Add a disease association to a protein")
    public ResponseEntity<DiseaseAssociationDTO.Response> addDiseaseAssociation(
            @PathVariable String uniprotId,
            @Valid @RequestBody DiseaseAssociationDTO.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(proteinService.addDiseaseAssociation(uniprotId, request));
    }

    @GetMapping("/{uniprotId}/diseases")
    @Operation(summary = "Get disease associations for a protein, optionally filtered by confidence score")
    public ResponseEntity<List<DiseaseAssociationDTO.Response>> getDiseaseAssociations(
            @PathVariable String uniprotId,
            @RequestParam(required = false) BigDecimal minScore) {
        return ResponseEntity.ok(proteinService.getDiseaseAssociations(uniprotId, minScore));
    }
}
