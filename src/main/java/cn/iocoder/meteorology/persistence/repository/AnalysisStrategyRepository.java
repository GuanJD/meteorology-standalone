package cn.iocoder.meteorology.persistence.repository;

import cn.iocoder.meteorology.persistence.entity.AnalysisStrategyEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnalysisStrategyRepository extends JpaRepository<AnalysisStrategyEntity, Long> {

    Page<AnalysisStrategyEntity> findByStrategyNameContainingIgnoreCase(String keyword, Pageable pageable);

    Page<AnalysisStrategyEntity> findByStatus(String status, Pageable pageable);

    Page<AnalysisStrategyEntity> findByStrategyNameContainingIgnoreCaseAndStatus(String keyword, String status, Pageable pageable);

    long countByStatus(String status);

}
