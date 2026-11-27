package com.quipux.equipo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Representa un equipo de fútbol.
 * Encapsula nombre, estadio, títulos y las dos listas de jugadores.
 * Responsabilidad única: ser el modelo de dominio del equipo.
 *
 * Los getters de listas devuelven vistas inmutables para proteger
 * el estado interno — la mutación solo es posible vía agregarTitular/agregarSuplente.
 */
public class Equipo {

    private final String nombre;
    private final String estadio;
    private final int titulos;
    private final List<Jugador> titulares;
    private final List<Jugador> suplentes;

    public Equipo(String nombre, String estadio, int titulos) {
        this.nombre = nombre;
        this.estadio = estadio;
        this.titulos = titulos;
        this.titulares = new ArrayList<>();
        this.suplentes = new ArrayList<>();
    }

    public void agregarTitular(Jugador jugador) {
        titulares.add(jugador);
    }

    public void agregarSuplente(Jugador jugador) {
        suplentes.add(jugador);
    }

    public String getNombre() { return nombre; }
    public String getEstadio() { return estadio; }
    public int getTitulos() { return titulos; }
    public List<Jugador> getTitulares() { return Collections.unmodifiableList(titulares); }
    public List<Jugador> getSuplentes() { return Collections.unmodifiableList(suplentes); }

    public int getTotalJugadores() {
        return titulares.size() + suplentes.size();
    }
}
