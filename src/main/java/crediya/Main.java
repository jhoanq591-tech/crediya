package crediya;

import crediya.config.BaseDatos;
import crediya.consola.Consola;
import crediya.consola.Menus;
import crediya.repositorio.PersonaRepositorio;
import crediya.repositorio.PrestamoRepositorio;
import crediya.servicio.PersonaServicio;
import crediya.servicio.PrestamoServicio;

import java.time.Clock;
import java.util.Scanner;

/** Punto de entrada: crea las capas y abre el menú. */
public class Main {

    public static void main(String[] args) {
        BaseDatos baseDatos = BaseDatos.desdeEntorno();
        PersonaRepositorio personas = new PersonaRepositorio(baseDatos);
        PrestamoServicio prestamos = new PrestamoServicio(
                baseDatos, personas, new PrestamoRepositorio(), Clock.systemDefaultZone());

        try (Scanner sc = new Scanner(System.in)) {
            new Menus(new Consola(sc), new PersonaServicio(personas), prestamos).principal();
        }
    }
}
