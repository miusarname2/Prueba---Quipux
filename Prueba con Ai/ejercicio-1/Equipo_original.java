// Clase ORIGINAL — tal como fue entregada en la prueba (PDF)
//
// BUG INTENCIONAL DEL ENUNCIADO: "LuisDefensa" no tiene guion separador.
// Al hacer split("-"), devuelve un array de 1 elemento y p[1] lanza
// ArrayIndexOutOfBoundsException tras imprimir los dos primeros titulares.
// El refactor debe corregir este bug al eliminar el parsing de Strings.
//
// Anti-patterns presentes:
//   - Todo en main: lógica de presentación + datos juntos
//   - Estado como variables locales sin encapsulamiento
//   - Parsing manual de String como sustituto de tipos (propenso a errores)
//   - Ausencia total de separación de responsabilidades

import java.util.*;

// Se omite 'public' en la clase para que compile directamente con javac Equipo_original.java
class Equipo {
    public static void main(String[] args) {
        String nombre = "Equipo A";
        String estadio = "Estadio Central";
        int titulos = 5;
        String[] titulares = {"Juan-Delantero", "Pedro-Portero", "LuisDefensa"};
        String[] suplentes = {"Mario-Mediocampo", "Ana-Delantero"};

        // Reporte básico
        System.out.println(nombre + " - Titulos: " + titulos +
            " - Total jugadores: " + (titulares.length + suplentes.length));

        // Reporte detallado
        for (int i = 0; i < titulares.length; i++) {
            String[] p = titulares[i].split("-");
            System.out.println("Titular: " + p[0] + " (" + p[1] + ")");
        }
        for (int i = 0; i < suplentes.length; i++) {
            String[] p = suplentes[i].split("-");
            System.out.println("Suplente: " + p[0] + " (" + p[1] + ")");
        }
    }
}
