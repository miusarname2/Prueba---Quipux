package com.quipux.playlist.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ListaDTO {

    @NotBlank(message = "El nombre de la lista es obligatorio")
    @JsonProperty("nombre")
    private String nombre;

    @JsonProperty("descripcion")
    private String descripcion;

    @Valid
    @JsonProperty("canciones")
    @Builder.Default
    private List<CancionDTO> canciones = new ArrayList<>();
}
