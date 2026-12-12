package cn.iocoder.meteorology.persistence.repository;

import cn.iocoder.meteorology.persistence.entity.DownloadStrategyEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DownloadStrategyRepository extends JpaRepository<DownloadStrategyEntity, Long> {

    Page<DownloadStrategyEntity> findByTaskNameContainingIgnoreCase(String keyword, Pageable pageable);

    Page<DownloadStrategyEntity> findByStatus(String status, Pageable pageable);

    Page<DownloadStrategyEntity> findByTaskNameContainingIgnoreCaseAndStatus(String keyword, String status, Pageable pageable);

    List<DownloadStrategyEntity> findByStatusOrderByIdAsc(String status);

    long countByStatus(String status);

}
