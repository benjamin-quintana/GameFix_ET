package cl.duoc.gamefix.exception;

/** Se incumple una regla de negocio de GameFix. */
public class ReglaNegocioException extends Exception {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}