package nl.cartax.repository;

import nl.cartax.domain.TaxRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface TaxRuleRepository extends JpaRepository<TaxRule, Long> {

    @Query("""
           SELECT DISTINCT r FROM TaxRule r
           LEFT JOIN FETCH r.brackets
           WHERE r.ruleType = :ruleType
             AND r.validFrom <= :onDate
             AND (r.validTo IS NULL OR r.validTo > :onDate)
           """)
    List<TaxRule> findActiveRulesWithBrackets(@Param("ruleType") String ruleType,
                                              @Param("onDate") LocalDate onDate);
}
