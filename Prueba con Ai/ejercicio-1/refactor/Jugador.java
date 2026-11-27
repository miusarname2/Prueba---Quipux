package com.quipux.equipo;

/**
 * Representa un jugador de fútbol con nombre y posición.
 * Clase de modelo puro: datos encapsulados, sin lógica de presentación.
 */
public class Jugador {

    private final String nombre;
    private final String posicion;

    public Jugador(String nombre, String posicion) {
        this.nombre = nombre;
        this.posicion = posicion;
    }

    public String getNombre() {
        return nombre;
    }

    public String getPosicion() {
        return posicion;
    }
}
