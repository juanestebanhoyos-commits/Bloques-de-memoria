package com.example.bloques_de_memoria.persistencia;

import com.example.bloques_de_memoria.model.Partida;
import com.example.bloques_de_memoria.model.PartidaGuardada;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Guarda y recupera la partida en un archivo binario mediante serialización de Java.
 * <p>
 * La aplicación conserva una sola partida guardada: cada guardado exitoso reemplaza
 * el archivo anterior. No usa JavaFX.
 */
public class GestorPartidas {
    /** Se crea en el directorio de trabajo de la aplicación (en IntelliJ: la carpeta del proyecto). */
    public static final Path ARCHIVO_POR_DEFECTO = Path.of("partida_guardada.ser");

    private final Path archivo;

    public GestorPartidas() {
        this(ARCHIVO_POR_DEFECTO);
    }

    public GestorPartidas(Path archivo) {
        this.archivo = archivo.toAbsolutePath();
    }

    public Path getArchivo() {
        return archivo;
    }

    /**
     * Serializa la partida con {@link ObjectOutputStream}.
     * <p>
     * Primero escribe en un archivo temporal y solo si termina bien lo mueve sobre el definitivo.
     * Así, si el guardado falla a la mitad, la partida guardada anterior no se daña.
     *
     * @throws GestorPartidasException si la partida no está lista para guardarse o falla la escritura
     */
    public void guardar(Partida partida) throws GestorPartidasException {
        PartidaGuardada estado;
        try {
            estado = partida.crearGuardado();
        } catch (IllegalStateException e) {
            throw new GestorPartidasException("No se puede guardar mientras hay una selección pendiente.", e);
        }

        Path temporal = archivo.resolveSibling(archivo.getFileName() + ".tmp");
        try {
            Files.createDirectories(archivo.getParent());
            try (ObjectOutputStream salida = new ObjectOutputStream(
                    new BufferedOutputStream(Files.newOutputStream(temporal)))) {
                salida.writeObject(estado);
            }
            Files.move(temporal, archivo, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            borrarSinFallar(temporal);
            throw new GestorPartidasException("No se pudo guardar la partida: " + describir(e), e);
        }
    }

    /**
     * Deserializa la partida con {@link ObjectInputStream}, comprueba el tipo del objeto leído
     * y valida su estado antes de reconstruir la {@link Partida}.
     *
     * @throws SinPartidaGuardadaException si todavía no existe una partida guardada
     * @throws GestorPartidasException     si el archivo no se puede leer o su contenido no es válido
     */
    public Partida cargar() throws GestorPartidasException {
        if (!Files.exists(archivo)) {
            throw new SinPartidaGuardadaException();
        }
        try (ObjectInputStream entrada = new ObjectInputStream(
                new BufferedInputStream(Files.newInputStream(archivo)))) {
            Object objeto = entrada.readObject();
            if (!(objeto instanceof PartidaGuardada)) {
                throw new GestorPartidasException("El archivo no contiene una partida guardada.");
            }
            return Partida.desdeGuardado((PartidaGuardada) objeto);
        } catch (NoSuchFileException e) {
            throw new SinPartidaGuardadaException();
        } catch (IOException | ClassNotFoundException e) {
            throw new GestorPartidasException("No se pudo leer la partida guardada: " + describir(e), e);
        } catch (IllegalArgumentException e) {
            throw new GestorPartidasException("La partida guardada no es válida: " + e.getMessage(), e);
        }
    }

    private static void borrarSinFallar(Path ruta) {
        try {
            Files.deleteIfExists(ruta);
        } catch (IOException ignorada) {
            // Si no se puede borrar el temporal no hay nada más que hacer.
        }
    }

    private static String describir(Exception e) {
        String mensaje = e.getMessage();
        return mensaje == null ? e.getClass().getSimpleName() : mensaje;
    }
}
