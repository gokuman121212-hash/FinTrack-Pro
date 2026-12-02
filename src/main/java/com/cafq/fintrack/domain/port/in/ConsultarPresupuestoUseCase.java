package com.cafq.fintrack.domain.port.in;

import com.cafq.fintrack.domain.model.Departamento;
import java.math.BigDecimal;
import java.util.List;

public interface ConsultarPresupuestoUseCase {
    List<Departamento> listarDepartamentos();
    Departamento obtenerPorId(Long departamentoId);
    BigDecimal calcularSaldoDisponible(Long departamentoId);
}
