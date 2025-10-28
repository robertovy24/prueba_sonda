package com.sonda.model;

public class BusquedaResponse {
    private long numeroRegistro;
    private int numeroOperacion;

    public BusquedaResponse(long numeroRegistro, int numeroOperacion) {
        this.numeroRegistro = numeroRegistro;
        this.numeroOperacion = numeroOperacion;
    }

    public long getNumeroRegistro() {
        return numeroRegistro;
    }

    public int getNumeroOperacion() {
        return numeroOperacion;
    }

    public void setNumeroRegistro(long numeroRegistro) {
        this.numeroRegistro = numeroRegistro;
    }

    public void setNumeroOperacion(int numeroOperacion) {
        this.numeroOperacion = numeroOperacion;
    }
}
