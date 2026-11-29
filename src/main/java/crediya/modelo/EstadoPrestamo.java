package crediya.modelo;

import java.util.Locale;

public enum EstadoPrestamo {
    PENDIENTE, APROBADO, CANCELADO, PAGADO;

    /** Texto con el que se guarda en la base de datos. */
    public String enBaseDatos() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static EstadoPrestamo desdeBaseDatos(String texto) {
        return valueOf(texto.toUpperCase(Locale.ROOT));
    }
}
