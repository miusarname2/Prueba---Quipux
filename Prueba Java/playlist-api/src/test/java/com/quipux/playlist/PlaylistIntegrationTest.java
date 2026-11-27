package com.quipux.playlist;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.quipux.playlist.dto.AuthRequestDTO;
import com.quipux.playlist.dto.CancionDTO;
import com.quipux.playlist.dto.ListaDTO;
import com.quipux.playlist.dto.RegisterRequestDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas de integración real End-to-End (sin @MockBean).
 * Ejercita SecurityConfig + JWT real + Controller + Service + JPA + H2.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("Playlist API - Integración End-to-End Real (JWT + H2)")
class PlaylistIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String obtenerTokenReal(String username, String password) throws Exception {
        AuthRequestDTO loginReq = new AuthRequestDTO(username, password);
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("token").asText();
    }

    @Test
    @DisplayName("Auth: login inválido debe retornar 401; registro inválido 400; registro duplicado 400")
    void authEndpoints_debenManejarErroresCorrectamente() throws Exception {
        // Login con contraseña incorrecta -> 401
        AuthRequestDTO badLogin = new AuthRequestDTO("admin", "clave-incorrecta");
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(badLogin)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));

        // Registro con datos inválidos (@Valid) -> 400
        RegisterRequestDTO invalidReg = new RegisterRequestDTO("a", "123", "no-es-email");
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidReg)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        // Registro nuevo válido -> 200
        RegisterRequestDTO validReg = new RegisterRequestDTO("nuevoe2e", "password123", "nuevoe2e@quipux.com");
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validReg)))
                .andExpect(status().isOk());

        // Registro duplicado -> 400 (IllegalArgumentException mapeada)
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validReg)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("Flujo completo E2E con JWT real: login -> crear -> consultar -> 403 USER -> 204 ADMIN -> 404")
    void flujoCompleto_conJwtRealYBaseDeDatosH2() throws Exception {
        String userToken = obtenerTokenReal("user", "user123");
        String adminToken = obtenerTokenReal("admin", "admin123");

        ListaDTO nuevaLista = ListaDTO.builder()
                .nombre("E2E Rock")
                .descripcion("Lista creada en test real")
                .canciones(List.of(CancionDTO.builder()
                        .titulo("Enter Sandman")
                        .artista("Metallica")
                        .album("Metallica")
                        .anno("1991")
                        .genero("Metal")
                        .build()))
                .build();

        // 1. Crear lista con JWT real de USER -> 201 + Location
        mockMvc.perform(post("/lists")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nuevaLista)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/lists/E2E%20Rock")))
                .andExpect(jsonPath("$.canciones[0].titulo").value("Enter Sandman"));

        // 2. Intentar duplicar lista -> 400
        mockMvc.perform(post("/lists")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nuevaLista)))
                .andExpect(status().isBadRequest());

        // 3. Consultar todas y por nombre -> 200 desde H2
        mockMvc.perform(get("/lists")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("E2E Rock"));

        mockMvc.perform(get("/lists/E2E Rock")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.canciones[0].artista").value("Metallica"));

        // 4. USER intenta eliminar -> 403 Forbidden
        mockMvc.perform(delete("/lists/E2E Rock")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());

        // 5. ADMIN elimina -> 204 No Content
        mockMvc.perform(delete("/lists/E2E Rock")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        // 6. Verificar que ya no existe en H2 -> 404
        mockMvc.perform(get("/lists/E2E Rock")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isNotFound());
    }
}
