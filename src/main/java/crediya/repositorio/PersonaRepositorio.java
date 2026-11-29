package crediya.repositorio;

import crediya.config.BaseDatos;
import crediya.modelo.Persona.Cliente;
import crediya.modelo.Persona.Credencial;
import crediya.modelo.Persona.Empleado;
import crediya.modelo.Rol;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Consultas SQL de clientes y empleados. */
public class PersonaRepositorio {

    private final BaseDatos baseDatos;

    public PersonaRepositorio(BaseDatos baseDatos) {
        this.baseDatos = baseDatos;
    }

    public void guardarCliente(Cliente c, String claveHash) throws SQLException {
        insertar("INSERT INTO clientes (nombre, documento, correo, telefono, ingresos, clave_hash) VALUES (?,?,?,?,?,?)",
                c.nombre(), c.documento(), c.correo(), c.telefono(), c.ingresos(), claveHash);
    }

    public void guardarEmpleado(Empleado e, String claveHash) throws SQLException {
        insertar("INSERT INTO empleados (nombre, documento, rol, correo, salario, clave_hash) VALUES (?,?,?,?,?,?)",
                e.nombre(), e.documento(), e.rol().nombre(), e.correo(), e.salario(), claveHash);
    }

    public List<Cliente> listarClientes() throws SQLException {
        try (Connection con = baseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT id, nombre, documento, correo, telefono, ingresos FROM clientes ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            List<Cliente> clientes = new ArrayList<>();
            while (rs.next()) {
                clientes.add(new Cliente(rs.getInt("id"), rs.getString("nombre"), rs.getString("documento"),
                        rs.getString("correo"), rs.getString("telefono"), rs.getBigDecimal("ingresos")));
            }
            return clientes;
        }
    }

    public List<Empleado> listarEmpleados() throws SQLException {
        try (Connection con = baseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT id, nombre, documento, rol, correo, salario FROM empleados ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            List<Empleado> empleados = new ArrayList<>();
            while (rs.next()) {
                empleados.add(new Empleado(rs.getInt("id"), rs.getString("nombre"), rs.getString("documento"),
                        Rol.desdeTexto(rs.getString("rol")), rs.getString("correo"), rs.getBigDecimal("salario")));
            }
            return empleados;
        }
    }

    public Optional<BigDecimal> ingresosDeCliente(int id) throws SQLException {
        try (Connection con = baseDatos.conectar();
             PreparedStatement ps = con.prepareStatement("SELECT ingresos FROM clientes WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(rs.getBigDecimal("ingresos")) : Optional.empty();
            }
        }
    }

    public Optional<Credencial> credencialCliente(String documento) throws SQLException {
        return credencial("SELECT id, nombre, clave_hash FROM clientes WHERE documento = ?", documento);
    }

    public Optional<Credencial> credencialAdministrador(String documento) throws SQLException {
        return credencial("SELECT id, nombre, clave_hash FROM empleados "
                + "WHERE documento = ? AND rol = 'Administrador'", documento);
    }

    private Optional<Credencial> credencial(String sql, String documento) throws SQLException {
        try (Connection con = baseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, documento);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(new Credencial(rs.getInt("id"), rs.getString("nombre"), rs.getString("clave_hash")))
                        : Optional.empty();
            }
        }
    }

    private void insertar(String sql, Object... valores) throws SQLException {
        try (Connection con = baseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < valores.length; i++) {
                ps.setObject(i + 1, valores[i]);
            }
            ps.executeUpdate();
        }
    }
}
