package com.quipux.playlist.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CancionDTO {

    @NotBlank(message = "El título de la canción es obligatorio")
    @JsonProperty("titulo")
    private String titulo;

    @JsonProperty("artista")
    private String artista;

    @JsonProperty("album")
    private String album;

    @JsonProperty("anno")
    private String anno;

    @JsonProperty("genero")
    private String genero;
}
