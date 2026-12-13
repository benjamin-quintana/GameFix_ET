package cl.duoc.gamefix.model;

import cl.duoc.gamefix.exception.ReglaNegocioException;

/** Contrato para dispositivos elegibles a garantía extendida (C3). */
public interface IGarantizable {

    boolean tieneGarantiaExtendida();

    void activarGarantiaExtendida() throws ReglaNegocioException;
}