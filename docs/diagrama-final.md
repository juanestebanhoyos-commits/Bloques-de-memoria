# Diagrama de clases — producto final

Versión entregada del proyecto: mecánicas, persistencia y interfaz.
Compárese con [`diagrama-inicial.md`](diagrama-inicial.md).

```mermaid
classDiagram
    direction LR

    class Launcher {
        +main(String[] args) void
    }

    class Aplicacion {
        +start(Stage stage) void
    }

    class JuegoController {
        -ComboBox~Nivel~ cbNivel
        -Button btnGuardar
        -Label lblNivelActual
        -Label lblIntentos
        -Label lblParejas
        -Label lblMensaje
        -GridPane tablero
        -Partida partida
        -List~Casilla~ casillas
        -GestorPartidas gestor
        -PauseTransition pausa
        +initialize() void
        +onNuevaPartida() void
        +onGuardarPartida() void
        +onContinuarPartida() void
        -onBloqueClick(int indice) void
        -mostrarPartida(Partida partida, String mensaje) void
        -construirTablero() void
        -actualizarVista() void
        -ajustarVentana() void
        -mostrarError(String titulo, String detalle) void
        -iniciarDialogo(Alert alerta) void
    }

    class Casilla {
        <<inner class>>
        -Button boton
        -Label simbolo
        -Label marca
        +mostrar(Bloque bloque) void
    }

    class Partida {
        -Nivel nivel
        -List~Bloque~ bloques
        -EstadoTurno estadoTurno
        -int primerIndice
        -int intentos
        -int parejasEncontradas
        +Partida(Nivel nivel)
        +desdeGuardado(PartidaGuardada guardada)$ Partida
        +crearGuardado() PartidaGuardada
        +seleccionar(int indice) ResultadoSeleccion
        +ocultarDistintos() void
        +getNivel() Nivel
        +getBloque(int indice) Bloque
        +getBloques() List~Bloque~
        +getTotalBloques() int
        +getIntentos() int
        +getParejasEncontradas() int
        +isTerminada() boolean
        +isListoParaNuevoIntento() boolean
    }

    class Bloque {
        -String simbolo
        -EstadoBloque estado
        +Bloque(String simbolo)
        +getSimbolo() String
        +getEstado() EstadoBloque
        +setEstado(EstadoBloque estado) void
        +estaEmparejado() boolean
    }

    class Nivel {
        <<enumeration>>
        FACIL
        INTERMEDIO
        AVANZADO
        -String nombre
        -int filas
        -int columnas
        +getFilas() int
        +getColumnas() int
        +getParejas() int
    }

    class EstadoBloque {
        <<enumeration>>
        OCULTO
        VISIBLE
        EMPAREJADO
    }

    class EstadoTurno {
        <<enumeration>>
        ESPERANDO
        SEGUNDO_BLOQUE
        PAUSA
        TERMINADA
    }

    class ResultadoSeleccion {
        <<enumeration>>
        IGNORADA
        PRIMER_BLOQUE
        PAREJA_ENCONTRADA
        PAR_DISTINTO
    }

    class PartidaGuardada {
        <<Serializable>>
        -Nivel nivel
        -String[] simbolos
        -boolean[] emparejados
        -int intentos
        -int parejasEncontradas
        +PartidaGuardada(Nivel, String[], boolean[], int, int)
        +getNivel() Nivel
        +getSimbolos() String[]
        +getEmparejados() boolean[]
        +getIntentos() int
        +getParejasEncontradas() int
        +validar() void
    }

    class GestorPartidas {
        +Path ARCHIVO_POR_DEFECTO$
        -Path archivo
        +GestorPartidas()
        +GestorPartidas(Path archivo)
        +getArchivo() Path
        +guardar(Partida partida) void
        +cargar() Partida
    }

    class GestorPartidasException {
        <<exception>>
    }

    class SinPartidaGuardadaException {
        <<exception>>
    }

    Launcher ..> Aplicacion : launch
    Aplicacion ..> JuegoController : carga juego.fxml
    JuegoController *-- Casilla : vista de cada bloque
    JuegoController --> Partida : controla
    JuegoController --> GestorPartidas : guarda / carga
    JuegoController ..> Nivel : elige
    JuegoController ..> ResultadoSeleccion : interpreta
    Partida "1" *-- "n" Bloque : contiene
    Partida --> Nivel : juega en
    Partida --> EstadoTurno : estado
    Partida ..> ResultadoSeleccion : devuelve
    Partida ..> PartidaGuardada : crea / reconstruye
    Bloque --> EstadoBloque : estado
    GestorPartidas ..> Partida : guarda / carga
    GestorPartidas ..> PartidaGuardada : serializa
    GestorPartidas ..> GestorPartidasException : lanza
    GestorPartidas ..> SinPartidaGuardadaException : lanza
    SinPartidaGuardadaException --|> GestorPartidasException : hereda
```

## Qué cambió respecto al diagrama inicial

| Inicial | Final |
|---|---|
| Sin persistencia (solo un boceto de `GestorPartidas`) | Paquete `persistencia/` con `GestorPartidas`, sus excepciones y `PartidaGuardada` serializable |
| `Partida` solo jugaba | Agrega `crearGuardado()` y `desdeGuardado()`; sigue sin conocer JavaFX |
| Símbolos `A`–`L` | 12 símbolos Unicode (★ ◆ ● ▲ ■ ♥ ♣ ♠ ☀ ☾ ✿ ♪) |
| `JuegoController` mínimo | Vista completa con `Casilla` (botón + símbolo + marca), alertas y ajuste de ventana |
| Sin interfaz terminada | `juego.fxml` y `estilos.css` con encabezado, tablero, leyenda y estados de bloque |

## Qué se serializa

`PartidaGuardada` guarda una instantánea con `ObjectOutputStream`: nivel, símbolo de cada bloque
en su posición, qué bloques están emparejados, intentos y parejas encontradas. Al continuar,
`Partida.desdeGuardado()` valida ese estado y reconstruye el tablero dejando los bloques no
emparejados ocultos y el turno listo para un nuevo intento.

## Decisiones de diseño

- El modelo no depende de JavaFX: la pausa de 1 s la ejecuta el controlador (`PauseTransition`)
  y luego llama a `ocultarDistintos()`.
- `PartidaGuardada` es un DTO inmutable con copias defensivas; `validar()` rechaza archivos
  manipulados o incoherentes antes de reconstruir la partida.
- El guardado escribe primero en un archivo temporal y lo mueve al definitivo, así un fallo a
  mitad de escritura no destruye la partida anterior.
- Los tests no usan JavaFX: prueban el modelo y la persistencia con archivos temporales.
