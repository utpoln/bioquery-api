package com.kallol.bioquery.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class DiseaseAssociationDTO {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Request {
        @NotBlank(message = "Disease ID is required")
        private String diseaseId;

        @NotBlank(message = "Disease name is required")
        private String diseaseName;

        @DecimalMin("0.0")
        @DecimalMax("1.0")
        private BigDecimal confidenceScore;

        private String source;
        private String evidence;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Response {
        private Long id;
        private String diseaseId;
        private String diseaseName;
        private BigDecimal confidenceScore;
        private String source;
        private String evidence;
        private LocalDateTime createdAt;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SearchResult {
        private String uniprotId;
        private String geneName;
        private String proteinName;
        private String diseaseId;
        private String diseaseName;
        private BigDecimal confidenceScore;
        private String source;
    }
}
