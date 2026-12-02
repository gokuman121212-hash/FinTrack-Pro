package com.cafq.fintrack.application.service;

import com.cafq.fintrack.domain.exception.PresupuestoExcedidoException;
import com.cafq.fintrack.domain.model.*;
import com.cafq.fintrack.domain.port.in.ConsultarPresupuestoUseCase;
import com.cafq.fintrack.domain.port.in.GestionarDepartamentoUseCase;
import com.cafq.fintrack.domain.port.in.RegistrarTransaccionUseCase;
import com.cafq.fintrack.domain.port.out.DepartamentoRepositoryPort;
import com.cafq.fintrack.domain.port.out.NotificacionPort;
import com.cafq.fintrack.domain.port.out.TransaccionRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class FinTrackService implements GestionarDepartamentoUseCase, RegistrarTransaccionUseCase, ConsultarPresupuestoUseCase {

    private final DepartamentoRepositoryPort departamentoRepository;
    private final TransaccionRepositoryPort transaccionRepository;
    private final NotificacionPort notificacionPort;

    public FinTrackService(DepartamentoRepositoryPort departamentoRepository,
                           TransaccionRepositoryPort transaccionRepository,
                           NotificacionPort notificacionPort) {
        this.departamentoRepository = departamentoRepository;
        this.transaccionRepository = transaccionRepository;
        this.notificacionPort = notificacionPort;
    }

    @Override
    public Departamento crearDepartamento(String empresa, String nombre, BigDecimal presupuestoMensual, boolean bloquearAlExceder) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del departamento es obligatorio.");
        }
        if (presupuestoMensual == null || presupuestoMensual.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El presupuesto mensual debe ser mayor a cero.");
        }
        String emp = (empresa == null || empresa.isBlank()) ? "FinTrack Enterprise" : empresa.trim();
        Departamento depto = new Departamento(null, emp, nombre.trim(), presupuestoMensual, BigDecimal.ZERO, bloquearAlExceder);
        return departamentoRepository.save(depto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Departamento> listarDepartamentos() {
        return departamentoRepository.findAllDepartamentos();
    }

    @Override
    @Transactional(readOnly = true)
    public Departamento obtenerPorId(Long departamentoId) {
        return departamentoRepository.findById(departamentoId)
                .orElseThrow(() -> new IllegalArgumentException("Departamento no encontrado: " + departamentoId));
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calcularSaldoDisponible(Long departamentoId) {
        Departamento d = obtenerPorId(departamentoId);
        return d.getPresupuestoMensual().subtract(d.getGastoAcumulado());
    }

    @Override
    public Transaccion registrar(Long departamentoId, TipoTransaccion tipo, BigDecimal monto,
                                 String categoria, String descripcion, String usuario) {
        Departamento depto = obtenerPorId(departamentoId);

        BigDecimal gastoAnterior = depto.getGastoAcumulado();
        BigDecimal presupuestoAnterior = depto.getPresupuestoMensual();

        depto.registrarMovimiento(tipo, monto);
        EstadoPresupuesto estado = depto.evaluarEstado();
        String alerta = null;

        if (tipo == TipoTransaccion.EGRESO) {
            if (estado == EstadoPresupuesto.EXCEDIDO_100) {
                String msg = String.format("CRITICO (100%%+): %s alcanzo %s%% de su presupuesto.",
                        depto.getNombre(), depto.calcularPorcentajeUso());
                notificacionPort.notificarAlertaPresupuesto(depto.getNombre(), msg);
                if (depto.isBloquearAlExceder()) {
                    depto.restaurarMontos(presupuestoAnterior, gastoAnterior);
                    throw new PresupuestoExcedidoException("Transaccion bloqueada por politica de sobregiro: " + msg);
                }
                alerta = msg;
            } else if (estado == EstadoPresupuesto.ADVERTENCIA_80) {
                alerta = String.format("ADVERTENCIA (80%%+): %s esta al %s%% de su limite mensual.",
                        depto.getNombre(), depto.calcularPorcentajeUso());
                notificacionPort.notificarAlertaPresupuesto(depto.getNombre(), alerta);
            }
        }

        departamentoRepository.save(depto);

        Transaccion tx = new Transaccion(
                null,
                depto.getId(),
                depto.getNombre(),
                tipo,
                monto,
                (categoria == null || categoria.isBlank()) ? "General" : categoria.trim(),
                descripcion == null ? "" : descripcion.trim(),
                usuario,
                LocalDateTime.now(),
                alerta
        );
        return transaccionRepository.save(tx);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Transaccion> listarTransacciones() {
        return transaccionRepository.findAllTransacciones();
    }
}
