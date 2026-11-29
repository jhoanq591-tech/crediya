package crediya.servicio;

import crediya.config.BaseDatos;
import crediya.modelo.EstadoPrestamo;
import crediya.modelo.Prestamo;
import crediya.modelo.ReglaNegocioException;
import crediya.repositorio.PersonaRepositorio;
import crediya.repositorio.PrestamoRepositorio;
import crediya.repositorio.PrestamoRepositorio.Pago;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

public class PrestamoServicio {

    private final BaseDatos baseDatos;
    private final PersonaRepositorio personas;
    private final PrestamoRepositorio prestamos;
    private final Clock reloj;

    public PrestamoServicio(BaseDatos baseDatos, PersonaRepositorio personas,
                            PrestamoRepositorio prestamos, Clock reloj) {
        this.baseDatos = baseDatos;
        this.personas = personas;
        this.prestamos = prestamos;
        this.reloj = reloj;
    }

    /** Todo préstamo nuevo queda pendiente hasta que el administrador decida. */
    public int solicitar(int clienteId, BigDecimal monto, int cuotas) throws SQLException {
        BigDecimal ingresos = personas.ingresosDeCliente(clienteId)
                .orElseThrow(() -> new ReglaNegocioException("No existe un cliente con ese ID."));
        ReglasPrestamo.validarSolicitud(monto, cuotas, ingresos);
        try (Connection con = baseDatos.conectar()) {
            return prestamos.crear(con, clienteId, monto, ReglasPrestamo.INTERES, cuotas, hoy());
        }
    }

    public void cambiarEstado(int prestamoId, EstadoPrestamo nuevo, int administradorId) throws SQLException {
        enTransaccion(con -> {
            Prestamo prestamo = buscar(con, prestamoId);
            ReglasPrestamo.validarCambioEstado(prestamo, nuevo);
            prestamos.cambiarEstado(con, prestamoId, nuevo, administradorId);
            if (nuevo == EstadoPrestamo.APROBADO) {
                prestamos.iniciar(con, prestamoId, hoy());
            }
            return null;
        });
    }

    /** Registra un abono y devuelve el saldo que queda. Todo se guarda junto o no se guarda nada. */
    public BigDecimal abonar(int prestamoId, BigDecimal abono) throws SQLException {
        return enTransaccion(con -> {
            Prestamo prestamo = buscar(con, prestamoId);
            ReglasPrestamo.validarAbono(prestamo, abono);
            prestamos.guardarPago(con, prestamoId, abono, hoy());
            BigDecimal saldo = ReglasPrestamo.saldo(prestamo).subtract(abono);
            if (saldo.signum() == 0) {
                prestamos.marcarPagado(con, prestamoId);
            }
            return saldo;
        });
    }

    public List<Prestamo> listar() throws SQLException {
        try (Connection con = baseDatos.conectar()) {
            return prestamos.listar(con);
        }
    }

    public List<Prestamo> listarDeCliente(int clienteId) throws SQLException {
        if (personas.ingresosDeCliente(clienteId).isEmpty()) {
            throw new ReglaNegocioException("No existe un cliente con ese ID.");
        }
        try (Connection con = baseDatos.conectar()) {
            return prestamos.listarDeCliente(con, clienteId);
        }
    }

    public List<Prestamo> activos() throws SQLException {
        return listar().stream().filter(p -> p.estado() == EstadoPrestamo.APROBADO).toList();
    }

    public List<Prestamo> morosos() throws SQLException {
        return listar().stream().filter(p -> ReglasPrestamo.esMoroso(p, hoy())).toList();
    }

    public List<Pago> pagos(int prestamoId) throws SQLException {
        try (Connection con = baseDatos.conectar()) {
            return prestamos.listarPagos(con, prestamoId);
        }
    }

    public LocalDate hoy() {
        return LocalDate.now(reloj);
    }

    private Prestamo buscar(Connection con, int id) throws SQLException {
        return prestamos.buscarYBloquear(con, id)
                .orElseThrow(() -> new ReglaNegocioException("No existe un préstamo con ese ID."));
    }

    private interface Operacion<T> {
        T ejecutar(Connection con) throws SQLException;
    }

    private <T> T enTransaccion(Operacion<T> operacion) throws SQLException {
        try (Connection con = baseDatos.conectar()) {
            con.setAutoCommit(false);
            try {
                T resultado = operacion.ejecutar(con);
                con.commit();
                return resultado;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }
}
