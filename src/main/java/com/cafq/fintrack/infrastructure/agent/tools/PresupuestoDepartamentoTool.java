package com.cafq.fintrack.infrastructure.agent.tools;

import com.cafq.fintrack.domain.model.Departamento;
import com.cafq.fintrack.domain.port.in.ConsultarPresupuestoUseCase;
import com.cafq.fintrack.infrastructure.agent.Herramienta;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class PresupuestoDepartamentoTool implements Herramienta {

    private final ConsultarPresupuestoUseCase consultarPresupuestoUseCase;

    public PresupuestoDepartamentoTool(ConsultarPresupuestoUseCase consultarPresupuestoUseCase) {
        this.consultarPresupuestoUseCase = consultarPresupuestoUseCase;
    }

    @Override
    public String nombre() {
        return "consultar_presupuesto_departamento";
    }

    @Override
    public String descripcion() {
        return "Consulta presupuesto mensual, gasto acumulado, saldo disponible, porcentaje de uso y estado de un departamento.";
    }

    @Override
    public String esquema() {
        return "{\"type\":\"object\",\"properties\":{\"departamentoId\":{\"type\":\"integer\"}},\"required\":[\"departamentoId\"]}";
    }

    @Override
    public String ejecutar(JsonNode entrada) {
        if (!entrada.has("departamentoId") || entrada.get("departamentoId").isNull()) {
            throw new IllegalArgumentException("El parametro departamentoId es obligatorio.");
        }
        long id = entrada.get("departamentoId").asLong();
        Departamento d = consultarPresupuestoUseCase.obtenerPorId(id);
        BigDecimal saldo = consultarPresupuestoUseCase.calcularSaldoDisponible(id);
        return String.format(
                "Departamento: %s (ID %d) | Presupuesto: S/ %.2f | Gastado: S/ %.2f | Saldo: S/ %.2f | Uso: %s%% | Estado: %s",
                d.getNombre(), d.getId(), d.getPresupuestoMensual(), d.getGastoAcumulado(),
                saldo, d.calcularPorcentajeUso(), d.evaluarEstado()
        );
    }
}
