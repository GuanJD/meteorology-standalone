package cn.iocoder.meteorology.persistence.repository;

import cn.iocoder.meteorology.persistence.entity.DownloadRecordEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DownloadRecordRepository extends JpaRepository<DownloadRecordEntity, Long> {

    Page<DownloadRecordEntity> findByStrategyIdOrderByIdDesc(Long strategyId, Pageable pageable);

    Page<DownloadRecordEntity> findAllByOrderByIdDesc(Pageable pageable);

    long countByExecuteStatus(String executeStatus);

    void deleteByStrategyId(Long strategyId);

}
