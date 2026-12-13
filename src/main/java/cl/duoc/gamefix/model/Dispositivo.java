package cl.duoc.gamefix.model;

import cl.duoc.gamefix.util.Validaciones;

import java.time.Year;
import java.util.Objects;

/** Dispositivo gamer ingresado al servicio técnico GameFix (C1, C2). */
public abstract class Dispositivo {

    private final TipoDispositivo tipo;
    private final String codigo;
    private String marca;
    private String modelo;
    private int anioFabricacion;
    private double peso;
    private EstadoReparacion estado;
    private Cliente cliente;

    protected Dispositivo(TipoDispositivo tipo, String codigo, String marca, String modelo,
                          int anioFabricacion, double peso, Cliente cliente) {
        this.tipo = Validaciones.opcionObligatoria(tipo, "Tipo de dispositivo");
        this.codigo = Validaciones.codigo(codigo, tipo);
        setMarca(marca);
        setModelo(modelo);
        setAnioFabricacion(anioFabricacion);
        setPeso(peso);
        setCliente(cliente);
        this.estado = EstadoReparacion.RECIBIDO;
    }

    public abstract double calcularCostoReparacion();

    public double calcularCostoReparacion(double descuento) {
        double base = calcularCostoReparacion();
        if (descuento < 0 || descuento > base) {
            throw new IllegalArgumentException("El descuento debe estar entre 0 y el costo estimado.");
        }
        return base - descuento;
    }

    public TipoDispositivo getTipo() {
        return tipo;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getMarca() {
        return marca;
    }

    public final void setMarca(String marca) {
        this.marca = Validaciones.textoObligatorio(marca, "Marca", 30);
    }

    public String getModelo() {
        return modelo;
    }

    public final void setModelo(String modelo) {
        this.modelo = Validaciones.textoObligatorio(modelo, "Modelo", 40);
    }

    public int getAnioFabricacion() {
        return anioFabricacion;
    }

    public final void setAnioFabricacion(int anioFabricacion) {
        this.anioFabricacion = Validaciones.enteroEnRango(
                anioFabricacion, 2000, Year.now().getValue(), "Año de fabricación");
    }

    public double getPeso() {
        return peso;
    }

    public final void setPeso(double peso) {
        this.peso = Validaciones.decimalMayorQueHasta(peso, 0, 30, "Peso");
    }

    public EstadoReparacion getEstado() {
        return estado;
    }

    public final void setEstado(EstadoReparacion estado) {
        this.estado = Validaciones.opcionObligatoria(estado, "Estado");
    }

    public Cliente getCliente() {
        return cliente;
    }

    public final void setCliente(Cliente cliente) {
        this.cliente = Validaciones.opcionObligatoria(cliente, "Cliente");
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Dispositivo)) {
            return false;
        }
        return codigo.equals(((Dispositivo) otro).codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }
}