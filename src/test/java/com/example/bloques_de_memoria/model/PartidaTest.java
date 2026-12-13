package com.example.bloques_de_memoria.model;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PartidaTest {

    @Test
    void cadaNivelTieneCadaSimboloDosVeces() {
        for (Nivel nivel : Nivel.values()) {
            Partida partida = new Partida(nivel);

            Map<String, Integer> veces = new HashMap<>();
            for (Bloque bloque : partida.getBloques()) {
                veces.merge(bloque.getSimbolo(), 1, Integer::sum);
            }

            assertEquals(nivel.getParejas() * 2, partida.getTotalBloques());
            assertEquals(nivel.getParejas(), veces.size());
            for (int cantidad : veces.values()) {
                assertEquals(2, cantidad);
            }
        }
    }

    @Test
    void sePuedeCompletarCadaNivel() {
        for (Nivel nivel : Nivel.values()) {
            Partida partida = new Partida(nivel);

            for (int i = 0; i < partida.getTotalBloques(); i++) {
                if (partida.getBloque(i).estaEmparejado()) {
                    continue;
                }
                assertEquals(ResultadoSeleccion.PRIMER_BLOQUE, partida.seleccionar(i));
                assertEquals(ResultadoSeleccion.PAREJA_ENCONTRADA,
                        partida.seleccionar(otroConMismoSimbolo(partida, i)));
            }

            assertTrue(partida.isTerminada());
            assertEquals(nivel.getParejas(), partida.getParejasEncontradas());
            assertEquals(nivel.getParejas(), partida.getIntentos());
        }
    }

    @Test
    void dosSimbolosIgualesQuedanEmparejados() {
        Partida partida = new Partida(Nivel.FACIL);
        int primero = 0;
        int segundo = otroConMismoSimbolo(partida, primero);

        assertEquals(ResultadoSeleccion.PRIMER_BLOQUE, partida.seleccionar(primero));
        assertEquals(ResultadoSeleccion.PAREJA_ENCONTRADA, partida.seleccionar(segundo));

        assertEquals(1, partida.getIntentos());
        assertEquals(1, partida.getParejasEncontradas());
        assertEquals(EstadoBloque.EMPAREJADO, partida.getBloque(primero).getEstado());
        assertEquals(EstadoBloque.EMPAREJADO, partida.getBloque(segundo).getEstado());
        assertTrue(partida.isListoParaNuevoIntento());
    }

    @Test
    void dosSimbolosDistintosPausanYIgnoranOtrosClics() {
        Partida partida = new Partida(Nivel.FACIL);
        int primero = 0;
        int segundo = otroConSimboloDistinto(partida, primero);
        int otroOculto = primerBloqueOcultoFueraDe(partida, primero, segundo);

        assertEquals(ResultadoSeleccion.PRIMER_BLOQUE, partida.seleccionar(primero));
        assertEquals(ResultadoSeleccion.PAR_DISTINTO, partida.seleccionar(segundo));

        assertEquals(1, partida.getIntentos());
        assertEquals(EstadoBloque.VISIBLE, partida.getBloque(primero).getEstado());
        assertEquals(EstadoBloque.VISIBLE, partida.getBloque(segundo).getEstado());
        assertFalse(partida.isListoParaNuevoIntento());

        // Tercer clic durante la pausa: no cuenta ni cambia nada.
        assertEquals(ResultadoSeleccion.IGNORADA, partida.seleccionar(otroOculto));
        assertEquals(1, partida.getIntentos());
        assertEquals(EstadoBloque.OCULTO, partida.getBloque(otroOculto).getEstado());

        partida.ocultarDistintos();
        assertEquals(EstadoBloque.OCULTO, partida.getBloque(primero).getEstado());
        assertEquals(EstadoBloque.OCULTO, partida.getBloque(segundo).getEstado());
        assertTrue(partida.isListoParaNuevoIntento());
    }

    @Test
    void clicRepetidoSobreElMismoBloqueNoCuenta() {
        Partida partida = new Partida(Nivel.FACIL);
        int primero = 0;
        int segundo = otroConSimboloDistinto(partida, primero);

        assertEquals(ResultadoSeleccion.PRIMER_BLOQUE, partida.seleccionar(primero));
        assertEquals(ResultadoSeleccion.IGNORADA, partida.seleccionar(primero));
        assertEquals(0, partida.getIntentos());

        // El siguiente clic sobre otro bloque sí cuenta como el segundo del intento.
        assertEquals(ResultadoSeleccion.PAR_DISTINTO, partida.seleccionar(segundo));
        assertEquals(1, partida.getIntentos());
    }

    private static int otroConMismoSimbolo(Partida partida, int indice) {
        String simbolo = partida.getBloque(indice).getSimbolo();
        for (int i = 0; i < partida.getTotalBloques(); i++) {
            if (i != indice && partida.getBloque(i).getSimbolo().equals(simbolo)) {
                return i;
            }
        }
        throw new AssertionError("El símbolo no existe dos veces: " + simbolo);
    }

    private static int otroConSimboloDistinto(Partida partida, int indice) {
        String simbolo = partida.getBloque(indice).getSimbolo();
        for (int i = 0; i < partida.getTotalBloques(); i++) {
            if (!partida.getBloque(i).getSimbolo().equals(simbolo)) {
                return i;
            }
        }
        throw new AssertionError("No hay un símbolo distinto a " + simbolo);
    }

    private static int primerBloqueOcultoFueraDe(Partida partida, int... excluidos) {
        for (int i = 0; i < partida.getTotalBloques(); i++) {
            if (partida.getBloque(i).getEstado() == EstadoBloque.OCULTO && !contiene(excluidos, i)) {
                return i;
            }
        }
        throw new AssertionError("No quedan bloques ocultos libres");
    }

    private static boolean contiene(int[] valores, int buscado) {
        for (int valor : valores) {
            if (valor == buscado) {
                return true;
            }
        }
        return false;
    }
}
