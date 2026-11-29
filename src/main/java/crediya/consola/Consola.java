package crediya.consola;

import crediya.modelo.ReglaNegocioException;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Scanner;

/** Entrada y salida por consola, en un solo lugar. */
public class Consola {

    private final Scanner sc;

    public Consola(Scanner sc) {
        this.sc = sc;
    }

    public void mostrar(String texto) {
        System.out.println(texto);
    }

    public String texto(String mensaje) {
        System.out.print(mensaje);
        return sc.nextLine().trim();
    }

    /** Repite la pregunta hasta recibir un número entero. */
    public int entero(String mensaje) {
        while (true) {
            try {
                return Integer.parseInt(texto(mensaje));
            } catch (NumberFormatException e) {
                mostrar("Escribe un número entero.");
            }
        }
    }

    /** Repite la pregunta hasta recibir un número. Usa punto para los decimales. */
    public BigDecimal dinero(String mensaje) {
        while (true) {
            try {
                return new BigDecimal(texto(mensaje));
            } catch (NumberFormatException e) {
                mostrar("Escribe un número, sin separadores de miles. Ejemplo: 1500000.50");
            }
        }
    }

    public interface Accion {
        void ejecutar() throws SQLException;
    }

    /** Ejecuta una acción del menú y muestra los errores de forma clara. */
    public void intentar(Accion accion) {
        try {
            accion.ejecutar();
        } catch (ReglaNegocioException e) {
            mostrar(e.getMessage());
        } catch (SQLException e) {
            mostrar("No se pudo usar la base de datos. Revisa que MySQL esté encendido y la configuración.");
            mostrar("Código del error: " + e.getSQLState());
        }
    }
}
