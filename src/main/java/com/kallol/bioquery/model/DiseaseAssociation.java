package com.kallol.bioquery.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "disease_associations", indexes = {
    @Index(name = "idx_disease_id", columnList = "diseaseId"),
    @Index(name = "idx_protein_disease", columnList = "protein_id, diseaseId")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiseaseAssociation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "protein_id", nullable = false)
    private Protein protein;

    @NotBlank
    @Column(nullable = false)
    private String diseaseId;       // e.g. OMIM:104300

    @NotBlank
    @Column(nullable = false)
    private String diseaseName;

    @DecimalMin("0.0")
    @DecimalMax("1.0")
    @Column(precision = 5, scale = 4)
    private BigDecimal confidenceScore;

    private String source;          // DisGeNET, OMIM, MalaCards

    @Column(columnDefinition = "TEXT")
    private String evidence;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
