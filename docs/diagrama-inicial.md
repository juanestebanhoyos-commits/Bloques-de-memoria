# Diagrama de clases — idea inicial

Estado del proyecto en la fase 3 (generación del tablero + reglas de turno).
Sirve como línea base para comparar con el diagrama final del equipo.

```mermaid
classDiagram
    direction LR

    class Aplicacion {
        +start(Stage stage) void
    }

    class JuegoController {
        -Partida partida
        -PauseTransition pausa
        +nuevaPartida(Nivel nivel) void
        +onBloqueClick(int indice) void
        +ocultarDistintos() void
        +actualizarVista() void
    }

    class Partida {
        -Nivel nivel
        -List~Bloque~ bloques
        -EstadoTurno estadoTurno
        -int primerIndice
        -int intentos
        -int parejasEncontradas
        +Partida(Nivel nivel)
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

    class GestorPartidas {
        <<futuro - compañero>>
        -File archivo
        +guardar(Partida partida) void
        +cargar() Partida
    }

    Aplicacion ..> JuegoController : carga juego.fxml
    JuegoController --> Partida : controla
    JuegoController ..> Nivel : elige
    Partida "1" *-- "n" Bloque : contiene
    Partida --> Nivel : juega en
    Partida --> EstadoTurno : estado
    Partida ..> ResultadoSeleccion : devuelve
    Bloque --> EstadoBloque : estado
    GestorPartidas ..> Partida : serializa
```

## Qué está implementado y qué no

| Elemento | Estado |
|---|---|
| `Nivel`, `Bloque`, `EstadoBloque` | Implementado (fase 2) |
| `Partida` (tablero, turnos, intentos, victoria) | Implementado (fases 2-3) |
| `EstadoTurno`, `ResultadoSeleccion` | Implementado (fase 3) |
| `JuegoController` + `juego.fxml` | Placeholder; se completa en la fase 4 |
| `Aplicacion` | Implementado (fase 1) |
| `GestorPartidas` (serialización) | No implementado: lo hace otro compañero |
| Diseño visual (CSS/estilos) | No implementado: lo hace otro compañero |

## Decisiones de diseño

- El modelo no conoce JavaFX: la pausa de 1 s la ejecuta el controlador y luego llama a `ocultarDistintos()`.
- `seleccionar()` devuelve un enum en vez de modificar la vista, para poder probar las reglas con JUnit sin interfaz.
- `Bloque` usa un enum de estado (`EstadoBloque`) en lugar de dos booleanos, así no existen estados imposibles.
- `Nivel` concentra filas, columnas y parejas; el tablero se arma desde ahí.
- `isListoParaNuevoIntento()` deja preparada la condición «Guardar partida habilitado entre intentos» sin implementar el guardado.
