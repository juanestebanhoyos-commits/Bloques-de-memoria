package com.example.bloques_de_memoria.persistencia;

import java.io.Serial;

/**
 * Error al guardar o recuperar una partida (fallo de archivo o estado inválido).
 * El mensaje está pensado para mostrarse al jugador.
 */
public class GestorPartidasException extends Exception {

    @Serial
    private static final long serialVersionUID = 1L;

    public GestorPartidasException(String mensaje) {
        super(mensaje);
    }

    public GestorPartidasException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}