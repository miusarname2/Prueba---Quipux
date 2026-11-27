package com.quipux.equipo;

public class Main {

    public static void main(String[] args) {
        Equipo equipo = new Equipo("Equipo A", "Estadio Central", 5);

        equipo.agregarTitular(new Jugador("Juan", "Delantero"));
        equipo.agregarTitular(new Jugador("Pedro", "Portero"));
        equipo.agregarTitular(new Jugador("Luis", "Defensa"));

        equipo.agregarSuplente(new Jugador("Mario", "Mediocampo"));
        equipo.agregarSuplente(new Jugador("Ana", "Delantero"));

        ReporteEquipo reporte = new ReporteEquipo(equipo);
        reporte.reporteBasico();
        reporte.reporteDetallado();
    }
}
