package crediya.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Un préstamo con lo que se ha abonado hasta ahora. */
public record Prestamo(
        int id,
        int clienteId,
        String cliente,
        BigDecimal monto,
        BigDecimal interes,
        int cuotas,
        LocalDate fechaInicio,
        EstadoPrestamo estado,
        BigDecimal pagado) {
}
