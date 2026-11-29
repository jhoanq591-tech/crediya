package crediya.modelo;

/** Error esperado: su mensaje se le puede mostrar a la persona que usa el programa. */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
