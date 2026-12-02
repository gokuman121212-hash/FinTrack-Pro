package com.cafq.fintrack.infrastructure.adapter.out.persistence;

import com.cafq.fintrack.domain.port.out.AuditoriaAgentePort;
import com.cafq.fintrack.infrastructure.adapter.out.persistence.entity.AuditoriaAgenteEntity;
import com.cafq.fintrack.infrastructure.adapter.out.persistence.repository.AuditoriaAgenteJpaRepository;
import org.springframework.stereotype.Component;

@Component
public class AuditoriaAgenteJpaAdapter implements AuditoriaAgentePort {

    private final AuditoriaAgenteJpaRepository repo;

    public AuditoriaAgenteJpaAdapter(AuditoriaAgenteJpaRepository repo) {
        this.repo = repo;
    }

    @Override
    public void registrarConsulta(String pregunta, String respuesta, int pasosUsados, long latenciaMs) {
        repo.save(new AuditoriaAgenteEntity(pregunta, respuesta, pasosUsados, latenciaMs));
    }
}
