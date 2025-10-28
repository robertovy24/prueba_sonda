package com.sonda.controller;

import com.sonda.model.BusquedaRequest;
import com.sonda.model.BusquedaResponse;
import com.sonda.service.BusquedaService;
import com.sonda.util.TablasReferenciasException;
import io.swagger.annotations.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

/**
 * Controlador REST que gestiona las operaciones de búsqueda.
 * Expone endpoints documentados con Swagger para facilitar
 * la integración y prueba del servicio.
 *
 * @author
 *     Equipo de Desarrollo Sonda
 * @version 1.1
 */
@RestController
@RequestMapping("/api/busqueda")
@Api(value = "BusquedaController", tags = "Operaciones de Búsqueda", description = "Endpoints para buscar operaciones por número de registro")
public class BusquedaController {

    @Autowired
    private BusquedaService busquedaService;

    /**
     * Busca una operación a partir del número de registro entregado.
     *
     * @param request Objeto que contiene el número de registro a buscar.
     * @return Un objeto {@link BusquedaResponse} si se encuentra el registro,
     *         o un mensaje de error en caso contrario.
     */
    @ApiOperation(
        value = "Buscar operación por número de registro",
        notes = "Permite buscar información de una operación usando su número de registro.",
        response = BusquedaResponse.class
    )
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Operación encontrada exitosamente."),
        @ApiResponse(code = 400, message = "El número de registro es obligatorio o inválido."),
        @ApiResponse(code = 404, message = "No se encontró ninguna operación con el número especificado."),
        @ApiResponse(code = 500, message = "Error interno al procesar la búsqueda.")
    })
    @PostMapping("/operacion")
    public ResponseEntity<?> buscarOperacion(
            @ApiParam(value = "Objeto con el número de registro a buscar", required = true)
            @RequestBody BusquedaRequest request) {
        
        if (request.getNumeroRegistro() == null || request.getNumeroRegistro() <= 0) {
            return new ResponseEntity<>("El Número de Registro es obligatorio y debe ser positivo.", HttpStatus.BAD_REQUEST);
        }

        try {
            BusquedaResponse response = busquedaService.buscarOperacionPorRegistro(request.getNumeroRegistro());

            if (response != null) {
                return new ResponseEntity<>(response, HttpStatus.OK);
            } else {
                return new ResponseEntity<>("Número de Registro no encontrado.", HttpStatus.NOT_FOUND);
            }

        } catch (IOException e) {
            System.err.println("Error de I/O al acceder al archivo binario: " + e.getMessage());
            return new ResponseEntity<>("Error interno al procesar la búsqueda en el archivo.", HttpStatus.INTERNAL_SERVER_ERROR);

        } catch (TablasReferenciasException e) {
            System.err.println("Error de formato de bytes: " + e.getMessage());
            return new ResponseEntity<>("Error de formato de datos en el archivo binario.", HttpStatus.INTERNAL_SERVER_ERROR);

        } catch (Exception e) {
            System.err.println("Error inesperado: " + e.getMessage());
            return new ResponseEntity<>("Error inesperado en el servidor.", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Endpoint de prueba que indica si el servicio está activo.
     */
    @ApiOperation(
        value = "Verifica el estado del servicio de búsqueda",
        notes = "Retorna un mensaje indicando que el servicio está operativo."
    )
    @GetMapping("/status")
    public ResponseEntity<String> status() {
        return ResponseEntity.ok("Servicio de búsqueda activo");
    }
}
