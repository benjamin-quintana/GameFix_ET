package cl.duoc.gamefix.model;

import cl.duoc.gamefix.exception.ValidacionException;

/** Tipos de dispositivos gamer atendidos en GameFix. */
public enum TipoDispositivo {
    CONSOLA(1, "Consola", "consolas", "GF-C"),
    PC_GAMER(2, "PC Gamer", "PC Gamer", "GF-P");

    private final int id;
    private final String etiqueta;
    private final String plural;
    private final String prefijo;

    TipoDispositivo(int id, String etiqueta, String plural, String prefijo) {
        this.id = id;
        this.etiqueta = etiqueta;
        this.plural = plural;
        this.prefijo = prefijo;
    }

    public int getId() {
        return id;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public String getPlural() {
        return plural;
    }

    public String getPrefijo() {
        return prefijo;
    }

    public static TipoDispositivo desdeId(int id) {
        for (TipoDispositivo tipo : values()) {
            if (tipo.id == id) {
                return tipo;
            }
        }
        throw new ValidacionException("Tipo de dispositivo: el id " + id + " no existe.");
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}