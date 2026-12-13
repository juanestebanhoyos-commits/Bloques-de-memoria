package com.example.bloques_de_memoria.model;

public enum Nivel {
    FACIL("Fácil", 2, 4),
    INTERMEDIO("Intermedio", 4, 4),
    AVANZADO("Avanzado", 4, 6);

    private final String nombre;
    private final int filas;
    private final int columnas;

    Nivel(String nombre, int filas, int columnas) {
        this.nombre = nombre;
        this.filas = filas;
        this.columnas = columnas;
    }

    public int getFilas() {
        return filas;
    }

    public int getColumnas() {
        return columnas;
    }

    public int getParejas() {
        return filas * columnas / 2;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
