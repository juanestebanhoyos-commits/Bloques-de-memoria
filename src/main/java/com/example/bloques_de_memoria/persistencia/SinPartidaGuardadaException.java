package com.example.bloques_de_memoria.persistencia;

import java.io.Serial;

/**
 * Todavía no existe ninguna partida guardada. No es un fallo: es el caso normal
 * la primera vez que se pulsa «Continuar partida».
 */
public class SinPartidaGuardadaException extends GestorPartidasException {

    @Serial
    private static final long serialVersionUID = 1L;

    public SinPartidaGuardadaException() {
        super("No hay una partida guardada");
    }
}
