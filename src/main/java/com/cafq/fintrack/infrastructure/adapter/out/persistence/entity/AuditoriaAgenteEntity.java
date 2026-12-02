package com.cafq.fintrack.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "auditoria_agente")
public class AuditoriaAgenteEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String pregunta;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String respuesta;

    @Column(name = "pasos_usados", nullable = false)
    private int pasosUsados;

    @Column(name = "latencia_ms", nullable = false)
    private long latenciaMs;

    @Column(name = "consultado_en", nullable = false)
    private LocalDateTime consultadoEn = LocalDateTime.now();

    public AuditoriaAgenteEntity() {}

    public AuditoriaAgenteEntity(String pregunta, String respuesta, int pasosUsados, long latenciaMs) {
        this.pregunta = pregunta;
        this.respuesta = respuesta;
        this.pasosUsados = pasosUsados;
        this.latenciaMs = latenciaMs;
        this.consultadoEn = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getPregunta() { return pregunta; }
    public String getRespuesta() { return respuesta; }
    public int getPasosUsados() { return pasosUsados; }
    public long getLatenciaMs() { return latenciaMs; }
    public LocalDateTime getConsultadoEn() { return consultadoEn; }
}
