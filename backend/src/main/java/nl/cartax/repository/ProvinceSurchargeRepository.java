package nl.cartax.repository;

import nl.cartax.domain.ProvinceSurcharge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ProvinceSurchargeRepository extends JpaRepository<ProvinceSurcharge, Long> {

    @Query("""
           SELECT p FROM ProvinceSurcharge p
           WHERE LOWER(p.province) = LOWER(:province)
             AND p.validFrom <= :onDate
             AND (p.validTo IS NULL OR p.validTo > :onDate)
           ORDER BY p.validFrom DESC
           """)
    Optional<ProvinceSurcharge> findActive(@Param("province") String province,
                                           @Param("onDate") LocalDate onDate);

    @Query("""
           SELECT DISTINCT p.province FROM ProvinceSurcharge p
           WHERE p.validFrom <= :onDate
             AND (p.validTo IS NULL OR p.validTo > :onDate)
           ORDER BY p.province
           """)
    List<String> findActiveProvinceNames(@Param("onDate") LocalDate onDate);
}
