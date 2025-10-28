package com.sonda.util;

import java.nio.ByteBuffer;

public class Util {

    private static final int MAXIMO_BYTE_TARJETA = 7;

    public static byte[] invertirCadena(byte[] arreglo) {
        byte[] invertido = new byte[arreglo.length];
        for (int i = 0; i < arreglo.length; i++) {
            invertido[i] = arreglo[arreglo.length - 1 - i];
        }
        return invertido;
    }

    /** Metodo que obtiene el numero en long de un arreglo de 7 bytes (little-endian en archivo). */
    public static long valor7bytesToInt(final byte[] leidoIn) throws TablasReferenciasException {
        if (leidoIn.length != MAXIMO_BYTE_TARJETA) {
            throw new TablasReferenciasException("Arreglo debe ser de 7 bytes.");
        }
        // El archivo almacena el registro en little-endian -> invertimos a big-endian antes de convertir
        byte[] leido = invertirCadena(leidoIn);

        // Preambulo a 8 bytes (0x00 + 7 bytes)
        byte[] bytes = new byte[8];
        System.arraycopy(leido, 0, bytes, 1, 7);

        ByteBuffer buffer = ByteBuffer.allocate(Long.BYTES);
        buffer.put(bytes);
        buffer.flip();
        return buffer.getLong();
    }

    /** Metodo que obtiene el numero en int de un arreglo de 2 bytes (también little-endian en archivo). */
    public static int valor2bytesToInt(final byte[] leidoIn) throws TablasReferenciasException {
        if (leidoIn.length != 2) {
            throw new TablasReferenciasException("Arreglo debe ser de 2 bytes.");
        }
        // El archivo guarda operación en 2 bytes little-endian -> invertimos para big-endian
        byte[] leido = invertirCadena(leidoIn);

        byte[] bytes = new byte[4];  // preámbulo de 2 bytes en 0
        bytes[2] = leido[0];
        bytes[3] = leido[1];

        ByteBuffer byteBuffer = ByteBuffer.allocate(Integer.BYTES);
        byteBuffer.put(bytes);
        byteBuffer.flip();
        return byteBuffer.getInt();
    }
}
