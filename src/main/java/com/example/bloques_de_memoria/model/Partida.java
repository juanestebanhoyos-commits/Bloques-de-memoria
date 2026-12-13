package com.example.bloques_de_memoria.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Partida {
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
            String simbolo = String.valueOf((char) ('A' + i));
            simbolos.add(simbolo);
            simbolos.add(simbolo);
        }
        Collections.shuffle(simbolos);
        for (String simbolo : simbolos) {
            bloques.add(new Bloque(simbolo));
        }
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
