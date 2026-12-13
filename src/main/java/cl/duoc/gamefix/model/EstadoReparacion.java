package cl.duoc.gamefix.model;

import cl.duoc.gamefix.exception.ValidacionException;

/** Estados de reparación del dispositivo, en orden de avance (C6). */
public enum EstadoReparacion {
    RECIBIDO(1, "Recibido"),
    DIAGNOSTICADO(2, "Diagnosticado"),
    EN_REPARACION(3, "En reparación"),
    REPARADO(4, "Reparado"),
    ENTREGADO(5, "Entregado");

    private final int id;
    private final String etiqueta;

    EstadoReparacion(int id, String etiqueta) {
        this.id = id;
        this.etiqueta = etiqueta;
    }

    public int getId() {
        return id;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public EstadoReparacion siguiente() {
        EstadoReparacion[] estados = values();
        int posicion = ordinal() + 1;
        return posicion < estados.length ? estados[posicion] : null;
    }

    public boolean puedeCambiarA(EstadoReparacion nuevo) {
        return nuevo == this || nuevo == siguiente();
    }

    public static EstadoReparacion desdeId(int id) {
        for (EstadoReparacion estado : values()) {
            if (estado.id == id) {
                return estado;
            }
        }
        throw new ValidacionException("Estado de reparación: el id " + id + " no existe.");
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}