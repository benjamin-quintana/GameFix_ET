package cl.duoc.gamefix.util;

import cl.duoc.gamefix.exception.ValidacionException;
import cl.duoc.gamefix.model.TipoDispositivo;

import java.util.regex.Pattern;

//Validaciones reutilizables; devuelven el dato limpio o lanzan ValidacionException.
public final class Validaciones {

    private static final Pattern PATRON_CODIGO = Pattern.compile("GF-[CP]-\\d{4}");
    private static final Pattern PATRON_RUT = Pattern.compile("(\\d{7,8})([0-9K])");
    private static final Pattern PATRON_TELEFONO = Pattern.compile("\\d{9}");

    private Validaciones() {
    }

    public static String textoObligatorio(String valor, String campo, int maximo) {
        if (valor == null || valor.isBlank()) {
            throw new ValidacionException(campo + ": es obligatorio.");
        }
        String limpio = valor.trim();
        if (limpio.length() > maximo) {
            throw new ValidacionException(campo + ": debe tener máximo " + maximo + " caracteres.");
        }
        return limpio;
    }

    public static int enteroEnRango(int valor, int minimo, int maximo, String campo) {
        if (valor < minimo || valor > maximo) {
            throw new ValidacionException(campo + ": debe estar entre " + minimo + " y " + maximo + ".");
        }
        return valor;
    }

    public static double decimalMayorQueHasta(double valor, double minimoExclusivo, double maximoInclusivo, String campo) {
        if (Double.isNaN(valor) || Double.isInfinite(valor) || valor <= minimoExclusivo || valor > maximoInclusivo) {
            throw new ValidacionException(campo + ": debe ser mayor que 0 y hasta " + (int) maximoInclusivo + " kg.");
        }
        return valor;
    }

    public static <T> T opcionObligatoria(T valor, String campo) {
        if (valor == null) {
            throw new ValidacionException(campo + ": debe seleccionar una opción.");
        }
        return valor;
    }

    public static int parsearEntero(String texto, String campo) {
        if (texto == null || texto.isBlank()) {
            throw new ValidacionException(campo + ": es obligatorio.");
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException(campo + ": debe ser un número entero.");
        }
    }

    public static double parsearDecimal(String texto, String campo) {
        if (texto == null || texto.isBlank()) {
            throw new ValidacionException(campo + ": es obligatorio.");
        }
        try {
            String normalizado = texto.trim().replace(",", ".");
            return Double.parseDouble(normalizado);
        } catch (NumberFormatException e) {
            throw new ValidacionException(campo + ": debe ser un número decimal válido (ej: 4.5).");
        }
    }

    public static String codigo(String valor, TipoDispositivo tipo) {
        opcionObligatoria(tipo, "Tipo de dispositivo");
        if (valor == null || valor.isBlank()) {
            throw new ValidacionException("Código: es obligatorio.");
        }
        String limpio = valor.trim().toUpperCase();
        if (!PATRON_CODIGO.matcher(limpio).matches()) {
            throw new ValidacionException("Código: debe tener formato " + tipo.getPrefijo()
                    + "-0000 (por ejemplo " + tipo.getPrefijo() + "-0001).");
        }
        if (!limpio.startsWith(tipo.getPrefijo() + "-")) {
            throw new ValidacionException("Código: para " + tipo.getEtiqueta().toLowerCase()
                    + " debe comenzar con " + tipo.getPrefijo() + "-.");
        }
        return limpio;
    }

    //Quita puntos y guion para validar el formato y lo devuelve estandarizado como 12345678-9.
    public static String rut(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new ValidacionException("RUT: es obligatorio.");
        }
        String limpio = valor.replace(".", "").replace("-", "").replace(" ", "").toUpperCase();
        var coincidencia = PATRON_RUT.matcher(limpio);
        if (!coincidencia.matches()) {
            throw new ValidacionException("RUT: formato inválido, use por ejemplo 12.345.678-9 o 12345678-9.");
        }
        String cuerpo = coincidencia.group(1);
        char digito = coincidencia.group(2).charAt(0);
        return cuerpo + "-" + digito;
    }

    public static String telefono(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new ValidacionException("Teléfono: es obligatorio.");
        }
        String limpio = valor.trim();
        if (!PATRON_TELEFONO.matcher(limpio).matches()) {
            throw new ValidacionException("Teléfono: debe tener exactamente 9 dígitos.");
        }
        return limpio;
    }
}