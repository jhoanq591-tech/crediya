package crediya.servicio;

import crediya.modelo.Persona.Cliente;
import crediya.modelo.Persona.Credencial;
import crediya.modelo.Persona.Empleado;
import crediya.modelo.ReglaNegocioException;
import crediya.repositorio.PersonaRepositorio;
import crediya.seguridad.Claves;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.Optional;

/** Registro, listados e inicio de sesión de clientes y empleados. */
public class PersonaServicio {

    private static final int MINIMO_CLAVE = 8;

    private final PersonaRepositorio repositorio;

    public PersonaServicio(PersonaRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    public void registrarCliente(Cliente cliente, String clave) throws SQLException {
        validar(cliente.nombre(), cliente.documento(), clave);
        ReglasPrestamo.validarDinero(cliente.ingresos(), "Los ingresos: el valor");
        try {
            repositorio.guardarCliente(cliente, Claves.generarHash(clave));
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new ReglaNegocioException("Ya existe un cliente con ese documento.");
        }
    }

    public void registrarEmpleado(Empleado empleado, String clave) throws SQLException {
        validar(empleado.nombre(), empleado.documento(), clave);
        ReglasPrestamo.validarDinero(empleado.salario(), "El salario");
        try {
            repositorio.guardarEmpleado(empleado, Claves.generarHash(clave));
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new ReglaNegocioException("Ya existe un empleado con ese documento.");
        }
    }

    public Optional<Credencial> ingresarCliente(String documento, String clave) throws SQLException {
        return verificar(repositorio.credencialCliente(documento), clave);
    }

    public Optional<Credencial> ingresarAdministrador(String documento, String clave) throws SQLException {
        return verificar(repositorio.credencialAdministrador(documento), clave);
    }

    public List<Cliente> clientes() throws SQLException {
        return repositorio.listarClientes();
    }

    public List<Empleado> empleados() throws SQLException {
        return repositorio.listarEmpleados();
    }

    private Optional<Credencial> verificar(Optional<Credencial> credencial, String clave) {
        return credencial.filter(c -> Claves.coincide(clave, c.claveHash()));
    }

    static void validar(String nombre, String documento, String clave) {
        if (nombre.isBlank() || documento.isBlank()) {
            throw new ReglaNegocioException("El nombre y el documento son obligatorios.");
        }
        if (clave.length() < MINIMO_CLAVE) {
            throw new ReglaNegocioException("La clave debe tener al menos " + MINIMO_CLAVE + " caracteres.");
        }
    }
}
