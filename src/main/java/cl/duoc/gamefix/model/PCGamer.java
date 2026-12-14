package cl.duoc.gamefix.model;

import cl.duoc.gamefix.exception.ReglaNegocioException;
import cl.duoc.gamefix.util.Validaciones;

import java.time.Year;

//Computador gamer recibido para reparación.
public class PCGamer extends Dispositivo implements IGarantizable {

    private int ramGb;
    private int gpuRamGb;
    private boolean coberturaAdicional;
    private boolean garantiaExtendida;

    public PCGamer(String codigo, String marca, String modelo, int anioFabricacion, double peso,
                   Cliente cliente, int ramGb, int gpuRamGb, boolean coberturaAdicional) {
        super(TipoDispositivo.PC_GAMER, codigo, marca, modelo, anioFabricacion, peso, cliente);
        setRamGb(ramGb);
        setGpuRamGb(gpuRamGb);
        this.coberturaAdicional = coberturaAdicional;
        this.garantiaExtendida = false;
    }

    public int getRamGb() {
        return ramGb;
    }

    public final void setRamGb(int ramGb) {
        this.ramGb = Validaciones.enteroEnRango(ramGb, 8, 128, "Memoria RAM (GB)");
    }

    public int getGpuRamGb() {
        return gpuRamGb;
    }

    public final void setGpuRamGb(int gpuRamGb) {
        this.gpuRamGb = Validaciones.enteroEnRango(gpuRamGb, 2, 24, "Memoria de tarjeta gráfica (GB)");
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

    //Tarifa base de Base de $30.000 más $2.000 por cada GB de RAM instalada.
    @Override
    public double calcularCostoReparacion() {
        return 30000 + 2000.0 * ramGb;
    }

    @Override
    public boolean tieneGarantiaExtendida() {
        return garantiaExtendida;
    }

    //Solo se permite activar garantía extendida en equipos con máximo 2 años de antigüedad.
    @Override
    public void activarGarantiaExtendida() throws ReglaNegocioException {
        if (!coberturaAdicional) {
            throw new ReglaNegocioException("No se puede activar la garantía extendida en el PC Gamer "
                    + getCodigo() + ": el cliente no contrató cobertura adicional.");
        }
        int anioMinimoPermitido = Year.now().getValue() - 2;
        if (getAnioFabricacion() < anioMinimoPermitido) {
            throw new ReglaNegocioException("No se puede activar la garantía extendida en el PC Gamer "
                    + getCodigo() + ": su año de fabricación (" + getAnioFabricacion()
                    + ") no está dentro de los últimos dos años (desde " + anioMinimoPermitido + ").");
        }
        this.garantiaExtendida = true;
    }
}