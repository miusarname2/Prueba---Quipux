package com.quipux.playlist;

import com.quipux.playlist.dto.CancionDTO;
import com.quipux.playlist.dto.ListaDTO;
import com.quipux.playlist.exception.ListaAlreadyExistsException;
import com.quipux.playlist.model.Cancion;
import com.quipux.playlist.model.Lista;
import com.quipux.playlist.repository.ListaRepository;
import com.quipux.playlist.service.ListaService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests de casos borde para ListaService — Ejercicio 2 Módulo IA.
 *
 * Tests identificados como FALTANTES en el análisis de cobertura
 * y escritos manualmente (con apoyo de IA para estructura base,
 * pero con lógica y escenarios definidos por el desarrollador).
 *
 * Escenarios cubiertos aquí:
 *   1. Nombre en blanco (espacios) — distinto de null — debe lanzar excepción
 *   2. Crear lista con múltiples canciones — verificar que TODAS se persisten correctamente
 *
 * NOTA: Este archivo es una copia del test en playlist-api/src/test/...
 * para documentación del módulo IA. El test real se ejecuta desde el proyecto Maven.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ListaService - Tests de Casos Borde (Ejercicio 2 IA)")
class ListaServiceEdgeCasesTest {

    @Mock
    private ListaRepository listaRepository;

    @InjectMocks
    private ListaService listaService;

    @Test
    @DisplayName("crearLista: nombre en blanco (solo espacios) debe lanzar IllegalArgumentException")
    void crearLista_conNombreBlanco_debeLanzarIllegalArgumentException() {
        ListaDTO listaConNombreBlanco = ListaDTO.builder()
                .nombre("   ")
                .descripcion("Esta lista tiene nombre inválido")
                .canciones(List.of())
                .build();
        assertThatThrownBy(() -> listaService.crearLista(listaConNombreBlanco))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("nombre");

        verify(listaRepository, never()).save(any());
        verify(listaRepository, never()).existsByNombre(any());
    }

    @Test
    @DisplayName("crearLista: con múltiples canciones debe persistir y retornar todas")
    void crearLista_conMultiplesCanciones_debeRetornarTodasLasCanciones() {
        List<CancionDTO> cancionDTOs = Arrays.asList(
                CancionDTO.builder().titulo("Bohemian Rhapsody").artista("Queen")
                        .album("A Night at the Opera").anno("1975").genero("Rock").build(),
                CancionDTO.builder().titulo("Stairway to Heaven").artista("Led Zeppelin")
                        .album("Led Zeppelin IV").anno("1971").genero("Rock").build(),
                CancionDTO.builder().titulo("Hotel California").artista("Eagles")
                        .album("Hotel California").anno("1977").genero("Rock").build()
        );

        ListaDTO listaConTresCanciones = ListaDTO.builder()
                .nombre("Clásicos del Rock")
                .descripcion("Los mejores temas de los 70s")
                .canciones(cancionDTOs)
                .build();

        Lista listaGuardada = Lista.builder()
                .id(1L)
                .nombre("Clásicos del Rock")
                .descripcion("Los mejores temas de los 70s")
                .canciones(new ArrayList<>())
                .build();

        Arrays.asList(
                new Cancion(1L, "Bohemian Rhapsody", "Queen", "A Night at the Opera", "1975", "Rock", listaGuardada),
                new Cancion(2L, "Stairway to Heaven", "Led Zeppelin", "Led Zeppelin IV", "1971", "Rock", listaGuardada),
                new Cancion(3L, "Hotel California", "Eagles", "Hotel California", "1977", "Rock", listaGuardada)
        ).forEach(listaGuardada::addCancion);

        when(listaRepository.existsByNombre("Clásicos del Rock")).thenReturn(false);
        when(listaRepository.save(any(Lista.class))).thenReturn(listaGuardada);
        ListaDTO resultado = listaService.crearLista(listaConTresCanciones);
        assertThat(resultado).isNotNull();
        assertThat(resultado.getNombre()).isEqualTo("Clásicos del Rock");
        assertThat(resultado.getCanciones()).hasSize(3);
        assertThat(resultado.getCanciones())
                .extracting(CancionDTO::getTitulo)
                .containsExactly("Bohemian Rhapsody", "Stairway to Heaven", "Hotel California");
        assertThat(resultado.getCanciones())
                .extracting(CancionDTO::getArtista)
                .containsExactly("Queen", "Led Zeppelin", "Eagles");
        assertThat(resultado.getCanciones())
                .extracting(CancionDTO::getGenero)
                .allMatch(g -> g.equals("Rock"));
        verify(listaRepository).save(any(Lista.class));
    }
}
