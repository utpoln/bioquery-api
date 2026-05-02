package com.kallol.bioquery.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kallol.bioquery.dto.ProteinDTO;
import com.kallol.bioquery.exception.ResourceNotFoundException;
import com.kallol.bioquery.service.ProteinService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProteinController.class)
@DisplayName("ProteinController Integration Tests")
class ProteinControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ProteinService proteinService;

    private ProteinDTO.Response sampleResponse() {
        return ProteinDTO.Response.builder()
            .id(1L)
            .uniprotId("P04637")
            .geneName("TP53")
            .proteinName("Cellular tumor antigen p53")
            .organism("Homo sapiens")
            .diseaseCount(3)
            .build();
    }

    @Test
    @DisplayName("GET /api/v1/proteins - returns 200 with paginated list")
    void getAllProteins_returns200() throws Exception {
        Page<ProteinDTO.Response> page = new PageImpl<>(List.of(sampleResponse()));
        when(proteinService.getAllProteins(any())).thenReturn(page);

        mockMvc.perform(get("/api/v1/proteins"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].uniprotId").value("P04637"))
            .andExpect(jsonPath("$.content[0].geneName").value("TP53"));
    }

    @Test
    @DisplayName("GET /api/v1/proteins/{id} - returns 200 when found")
    void getProtein_found() throws Exception {
        ProteinDTO.DetailResponse detail = ProteinDTO.DetailResponse.builder()
            .id(1L).uniprotId("P04637").geneName("TP53")
            .proteinName("Cellular tumor antigen p53")
            .diseaseAssociations(List.of())
            .build();
        when(proteinService.getProteinByUniprotId("P04637")).thenReturn(detail);

        mockMvc.perform(get("/api/v1/proteins/P04637"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.uniprotId").value("P04637"))
            .andExpect(jsonPath("$.diseaseAssociations").isArray());
    }

    @Test
    @DisplayName("GET /api/v1/proteins/{id} - returns 404 when not found")
    void getProtein_notFound() throws Exception {
        when(proteinService.getProteinByUniprotId("INVALID"))
            .thenThrow(new ResourceNotFoundException("Protein not found: INVALID"));

        mockMvc.perform(get("/api/v1/proteins/INVALID"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.message").value("Protein not found: INVALID"));
    }

    @Test
    @DisplayName("POST /api/v1/proteins - returns 201 on valid request")
    void createProtein_created() throws Exception {
        ProteinDTO.Request request = ProteinDTO.Request.builder()
            .uniprotId("P04637")
            .geneName("TP53")
            .proteinName("Cellular tumor antigen p53")
            .organism("Homo sapiens")
            .build();
        when(proteinService.createProtein(any())).thenReturn(sampleResponse());

        mockMvc.perform(post("/api/v1/proteins")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.uniprotId").value("P04637"));
    }

    @Test
    @DisplayName("POST /api/v1/proteins - returns 400 on missing required fields")
    void createProtein_validationFails() throws Exception {
        ProteinDTO.Request invalid = ProteinDTO.Request.builder().build(); // missing required fields

        mockMvc.perform(post("/api/v1/proteins")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalid)))
            .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("DELETE /api/v1/proteins/{id} - returns 204")
    void deleteProtein_noContent() throws Exception {
        mockMvc.perform(delete("/api/v1/proteins/P04637"))
            .andExpect(status().isNoContent());
    }
}
