package com.quipux.equipo;

/**
 * Responsable exclusivamente de generar los reportes del equipo.
 * Separación de la lógica de presentación del modelo de datos (SRP).
 *
 * Decisión de diseño: clase concreta, sin interfaz Reportable.
 * Solo hay una implementación de reporte; añadir una interfaz aquí
 * sería sobre-ingeniería (viola KISS y YAGNI).
 */
public class ReporteEquipo {

    private final Equipo equipo;

    public ReporteEquipo(Equipo equipo) {
        this.equipo = equipo;
    }

    /**
     * Imprime una línea resumen: nombre, títulos y total de jugadores.
     * Salida idéntica al original.
     */
    public void reporteBasico() {
        System.out.println(
            equipo.getNombre() +
            " - Titulos: " + equipo.getTitulos() +
            " - Total jugadores: " + equipo.getTotalJugadores()
        );
    }

    /**
     * Imprime el detalle de titulares y suplentes con nombre y posición.
     * Salida idéntica al original.
     */
    public void reporteDetallado() {
        for (Jugador j : equipo.getTitulares()) {
            System.out.println("Titular: " + j.getNombre() + " (" + j.getPosicion() + ")");
        }
        for (Jugador j : equipo.getSuplentes()) {
            System.out.println("Suplente: " + j.getNombre() + " (" + j.getPosicion() + ")");
        }
    }
}
