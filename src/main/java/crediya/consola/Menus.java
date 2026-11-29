package crediya.consola;

import crediya.modelo.EstadoPrestamo;
import crediya.modelo.Persona.Cliente;
import crediya.modelo.Persona.Empleado;
import crediya.modelo.Prestamo;
import crediya.modelo.Rol;
import crediya.servicio.PersonaServicio;
import crediya.servicio.PrestamoServicio;
import crediya.servicio.ReglasPrestamo;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class Menus {

    private final Consola consola;
    private final PersonaServicio personas;
    private final PrestamoServicio prestamos;

    public Menus(Consola consola, PersonaServicio personas, PrestamoServicio prestamos) {
        this.consola = consola;
        this.personas = personas;
        this.prestamos = prestamos;
    }

    public void principal() {
        int opcion;
        do {
            opcion = consola.entero("""

                    ===== CREDIYA S.A.S. =====
                    1. Ingresar como cliente
                    2. Ingresar como administrador
                    0. Salir
                    Elige una opción:\s""");
            switch (opcion) {
                case 1 -> consola.intentar(() -> ingresar(false));
                case 2 -> consola.intentar(() -> ingresar(true));
                case 0 -> consola.mostrar("Hasta pronto.");
                default -> consola.mostrar("Opción inválida.");
            }
        } while (opcion != 0);
    }

    private void ingresar(boolean administrador) throws SQLException {
        String documento = consola.texto("Documento: ");
        String clave = consola.texto("Clave: ");
        var credencial = administrador
                ? personas.ingresarAdministrador(documento, clave)
                : personas.ingresarCliente(documento, clave);
        if (credencial.isEmpty()) {
            consola.mostrar("Documento o clave incorrectos.");
            return;
        }
        consola.mostrar("Bienvenido, " + credencial.get().nombre() + ".");
        if (administrador) {
            administrador(credencial.get().id());
        } else {
            cliente(credencial.get().id());
        }
    }

    private void cliente(int clienteId) {
        int opcion;
        do {
            opcion = consola.entero("""

                    ----- MENÚ CLIENTE -----
                    1. Solicitar un préstamo
                    2. Ver mis préstamos
                    0. Cerrar sesión
                    Elige una opción:\s""");
            switch (opcion) {
                case 1 -> consola.intentar(() -> solicitar(clienteId));
                case 2 -> consola.intentar(() -> mostrar(prestamos.listarDeCliente(clienteId)));
                case 0 -> consola.mostrar("Sesión cerrada.");
                default -> consola.mostrar("Opción inválida.");
            }
        } while (opcion != 0);
    }

    private void administrador(int administradorId) {
        int opcion;
        do {
            opcion = consola.entero("""

                    ----- MENÚ ADMINISTRADOR -----
                     1. Registrar empleado        2. Listar empleados
                     3. Registrar cliente         4. Listar clientes
                     5. Ver todos los préstamos   6. Ver préstamos de un cliente
                     7. Cambiar estado            8. Crear préstamo a un cliente
                     9. Registrar abono          10. Listar pagos
                    11. Préstamos activos        12. Préstamos morosos
                     0. Cerrar sesión
                    Elige una opción:\s""");
            switch (opcion) {
                case 1 -> consola.intentar(this::registrarEmpleado);
                case 2 -> consola.intentar(() -> personas.empleados().forEach(e -> consola.mostrar(
                        e.id() + " | " + e.nombre() + " | " + e.documento() + " | " + e.rol().nombre()
                                + " | " + e.correo() + " | $" + e.salario())));
                case 3 -> consola.intentar(this::registrarCliente);
                case 4 -> consola.intentar(() -> personas.clientes().forEach(c -> consola.mostrar(
                        c.id() + " | " + c.nombre() + " | " + c.documento() + " | " + c.correo()
                                + " | " + c.telefono() + " | ingresos $" + c.ingresos())));
                case 5 -> consola.intentar(() -> mostrar(prestamos.listar()));
                case 6 -> consola.intentar(() -> mostrar(prestamos.listarDeCliente(consola.entero("ID del cliente: "))));
                case 7 -> consola.intentar(() -> cambiarEstado(administradorId));
                case 8 -> consola.intentar(() -> solicitar(consola.entero("ID del cliente: ")));
                case 9 -> consola.intentar(this::abonar);
                case 10 -> consola.intentar(this::listarPagos);
                case 11 -> consola.intentar(() -> mostrar(prestamos.activos()));
                case 12 -> consola.intentar(() -> mostrar(prestamos.morosos()));
                case 0 -> consola.mostrar("Sesión cerrada.");
                default -> consola.mostrar("Opción inválida.");
            }
        } while (opcion != 0);
    }

    private void registrarEmpleado() throws SQLException {
        String nombre = consola.texto("Nombre: ");
        String documento = consola.texto("Documento: ");
        Rol rol = Rol.desdeTexto(consola.texto("Rol (Administrador / Asesor / Cobrador): "));
        String correo = consola.texto("Correo: ");
        BigDecimal salario = consola.dinero("Salario: ");
        String clave = consola.texto("Clave (mínimo 8 caracteres): ");
        personas.registrarEmpleado(new Empleado(0, nombre, documento, rol, correo, salario), clave);
        consola.mostrar("Empleado registrado.");
    }

    private void registrarCliente() throws SQLException {
        String nombre = consola.texto("Nombre: ");
        String documento = consola.texto("Documento: ");
        String correo = consola.texto("Correo: ");
        String telefono = consola.texto("Teléfono: ");
        BigDecimal ingresos = consola.dinero("Ingresos mensuales: ");
        String clave = consola.texto("Clave (mínimo 8 caracteres): ");
        personas.registrarCliente(new Cliente(0, nombre, documento, correo, telefono, ingresos), clave);
        consola.mostrar("Cliente registrado.");
    }

    private void solicitar(int clienteId) throws SQLException {
        BigDecimal monto = consola.dinero("Monto del préstamo: ");
        int cuotas = consola.entero("Número de cuotas: ");
        int id = prestamos.solicitar(clienteId, monto, cuotas);
        BigDecimal total = ReglasPrestamo.total(monto, ReglasPrestamo.INTERES);
        consola.mostrar("Préstamo " + id + " solicitado. Queda PENDIENTE de revisión.");
        consola.mostrar("Total a pagar: $" + total);
        consola.mostrar("Cuota aproximada: $" + ReglasPrestamo.valorCuota(total, cuotas));
    }

    private void cambiarEstado(int administradorId) throws SQLException {
        int id = consola.entero("ID del préstamo: ");
        EstadoPrestamo estado = switch (consola.entero("1. Aprobar  2. Cancelar  3. Dejar pendiente: ")) {
            case 1 -> EstadoPrestamo.APROBADO;
            case 2 -> EstadoPrestamo.CANCELADO;
            case 3 -> EstadoPrestamo.PENDIENTE;
            default -> null;
        };
        if (estado == null) {
            consola.mostrar("Opción inválida.");
            return;
        }
        prestamos.cambiarEstado(id, estado, administradorId);
        consola.mostrar("El préstamo " + id + " quedó " + estado + ".");
    }

    private void abonar() throws SQLException {
        int id = consola.entero("ID del préstamo: ");
        BigDecimal saldo = prestamos.abonar(id, consola.dinero("Monto del abono: "));
        consola.mostrar("Abono registrado. Saldo pendiente: $" + saldo);
        if (saldo.signum() == 0) {
            consola.mostrar("El préstamo quedó PAGADO.");
        }
    }

    private void listarPagos() throws SQLException {
        var pagos = prestamos.pagos(consola.entero("ID del préstamo (0 para ver todos): "));
        if (pagos.isEmpty()) {
            consola.mostrar("(sin pagos)");
        }
        pagos.forEach(p -> consola.mostrar(
                p.id() + " | préstamo " + p.prestamoId() + " | " + p.fecha() + " | $" + p.monto()));
    }

    private void mostrar(List<Prestamo> lista) {
        if (lista.isEmpty()) {
            consola.mostrar("(sin préstamos)");
        }
        for (Prestamo p : lista) {
            String mora = ReglasPrestamo.esMoroso(p, prestamos.hoy()) ? " | MOROSO" : "";
            consola.mostrar("Préstamo " + p.id() + " | " + p.cliente() + " | " + p.estado()
                    + " | $" + p.monto() + " | " + p.cuotas() + " cuotas | desde " + p.fechaInicio()
                    + " | total $" + ReglasPrestamo.total(p.monto(), p.interes())
                    + " | pagado $" + p.pagado() + " | saldo $" + ReglasPrestamo.saldo(p) + mora);
        }
    }
}
