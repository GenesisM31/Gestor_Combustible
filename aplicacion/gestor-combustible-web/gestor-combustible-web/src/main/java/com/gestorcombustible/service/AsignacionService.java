
package com.gestorcombustible.service;

import com.gestorcombustible.model.Asignacion;
import com.gestorcombustible.repository.AsignacionRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AsignacionService {

    private final AsignacionRepository repository;

    public AsignacionService(AsignacionRepository repository) {
        this.repository = repository;
    }

    public List<Map<String, Object>> listarConductoresActivos() {
        return repository.listarConductoresActivos();
    }

    public List<Map<String, Object>> listarVehiculosActivos() {
        return repository.listarVehiculosActivos();
    }

    public List<Asignacion> listarTodas() {
        return repository.listarTodas();
    }

    @Transactional
    public void guardar(Asignacion a) {

        if (a == null
                || a.getIdConductor() == null
                || a.getIdVehiculo() == null
                || a.getFechaAsignacion() == null) {

            throw new IllegalArgumentException(
                    "Completa todos los campos obligatorios.");
        }

        if (a.getIdConductor() <= 0 || a.getIdVehiculo() <= 0) {
            throw new IllegalArgumentException(
                    "El conductor o vehículo seleccionado no es válido.");
        }

        if (a.getFechaAsignacion().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "La fecha de asignación no puede ser futura.");
        }

        if (a.getFechaFin() != null
                && a.getFechaFin().isBefore(a.getFechaAsignacion())) {

            throw new IllegalArgumentException(
                    "La fecha final no puede ser anterior a la asignación.");
        }

        if (!repository.conductorActivo(a.getIdConductor())) {
            throw new IllegalArgumentException(
                    "El conductor no existe o está inactivo.");
        }

        if (!repository.vehiculoActivo(a.getIdVehiculo())) {
            throw new IllegalArgumentException(
                    "El vehículo no existe o está inactivo.");
        }

        if (repository.existeAsignacionVigente(
                a.getIdConductor(), a.getIdVehiculo())) {

            throw new IllegalArgumentException(
                    "Este conductor ya tiene una asignación vigente "
                    + "con ese vehículo.");
        }

        repository.guardar(a);
    }
}
