package com.example.bloques_de_memoria.persistencia;

import com.example.bloques_de_memoria.model.EstadoBloque;
import com.example.bloques_de_memoria.model.Nivel;
import com.example.bloques_de_memoria.model.Partida;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GestorPartidasTest {

    @TempDir
    Path carpeta;

    @Test
    void guardarYCargarConservaLaPartidaTrasReabrir() throws Exception {
        Path archivo = carpeta.resolve("partida_guardada.ser");
        Partida original = new Partida(Nivel.INTERMEDIO);
        int primero = 0;
        int segundo = buscarPareja(original, primero);
        original.seleccionar(primero);
        original.seleccionar(segundo);

        new GestorPartidas(archivo).guardar(original);

        // Instancia nueva de gestor: equivale a cerrar y reabrir la aplicación.
        Partida recuperada = new GestorPartidas(archivo).cargar();

        assertEquals(Nivel.INTERMEDIO, recuperada.getNivel());
        for (int i = 0; i < original.getTotalBloques(); i++) {
            assertEquals(original.getBloque(i).getSimbolo(), recuperada.getBloque(i).getSimbolo());
            if (i == primero || i == segundo) {
                assertEquals(EstadoBloque.EMPAREJADO, recuperada.getBloque(i).getEstado());
            } else {
                assertEquals(EstadoBloque.OCULTO, recuperada.getBloque(i).getEstado());
            }
        }
        assertEquals(original.getIntentos(), recuperada.getIntentos());
        assertEquals(1, recuperada.getParejasEncontradas());
        assertTrue(recuperada.isListoParaNuevoIntento());

        completar(recuperada);
        assertTrue(recuperada.isTerminada());
        assertEquals(Nivel.INTERMEDIO.getParejas(), recuperada.getParejasEncontradas());
    }

    @Test
    void continuarSinPartidaGuardadaAvisaQueNoHayPartida() {
        GestorPartidas gestor = new GestorPartidas(carpeta.resolve("no-existe.ser"));

        SinPartidaGuardadaException error =
                assertThrows(SinPartidaGuardadaException.class, gestor::cargar);

        assertEquals("No hay una partida guardada", error.getMessage());
    }

    @Test
    void archivoInvalidoAvisaDelProblema() throws Exception {
        Path archivo = carpeta.resolve("invalida.ser");
        Files.write(archivo, "esto no es una partida".getBytes(StandardCharsets.UTF_8));

        GestorPartidasException error = assertThrows(GestorPartidasException.class,
                () -> new GestorPartidas(archivo).cargar());

        assertTrue(error.getMessage().startsWith("No se pudo leer la partida guardada"));
    }

    private static int buscarPareja(Partida partida, int indice) {
        String simbolo = partida.getBloque(indice).getSimbolo();
        for (int i = 0; i < partida.getTotalBloques(); i++) {
            if (i != indice && partida.getBloque(i).getSimbolo().equals(simbolo)) {
                return i;
            }
        }
        throw new AssertionError("El símbolo no existe dos veces: " + simbolo);
    }

    private static void completar(Partida partida) {
        for (int i = 0; i < partida.getTotalBloques(); i++) {
            if (partida.getBloque(i).estaEmparejado()) {
                continue;
            }
            partida.seleccionar(i);
            partida.seleccionar(buscarPareja(partida, i));
        }
    }
}
