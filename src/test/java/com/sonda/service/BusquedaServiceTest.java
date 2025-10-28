package com.sonda.service;

import com.sonda.model.BusquedaResponse;
import com.sonda.util.TablasReferenciasException;
import com.sonda.util.Util;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.net.URL;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servicio responsable de realizar la búsqueda binaria dentro del archivo binario
 * OperacionesBinarias.bin sin cargarlo completamente en memoria.
 *
 * <p>El archivo está compuesto por registros de 9 bytes:
 * <ul>
 *     <li>7 bytes → número de registro (formato little-endian)</li>
 *     <li>2 bytes → número de operación (formato little-endian)</li>
 * </ul>
 *
 * <p>Este servicio implementa una búsqueda binaria eficiente, retornando un objeto
 * {@link BusquedaResponse} cuando encuentra coincidencias exactas.</p>
 */
@Service
public class BusquedaServiceTest {

    private static final Logger LOGGER = Logger.getLogger(BusquedaServiceTest.class.getName());

    /** Tamaño de cada registro: 7 bytes (registro) + 2 bytes (operación) */
    private static final int RECORD_LENGTH = 9;

    /** Nombre del archivo binario dentro de /resources */
    private static final String DATA_FILE = "OperacionesBinarias.bin";

    /**
     * Busca un número de registro dentro del archivo binario.
     *
     * @param numeroRegistro número de registro a buscar.
     * @return {@link BusquedaResponse} con los datos encontrados o null si no existe.
     * @throws IOException si el archivo no existe o hay error de lectura.
     * @throws TablasReferenciasException si los datos del archivo son inválidos.
     */
    public BusquedaResponse buscarOperacionPorRegistro(long numeroRegistro)
            throws IOException, TablasReferenciasException {

        File file = localizarArchivo();

        // ✅ Validación robusta: existencia y accesibilidad
        if (file == null || !file.exists() || !file.isFile()) {
            LOGGER.severe("Archivo binario no encontrado o inválido: " + DATA_FILE);
            throw new IOException("No se encontró el archivo binario: " + DATA_FILE);
        }

        try (RandomAccessFile raf = new RandomAccessFile(file, "r")) {
            long totalRegistros = raf.length() / RECORD_LENGTH;
            LOGGER.info("Archivo cargado correctamente. Total de registros: " + totalRegistros);

            long inicio = 0;
            long fin = totalRegistros - 1;

            // 🔍 Búsqueda binaria
            while (inicio <= fin) {
                long medio = (inicio + fin) / 2;
                raf.seek(medio * RECORD_LENGTH);

                byte[] registroBytes = new byte[7];
                byte[] operacionBytes = new byte[2];

                raf.readFully(registroBytes);
                raf.readFully(operacionBytes);

                long registroActual = Util.valor7bytesToInt(registroBytes);

                if (registroActual == numeroRegistro) {
                    int operacion = Util.valor2bytesToInt(operacionBytes);
                    LOGGER.info("Registro encontrado -> Registro: " + registroActual + " | Operación: " + operacion);
                    return new BusquedaResponse(numeroRegistro, operacion);
                } else if (registroActual < numeroRegistro) {
                    inicio = medio + 1;
                } else {
                    fin = medio - 1;
                }
            }

            LOGGER.warning("Número de Registro no encontrado: " + numeroRegistro);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error de lectura en el archivo binario", e);
            throw e;
        } catch (TablasReferenciasException e) {
            LOGGER.log(Level.SEVERE, "Error al convertir bytes del archivo", e);
            throw e;
        }

        return null;
    }

    /**
     * Localiza el archivo binario tanto en ejecución empaquetada (classpath)
     * como en entorno de desarrollo (src/main/resources).
     *
     * <p>Declarado como protected para permitir su sobreescritura en tests unitarios.</p>
     *
     * @return archivo {@link File} si se encuentra, o null si no está disponible.
     */
    protected File localizarArchivo() {
        try {
            // 1️⃣ Buscar en el classpath (modo producción / JAR)
            URL resource = getClass().getClassLoader().getResource(DATA_FILE);
            if (resource != null) {
                File file = new File(resource.toURI());
                if (file.exists()) {
                    return file;
                }
            }

            // 2️⃣ Buscar directamente en modo desarrollo (Eclipse, IntelliJ)
            File local = new File("src/main/resources/" + DATA_FILE);
            if (local.exists()) {
                return local;
            }

            LOGGER.warning("Archivo no encontrado en classpath ni en carpeta local.");
            return null;

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error localizando archivo binario.", e);
            return null;
        }
    }
}
