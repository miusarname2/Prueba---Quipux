package com.quipux.playlist.controller;

import com.quipux.playlist.dto.ListaDTO;
import com.quipux.playlist.service.ListaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/lists")
@CrossOrigin(origins = "*")
public class ListaController {

    private final ListaService listaService;

    public ListaController(ListaService listaService) {
        this.listaService = listaService;
    }

    /**
     * POST /lists
     */
    @PostMapping
    public ResponseEntity<ListaDTO> crearLista(@Valid @RequestBody ListaDTO listaDTO) {
        ListaDTO creada = listaService.crearLista(listaDTO);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{listName}")
                .buildAndExpand(creada.getNombre())
                .toUri();

        return ResponseEntity.created(location).body(creada);
    }

    /**
     * GET /lists
     */
    @GetMapping
    public ResponseEntity<List<ListaDTO>> obtenerTodasLasListas() {
        List<ListaDTO> listas = listaService.obtenerTodasLasListas();
        return ResponseEntity.ok(listas);
    }

    /**
     * GET /lists/{listName}
     */
    @GetMapping("/{listName}")
    public ResponseEntity<ListaDTO> obtenerListaPorNombre(@PathVariable String listName) {
        ListaDTO lista = listaService.obtenerListaPorNombre(listName);
        return ResponseEntity.ok(lista);
    }

    /**
     * DELETE /lists/{listName}
     */
    @DeleteMapping("/{listName}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminarLista(@PathVariable String listName) {
        listaService.eliminarLista(listName);
        return ResponseEntity.noContent().build();
    }
}
