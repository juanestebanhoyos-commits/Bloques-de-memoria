package com.example.bloques_de_memoria.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Partida {
    /**
     * Símbolos del juego (se usan los primeros N según el nivel). Van como escapes Unicode
     * para que no dependan de la codificación del archivo fuente.
     */
    private static final String[] SIMBOLOS = {
            "\u2605", // estrella
            "\u25C6", // rombo
            "\u25CF", // círculo
            "\u25B2", // triángulo
            "\u25A0", // cuadrado
            "\u2665", // corazón
            "\u2663", // trébol
            "\u2660", // pica
            "\u2600", // sol
            "\u263E", // luna
            "\u273F", // flor
            "\u266A"  // nota musical
    };

    private final Nivel nivel;
    private final List<Bloque> bloques = new ArrayList<>();

    private EstadoTurno estadoTurno = EstadoTurno.ESPERANDO;
    private int primerIndice = -1;
    private int intentos;
    private int parejasEncontradas;

    public Partida(Nivel nivel) {
        this.nivel = nivel;
        List<String> simbolos = new ArrayList<>();
        for (int i = 0; i < nivel.getParejas(); i++) {
            String simbolo = SIMBOLOS[i];
            simbolos.add(simbolo);
            simbolos.add(simbolo);
        }
        Collections.shuffle(simbolos);
        for (String simbolo : simbolos) {
            bloques.add(new Bloque(simbolo));
        }
    }

    /** Reconstruye una partida a partir de un estado ya validado (ver {@link #desdeGuardado}). */
    private Partida(PartidaGuardada guardada) {
        this.nivel = guardada.getNivel();
        String[] simbolos = guardada.getSimbolos();
        boolean[] emparejados = guardada.getEmparejados();
        for (int i = 0; i < simbolos.length; i++) {
            Bloque bloque = new Bloque(simbolos[i]);
            if (emparejados[i]) {
                bloque.setEstado(EstadoBloque.EMPAREJADO);
            }
            bloques.add(bloque);
        }
        this.intentos = guardada.getIntentos();
        this.parejasEncontradas = guardada.getParejasEncontradas();
        // estadoTurno = ESPERANDO y primerIndice = -1: se continúa desde un nuevo intento.
    }

    /**
     * Recupera una partida guardada: misma distribución de símbolos, mismas parejas
     * encontradas, mismos intentos y el resto de bloques ocultos.
     *
     * @throws IllegalArgumentException si el estado guardado no es válido
     */
    public static Partida desdeGuardado(PartidaGuardada guardada) {
        guardada.validar();
        return new Partida(guardada);
    }

    /**
     * Toma una instantánea del estado actual para serializarla. Solo se puede guardar
     * entre intentos: sin un bloque a medio voltear y sin una pausa en curso.
     *
     * @throws IllegalStateException si el tablero no está listo para un nuevo intento
     */
    public PartidaGuardada crearGuardado() {
        if (!isListoParaNuevoIntento()) {
            throw new IllegalStateException("La partida solo se guarda entre intentos");
        }
        String[] simbolos = new String[bloques.size()];
        boolean[] emparejados = new boolean[bloques.size()];
        for (int i = 0; i < bloques.size(); i++) {
            simbolos[i] = bloques.get(i).getSimbolo();
            emparejados[i] = bloques.get(i).estaEmparejado();
        }
        return new PartidaGuardada(nivel, simbolos, emparejados, intentos, parejasEncontradas);
    }

    public ResultadoSeleccion seleccionar(int indice) {
        if (estadoTurno == EstadoTurno.PAUSA || estadoTurno == EstadoTurno.TERMINADA) {
            return ResultadoSeleccion.IGNORADA;
        }
        Bloque bloque = bloques.get(indice);
        if (bloque.getEstado() != EstadoBloque.OCULTO) {
            return ResultadoSeleccion.IGNORADA;
        }
        bloque.setEstado(EstadoBloque.VISIBLE);

        if (estadoTurno == EstadoTurno.ESPERANDO) {
            primerIndice = indice;
            estadoTurno = EstadoTurno.SEGUNDO_BLOQUE;
            return ResultadoSeleccion.PRIMER_BLOQUE;
        }

        intentos++;
        Bloque primero = bloques.get(primerIndice);
        if (primero.getSimbolo().equals(bloque.getSimbolo())) {
            primero.setEstado(EstadoBloque.EMPAREJADO);
            bloque.setEstado(EstadoBloque.EMPAREJADO);
            parejasEncontradas++;
            primerIndice = -1;
            estadoTurno = parejasEncontradas == nivel.getParejas()
                    ? EstadoTurno.TERMINADA
                    : EstadoTurno.ESPERANDO;
            return ResultadoSeleccion.PAREJA_ENCONTRADA;
        }

        estadoTurno = EstadoTurno.PAUSA;
        return ResultadoSeleccion.PAR_DISTINTO;
    }

    public void ocultarDistintos() {
        if (estadoTurno != EstadoTurno.PAUSA) {
            return;
        }
        for (Bloque bloque : bloques) {
            if (bloque.getEstado() == EstadoBloque.VISIBLE) {
                bloque.setEstado(EstadoBloque.OCULTO);
            }
        }
        primerIndice = -1;
        estadoTurno = EstadoTurno.ESPERANDO;
    }

    public Nivel getNivel() {
        return nivel;
    }

    public List<Bloque> getBloques() {
        return Collections.unmodifiableList(bloques);
    }

    public Bloque getBloque(int indice) {
        return bloques.get(indice);
    }

    public int getTotalBloques() {
        return bloques.size();
    }

    public int getIntentos() {
        return intentos;
    }

    public int getParejasEncontradas() {
        return parejasEncontradas;
    }

    public boolean isTerminada() {
        return estadoTurno == EstadoTurno.TERMINADA;
    }

    public boolean isListoParaNuevoIntento() {
        return estadoTurno == EstadoTurno.ESPERANDO;
    }
}
