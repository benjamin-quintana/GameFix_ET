package cl.duoc.gamefix.model;

import cl.duoc.gamefix.exception.ReglaNegocioException;
import cl.duoc.gamefix.util.Validaciones;

// Consola de videojuegos recibida para reparación.
public class Consola extends Dispositivo implements IGarantizable {

    private int almacenamientoGb;
    private boolean controlOriginal;
    private boolean coberturaAdicional;
    private boolean garantiaExtendida;

    public Consola(String codigo, String marca, String modelo, int anioFabricacion, double peso,
                   Cliente cliente, int almacenamientoGb, boolean controlOriginal, boolean coberturaAdicional) {
        super(TipoDispositivo.CONSOLA, codigo, marca, modelo, anioFabricacion, peso, cliente);
        setAlmacenamientoGb(almacenamientoGb);
        this.controlOriginal = controlOriginal;
        this.coberturaAdicional = coberturaAdicional;
        this.garantiaExtendida = false;
    }

    public int getAlmacenamientoGb() {
        return almacenamientoGb;
    }

    public final void setAlmacenamientoGb(int almacenamientoGb) {
        this.almacenamientoGb = Validaciones.enteroEnRango(
                almacenamientoGb, 256, 2000, "Almacenamiento (GB)");
    }

    public boolean isControlOriginal() {
        return controlOriginal;
    }

    public void setControlOriginal(boolean controlOriginal) {
        this.controlOriginal = controlOriginal;
    }

    public boolean isCoberturaAdicional() {
        return coberturaAdicional;
    }

    public void setCoberturaAdicional(boolean coberturaAdicional) {
        this.coberturaAdicional = coberturaAdicional;
        if (!coberturaAdicional) {
            this.garantiaExtendida = false;
        }
    }

    public void setGarantiaExtendida(boolean garantiaExtendida) {
        this.garantiaExtendida = garantiaExtendida;
    }

    //Tarifa base de $25.000, si viene sin control original se suman $10.000 por revisión o pruebas.
    @Override
    public double calcularCostoReparacion() {
        return 25000 + (controlOriginal ? 0 : 10000);
    }

    @Override
    public boolean tieneGarantiaExtendida() {
        return garantiaExtendida;
    }

    @Override
    public void activarGarantiaExtendida() throws ReglaNegocioException {
        if (!coberturaAdicional) {
            throw new ReglaNegocioException("No se puede activar la garantía extendida en la consola "
                    + getCodigo() + ": el cliente no contrató cobertura adicional.");
        }
        this.garantiaExtendida = true;
    }
}