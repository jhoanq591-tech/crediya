package crediya;

import crediya.modelo.EstadoPrestamo;
import crediya.modelo.Prestamo;
import crediya.modelo.ReglaNegocioException;
import crediya.seguridad.Claves;
import crediya.servicio.ReglasPrestamo;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ReglasPrestamoTest {

    private static final LocalDate INICIO = LocalDate.of(2026, 1, 1);

    /** Préstamo de 1.000.000 al 5 % en 10 cuotas de 105.000. */
    private static Prestamo prestamo(EstadoPrestamo estado, String pagado) {
        return new Prestamo(1, 1, "Cliente de prueba", new BigDecimal("1000000"), new BigDecimal("5"), 10,
                INICIO, estado, new BigDecimal(pagado));
    }

    private static boolean moroso(String pagado, int dias) {
        return ReglasPrestamo.esMoroso(prestamo(EstadoPrestamo.APROBADO, pagado), INICIO.plusDays(dias));
    }

    @Test
    void calculaTotalYCuota() {
        BigDecimal total = ReglasPrestamo.total(new BigDecimal("1000000"), new BigDecimal("5"));
        assertEquals(new BigDecimal("1050000.00"), total);
        assertEquals(new BigDecimal("105000.00"), ReglasPrestamo.valorCuota(total, 10));
    }

    @Test
    void laCuotaSoloEstaVencidaDespuesDeSuFecha() {
        assertFalse(moroso("0", 30));
        assertTrue(moroso("0", 31));
    }

    @Test
    void quienEstaAlDiaNoEsMoroso() {
        assertFalse(moroso("105000", 45));
        assertFalse(moroso("210000", 90));
        assertTrue(moroso("210000", 91));
    }

    @Test
    void unPagoParcialNoCubreLaCuota() {
        assertTrue(moroso("104999.99", 31));
    }

    @Test
    void alFinalDelPlazoSeExigeTodo() {
        assertTrue(moroso("1049999.99", 400));
        assertFalse(moroso("1050000", 400));
    }

    @Test
    void laUltimaCuotaAbsorbeElRedondeo() {
        Prestamo p = new Prestamo(2, 1, "Cliente de prueba", new BigDecimal("100"), BigDecimal.ZERO, 3,
                INICIO, EstadoPrestamo.APROBADO, new BigDecimal("99.99"));
        assertTrue(ReglasPrestamo.esMoroso(p, INICIO.plusDays(91)));
        assertEquals(new BigDecimal("100.00"), ReglasPrestamo.valorExigido(p, INICIO.plusDays(91)));
    }

    @Test
    void unPrestamoPendienteNuncaEsMoroso() {
        assertFalse(ReglasPrestamo.esMoroso(prestamo(EstadoPrestamo.PENDIENTE, "0"), INICIO.plusDays(500)));
    }

    @Test
    void noPermiteCancelarUnPrestamoConAbonos() {
        assertThrows(ReglaNegocioException.class, () -> ReglasPrestamo.validarCambioEstado(
                prestamo(EstadoPrestamo.APROBADO, "1000"), EstadoPrestamo.CANCELADO));
    }

    @Test
    void permiteAprobarUnPrestamoPendiente() {
        assertDoesNotThrow(() -> ReglasPrestamo.validarCambioEstado(
                prestamo(EstadoPrestamo.PENDIENTE, "0"), EstadoPrestamo.APROBADO));
    }

    @Test
    void noPermiteMarcarComoPagadoAMano() {
        assertThrows(ReglaNegocioException.class, () -> ReglasPrestamo.validarCambioEstado(
                prestamo(EstadoPrestamo.APROBADO, "0"), EstadoPrestamo.PAGADO));
    }

    @Test
    void validaLosAbonos() {
        Prestamo aprobado = prestamo(EstadoPrestamo.APROBADO, "1000000");
        assertDoesNotThrow(() -> ReglasPrestamo.validarAbono(aprobado, new BigDecimal("50000")));
        for (String malo : new String[] {"50000.01", "0", "-5", "1.001"}) {
            assertThrows(ReglaNegocioException.class,
                    () -> ReglasPrestamo.validarAbono(aprobado, new BigDecimal(malo)), malo);
        }
        assertThrows(ReglaNegocioException.class, () -> ReglasPrestamo.validarAbono(
                prestamo(EstadoPrestamo.PENDIENTE, "0"), BigDecimal.TEN));
    }

    @Test
    void respetaElTopeDeCincoVecesLosIngresos() {
        BigDecimal ingresos = new BigDecimal("1000");
        assertDoesNotThrow(() -> ReglasPrestamo.validarSolicitud(new BigDecimal("5000"), 5, ingresos));
        assertThrows(ReglaNegocioException.class,
                () -> ReglasPrestamo.validarSolicitud(new BigDecimal("5000.01"), 5, ingresos));
        assertThrows(ReglaNegocioException.class,
                () -> ReglasPrestamo.validarSolicitud(BigDecimal.TEN, 0, ingresos));
    }

    @Test
    void lasClavesSeGuardanComoHashConSal() {
        String primero = Claves.generarHash("clave-de-prueba");
        String segundo = Claves.generarHash("clave-de-prueba");
        assertNotEquals(primero, segundo);
        assertFalse(primero.contains("clave-de-prueba"));
        assertTrue(Claves.coincide("clave-de-prueba", primero));
        assertFalse(Claves.coincide("otra-clave", primero));
    }
}
