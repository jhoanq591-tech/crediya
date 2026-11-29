package crediya.modelo;

public enum Rol {
    ADMINISTRADOR("Administrador"),
    ASESOR("Asesor"),
    COBRADOR("Cobrador");

    private final String nombre;

    Rol(String nombre) {
        this.nombre = nombre;
    }

    public String nombre() {
        return nombre;
    }

    public static Rol desdeTexto(String texto) {
        for (Rol rol : values()) {
            if (rol.nombre.equalsIgnoreCase(texto.trim())) {
                return rol;
            }
        }
        throw new ReglaNegocioException("El rol debe ser Administrador, Asesor o Cobrador.");
    }
}
