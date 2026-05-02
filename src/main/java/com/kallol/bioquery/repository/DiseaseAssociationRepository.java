package com.kallol.bioquery.repository;

import com.kallol.bioquery.model.DiseaseAssociation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface DiseaseAssociationRepository extends JpaRepository<DiseaseAssociation, Long> {

    List<DiseaseAssociation> findByProteinId(Long proteinId);

    Page<DiseaseAssociation> findByDiseaseNameContainingIgnoreCase(String diseaseName, Pageable pageable);

    @Query("SELECT da FROM DiseaseAssociation da WHERE da.protein.id = :proteinId " +
           "AND da.confidenceScore >= :minScore ORDER BY da.confidenceScore DESC")
    List<DiseaseAssociation> findByProteinIdAndMinScore(
        @Param("proteinId") Long proteinId,
        @Param("minScore") BigDecimal minScore
    );

    @Query("SELECT da FROM DiseaseAssociation da WHERE da.source = :source")
    Page<DiseaseAssociation> findBySource(@Param("source") String source, Pageable pageable);

    boolean existsByProteinIdAndDiseaseId(Long proteinId, String diseaseId);
}
