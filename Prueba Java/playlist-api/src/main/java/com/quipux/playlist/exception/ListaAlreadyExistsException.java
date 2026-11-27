package com.quipux.playlist.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class ListaAlreadyExistsException extends RuntimeException {

    public ListaAlreadyExistsException(String nombre) {
        super("Ya existe una lista de reproducción con el nombre: " + nombre);
    }
}
