
package com.gestorcombustible.service;

import com.gestorcombustible.model.Conductor;
import com.gestorcombustible.model.Entidad;
import com.gestorcombustible.repository.PersonaRepository;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PersonaService {

    private final PersonaRepository personaRepository;

    public PersonaService(PersonaRepository personaRepository) {
        this.personaRepository = personaRepository;
    }

    // ==========================================
    // LISTAR CONDUCTORES
    // ==========================================
    public List<Conductor> listarConductores() {
        return personaRepository.listarConductores();
    }

    // ==========================================
    // REGISTRAR CONDUCTOR
    // ==========================================
    @Transactional
    public void registrarConductor(Conductor conductor) {

        if (conductor == null) {
            throw new IllegalArgumentException(
                "Los datos del conductor son obligatorios."
            );
        }

        if (vacio(conductor.getCiDni())) {
            throw new IllegalArgumentException(
                "El CI/DNI es obligatorio."
            );
        }

        if (vacio(conductor.getNombreCompleto())) {
            throw new IllegalArgumentException(
                "El nombre completo es obligatorio."
            );
        }

        conductor.setCiDni(conductor.getCiDni().trim());
        conductor.setNombreCompleto(
            conductor.getNombreCompleto().trim()
        );

        personaRepository.registrarConductor(conductor);
    }

    // ==========================================
    // LISTAR PERSONAS NATURALES
    // ==========================================
    public List<Entidad> listarPersonas() {
        return personaRepository.listarPersonas();
    }

    // ==========================================
    // LISTAR EMPRESAS
    // ==========================================
    public List<Entidad> listarEmpresas() {
        return personaRepository.listarEmpresas();
    }

    // ==========================================
    // LISTAR TODOS LOS PROPIETARIOS
    // Se conserva para el módulo de vehículos
    // ==========================================
    public List<Entidad> listarPropietarios() {
        return personaRepository.listarPropietarios();
    }

    // ==========================================
    // REGISTRAR PROPIETARIO
    // ==========================================
    @Transactional
    public void registrarPropietario(Entidad entidad) {

        if (entidad == null) {
            throw new IllegalArgumentException(
                "Los datos del propietario son obligatorios."
            );
        }

        if (vacio(entidad.getNombreEntidad())) {
            throw new IllegalArgumentException(
                "El nombre del propietario es obligatorio."
            );
        }

        if (vacio(entidad.getTipoEntidad())) {
            throw new IllegalArgumentException(
                "Debe seleccionar el tipo de entidad."
            );
        }

        entidad.setTipoEntidad(
            entidad.getTipoEntidad().trim().toUpperCase()
        );

        if (!"PERSONA".equals(entidad.getTipoEntidad())
                && !"EMPRESA".equals(entidad.getTipoEntidad())) {

            throw new IllegalArgumentException(
                "El tipo debe ser PERSONA o EMPRESA."
            );
        }

        if (vacio(entidad.getCiNit())) {
            throw new IllegalArgumentException(
                "El CI/NIT es obligatorio."
            );
        }

        entidad.setNombreEntidad(
            entidad.getNombreEntidad().trim()
        );

        entidad.setCiNit(entidad.getCiNit().trim());

        personaRepository.registrarPropietario(entidad);
    }

    // ==========================================
    // VALIDAR TEXTO VACÍO
    // ==========================================
    private boolean vacio(String valor) {
        return valor == null || valor.trim().isEmpty();
    }
}
