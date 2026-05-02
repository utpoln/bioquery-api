package com.kallol.bioquery.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "proteins", indexes = {
    @Index(name = "idx_uniprot_id", columnList = "uniprotId", unique = true),
    @Index(name = "idx_gene_name", columnList = "geneName")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Protein {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 20)
    @Column(nullable = false, unique = true)
    private String uniprotId;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false)
    private String geneName;

    @NotBlank
    @Size(max = 255)
    @Column(nullable = false)
    private String proteinName;

    @Size(max = 50)
    private String organism;

    @Column(columnDefinition = "TEXT")
    private String function;

    @Size(max = 20)
    private String sequence_length;

    @OneToMany(mappedBy = "protein", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<DiseaseAssociation> diseaseAssociations;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
