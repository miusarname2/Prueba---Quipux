package com.quipux.playlist;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quipux.playlist.dto.CancionDTO;
import com.quipux.playlist.dto.ListaDTO;
import com.quipux.playlist.exception.ListaNotFoundException;
import com.quipux.playlist.service.ListaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas de integración para ListaController.
 * Usa @SpringBootTest con MockMvc para evitar problemas de contexto
 * al tener Spring Security con JWT configurado.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("ListaController - Pruebas de Integración")
class ListaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ListaService listaService;

    @Autowired
    private ObjectMapper objectMapper;

    private ListaDTO listaDTO;

    @BeforeEach
    void setUp() {
        CancionDTO cancion = CancionDTO.builder()
                .titulo("Stairway to Heaven")
                .artista("Led Zeppelin")
                .album("Led Zeppelin IV")
                .anno("1971")
                .genero("Rock")
                .build();

        listaDTO = ListaDTO.builder()
                .nombre("Mi Lista Rock")
                .descripcion("Clásicos del rock")
                .canciones(List.of(cancion))
                .build();
    }

    @Test
    @WithMockUser
    @DisplayName("POST /lists: debe retornar 201 cuando la lista es creada")
    void postLista_conDatosValidos_debeRetornar201() throws Exception {
        when(listaService.crearLista(any(ListaDTO.class))).thenReturn(listaDTO);

        mockMvc.perform(post("/lists")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(listaDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Mi Lista Rock"))
                .andExpect(jsonPath("$.descripcion").value("Clásicos del rock"))
                .andExpect(jsonPath("$.canciones[0].titulo").value("Stairway to Heaven"));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /lists: debe retornar 400 cuando el nombre es vacío")
    void postLista_conNombreVacio_debeRetornar400() throws Exception {
        ListaDTO listaSinNombre = ListaDTO.builder()
                .nombre("")
                .descripcion("Sin nombre")
                .canciones(Collections.emptyList())
                .build();

        mockMvc.perform(post("/lists")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(listaSinNombre)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /lists: debe retornar 401 sin autenticación")
    void postLista_sinAutenticacion_debeRetornar401() throws Exception {
        mockMvc.perform(post("/lists")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(listaDTO)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    @DisplayName("GET /lists: debe retornar todas las listas")
    void getListas_debeRetornarTodasLasListas() throws Exception {
        List<ListaDTO> listas = Arrays.asList(listaDTO,
                ListaDTO.builder()
                        .nombre("Lista 2")
                        .descripcion("Pop")
                        .canciones(Collections.emptyList())
                        .build());
        when(listaService.obtenerTodasLasListas()).thenReturn(listas);

        mockMvc.perform(get("/lists"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nombre").value("Mi Lista Rock"));
    }

    @Test
    @DisplayName("GET /lists: debe retornar 401 sin autenticación")
    void getListas_sinAutenticacion_debeRetornar401() throws Exception {
        mockMvc.perform(get("/lists"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    @DisplayName("GET /lists/{listName}: debe retornar 200 cuando la lista existe")
    void getListaPorNombre_conNombreExistente_debeRetornar200() throws Exception {
        when(listaService.obtenerListaPorNombre("Mi Lista Rock")).thenReturn(listaDTO);

        mockMvc.perform(get("/lists/Mi Lista Rock"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Mi Lista Rock"))
                .andExpect(jsonPath("$.canciones[0].artista").value("Led Zeppelin"));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /lists/{listName}: debe retornar 404 si la lista no existe")
    void getListaPorNombre_conNombreInexistente_debeRetornar404() throws Exception {
        when(listaService.obtenerListaPorNombre("NoExiste"))
                .thenThrow(new ListaNotFoundException("NoExiste"));

        mockMvc.perform(get("/lists/NoExiste"))
                .andExpect(status().isNotFound());
    }

    // ==================== DELETE /lists/{listName} ====================

    @Test
    @WithMockUser
    @DisplayName("DELETE /lists/{listName}: debe retornar 204 al eliminar correctamente")
    void deleteLista_conNombreExistente_debeRetornar204() throws Exception {
        doNothing().when(listaService).eliminarLista("Mi Lista Rock");

        mockMvc.perform(delete("/lists/Mi Lista Rock"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser
    @DisplayName("DELETE /lists/{listName}: debe retornar 404 si la lista no existe")
    void deleteLista_conNombreInexistente_debeRetornar404() throws Exception {
        doThrow(new ListaNotFoundException("NoExiste"))
                .when(listaService).eliminarLista("NoExiste");

        mockMvc.perform(delete("/lists/NoExiste"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /lists/{listName}: debe retornar 401 sin autenticación")
    void deleteLista_sinAutenticacion_debeRetornar401() throws Exception {
        mockMvc.perform(delete("/lists/Mi Lista Rock"))
                .andExpect(status().isUnauthorized());
    }
}
