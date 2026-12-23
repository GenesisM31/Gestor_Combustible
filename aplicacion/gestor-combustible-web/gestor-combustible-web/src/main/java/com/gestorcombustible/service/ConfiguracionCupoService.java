
package com.gestorcombustible.service;

import com.gestorcombustible.model.ConfiguracionCupo;
import com.gestorcombustible.model.GrupoCategoria;
import com.gestorcombustible.model.TipoCombustible;
import com.gestorcombustible.repository.ConfiguracionCupoRepository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConfiguracionCupoService {

    private final ConfiguracionCupoRepository repository;

    public ConfiguracionCupoService(
            ConfiguracionCupoRepository repository) {
        this.repository = repository;
    }

    // ==========================================
    // LISTADOS
    // ==========================================

    public List<ConfiguracionCupo> listarTodas() {
        return repository.listarTodas();
    }

    public List<GrupoCategoria> listarGrupos() {
        return repository.listarGrupos();
    }

    public List<TipoCombustible> listarCombustibles() {
        return repository.listarCombustibles();
    }

    // ==========================================
    // BUSCAR
    // ==========================================

    public ConfiguracionCupo buscarPorId(Long id) {

        validarId(id);

        return repository.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe la configuración de cupo con ID: " + id
                ));
    }

    // ==========================================
    // REGISTRAR
    // ==========================================

    @Transactional
    public void registrar(ConfiguracionCupo c) {

        validarConfiguracion(c);

        if ("A".equals(c.getEstado())
                && "MENSUAL".equals(c.getModalidad())
                && repository.existeMensualActivo(
                        c.getIdGrupo(),
                        c.getIdTipoCombustible(),
                        null)) {

            throw new IllegalArgumentException(
                    "Ya existe una configuración mensual activa "
                    + "para ese grupo y combustible."
            );
        }

        repository.insertar(c);
    }

    // ==========================================
    // ACTUALIZAR
    // ==========================================

    @Transactional
    public void actualizar(ConfiguracionCupo c) {

        if (c == null) {
            throw new IllegalArgumentException(
                    "Los datos de configuración son obligatorios."
            );
        }

        validarId(c.getIdConfiguracion());
        buscarPorId(c.getIdConfiguracion());

        validarConfiguracion(c);

        if ("A".equals(c.getEstado())
                && "MENSUAL".equals(c.getModalidad())
                && repository.existeMensualActivo(
                        c.getIdGrupo(),
                        c.getIdTipoCombustible(),
                        c.getIdConfiguracion())) {

            throw new IllegalArgumentException(
                    "Ya existe otra configuración mensual activa "
                    + "para ese grupo y combustible."
            );
        }

        repository.actualizar(c);
    }

    // ==========================================
    // ACTIVAR
    // ==========================================

    @Transactional
    public void activar(Long id) {

        ConfiguracionCupo c = buscarPorId(id);

        if ("MENSUAL".equals(c.getModalidad())
                && repository.existeMensualActivo(
                        c.getIdGrupo(),
                        c.getIdTipoCombustible(),
                        id)) {

            throw new IllegalArgumentException(
                    "No se puede activar: ya existe otra configuración "
                    + "mensual activa para ese grupo y combustible."
            );
        }

        repository.cambiarEstado(id, "A");
    }

    // ==========================================
    // DESACTIVAR
    // ==========================================

    @Transactional
    public void desactivar(Long id) {

        buscarPorId(id);
        repository.cambiarEstado(id, "I");
    }

    // ==========================================
    // VALIDACIONES
    // ==========================================

    private void validarConfiguracion(ConfiguracionCupo c) {

        if (c == null) {
            throw new IllegalArgumentException(
                    "Los datos de configuración son obligatorios."
            );
        }

        if (c.getIdGrupo() == null || c.getIdGrupo() <= 0) {
            throw new IllegalArgumentException(
                    "Debe seleccionar un grupo de vehículos."
            );
        }

        if (c.getIdTipoCombustible() == null
                || c.getIdTipoCombustible() <= 0) {

            throw new IllegalArgumentException(
                    "Debe seleccionar un tipo de combustible."
            );
        }

        if (c.getCupoCantidad() == null
                || c.getCupoCantidad().compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "El cupo debe ser mayor o igual que cero."
            );
        }

        if (c.getCupoCantidad().scale() > 3) {
            throw new IllegalArgumentException(
                    "El cupo admite como máximo tres decimales."
            );
        }

        if (!"MENSUAL".equals(c.getModalidad())
                && !"TEMPORAL".equals(c.getModalidad())) {

            throw new IllegalArgumentException(
                    "La modalidad seleccionada no es válida."
            );
        }

        if ("MENSUAL".equals(c.getModalidad())) {

            c.setFechaInicio(null);
            c.setFechaFin(null);

        } else {

            if (c.getFechaInicio() == null || c.getFechaFin() == null) {
                throw new IllegalArgumentException(
                        "La modalidad temporal requiere fecha inicial y final."
                );
            }

            if (c.getFechaFin().isBefore(c.getFechaInicio())) {
                throw new IllegalArgumentException(
                        "La fecha final no puede ser anterior a la inicial."
                );
            }
        }

        if (!"S".equals(c.getSubvencionActiva())
                && !"N".equals(c.getSubvencionActiva())) {

            throw new IllegalArgumentException(
                    "La opción de subvención no es válida."
            );
        }

        if (!"A".equals(c.getEstado())
                && !"I".equals(c.getEstado())) {

            throw new IllegalArgumentException(
                    "El estado seleccionado no es válido."
            );
        }

        if ("N".equals(c.getSubvencionActiva())) {
            c.setCupoCantidad(BigDecimal.ZERO);
        }
    }

    private void validarId(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "El identificador de configuración no es válido."
            );
        }
    }

    // ==========================================
    // CONTADORES
    // ==========================================

    public int contarTotal() {
        return repository.contarTotal();
    }

    public int contarActivas() {
        return repository.contarActivas();
    }

    public int contarInactivas() {
        return repository.contarInactivas();
    }
}
