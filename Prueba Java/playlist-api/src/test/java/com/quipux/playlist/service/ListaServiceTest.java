package com.quipux.playlist.service;

import com.quipux.playlist.dto.CancionDTO;
import com.quipux.playlist.dto.ListaDTO;
import com.quipux.playlist.exception.ListaAlreadyExistsException;
import com.quipux.playlist.exception.ListaNotFoundException;
import com.quipux.playlist.model.Cancion;
import com.quipux.playlist.model.Lista;
import com.quipux.playlist.repository.ListaRepository;
import org.junit.jupiter.api.BeforeEach;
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
 * Pruebas unitarias para ListaService.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ListaService - Pruebas Unitarias")
class ListaServiceTest {

    @Mock
    private ListaRepository listaRepository;

    @InjectMocks
    private ListaService listaService;

    private ListaDTO listaDTO;
    private Lista lista;

    @BeforeEach
    void setUp() {
        CancionDTO cancionDTO = CancionDTO.builder()
                .titulo("Bohemian Rhapsody")
                .artista("Queen")
                .album("A Night at the Opera")
                .anno("1975")
                .genero("Rock")
                .build();

        listaDTO = ListaDTO.builder()
                .nombre("Lista 1")
                .descripcion("Lista de canciones de Spotify")
                .canciones(Arrays.asList(cancionDTO))
                .build();

        Cancion cancion = Cancion.builder()
                .id(1L)
                .titulo("Bohemian Rhapsody")
                .artista("Queen")
                .album("A Night at the Opera")
                .anno("1975")
                .genero("Rock")
                .build();

        lista = Lista.builder()
                .id(1L)
                .nombre("Lista 1")
                .descripcion("Lista de canciones de Spotify")
                .canciones(new ArrayList<>(Arrays.asList(cancion)))
                .build();
        cancion.setLista(lista);
    }

    @Test
    @DisplayName("crearLista: debe crear exitosamente una lista válida")
    void crearLista_conDatosValidos_debeRetornarListaCreada() {
        when(listaRepository.existsByNombre("Lista 1")).thenReturn(false);
        when(listaRepository.save(any(Lista.class))).thenReturn(lista);
        ListaDTO resultado = listaService.crearLista(listaDTO);
        assertThat(resultado).isNotNull();
        assertThat(resultado.getNombre()).isEqualTo("Lista 1");
        assertThat(resultado.getDescripcion()).isEqualTo("Lista de canciones de Spotify");
        assertThat(resultado.getCanciones()).hasSize(1);
        assertThat(resultado.getCanciones().get(0).getTitulo()).isEqualTo("Bohemian Rhapsody");
        verify(listaRepository).save(any(Lista.class));
    }

    @Test
    @DisplayName("crearLista: debe lanzar excepción si el nombre es nulo")
    void crearLista_conNombreNulo_debeLanzarIllegalArgumentException() {
        ListaDTO listaSinNombre = ListaDTO.builder()
                .nombre(null)
                .descripcion("Sin nombre")
                .build();
        assertThatThrownBy(() -> listaService.crearLista(listaSinNombre))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("nombre");
    }

    @Test
    @DisplayName("crearLista: debe lanzar excepción si ya existe una lista con ese nombre")
    void crearLista_conNombreExistente_debeLanzarListaAlreadyExistsException() {
        when(listaRepository.existsByNombre("Lista 1")).thenReturn(true);
        assertThatThrownBy(() -> listaService.crearLista(listaDTO))
                .isInstanceOf(ListaAlreadyExistsException.class)
                .hasMessageContaining("Lista 1");
        verify(listaRepository, never()).save(any());
    }

    @Test
    @DisplayName("obtenerTodasLasListas: debe retornar lista de todas las playlists")
    void obtenerTodasLasListas_debeRetornarTodasLasListas() {
        Lista lista2 = Lista.builder()
                .id(2L)
                .nombre("Lista 2")
                .descripcion("Otra lista")
                .canciones(new ArrayList<>())
                .build();
        when(listaRepository.findAll()).thenReturn(Arrays.asList(lista, lista2));
        List<ListaDTO> resultado = listaService.obtenerTodasLasListas();
        assertThat(resultado).hasSize(2);
        assertThat(resultado).extracting(ListaDTO::getNombre)
                .containsExactly("Lista 1", "Lista 2");
    }

    @Test
    @DisplayName("obtenerTodasLasListas: debe retornar lista vacía si no hay playlists")
    void obtenerTodasLasListas_sinListas_debeRetornarListaVacia() {
        when(listaRepository.findAll()).thenReturn(new ArrayList<>());
        List<ListaDTO> resultado = listaService.obtenerTodasLasListas();
        assertThat(resultado).isEmpty();
    }

    @Test
    @DisplayName("obtenerListaPorNombre: debe retornar la lista correcta")
    void obtenerListaPorNombre_conNombreExistente_debeRetornarLista() {
        when(listaRepository.findByNombre("Lista 1")).thenReturn(Optional.of(lista));
        ListaDTO resultado = listaService.obtenerListaPorNombre("Lista 1");
        assertThat(resultado).isNotNull();
        assertThat(resultado.getNombre()).isEqualTo("Lista 1");
        assertThat(resultado.getCanciones()).hasSize(1);
    }

    @Test
    @DisplayName("obtenerListaPorNombre: debe lanzar 404 si la lista no existe")
    void obtenerListaPorNombre_conNombreInexistente_debeLanzarListaNotFoundException() {
        when(listaRepository.findByNombre("NoExiste")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> listaService.obtenerListaPorNombre("NoExiste"))
                .isInstanceOf(ListaNotFoundException.class)
                .hasMessageContaining("NoExiste");
    }

    @Test
    @DisplayName("eliminarLista: debe eliminar exitosamente la lista")
    void eliminarLista_conNombreExistente_debeEliminarCorrectamente() {
        when(listaRepository.findByNombre("Lista 1")).thenReturn(Optional.of(lista));
        doNothing().when(listaRepository).delete(lista);
        listaService.eliminarLista("Lista 1");
        verify(listaRepository).delete(lista);
    }

    @Test
    @DisplayName("eliminarLista: debe lanzar 404 si la lista no existe")
    void eliminarLista_conNombreInexistente_debeLanzarListaNotFoundException() {
        when(listaRepository.findByNombre("NoExiste")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> listaService.eliminarLista("NoExiste"))
                .isInstanceOf(ListaNotFoundException.class)
                .hasMessageContaining("NoExiste");
        verify(listaRepository, never()).delete(any());
    }
}
