package com.example.bloques_de_memoria.model;

public class Bloque {
    private final String simbolo;
    private EstadoBloque estado = EstadoBloque.OCULTO;

    public Bloque(String simbolo) {
        this.simbolo = simbolo;
    }

    public String getSimbolo() {
        return simbolo;
    }

    public EstadoBloque getEstado() {
        return estado;
    }

    public void setEstado(EstadoBloque estado) {
        this.estado = estado;
    }

    public boolean estaEmparejado() {
        return estado == EstadoBloque.EMPAREJADO;
    }
}
