package crediya;

import crediya.config.BaseDatos;
import crediya.modelo.EstadoPrestamo;
import crediya.modelo.ReglaNegocioException;
import crediya.repositorio.PersonaRepositorio;
import crediya.repositorio.PrestamoRepositorio;
import crediya.servicio.PersonaServicio;
import crediya.servicio.PrestamoServicio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Clock;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Prueba de integración con MySQL real. Solo corre si CREDIYA_TEST_DB_URL está definida.
 * BORRA las tablas, por eso exige que la base termine en "_pruebas".
 */
@EnabledIfEnvironmentVariable(named = "CREDIYA_TEST_DB_URL", matches = ".+")
class MySqlIT {

    private PersonaServicio personas;
    private PrestamoServicio prestamos;

    @BeforeEach
    void prepararBase() throws SQLException, IOException {
        BaseDatos baseDatos = new BaseDatos(System.getenv("CREDIYA_TEST_DB_URL"),
                System.getenv().getOrDefault("DB_USER", "root"),
                System.getenv().getOrDefault("DB_PASSWORD", ""));
        try (Connection con = baseDatos.conectar(); Statement st = con.createStatement()) {
            assertTrue(con.getCatalog().endsWith("_pruebas"), "La base de pruebas debe terminar en _pruebas");
            for (String tabla : new String[] {"pagos", "prestamos", "clientes", "empleados"}) {
                st.execute("DROP TABLE IF EXISTS " + tabla);
            }
            ejecutar(st, "sql/schema.sql");
            ejecutar(st, "sql/datos.sql");
        }
        PersonaRepositorio repositorio = new PersonaRepositorio(baseDatos);
        personas = new PersonaServicio(repositorio);
        prestamos = new PrestamoServicio(baseDatos, repositorio, new PrestamoRepositorio(), Clock.systemDefaultZone());
    }

    private static void ejecutar(Statement st, String archivo) throws IOException, SQLException {
        String sql = Files.readString(Path.of(archivo)).replaceAll("(?m)^--.*$", "");
        for (String sentencia : sql.split(";")) {
            if (!sentencia.isBlank()) {
                st.execute(sentencia);
            }
        }
    }

    @Test
    void iniciaSesionConLosUsuariosDeEjemplo() throws SQLException {
        assertTrue(personas.ingresarAdministrador("1001", "admin123").isPresent());
        assertTrue(personas.ingresarCliente("2001", "carlos123").isPresent());
        assertTrue(personas.ingresarCliente("2001", "incorrecta").isEmpty());
        assertTrue(personas.ingresarAdministrador("1002", "asesor123").isEmpty());
    }

    @Test
    void recorreUnPrestamoDesdeLaSolicitudHastaElPago() throws SQLException {
        int id = prestamos.solicitar(1, new BigDecimal("1000"), 2);
        prestamos.cambiarEstado(id, EstadoPrestamo.APROBADO, 1);
        assertEquals(new BigDecimal("550.00"), prestamos.abonar(id, new BigDecimal("500")));
        assertThrows(ReglaNegocioException.class,
                () -> prestamos.cambiarEstado(id, EstadoPrestamo.CANCELADO, 1));
        assertEquals(0, prestamos.abonar(id, new BigDecimal("550")).signum());
        assertEquals(2, prestamos.pagos(id).size());
        assertThrows(ReglaNegocioException.class, () -> prestamos.abonar(id, BigDecimal.ONE));
    }

    @Test
    void identificaSoloAlMorosoDeLosDatosDeEjemplo() throws SQLException {
        var morosos = prestamos.morosos();
        assertEquals(1, morosos.size());
        assertEquals(2, morosos.get(0).id());
    }
}
