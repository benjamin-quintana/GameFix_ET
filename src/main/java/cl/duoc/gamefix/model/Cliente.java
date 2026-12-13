package cl.duoc.gamefix.model;

import cl.duoc.gamefix.util.Validaciones;

import java.util.Objects;

/** Cliente propietario de uno o más dispositivos gamer; se identifica por su RUT. */
public class Cliente {

    private final String rut;
    private String nombre;
    private String telefono;

    public Cliente(String rut, String nombre, String telefono) {
        this.rut = Validaciones.rut(rut);
        setNombre(nombre);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public String getNombre() {
        return nombre;
    }

    public final void setNombre(String nombre) {
        this.nombre = Validaciones.textoObligatorio(nombre, "Nombre completo", 60);
    }

    public String getTelefono() {
        return telefono;
    }

    public final void setTelefono(String telefono) {
        this.telefono = Validaciones.telefono(telefono);
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Cliente)) {
            return false;
        }
        return rut.equals(((Cliente) otro).rut);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rut);
    }

    @Override
    public String toString() {
        return nombre + " (" + rut + ")";
    }
}