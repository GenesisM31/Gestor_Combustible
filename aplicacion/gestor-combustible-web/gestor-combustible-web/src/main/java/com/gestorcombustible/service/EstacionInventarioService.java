
package com.gestorcombustible.service;

import com.gestorcombustible.model.EstacionInventario;
import com.gestorcombustible.model.EstacionServicio;
import com.gestorcombustible.repository.EstacionInventarioRepository;
import com.gestorcombustible.repository.EstacionServicioRepository;
import java.util.Collections;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class EstacionInventarioService {

    @Autowired
    private EstacionInventarioRepository inventarioRepository;

    @Autowired
    private EstacionServicioRepository estacionRepository;

    /*
     * BUSCAR ESTACIÓN POR CÓDIGO ANH.
     */
    public EstacionServicio buscarEstacion(String codigoAnh) {

        if (codigoAnh == null || codigoAnh.trim().isEmpty()) {
            return null;
        }

        String codigo = codigoAnh.trim();

        List<EstacionServicio> estaciones =
                estacionRepository.listarTodas();

        return estaciones.stream()
                .filter(e -> e.getCodigoAnh() != null
                        && e.getCodigoAnh().equalsIgnoreCase(codigo))
                .findFirst()
                .orElse(null);
    }

    /*
     * CONSULTAR INVENTARIO ACTUAL.
     */
    public List<EstacionInventario> obtenerInventarioActual(
            String codigoAnh) {

        validarCodigo(codigoAnh);

        return inventarioRepository.listarInventarioActual(
                codigoAnh.trim());
    }

    /*
     * CONSULTAR HISTORIAL COMPLETO DE INVENTARIO.
     */
    public List<EstacionInventario> obtenerHistorial(
            String codigoAnh) {

        validarCodigo(codigoAnh);

        return inventarioRepository.listarHistorial(
                codigoAnh.trim());
    }

    /*
     * VALIDAR QUE EL CÓDIGO ANH SEA CORRECTO.
     */
    private void validarCodigo(String codigoAnh) {

        if (codigoAnh == null || codigoAnh.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Debe proporcionar el código ANH de la estación.");
        }
    }

    /*
     * CONSULTAR TODA LA INFORMACIÓN DE UNA ESTACIÓN.
     */
    public EstacionServicio obtenerEstacion(String codigoAnh) {

        EstacionServicio estacion = buscarEstacion(codigoAnh);

        if (estacion == null) {
            throw new IllegalArgumentException(
                    "No se encontró una estación con el código ANH: "
                    + codigoAnh);
        }

        return estacion;
    }

}
