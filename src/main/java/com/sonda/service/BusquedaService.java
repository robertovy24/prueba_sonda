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

@Service
public class BusquedaService {

    private static final Logger LOGGER = Logger.getLogger(BusquedaService.class.getName());
    private static final int RECORD_LENGTH = 9; // 7 bytes registro + 2 bytes operación
    private static final String DATA_FILE = "OperacionesBinarias.bin";

    /**
     * Busca un registro dentro del archivo binario mediante búsqueda binaria sin cargar todo en memoria.
     *
     * @param numeroRegistro número de registro a buscar.
     * @return objeto BusquedaResponse con el número de registro y operación, o null si no se encuentra.
     */
    public BusquedaResponse buscarOperacionPorRegistro(long numeroRegistro)
            throws IOException, TablasReferenciasException {

        File file = localizarArchivo();

        if (file == null || !file.exists()) {
            LOGGER.severe("Archivo binario no encontrado en resources: " + DATA_FILE);
            throw new IOException("No se encontró el archivo binario " + DATA_FILE);
        }

        try (RandomAccessFile raf = new RandomAccessFile(file, "r")) {

            long totalRegistros = raf.length() / RECORD_LENGTH;
            LOGGER.info("Archivo cargado correctamente. Total de registros: " + totalRegistros);

            long inicio = 0;
            long fin = totalRegistros - 1;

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
     * Localiza el archivo binario en resources o carpeta raíz del proyecto.
     */
    private File localizarArchivo() {
        try {            URL resource = getClass().getClassLoader().getResource(DATA_FILE);
            if (resource != null) {
                File file = new File(resource.toURI());
                if (file.exists()) {
                    return file;
                }
            }
            File local = new File("src/main/resources/" + DATA_FILE);
            if (local.exists()) {
                return local;
            }

            LOGGER.warning("Archivo no encontrado ni en classpath ni en ruta local.");
            return null;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error localizando archivo binario.", e);
            return null;
        }
    }
}
