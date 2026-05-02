package com.kallol.bioquery.service;

import com.kallol.bioquery.dto.DiseaseAssociationDTO;
import com.kallol.bioquery.dto.ProteinDTO;
import com.kallol.bioquery.exception.DuplicateResourceException;
import com.kallol.bioquery.exception.ResourceNotFoundException;
import com.kallol.bioquery.model.DiseaseAssociation;
import com.kallol.bioquery.model.Protein;
import com.kallol.bioquery.repository.DiseaseAssociationRepository;
import com.kallol.bioquery.repository.ProteinRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ProteinService {

    private final ProteinRepository proteinRepository;
    private final DiseaseAssociationRepository diseaseAssociationRepository;

    public Page<ProteinDTO.Response> getAllProteins(Pageable pageable) {
        return proteinRepository.findAll(pageable).map(this::toResponse);
    }

    public ProteinDTO.DetailResponse getProteinByUniprotId(String uniprotId) {
        Protein protein = proteinRepository.findByUniprotId(uniprotId)
            .orElseThrow(() -> new ResourceNotFoundException("Protein not found: " + uniprotId));
        return toDetailResponse(protein);
    }

    public Page<ProteinDTO.Response> searchProteins(String query, Pageable pageable) {
        return proteinRepository.searchProteins(query, pageable).map(this::toResponse);
    }

    public Page<ProteinDTO.Response> findByDisease(String diseaseName, Pageable pageable) {
        return proteinRepository.findByDiseaseName(diseaseName, pageable).map(this::toResponse);
    }

    @Transactional
    public ProteinDTO.Response createProtein(ProteinDTO.Request request) {
        if (proteinRepository.existsByUniprotId(request.getUniprotId())) {
            throw new DuplicateResourceException("Protein already exists: " + request.getUniprotId());
        }
        Protein protein = Protein.builder()
            .uniprotId(request.getUniprotId())
            .geneName(request.getGeneName())
            .proteinName(request.getProteinName())
            .organism(request.getOrganism())
            .function(request.getFunction())
            .sequence_length(request.getSequenceLength())
            .build();
        Protein saved = proteinRepository.save(protein);
        log.info("Created protein: {}", saved.getUniprotId());
        return toResponse(saved);
    }

    @Transactional
    public ProteinDTO.Response updateProtein(String uniprotId, ProteinDTO.Request request) {
        Protein protein = proteinRepository.findByUniprotId(uniprotId)
            .orElseThrow(() -> new ResourceNotFoundException("Protein not found: " + uniprotId));
        protein.setGeneName(request.getGeneName());
        protein.setProteinName(request.getProteinName());
        protein.setOrganism(request.getOrganism());
        protein.setFunction(request.getFunction());
        protein.setSequence_length(request.getSequenceLength());
        return toResponse(proteinRepository.save(protein));
    }

    @Transactional
    public void deleteProtein(String uniprotId) {
        Protein protein = proteinRepository.findByUniprotId(uniprotId)
            .orElseThrow(() -> new ResourceNotFoundException("Protein not found: " + uniprotId));
        proteinRepository.delete(protein);
        log.info("Deleted protein: {}", uniprotId);
    }

    @Transactional
    public DiseaseAssociationDTO.Response addDiseaseAssociation(
            String uniprotId, DiseaseAssociationDTO.Request request) {
        Protein protein = proteinRepository.findByUniprotId(uniprotId)
            .orElseThrow(() -> new ResourceNotFoundException("Protein not found: " + uniprotId));
        if (diseaseAssociationRepository.existsByProteinIdAndDiseaseId(protein.getId(), request.getDiseaseId())) {
            throw new DuplicateResourceException(
                "Association already exists for protein " + uniprotId + " and disease " + request.getDiseaseId());
        }
        DiseaseAssociation da = DiseaseAssociation.builder()
            .protein(protein)
            .diseaseId(request.getDiseaseId())
            .diseaseName(request.getDiseaseName())
            .confidenceScore(request.getConfidenceScore())
            .source(request.getSource())
            .evidence(request.getEvidence())
            .build();
        DiseaseAssociation saved = diseaseAssociationRepository.save(da);
        return toDiseaseResponse(saved);
    }

    public List<DiseaseAssociationDTO.Response> getDiseaseAssociations(
            String uniprotId, BigDecimal minScore) {
        Protein protein = proteinRepository.findByUniprotId(uniprotId)
            .orElseThrow(() -> new ResourceNotFoundException("Protein not found: " + uniprotId));
        List<DiseaseAssociation> associations = minScore != null
            ? diseaseAssociationRepository.findByProteinIdAndMinScore(protein.getId(), minScore)
            : diseaseAssociationRepository.findByProteinId(protein.getId());
        return associations.stream().map(this::toDiseaseResponse).collect(Collectors.toList());
    }

    // --- Mappers ---

    private ProteinDTO.Response toResponse(Protein p) {
        int diseaseCount = p.getDiseaseAssociations() != null ? p.getDiseaseAssociations().size() : 0;
        return ProteinDTO.Response.builder()
            .id(p.getId())
            .uniprotId(p.getUniprotId())
            .geneName(p.getGeneName())
            .proteinName(p.getProteinName())
            .organism(p.getOrganism())
            .function(p.getFunction())
            .sequenceLength(p.getSequence_length())
            .diseaseCount(diseaseCount)
            .createdAt(p.getCreatedAt())
            .updatedAt(p.getUpdatedAt())
            .build();
    }

    private ProteinDTO.DetailResponse toDetailResponse(Protein p) {
        List<DiseaseAssociationDTO.Response> diseases = p.getDiseaseAssociations() != null
            ? p.getDiseaseAssociations().stream().map(this::toDiseaseResponse).collect(Collectors.toList())
            : List.of();
        return ProteinDTO.DetailResponse.builder()
            .id(p.getId())
            .uniprotId(p.getUniprotId())
            .geneName(p.getGeneName())
            .proteinName(p.getProteinName())
            .organism(p.getOrganism())
            .function(p.getFunction())
            .sequenceLength(p.getSequence_length())
            .diseaseAssociations(diseases)
            .createdAt(p.getCreatedAt())
            .updatedAt(p.getUpdatedAt())
            .build();
    }

    private DiseaseAssociationDTO.Response toDiseaseResponse(DiseaseAssociation da) {
        return DiseaseAssociationDTO.Response.builder()
            .id(da.getId())
            .diseaseId(da.getDiseaseId())
            .diseaseName(da.getDiseaseName())
            .confidenceScore(da.getConfidenceScore())
            .source(da.getSource())
            .evidence(da.getEvidence())
            .createdAt(da.getCreatedAt())
            .build();
    }
}
