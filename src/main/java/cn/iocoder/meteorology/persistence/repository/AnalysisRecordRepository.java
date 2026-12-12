package cn.iocoder.meteorology.persistence.repository;

import cn.iocoder.meteorology.persistence.entity.AnalysisRecordEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnalysisRecordRepository extends JpaRepository<AnalysisRecordEntity, Long> {

    Page<AnalysisRecordEntity> findByStrategyIdOrderByIdDesc(Long strategyId, Pageable pageable);

    Page<AnalysisRecordEntity> findAllByOrderByIdDesc(Pageable pageable);

    long countByExecuteStatus(String executeStatus);

    void deleteByStrategyId(Long strategyId);

}
