package com.cafq.fintrack.domain.port.out;

public interface AuditoriaAgentePort {
    void registrarConsulta(String pregunta, String respuesta, int pasosUsados, long latenciaMs);
}
