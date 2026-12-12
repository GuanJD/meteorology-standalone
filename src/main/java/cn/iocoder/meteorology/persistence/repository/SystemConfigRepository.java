package cn.iocoder.meteorology.persistence.repository;

import cn.iocoder.meteorology.persistence.entity.SystemConfigEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SystemConfigRepository extends JpaRepository<SystemConfigEntity, String> {
}
