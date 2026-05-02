package com.kallol.bioquery.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class ProteinDTO {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Request {
        @NotBlank(message = "UniProt ID is required")
        @Size(max = 20)
        private String uniprotId;

        @NotBlank(message = "Gene name is required")
        @Size(max = 100)
        private String geneName;

        @NotBlank(message = "Protein name is required")
        @Size(max = 255)
        private String proteinName;

        @Size(max = 50)
        private String organism;

        private String function;
        private String sequenceLength;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Response {
        private Long id;
        private String uniprotId;
        private String geneName;
        private String proteinName;
        private String organism;
        private String function;
        private String sequenceLength;
        private int diseaseCount;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DetailResponse {
        private Long id;
        private String uniprotId;
        private String geneName;
        private String proteinName;
        private String organism;
        private String function;
        private String sequenceLength;
        private List<DiseaseAssociationDTO.Response> diseaseAssociations;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }
}
