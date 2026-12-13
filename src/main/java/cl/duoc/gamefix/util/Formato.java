package cl.duoc.gamefix.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Formatos de presentación. */
public final class Formato {

    private static final Locale CHILE = Locale.forLanguageTag("es-CL");

    private Formato() {
    }

    public static String pesos(double monto) {
        DecimalFormat formato = new DecimalFormat("'$'#,##0", DecimalFormatSymbols.getInstance(CHILE));
        return formato.format(Math.round(monto));
    }

    public static String kilos(double peso) {
        DecimalFormat formato = new DecimalFormat("#,##0.##", DecimalFormatSymbols.getInstance(CHILE));
        return formato.format(peso) + " kg";
    }
}