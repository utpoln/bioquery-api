package com.kallol.bioquery.service;

import com.kallol.bioquery.dto.ProteinDTO;
import com.kallol.bioquery.exception.DuplicateResourceException;
import com.kallol.bioquery.exception.ResourceNotFoundException;
import com.kallol.bioquery.model.Protein;
import com.kallol.bioquery.repository.DiseaseAssociationRepository;
import com.kallol.bioquery.repository.ProteinRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProteinService Unit Tests")
class ProteinServiceTest {

    @Mock
    private ProteinRepository proteinRepository;

    @Mock
    private DiseaseAssociationRepository diseaseAssociationRepository;

    @InjectMocks
    private ProteinService proteinService;

    private Protein sampleProtein;
    private ProteinDTO.Request sampleRequest;

    @BeforeEach
    void setUp() {
        sampleProtein = Protein.builder()
            .id(1L)
            .uniprotId("P04637")
            .geneName("TP53")
            .proteinName("Cellular tumor antigen p53")
            .organism("Homo sapiens")
            .function("Acts as a tumor suppressor")
            .diseaseAssociations(new ArrayList<>())
            .build();

        sampleRequest = ProteinDTO.Request.builder()
            .uniprotId("P04637")
            .geneName("TP53")
            .proteinName("Cellular tumor antigen p53")
            .organism("Homo sapiens")
            .function("Acts as a tumor suppressor")
            .build();
    }

    @Test
    @DisplayName("getProteinByUniprotId - returns protein when found")
    void getProteinByUniprotId_found() {
        when(proteinRepository.findByUniprotId("P04637")).thenReturn(Optional.of(sampleProtein));

        ProteinDTO.DetailResponse result = proteinService.getProteinByUniprotId("P04637");

        assertThat(result).isNotNull();
        assertThat(result.getUniprotId()).isEqualTo("P04637");
        assertThat(result.getGeneName()).isEqualTo("TP53");
        verify(proteinRepository, times(1)).findByUniprotId("P04637");
    }

    @Test
    @DisplayName("getProteinByUniprotId - throws ResourceNotFoundException when not found")
    void getProteinByUniprotId_notFound() {
        when(proteinRepository.findByUniprotId("INVALID")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> proteinService.getProteinByUniprotId("INVALID"))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("INVALID");
    }

    @Test
    @DisplayName("createProtein - successfully creates new protein")
    void createProtein_success() {
        when(proteinRepository.existsByUniprotId("P04637")).thenReturn(false);
        when(proteinRepository.save(any(Protein.class))).thenReturn(sampleProtein);

        ProteinDTO.Response result = proteinService.createProtein(sampleRequest);

        assertThat(result).isNotNull();
        assertThat(result.getUniprotId()).isEqualTo("P04637");
        assertThat(result.getGeneName()).isEqualTo("TP53");
        verify(proteinRepository).save(any(Protein.class));
    }

    @Test
    @DisplayName("createProtein - throws DuplicateResourceException when protein exists")
    void createProtein_duplicate() {
        when(proteinRepository.existsByUniprotId("P04637")).thenReturn(true);

        assertThatThrownBy(() -> proteinService.createProtein(sampleRequest))
            .isInstanceOf(DuplicateResourceException.class)
            .hasMessageContaining("P04637");

        verify(proteinRepository, never()).save(any());
    }

    @Test
    @DisplayName("updateProtein - successfully updates existing protein")
    void updateProtein_success() {
        when(proteinRepository.findByUniprotId("P04637")).thenReturn(Optional.of(sampleProtein));
        when(proteinRepository.save(any(Protein.class))).thenReturn(sampleProtein);

        ProteinDTO.Request updateRequest = ProteinDTO.Request.builder()
            .uniprotId("P04637")
            .geneName("TP53")
            .proteinName("Updated protein name")
            .organism("Homo sapiens")
            .build();

        ProteinDTO.Response result = proteinService.updateProtein("P04637", updateRequest);

        assertThat(result).isNotNull();
        verify(proteinRepository).save(any(Protein.class));
    }

    @Test
    @DisplayName("updateProtein - throws ResourceNotFoundException when protein not found")
    void updateProtein_notFound() {
        when(proteinRepository.findByUniprotId("INVALID")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> proteinService.updateProtein("INVALID", sampleRequest))
            .isInstanceOf(ResourceNotFoundException.class);

        verify(proteinRepository, never()).save(any());
    }

    @Test
    @DisplayName("deleteProtein - successfully deletes protein")
    void deleteProtein_success() {
        when(proteinRepository.findByUniprotId("P04637")).thenReturn(Optional.of(sampleProtein));

        proteinService.deleteProtein("P04637");

        verify(proteinRepository).delete(sampleProtein);
    }

    @Test
    @DisplayName("deleteProtein - throws ResourceNotFoundException when not found")
    void deleteProtein_notFound() {
        when(proteinRepository.findByUniprotId("INVALID")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> proteinService.deleteProtein("INVALID"))
            .isInstanceOf(ResourceNotFoundException.class);

        verify(proteinRepository, never()).delete(any());
    }

    @Test
    @DisplayName("getAllProteins - returns paginated results")
    void getAllProteins_paginated() {
        Page<Protein> page = new PageImpl<>(List.of(sampleProtein));
        when(proteinRepository.findAll(any(PageRequest.class))).thenReturn(page);

        Page<ProteinDTO.Response> result = proteinService.getAllProteins(PageRequest.of(0, 20));

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getUniprotId()).isEqualTo("P04637");
    }
}
