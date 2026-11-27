package com.quipux.playlist.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class ListaNotFoundException extends RuntimeException {

    public ListaNotFoundException(String nombre) {
        super("Lista de reproducción no encontrada: " + nombre);
    }
}
