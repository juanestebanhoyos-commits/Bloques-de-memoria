# Bloques de memoria

Juego de memoria para un jugador hecho con JavaFX (MVC). Se elige un nivel, se voltean dos
bloques por turno y se gana al encontrar todas las parejas. La partida se puede guardar en un
archivo binario y continuar después de cerrar la aplicación.

## Requisitos

- Java 17 o superior (el proyecto usa JavaFX 21)
- Maven (o los scripts `mvnw` / `mvnw.cmd` incluidos)

## Ejecutar

```powershell
.\mvnw.cmd javafx:run
```

En Linux o macOS: `./mvnw javafx:run`.
Desde IntelliJ: ejecutar la clase `Launcher`.

## Cómo jugar

1. Elige el nivel: Fácil (2×4), Intermedio (4×4) o Avanzado (4×6).
2. Pulsa **Nueva partida** para mezclar el tablero.
3. Voltea dos bloques: si coinciden quedan visibles; si no, se ocultan tras un segundo.
4. El juego termina cuando se encuentran todas las parejas y se muestra el total de intentos.

## Guardar y continuar

- **Guardar partida** solo está habilitado entre intentos (no durante una pausa ni con un
  bloque a medio voltear).
- La partida se guarda en `partida_guardada.ser`, en el directorio desde donde se ejecuta la
  aplicación. Cada guardado reemplaza el anterior.
- **Continuar partida** recupera el mismo nivel, la posición de cada símbolo, las parejas
  encontradas y el número de intentos.
- Si no existe el archivo, se informa «No hay una partida guardada». Si el archivo está dañado,
  se informa el problema y se puede volver al menú o iniciar una partida nueva.

## Pruebas

```powershell
.\mvnw.cmd test
```

Resultado actual: **8 tests, 0 fallos**. Las pruebas mínimas del enunciado quedan cubiertas así:

| Prueba mínima | Dónde |
|---|---|
| Cada símbolo aparece dos veces y cada nivel se puede completar | `model/PartidaTest` |
| Dos símbolos iguales, dos distintos, clic repetido y tercer clic durante la pausa | `model/PartidaTest` |
| Guardar, reabrir y recuperar la partida; completar la partida recuperada | `persistencia/GestorPartidasTest` |
| Continuar sin archivo guardado y con un archivo inválido | `persistencia/GestorPartidasTest` |

## Estructura

```
src/main/java/com/example/bloques_de_memoria/
├── Aplicacion.java / Launcher.java     arranque de JavaFX
├── model/                              Nivel, Bloque, Partida, PartidaGuardada
├── controller/                         JuegoController (conecta modelo y vista)
└── persistencia/                       GestorPartidas (serialización binaria)

src/main/resources/com/example/bloques_de_memoria/
├── juego.fxml                          vista
└── estilos.css                         estilos
```

Diagramas de clases: [`docs/diagrama-inicial.md`](docs/diagrama-inicial.md) (idea inicial) y
[`docs/diagrama-final.md`](docs/diagrama-final.md) (producto final).
