
package com.gestorcombustible.service;

import com.gestorcombustible.model.Vehiculo;
import com.gestorcombustible.model.TipoCombustible;
import com.gestorcombustible.model.CategoriaVehiculo;
import com.gestorcombustible.model.Entidad;

import com.gestorcombustible.repository.VehiculoRepository;
import com.gestorcombustible.repository.CatalogoVehiculoRepository;

import java.util.List;
import java.math.BigDecimal;
import java.time.Year;

import org.springframework.stereotype.Service;

@Service
public class VehiculoService {

    private final VehiculoRepository vehiculoRepository;
    private final CatalogoVehiculoRepository catalogoRepository;

    public VehiculoService(
            VehiculoRepository vehiculoRepository,
            CatalogoVehiculoRepository catalogoRepository) {

        this.vehiculoRepository = vehiculoRepository;
        this.catalogoRepository = catalogoRepository;
    }

    // Listar todos los vehículos
    public List<Vehiculo> listarTodos() {
        return vehiculoRepository.listarTodos();
    }

    // Buscar vehículos por placa
    public List<Vehiculo> buscarPorPlaca(String placa) {
        return vehiculoRepository.buscarPorPlaca(placa);
    }

    // Registrar un vehículo
    public void guardar(Vehiculo vehiculo) {

        validarCamposObligatorios(vehiculo);
        validarPlaca(vehiculo);
        validarDatosTecnicos(vehiculo);
        validarCatalogos(vehiculo);

        // Comprobar si la placa ya existe
        if (vehiculoRepository.existePorPlaca(
                vehiculo.getPlaca())) {

            throw new IllegalArgumentException(
                "La placa " + vehiculo.getPlaca()
                + " ya está registrada."
            );
        }

        // Comprobar si el VIN ya existe
        if (vehiculo.getVin() != null
                && !vehiculo.getVin().trim().isEmpty()
                && vehiculoRepository.existePorVin(
                        vehiculo.getVin())) {

            throw new IllegalArgumentException(
                "El VIN " + vehiculo.getVin()
                + " ya está registrado en otro vehículo."
            );
        }

        vehiculoRepository.guardar(vehiculo);
    }

    // Buscar un vehículo por su ID
    public Vehiculo buscarPorId(Long id) {

        return vehiculoRepository.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException(
                    "No se encontró el vehículo con ID: " + id
                ));
    }

    // Actualizar un vehículo existente
    public void actualizar(Vehiculo vehiculo) {

        if (vehiculo.getIdVehiculo() == null
                || vehiculo.getIdVehiculo() <= 0) {

            throw new IllegalArgumentException(
                "El ID del vehículo no es válido."
            );
        }

        validarCamposObligatorios(vehiculo);
        validarPlaca(vehiculo);
        validarDatosTecnicos(vehiculo);
        validarCatalogos(vehiculo);

        // Comprobar si otro vehículo utiliza la misma placa
        if (vehiculoRepository.existePorPlacaYDistintoId(
                vehiculo.getPlaca(),
                vehiculo.getIdVehiculo())) {

            throw new IllegalArgumentException(
                "La placa " + vehiculo.getPlaca()
                + " ya pertenece a otro vehículo."
            );
        }

        // Comprobar si otro vehículo utiliza el mismo VIN
        if (vehiculo.getVin() != null
                && !vehiculo.getVin().trim().isEmpty()
                && vehiculoRepository.existePorVinYDistintoId(
                        vehiculo.getVin(),
                        vehiculo.getIdVehiculo())) {

            throw new IllegalArgumentException(
                "El VIN " + vehiculo.getVin()
                + " ya pertenece a otro vehículo."
            );
        }

        vehiculoRepository.actualizar(vehiculo);
    }

    // Validar campos obligatorios
    private void validarCamposObligatorios(Vehiculo vehiculo) {

        if (vehiculo.getPlaca() == null
                || vehiculo.getPlaca().trim().isEmpty()) {

            throw new IllegalArgumentException(
                "La placa del vehículo es obligatoria."
            );
        }

        if (vehiculo.getEstado() == null
                || vehiculo.getEstado().trim().isEmpty()) {

            throw new IllegalArgumentException(
                "Debe seleccionar el estado del vehículo."
            );
        }

        if (vehiculo.getIdTipoCombustible() == null
                || vehiculo.getIdTipoCombustible() <= 0) {

            throw new IllegalArgumentException(
                "Debe seleccionar un tipo de combustible."
            );
        }

        if (vehiculo.getIdCategoria() == null
                || vehiculo.getIdCategoria() <= 0) {

            throw new IllegalArgumentException(
                "Debe seleccionar una categoría."
            );
        }

        if (vehiculo.getIdEntidad() == null
                || vehiculo.getIdEntidad() <= 0) {

            throw new IllegalArgumentException(
                "Debe seleccionar una entidad responsable."
            );
        }
    }

    // Validar que los IDs de los catálogos sean válidos
    private void validarCatalogos(Vehiculo vehiculo) {

        if (!catalogoRepository.existeTipoCombustible(
                vehiculo.getIdTipoCombustible())) {

            throw new IllegalArgumentException(
                "El tipo de combustible seleccionado no existe."
            );
        }

        if (!catalogoRepository.existeCategoria(
                vehiculo.getIdCategoria())) {

            throw new IllegalArgumentException(
                "La categoría seleccionada no existe."
            );
        }

        if (!catalogoRepository.existeEntidadActiva(
                vehiculo.getIdEntidad())) {

            throw new IllegalArgumentException(
                "La entidad seleccionada no existe o está inactiva."
            );
        }
    }

    // Validar y normalizar la placa
    private void validarPlaca(Vehiculo vehiculo) {

        vehiculo.setPlaca(
            vehiculo.getPlaca().trim().toUpperCase()
        );

        // Formato: cuatro números y tres letras
        if (!vehiculo.getPlaca().matches("^[0-9]{4}[A-Z]{3}$")) {

            throw new IllegalArgumentException(
                "Formato de placa incorrecto. "
                + "Debe tener 4 números y 3 letras. "
                + "Ejemplo: 1234ABC."
            );
        }
    }

    // Validar datos técnicos del vehículo
    private void validarDatosTecnicos(Vehiculo vehiculo) {

        // Validar año de fabricación
        if (vehiculo.getAnio() != null) {

            int anioActual = Year.now().getValue();

            if (vehiculo.getAnio() < 1900
                    || vehiculo.getAnio() > anioActual) {

                throw new IllegalArgumentException(
                    "El año debe estar entre 1900 y "
                    + anioActual + "."
                );
            }
        }

        // Validar cilindrada
        if (vehiculo.getCilindradaCc() != null
                && vehiculo.getCilindradaCc()
                        .compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                "La cilindrada debe ser mayor que cero."
            );
        }

        // Validar capacidad del tanque
        if (vehiculo.getCapacidadTanque() != null
                && vehiculo.getCapacidadTanque()
                        .compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                "La capacidad del tanque debe ser mayor que cero."
            );
        }
    }

    // Listar tipos de combustible
    public List<TipoCombustible> listarCombustibles() {
        return catalogoRepository.listarCombustibles();
    }

    // Listar categorías
    public List<CategoriaVehiculo> listarCategorias() {
        return catalogoRepository.listarCategorias();
    }

    // Listar entidades activas
    public List<Entidad> listarEntidadesActivas() {
        return catalogoRepository.listarEntidadesActivas();
    }
        // Contar todos los vehículos
    public int contarTotal() {
        return vehiculoRepository.contarTotal();
    }

    // Contar vehículos activos
    public int contarActivos() {
        return vehiculoRepository.contarActivos();
    }

    // Contar vehículos dados de baja
    public int contarInactivos() {
        return vehiculoRepository.contarInactivos();
    }

    // Dar de baja un vehículo
    public void darDeBaja(Long id) {
        Vehiculo vehiculo = buscarPorId(id);

        if ("INACTIVO".equalsIgnoreCase(vehiculo.getEstado())) {
            throw new IllegalArgumentException(
                "El vehículo ya se encuentra dado de baja."
            );
        }

        vehiculoRepository.cambiarEstado(id, "INACTIVO");
    }

    // Reactivar un vehículo
    public void reactivar(Long id) {
        Vehiculo vehiculo = buscarPorId(id);

        if ("ACTIVO".equalsIgnoreCase(vehiculo.getEstado())) {
            throw new IllegalArgumentException(
                "El vehículo ya se encuentra activo."
            );
        }

        vehiculoRepository.cambiarEstado(id, "ACTIVO");
    }
}
