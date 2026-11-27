package com.quipux.playlist.service;

import com.quipux.playlist.dto.CancionDTO;
import com.quipux.playlist.dto.ListaDTO;
import com.quipux.playlist.exception.ListaAlreadyExistsException;
import com.quipux.playlist.exception.ListaNotFoundException;
import com.quipux.playlist.model.Cancion;
import com.quipux.playlist.model.Lista;
import com.quipux.playlist.repository.ListaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ListaService {

    private final ListaRepository listaRepository;

    public ListaService(ListaRepository listaRepository) {
        this.listaRepository = listaRepository;
    }

    /**
     * Crea una nueva lista de reproducción.
     * @throws ListaAlreadyExistsException si ya existe una lista con ese nombre.
     */
    public ListaDTO crearLista(ListaDTO listaDTO) {
        if (listaDTO.getNombre() == null || listaDTO.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre de la lista no puede ser nulo o vacío");
        }

        if (listaRepository.existsByNombre(listaDTO.getNombre())) {
            throw new ListaAlreadyExistsException(listaDTO.getNombre());
        }

        Lista lista = Lista.builder()
                .nombre(listaDTO.getNombre())
                .descripcion(listaDTO.getDescripcion())
                .build();

        if (listaDTO.getCanciones() != null) {
            listaDTO.getCanciones().forEach(cancionDTO -> {
                Cancion cancion = mapToCancion(cancionDTO);
                lista.addCancion(cancion);
            });
        }

        Lista savedLista = listaRepository.save(lista);
        return mapToDTO(savedLista);
    }

    @Transactional(readOnly = true)
    public List<ListaDTO> obtenerTodasLasListas() {
        return listaRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Retorna una lista de reproducción por nombre.
     * @throws ListaNotFoundException si no se encuentra la lista.
     */
    @Transactional(readOnly = true)
    public ListaDTO obtenerListaPorNombre(String nombre) {
        Lista lista = listaRepository.findByNombre(nombre)
                .orElseThrow(() -> new ListaNotFoundException(nombre));
        return mapToDTO(lista);
    }

    /**
     * Elimina una lista de reproducción por nombre.
     * @throws ListaNotFoundException si no se encuentra la lista.
     */
    public void eliminarLista(String nombre) {
        Lista lista = listaRepository.findByNombre(nombre)
                .orElseThrow(() -> new ListaNotFoundException(nombre));
        listaRepository.delete(lista);
    }

    private ListaDTO mapToDTO(Lista lista) {
        List<CancionDTO> cancionDTOs = lista.getCanciones().stream()
                .map(this::mapToCancionDTO)
                .collect(Collectors.toList());

        return ListaDTO.builder()
                .nombre(lista.getNombre())
                .descripcion(lista.getDescripcion())
                .canciones(cancionDTOs)
                .build();
    }

    private CancionDTO mapToCancionDTO(Cancion cancion) {
        return CancionDTO.builder()
                .titulo(cancion.getTitulo())
                .artista(cancion.getArtista())
                .album(cancion.getAlbum())
                .anno(cancion.getAnno())
                .genero(cancion.getGenero())
                .build();
    }

    private Cancion mapToCancion(CancionDTO dto) {
        return Cancion.builder()
                .titulo(dto.getTitulo())
                .artista(dto.getArtista())
                .album(dto.getAlbum())
                .anno(dto.getAnno())
                .genero(dto.getGenero())
                .build();
    }
}
