package cl.duoc.gamefix.exception;

/** Dato inválido; el mensaje indica qué debe corregirse. */
public class ValidacionException extends RuntimeException {

    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}