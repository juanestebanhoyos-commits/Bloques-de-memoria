package com.example.bloques_de_memoria.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * Instantánea serializable del estado de una {@link Partida}.
 * <p>
 * Es lo que realmente se escribe en el archivo binario (.ser). Guarda exactamente lo que
 * pide el enunciado: el nivel, el símbolo de cada bloque en su posición, qué bloques ya están
 * emparejados, las parejas encontradas y el número de intentos.
 * <p>
 * No depende de JavaFX ni de la clase {@code Partida}: así el formato del archivo queda
 * separado de la lógica del juego.
 */
public class PartidaGuardada implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final Nivel nivel;
    private final String[] simbolos;
    private final boolean[] emparejados;
    private final int intentos;
    private final int parejasEncontradas;

    public PartidaGuardada(Nivel nivel, String[] simbolos, boolean[] emparejados,
                           int intentos, int parejasEncontradas) {
        this.nivel = nivel;
        // Copias defensivas: la instantánea no cambia si luego cambia la partida.
        this.simbolos = simbolos == null ? null : simbolos.clone();
        this.emparejados = emparejados == null ? null : emparejados.clone();
        this.intentos = intentos;
        this.parejasEncontradas = parejasEncontradas;
    }

    public Nivel getNivel() {
        return nivel;
    }

    public String[] getSimbolos() {
        return simbolos.clone();
    }

    public boolean[] getEmparejados() {
        return emparejados.clone();
    }

    public int getIntentos() {
        return intentos;
    }

    public int getParejasEncontradas() {
        return parejasEncontradas;
    }

    /**
     * Comprueba que el estado leído del archivo tiene sentido antes de reconstruir la partida.
     * La deserialización no pasa por el constructor, así que un archivo dañado o modificado
     * podría traer datos imposibles.
     *
     * @throws IllegalArgumentException con el motivo, si el estado no es válido
     */
    public void validar() {
        if (nivel == null) {
            throw new IllegalArgumentException("no indica el nivel");
        }
        int total = nivel.getFilas() * nivel.getColumnas();
        if (simbolos == null || simbolos.length != total) {
            throw new IllegalArgumentException("el nivel " + nivel + " necesita " + total + " bloques");
        }
        if (emparejados == null || emparejados.length != total) {
            throw new IllegalArgumentException("faltan datos del estado de los bloques");
        }

        Map<String, Integer> veces = new HashMap<>();
        for (String simbolo : simbolos) {
            if (simbolo == null || simbolo.isBlank()) {
                throw new IllegalArgumentException("hay un bloque sin símbolo");
            }
            veces.merge(simbolo, 1, Integer::sum);
        }
        if (veces.size() != nivel.getParejas()) {
            throw new IllegalArgumentException("el nivel " + nivel + " necesita " + nivel.getParejas() + " símbolos distintos");
        }
        for (int cantidad : veces.values()) {
            if (cantidad != 2) {
                throw new IllegalArgumentException("cada símbolo debe aparecer exactamente dos veces");
            }
        }

        Map<String, Integer> emparejadosPorSimbolo = new HashMap<>();
        int bloquesEmparejados = 0;
        for (int i = 0; i < total; i++) {
            if (emparejados[i]) {
                emparejadosPorSimbolo.merge(simbolos[i], 1, Integer::sum);
                bloquesEmparejados++;
            }
        }
        for (int cantidad : emparejadosPorSimbolo.values()) {
            if (cantidad != 2) {
                throw new IllegalArgumentException("hay una pareja marcada a medias");
            }
        }

        int parejas = bloquesEmparejados / 2;
        if (parejasEncontradas != parejas) {
            throw new IllegalArgumentException("las parejas encontradas no coinciden con el tablero");
        }
        if (parejas >= nivel.getParejas()) {
            throw new IllegalArgumentException("la partida ya estaba terminada");
        }
        if (intentos < parejas) {
            throw new IllegalArgumentException("el número de intentos no es coherente");
        }
    }
}
