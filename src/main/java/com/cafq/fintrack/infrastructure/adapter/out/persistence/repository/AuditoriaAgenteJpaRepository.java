package com.cafq.fintrack.infrastructure.adapter.out.persistence.repository;

import com.cafq.fintrack.infrastructure.adapter.out.persistence.entity.AuditoriaAgenteEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AuditoriaAgenteJpaRepository extends JpaRepository<AuditoriaAgenteEntity, Long> {
    List<AuditoriaAgenteEntity> findTop20ByOrderByIdDesc();
}
