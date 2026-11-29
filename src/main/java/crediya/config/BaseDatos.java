package crediya.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Conexión a MySQL. Los datos se toman de las variables de entorno
 * DB_URL, DB_USER y DB_PASSWORD, así ninguna contraseña queda en el código.
 */
public class BaseDatos {

    private final String url;
    private final String usuario;
    private final String clave;

    public BaseDatos(String url, String usuario, String clave) {
        this.url = url;
        this.usuario = usuario;
        this.clave = clave;
    }

    public static BaseDatos desdeEntorno() {
        return new BaseDatos(
                variable("DB_URL", "jdbc:mysql://localhost:3306/crediya_db"),
                variable("DB_USER", "root"),
                variable("DB_PASSWORD", ""));
    }

    private static String variable(String nombre, String porDefecto) {
        String valor = System.getenv(nombre);
        return valor == null || valor.isBlank() ? porDefecto : valor;
    }

    public Connection conectar() throws SQLException {
        return DriverManager.getConnection(url, usuario, clave);
    }
}
