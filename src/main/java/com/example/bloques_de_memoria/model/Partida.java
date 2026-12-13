package com.example.bloques_de_memoria.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Partida {
    private final Nivel nivel;
    private final List<Bloque> bloques = new ArrayList<>();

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
}
