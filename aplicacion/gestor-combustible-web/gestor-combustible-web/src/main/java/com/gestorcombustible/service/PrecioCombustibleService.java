package com.gestorcombustible.service;

import com.gestorcombustible.model.PrecioCombustible;
import com.gestorcombustible.repository.PrecioCombustibleRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PrecioCombustibleService {

    private final PrecioCombustibleRepository repository;

    public PrecioCombustibleService(
            PrecioCombustibleRepository repository) {
        this.repository = repository;
    }

    public List<PrecioCombustible> listarTodos() {
        return repository.listarTodos();
    }

    public List<PrecioCombustible> listarCombustibles() {
        return repository.listarCombustibles();
    }

    public PrecioCombustible buscarPorId(Long id) {
        validarId(id);

        return repository.buscarPorId(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "No se encontró el precio seleccionado."
                        ));
    }

    @Transactional
    public void registrar(PrecioCombustible precio) {

        validarPrecio(precio);

        if (repository.existeMismaFecha(
                precio.getIdTipoCombustible(),
                precio.getTipoPrecio(),
                precio.getVigenteDesde(),
                null)) {

            throw new IllegalArgumentException(
                    "Ya existe un precio de ese tipo para ese combustible "
                    + "con la misma fecha de inicio."
            );
        }

        if (repository.existePrecioPosterior(
                precio.getIdTipoCombustible(),
                precio.getTipoPrecio(),
                precio.getVigenteDesde())) {

            throw new IllegalArgumentException(
                    "Ya existe un precio posterior para ese combustible "
                    + "y tipo. Registra primero la fecha después del último "
                    + "precio existente."
            );
        }

        // Cierra el precio anterior el día anterior al nuevo inicio.
        repository.cerrarVigenciasAnteriores(
                precio.getIdTipoCombustible(),
                precio.getTipoPrecio(),
                precio.getVigenteDesde()
        );

        // El nuevo precio queda vigente sin fecha final.
        precio.setVigenteHasta(null);

        repository.insertar(precio);
    }

    @Transactional
    public void actualizar(PrecioCombustible precio) {

        validarPrecio(precio);
        validarId(precio.getIdPrecio());

        buscarPorId(precio.getIdPrecio());

        if (repository.existeMismaFecha(
                precio.getIdTipoCombustible(),
                precio.getTipoPrecio(),
                precio.getVigenteDesde(),
                precio.getIdPrecio())) {

            throw new IllegalArgumentException(
                    "Ya existe otro precio con el mismo combustible, "
                    + "tipo y fecha de inicio."
            );
        }

        repository.actualizar(precio);
    }

    private void validarPrecio(PrecioCombustible precio) {

        if (precio == null) {
            throw new IllegalArgumentException(
                    "No se recibieron los datos del precio."
            );
        }

        if (precio.getIdTipoCombustible() == null
                || precio.getIdTipoCombustible() <= 0) {
            throw new IllegalArgumentException(
                    "Selecciona un combustible válido."
            );
        }

        if (precio.getTipoPrecio() == null
                || (!precio.getTipoPrecio().equals("SUBVENCIONADO")
                && !precio.getTipoPrecio().equals("INTERNACIONAL"))) {
            throw new IllegalArgumentException(
                    "Selecciona un tipo de precio válido."
            );
        }

        BigDecimal valor = precio.getPrecioLitro();

        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "El precio debe ser mayor que cero."
            );
        }

        if (valor.scale() > 2) {
            throw new IllegalArgumentException(
                    "El precio admite como máximo dos decimales."
            );
        }

        if (precio.getVigenteDesde() == null) {
            throw new IllegalArgumentException(
                    "Debes indicar la fecha de inicio de vigencia."
            );
        }

        LocalDate desde = precio.getVigenteDesde();
        LocalDate hasta = precio.getVigenteHasta();

        if (hasta != null && hasta.isBefore(desde)) {
            throw new IllegalArgumentException(
                    "La fecha final no puede ser anterior a la fecha inicial."
            );
        }
    }

    private void validarId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del precio no es válido."
            );
        }
    }
}