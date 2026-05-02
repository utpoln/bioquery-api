package com.kallol.bioquery.repository;

import com.kallol.bioquery.model.Protein;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProteinRepository extends JpaRepository<Protein, Long> {

    Optional<Protein> findByUniprotId(String uniprotId);

    boolean existsByUniprotId(String uniprotId);

    Page<Protein> findByGeneNameContainingIgnoreCase(String geneName, Pageable pageable);

    Page<Protein> findByOrganismIgnoreCase(String organism, Pageable pageable);

    @Query("SELECT p FROM Protein p WHERE " +
           "LOWER(p.geneName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(p.proteinName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(p.uniprotId) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<Protein> searchProteins(@Param("query") String query, Pageable pageable);

    @Query("SELECT p FROM Protein p JOIN p.diseaseAssociations da WHERE " +
           "LOWER(da.diseaseName) LIKE LOWER(CONCAT('%', :diseaseName, '%'))")
    Page<Protein> findByDiseaseName(@Param("diseaseName") String diseaseName, Pageable pageable);
}
