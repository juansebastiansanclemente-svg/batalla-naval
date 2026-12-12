# Batalla Naval

Juego de estrategia para un jugador contra la máquina, desarrollado como
**Miniproyecto 4** de la asignatura *Fundamentos de Programación Orientada a
Eventos (750014C)*.

El jugador despliega su flota en un tablero de 10 × 10 y dispara sobre el
territorio enemigo intentando hundir los diez barcos de la máquina. La máquina
coloca su flota y dispara de forma autónoma.

---

## Características

- Interfaz gráfica JavaFX con tema oscuro, figuras 2D y hoja de estilos propia.
- Dos tableros de 10 × 10: territorio propio y territorio enemigo.
- Flota de 10 barcos por jugador: 1 portaaviones, 2 submarinos, 3 destructores y
  4 fragatas.
- Colocación manual (clic, orientación horizontal/vertical, vista previa y
  validación) o aleatoria.
- Disparos con resultado **agua**, **tocado** o **hundido**, con cambio de turno
  según las reglas.
- Máquina autónoma que elige casillas al azar y conserva el turno cuando acierta.
- Verificación del tablero enemigo **solo antes** de comenzar la partida (HU-3).
- Guardado automático después de cada jugada (HU-5).
- Al iniciar, opción de continuar la última partida o comenzar una nueva (HU-6).
- Documentación Javadoc en todas las clases públicas.

---

## Requisitos

- **JDK 17 o superior** (el proyecto compila con `source`/`target` 17 y JavaFX
  17). No funciona con Java 8.
- **Maven Wrapper** incluido (`mvnw.cmd` / `mvnw`). No es necesario instalar
  Maven.
- Sistema operativo con entorno gráfico (Windows, macOS o Linux).

---

## Cómo ejecutar

Windows (PowerShell):

```powershell
$env:JAVA_HOME="C:\ruta\al\jdk-17"
.\mvnw.cmd javafx:run
```

macOS / Linux:

```bash
JAVA_HOME=/ruta/al/jdk-17 ./mvnw javafx:run
```

> El plugin de JavaFX descarga automáticamente las dependencias de JavaFX 17
> declaradas en `pom.xml`.

### Pruebas

```powershell
.\mvnw.cmd test
```

```bash
./mvnw test
```

### Javadoc

```powershell
.\mvnw.cmd javadoc:javadoc
```

La documentación se genera en `target/site/apidocs/index.html`.

---

## Cómo jugar

1. Escribe tu nickname y pulsa **Desplegar mi flota**.
2. Selecciona un barco en el panel derecho, elige la orientación y haz clic en el
   tablero para colocarlo. También puedes usar **Colocar al azar**.
3. Antes de comenzar puedes pulsar **Ver tablero enemigo** para comprobar la
   posición de la flota de la máquina. Esta vista desaparece al iniciar la
   partida.
4. Pulsa **Comenzar batalla**.
5. Haz clic en el tablero enemigo para disparar. Si das en el agua, el turno pasa
   a la máquina; si aciertas, sigues disparando.
6. Gana quien hunda primero los diez barcos del rival.

---

## Reglas

| Barco         | Cantidad | Casillas |
| ------------- | -------- | -------- |
| Portaaviones  | 1        | 4        |
| Submarino     | 2        | 3        |
| Destructor    | 3        | 2        |
| Fragata       | 4        | 1        |

- **Agua**: la casilla no tenía barco; se marca con una X y el turno cambia.
- **Tocado**: la casilla tenía parte de un barco de dos o más casillas; el
  jugador vuelve a disparar.
- **Hundido**: se completaron todas las casillas del barco; el jugador vuelve a
  disparar.
- Los barcos no pueden superponerse ni salir del tablero.
- Una vez iniciada la partida, los barcos no se pueden mover.

---

## Arquitectura

El proyecto sigue el patrón **Modelo–Vista–Controlador (MVC)**:

```
Vista (JavaFX)  ──acciones──▶  Controlador  ──reglas──▶  Modelo
      ▲                            │                        │
      └──────── eventos ───────────┴──── GameListener ◀──────┘
```

| Paquete                 | Responsabilidad                                                        |
| ----------------------- | ---------------------------------------------------------------------- |
| `com.battleship.model`  | Tablero, barcos, coordenadas, estado completo, historial y estrategia. |
| `com.battleship.controller` | `GameController`: creación, turnos, disparos, avisos y persistencia. |
| `com.battleship.view`   | Pantallas, tableros, figuras 2D, diálogos y navegación.                |
| `com.battleship.persistence` | Guardado/carga en archivos serializables y planos.                |

La vista nunca modifica el modelo directamente: llama al controlador y se
actualiza mediante `GameListener`. El modelo no depende de JavaFX.

---

## Patrones de diseño

### Factory Method — creacional

`ShipFigure.create(...)` es el punto de creación de las figuras 2D. Según el
tipo de barco y su estado construye un `Group` de JavaFX con las formas
adecuadas (casco, ojos de buey, proa, vela, explosión o cruz de hundido). La
vista no conoce los detalles de construcción de cada figura.

### Adapter — estructural

`FileGameRepository` adapta la API de archivos de Java (`ObjectOutputStream`,
`Files`, `Path`) a la interfaz de dominio `GameRepository`. El controlador trabaja
con `save/load/summary/clear` y desconoce si el almacenamiento es un archivo, una
base de datos o memoria.

### Strategy — de comportamiento

`ShotStrategy` define cómo elige la máquina su próximo disparo.
`RandomShotStrategy` es la implementación actual. El controlador depende de la
interfaz, por lo que se puede sustituir por una estrategia más inteligente sin
tocar las reglas del juego.

### Observer — de comportamiento (adicional)

`GameController` notifica a los `GameListener` registrados cuando cambia el
estado, cuando hay un mensaje o cuando termina la partida. `GameView` y
`PlacementView` se suscriben para refrescar la interfaz.

---

## Persistencia

El guardado automático escribe dos archivos en la carpeta `saves/` (ignorada por
Git):

| Archivo        | Contenido                                                                 |
| -------------- | ------------------------------------------------------------------------- |
| `partida.ser`  | `GameState` serializado: ambos tableros, turno, estado e historial.       |
| `partida.txt`  | Archivo plano con nickname, estado y contadores de barcos hundidos.       |

Ejemplo de `partida.txt`:

```properties
jugador=Ana
estado=IN_PROGRESS
hundidos_jugador=2
hundidos_maquina=1
hundidos_totales=3
disparos=24
guardado=2026-12-12T18:30:00Z
```

- Se guarda tras cada cambio relevante: colocación, inicio de batalla, disparo
  del jugador y disparo de la máquina.
- La escritura usa un archivo temporal y un movimiento atómico para evitar
  guardados incompletos.
- Al arrancar, la pantalla de bienvenida ofrece **Continuar partida** si el
  guardado sigue en curso.
- Si el guardado ya terminó, se elimina y se fuerza una partida nueva.
- Si el archivo está corrupto, se informa al jugador y se permite empezar de
  nuevo sin cerrar la aplicación.

---

## Historias de usuario

| HU   | Funcionalidad                        | Estado |
| ---- | ------------------------------------ | ------ |
| HU-1 | Colocación de barcos                 | ✅     |
| HU-2 | Realización de disparos              | ✅     |
| HU-3 | Visualización del tablero enemigo    | ✅     |
| HU-4 | Inteligencia artificial de la máquina | ✅     |
| HU-5 | Guardado automático del juego        | ✅     |
| HU-6 | Inicio del juego y continuación      | ✅     |

---

## Estructura del proyecto

```
batalla-naval/
├── src/main/java/com/battleship/
│   ├── App.java / Main.java
│   ├── controller/
│   │   ├── GameController.java
│   │   ├── GameListener.java
│   │   └── MessageTone.java
│   ├── model/
│   │   ├── Board.java, Ship.java, ShipType.java, ...
│   │   ├── GameState.java, ShotRecord.java
│   │   └── strategy/
│   │       ├── ShotStrategy.java
│   │       └── RandomShotStrategy.java
│   ├── persistence/
│   │   ├── GameRepository.java
│   │   ├── FileGameRepository.java
│   │   ├── SaveSummary.java
│   │   └── PersistenceException.java
│   └── view/
│       ├── MainView.java
│       ├── StartView.java, PlacementView.java, GameView.java
│       ├── BoardView.java, BoardPanel.java, ShipFigure.java
│       ├── OpponentPreviewDialog.java
│       └── Alerts.java, ViewPalette.java, LegendView.java, FleetCard.java
├── src/main/resources/com/battleship/view/game.css
├── src/test/java/com/battleship/
│   ├── model/BoardTest.java
│   ├── controller/GameControllerTest.java
│   └── persistence/FileGameRepositoryTest.java
├── pom.xml
├── mvnw / mvnw.cmd
└── README.md
```

---

## Pruebas incluidas

- **Modelo**: colocación válida, superposición, límites, disparos, tocado,
  hundido y casilla repetida.
- **Controlador**: creación de partida, flota completa, turnos, disparo de la
  máquina, victoria/derrota y vista previa del tablero enemigo solo en
  preparación.
- **Persistencia**: guardado automático tras cada disparo, round-trip completo,
  archivo plano con nickname y hundidos, resumen, partida terminada, borrado,
  reanudación en preparación y archivo corrupto.

---

## Tecnologías

- **Java 17**
- **JavaFX 17** (controles, gráficos y CSS; interfaz construida por código, sin
  FXML)
- **Maven Wrapper**
- **JUnit 5**
- **Git / GitHub** con ramas y Pull Requests por historia de usuario

---

Proyecto académico para la asignatura *Fundamentos de Programación Orientada a
Eventos (750014C)* — Miniproyecto 4.
