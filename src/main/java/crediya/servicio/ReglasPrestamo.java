package crediya.servicio;

import crediya.modelo.EstadoPrestamo;
import crediya.modelo.Prestamo;
import crediya.modelo.ReglaNegocioException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Reglas del negocio. No usan la base de datos, por eso se prueban fácilmente. */
public final class ReglasPrestamo {

    /** Interés total (%) de los préstamos nuevos. */
    public static final BigDecimal INTERES = new BigDecimal("5");
    /** Un cliente no puede pedir más de 5 veces sus ingresos. */
    public static final BigDecimal TOPE_INGRESOS = new BigDecimal("5");
    public static final int DIAS_POR_CUOTA = 30;
    public static final int MAXIMO_CUOTAS = 120;

    private ReglasPrestamo() {
    }

    public static void validarSolicitud(BigDecimal monto, int cuotas, BigDecimal ingresos) {
        validarDinero(monto, "El monto");
        if (cuotas < 1 || cuotas > MAXIMO_CUOTAS) {
            throw new ReglaNegocioException("Las cuotas deben estar entre 1 y " + MAXIMO_CUOTAS + ".");
        }
        BigDecimal maximo = ingresos.multiply(TOPE_INGRESOS);
        if (monto.compareTo(maximo) > 0) {
            throw new ReglaNegocioException(
                    "El monto supera lo permitido según los ingresos (máximo $" + maximo.toPlainString() + ").");
        }
    }

    public static void validarDinero(BigDecimal valor, String nombre) {
        if (valor.signum() <= 0) {
            throw new ReglaNegocioException(nombre + " debe ser mayor a cero.");
        }
        if (valor.stripTrailingZeros().scale() > 2) {
            throw new ReglaNegocioException(nombre + " admite máximo 2 decimales.");
        }
    }

    public static BigDecimal total(BigDecimal monto, BigDecimal interes) {
        return monto.add(monto.multiply(interes).movePointLeft(2)).setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal saldo(Prestamo p) {
        return total(p.monto(), p.interes()).subtract(p.pagado());
    }

    public static BigDecimal valorCuota(BigDecimal total, int cuotas) {
        return total.divide(BigDecimal.valueOf(cuotas), 2, RoundingMode.HALF_UP);
    }

    /** Una cuota vence cada 30 días; se considera vencida al día siguiente de su fecha. */
    public static int cuotasVencidas(LocalDate inicio, int cuotas, LocalDate hoy) {
        long dias = ChronoUnit.DAYS.between(inicio, hoy);
        if (dias <= 0) {
            return 0;
        }
        return (int) Math.min(cuotas, (dias - 1) / DIAS_POR_CUOTA);
    }

    /** Lo que ya debería estar pagado a la fecha. La última cuota absorbe el redondeo. */
    public static BigDecimal valorExigido(Prestamo p, LocalDate hoy) {
        BigDecimal total = total(p.monto(), p.interes());
        int vencidas = cuotasVencidas(p.fechaInicio(), p.cuotas(), hoy);
        if (vencidas >= p.cuotas()) {
            return total;
        }
        return valorCuota(total, p.cuotas()).multiply(BigDecimal.valueOf(vencidas)).min(total);
    }

    public static boolean esMoroso(Prestamo p, LocalDate hoy) {
        return p.estado() == EstadoPrestamo.APROBADO && p.pagado().compareTo(valorExigido(p, hoy)) < 0;
    }

    public static void validarCambioEstado(Prestamo p, EstadoPrestamo nuevo) {
        if (p.estado() == EstadoPrestamo.PAGADO) {
            throw new ReglaNegocioException("Ese préstamo ya está pagado y no se puede cambiar.");
        }
        if (p.pagado().signum() > 0) {
            throw new ReglaNegocioException("Ese préstamo ya tiene abonos y no se puede cambiar su estado.");
        }
        if (nuevo == EstadoPrestamo.PAGADO) {
            throw new ReglaNegocioException("Un préstamo solo queda pagado al registrar sus abonos.");
        }
        if (nuevo == p.estado()) {
            throw new ReglaNegocioException("El préstamo ya está en ese estado.");
        }
    }

    public static void validarAbono(Prestamo p, BigDecimal abono) {
        validarDinero(abono, "El abono");
        if (p.estado() != EstadoPrestamo.APROBADO) {
            throw new ReglaNegocioException(
                    "Solo se pueden abonar préstamos aprobados (este está " + p.estado().enBaseDatos() + ").");
        }
        if (abono.compareTo(saldo(p)) > 0) {
            throw new ReglaNegocioException("El abono supera el saldo pendiente ($" + saldo(p) + ").");
        }
    }
}
