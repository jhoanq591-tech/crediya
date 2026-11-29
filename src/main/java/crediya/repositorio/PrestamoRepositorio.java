package crediya.repositorio;

import crediya.modelo.EstadoPrestamo;
import crediya.modelo.Prestamo;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Consultas SQL de préstamos y pagos. Cada método recibe la conexión,
 * para que el servicio pueda agrupar varios en una transacción.
 */
public class PrestamoRepositorio {

    private static final String SELECCION =
            "SELECT p.id, p.cliente_id, c.nombre, p.monto, p.interes, p.cuotas, p.fecha_inicio, p.estado, "
            + "(SELECT COALESCE(SUM(g.monto), 0) FROM pagos g WHERE g.prestamo_id = p.id) AS pagado "
            + "FROM prestamos p JOIN clientes c ON c.id = p.cliente_id ";

    /** Un pago registrado. */
    public record Pago(int id, int prestamoId, LocalDate fecha, BigDecimal monto) {
    }

    public List<Prestamo> listar(Connection con) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SELECCION + "ORDER BY p.cliente_id, p.id")) {
            return leer(ps);
        }
    }

    public List<Prestamo> listarDeCliente(Connection con, int clienteId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SELECCION + "WHERE p.cliente_id = ? ORDER BY p.id")) {
            ps.setInt(1, clienteId);
            return leer(ps);
        }
    }

    /** Bloquea el préstamo hasta terminar la transacción y luego lo lee. */
    public Optional<Prestamo> buscarYBloquear(Connection con, int id) throws SQLException {
        try (PreparedStatement bloqueo = con.prepareStatement("SELECT id FROM prestamos WHERE id = ? FOR UPDATE")) {
            bloqueo.setInt(1, id);
            bloqueo.executeQuery().close();
        }
        try (PreparedStatement ps = con.prepareStatement(SELECCION + "WHERE p.id = ?")) {
            ps.setInt(1, id);
            return leer(ps).stream().findFirst();
        }
    }

    public int crear(Connection con, int clienteId, BigDecimal monto, BigDecimal interes, int cuotas,
                     LocalDate fecha) throws SQLException {
        String sql = "INSERT INTO prestamos (cliente_id, monto, interes, cuotas, fecha_inicio, estado) "
                + "VALUES (?,?,?,?,?,'pendiente')";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, clienteId);
            ps.setBigDecimal(2, monto);
            ps.setBigDecimal(3, interes);
            ps.setInt(4, cuotas);
            ps.setObject(5, fecha);
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                claves.next();
                return claves.getInt(1);
            }
        }
    }

    public void cambiarEstado(Connection con, int id, EstadoPrestamo estado, int empleadoId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "UPDATE prestamos SET estado = ?, empleado_id = ? WHERE id = ?")) {
            ps.setString(1, estado.enBaseDatos());
            ps.setInt(2, empleadoId);
            ps.setInt(3, id);
            ps.executeUpdate();
        }
    }

    public void iniciar(Connection con, int id, LocalDate fecha) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("UPDATE prestamos SET fecha_inicio = ? WHERE id = ?")) {
            ps.setObject(1, fecha);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void marcarPagado(Connection con, int id) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("UPDATE prestamos SET estado = 'pagado' WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public void guardarPago(Connection con, int prestamoId, BigDecimal monto, LocalDate fecha) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO pagos (prestamo_id, fecha_pago, monto) VALUES (?,?,?)")) {
            ps.setInt(1, prestamoId);
            ps.setObject(2, fecha);
            ps.setBigDecimal(3, monto);
            ps.executeUpdate();
        }
    }

    /** Con prestamoId = 0 devuelve todos los pagos. */
    public List<Pago> listarPagos(Connection con, int prestamoId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT id, prestamo_id, fecha_pago, monto FROM pagos WHERE ? = 0 OR prestamo_id = ? ORDER BY id")) {
            ps.setInt(1, prestamoId);
            ps.setInt(2, prestamoId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Pago> pagos = new ArrayList<>();
                while (rs.next()) {
                    pagos.add(new Pago(rs.getInt("id"), rs.getInt("prestamo_id"),
                            rs.getObject("fecha_pago", LocalDate.class), rs.getBigDecimal("monto")));
                }
                return pagos;
            }
        }
    }

    private List<Prestamo> leer(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            List<Prestamo> prestamos = new ArrayList<>();
            while (rs.next()) {
                prestamos.add(new Prestamo(rs.getInt("id"), rs.getInt("cliente_id"), rs.getString("nombre"),
                        rs.getBigDecimal("monto"), rs.getBigDecimal("interes"), rs.getInt("cuotas"),
                        rs.getObject("fecha_inicio", LocalDate.class),
                        EstadoPrestamo.desdeBaseDatos(rs.getString("estado")), rs.getBigDecimal("pagado")));
            }
            return prestamos;
        }
    }
}
