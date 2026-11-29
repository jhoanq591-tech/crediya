package crediya.modelo;

import java.math.BigDecimal;

/** Modelos de las personas del sistema. */
public final class Persona {

    private Persona() {
    }

    public record Cliente(int id, String nombre, String documento, String correo,
                          String telefono, BigDecimal ingresos) {
    }

    public record Empleado(int id, String nombre, String documento, Rol rol,
                           String correo, BigDecimal salario) {
    }

    /** Datos mínimos para iniciar sesión. */
    public record Credencial(int id, String nombre, String claveHash) {
    }
}
