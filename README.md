# Integrantes
Juan David Silva Restrepo - Juan Sebastian Sanclemente - Eduardo Ruales

## Características

- Interfaz gráfica JavaFX con tema oscuro, figuras 2D, vistas FXML compatibles
  con Scene Builder y hoja de estilos propia.
- Dos tableros de 10 × 10: territorio propio y territorio enemigo.
- Flota de 10 barcos por jugador: 1 portaaviones, 2 submarinos, 3 destructores y
  4 fragatas.
- Colocación manual arrastrando un barco desde su tarjeta al tablero o haciendo
  clic en una casilla, con orientación horizontal/vertical, vista previa y
  validación; también se puede colocar la flota al azar.
- Disparos con resultado **agua**, **tocado** o **hundido**, con cambio de turno
  según las reglas.
- Máquina autónoma que elige casillas al azar y conserva el turno cuando acierta.
- Verificación del tablero enemigo **solo antes** de comenzar la partida (HU-3).
- Guardado automático después de cada jugada (HU-5).
- Al iniciar, opción de continuar la última partida o comenzar una nueva (HU-6).
- En el tablero enemigo, un disparo **tocado** muestra solo la explosión; el
  casco del barco se revela cuando se hunde.
- Reglas disponibles en partida con el botón **Ayuda** o la tecla **F1**.
- Documentación Javadoc en todas las clases públicas.

## Cómo jugar

1. Escribe tu nickname y pulsa **Desplegar mi flota**.
2. Arrastra un barco desde el panel derecho hasta una casilla del tablero o
   selecciónalo, elige la orientación y haz clic en la casilla. La vista previa
   en verde o rojo indica si la posición es válida. También puedes usar
   **Colocar al azar**.
3. Antes de comenzar puedes pulsar **Ver tablero enemigo** para comprobar la
   posición de la flota de la máquina. Esta vista desaparece al iniciar la
   partida.
4. Pulsa **Comenzar batalla**.
5. Haz clic en el tablero enemigo para disparar. Si das en el agua, el turno pasa
   a la máquina; si aciertas, sigues disparando.
6. Gana quien hunda primero los diez barcos del rival.
7. Durante la batalla puedes pulsar **Ayuda** o **F1** para repasar las reglas,
   la flota y los controles.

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

## Usabilidad

La interfaz se diseñó siguiendo las diez heurísticas de usabilidad de Jakob
Nielsen:

| #  | Heurística | Cómo se aplica |
| -- | ---------- | -------------- |
| 1  | **Visibilidad del estado del sistema** | El turno actual, los barcos hundidos, el progreso de ambas flotas, el registro de batalla, el mensaje de estado y el indicador de autoguardado se actualizan tras cada jugada. |
| 2  | **Relación entre el sistema y el mundo real** | Se usan términos navales conocidos (flota, portaaviones, submarino, destructor, fragata, agua, tocado, hundido) y coordenadas A–J / 1–10 como en el juego de mesa. |
| 3  | **Control y libertad del usuario** | El jugador puede volver al menú, abandonar con confirmación, continuar o iniciar una partida nueva, retirar o recolocar barcos durante la preparación, colocar la flota al azar y jugar otra vez al terminar. |
| 4  | **Consistencia y estándares** | Todas las pantallas comparten el mismo tema oscuro, tipografías, botones, colores de estado y vocabulario; la máquina y el jugador siguen exactamente las mismas reglas. |
| 5  | **Prevención de errores** | La vista previa de colocación marca en verde o rojo las posiciones válidas mientras se arrastra o se pasa el ratón, el tablero enemigo solo acepta clic cuando es el turno del jugador, el nickname se valida y el guardado usa un archivo temporal con movimiento atómico. |
| 6  | **Reconocimiento antes que recuerdo** | La leyenda de colores, las tarjetas de flota con cantidades, los tooltips por casilla, las pistas de la barra inferior y el diálogo de ayuda muestran la información necesaria sin tener que memorizarla. |
| 7  | **Flexibilidad y eficiencia de uso** | Se puede colocar la flota arrastrando un barco o con clic, o al azar, girar la orientación con **R**, consultar la ayuda con **F1** y disparar con un solo clic. |
| 8  | **Diseño estético y minimalista** | La paleta oceánica, las figuras 2D y la jerarquía de tarjetas separan tableros, acciones y registro sin saturar la pantalla. |
| 9  | **Ayudar a reconocer, diagnosticar y recuperarse de errores** | Los mensajes usan tonos diferenciados (información, éxito, advertencia, peligro), los errores de colocación o de guardado explican qué ocurrió y una partida guardada corrupta invita a empezar de nuevo sin cerrar la aplicación. |
| 10 | **Ayuda y documentación** | El botón **Ayuda** y la tecla **F1** abren un resumen de reglas, flota y controles; además hay tooltips, README y Javadoc en todas las clases públicas. |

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

## Patrones de diseño

La separación entre `model`, `view` y `controller` sigue el patrón
arquitectónico MVC: el controlador no depende de JavaFX y las vistas se
comunican con él a través de su API y de `GameListener`.

| Patrón | Tipo | Clases | Aplicación |
| ------ | ---- | ------ | ---------- |
| **Factory** | Creacional | `ShipFactory`, `Ship`, `ShipType` | `ShipFactory.createShip` instancia los barcos validando tipo, origen y orientación, y `createStandardFleetTypes` construye la composición estándar de 10 barcos; `Board` y los colocadores no crean `Ship` directamente. |
| **Strategy** | Comportamiento | `ShotStrategy`, `RandomShotStrategy`, `HuntTargetShotStrategy`, `GameController` | `ShotStrategy.chooseTarget` encapsula cómo elige la máquina su próximo disparo. `GameController` recibe la estrategia por constructor y por defecto usa `HuntTargetShotStrategy` (dispara al azar y, al tocar un barco, elige al azar entre las casillas vecinas); `RandomShotStrategy` es la alternativa totalmente aleatoria. |
| **Observer** | Comportamiento | `GameListener`, `GameController`, `GameView` | `GameController` mantiene una lista de `GameListener` y notifica cambios de estado, mensajes y fin de partida. `GameView` registra su listener al mostrarse y se desuscribe en `dispose()`. |
| **Adapter** | Estructural | `GameRepository`, `FileGameRepository` | `FileGameRepository` adapta la API de archivos y serialización de Java (`java.nio`, `ObjectOutputStream`) a la interfaz de dominio `GameRepository`; el controlador solo depende de la interfaz. El Javadoc de la clase declara explícitamente este rol. |

Además, `ShipFigure.create` actúa como un *Factory Method* en la vista:
centraliza la construcción de las figuras 2D del casco, la explosión y el barco
hundido.

## Vistas FXML y Scene Builder

Las pantallas y diálogos declaran su estructura estática en archivos FXML que
pueden abrirse y editarse con **Scene Builder**:

| Vista | FXML | Responsabilidad de la clase Java |
| ----- | ---- | --------------------------------- |
| Bienvenida | `start-view.fxml` | Valida el nickname y añade el panel de partida guardada (HU-6). |
| Colocación | `placement-view.fxml` | Inserta el tablero, conecta las tarjetas arrastrables, la orientación y los botones. |
| Batalla | `game-view.fxml` | Inserta los tableros, actualiza turnos, progreso y registro, y gestiona la ayuda. |
| Ayuda | `help-dialog.fxml` | Carga el contenido del diálogo de reglas. |
| Verificación enemiga | `opponent-preview-dialog.fxml` | Inserta el tablero de solo lectura con la flota de la máquina (HU-3). |

Los componentes reutilizables (`BoardView`, `BoardPanel`, `FleetCard` y
`ShipFigure`) se construyen por código y se insertan en los contenedores
definidos en FXML, porque contienen comportamiento interactivo y figuras
dinámicas. El estilo sigue centralizado en `game.css`.

Para arrastrar y soltar, `FleetCard` inicia el arrastre con el formato
`FleetCard.SHIP_TYPE_FORMAT`, `PlacementView` escucha los eventos sobre el
tablero y `BoardView.getCoordinateAt` traduce la posición del puntero a una
coordenada. El tablero muestra la misma vista previa válida/inválida que al
colocar con clic y conserva la orientación seleccionada.

## Hilos y concurrencia

- La interfaz se ejecuta en el **hilo de la aplicación JavaFX** (*JavaFX
  Application Thread*): la creación de escenas, los eventos de ratón y teclado,
  el repintado y las actualizaciones de `GameView` ocurren en ese hilo.
- El proyecto no crea hilos de trabajo propios (`Thread`, `ExecutorService` ni
  `CompletableFuture`). Las llamadas a `GameController` se hacen desde el hilo
  de JavaFX y el modelo/controlador no usan bloqueos ni estructuras
  sincronizadas.
- El turno de la máquina se agenda con un `PauseTransition` de 750 ms, que no
  bloquea la interfaz: al terminar ejecuta `controller.performMachineShot()` en
  el hilo de JavaFX. Si la máquina acierta, se agenda otro turno.
- `Platform.runLater` se usa en `GameView` para diferir la aparición de la
  pantalla de fin de partida hasta que termine el evento en curso, manteniendo
  todas las modificaciones de la escena en el hilo de JavaFX.
- El guardado automático de `FileGameRepository` es síncrono y se realiza en el
  mismo hilo dentro de `notifyStateChanged`, antes de avisar a los listeners.
  Como los archivos son pequeños, la escritura es rápida; el archivo `.ser` se
  escribe en un temporal y se mueve de forma atómica para evitar guardados
  corruptos.
- Las pruebas JUnit se ejecutan en el hilo de ejecución de las pruebas y no
  requieren el toolkit de JavaFX, porque el modelo, el controlador y la
  persistencia no dependen de JavaFX.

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
│   │   ├── Board.java, Ship.java, ShipFactory.java, ShipType.java, ...
│   │   ├── GameState.java, ShotRecord.java
│   │   └── strategy/
│   │       ├── ShotStrategy.java
│   │       ├── RandomShotStrategy.java
│   │       └── HuntTargetShotStrategy.java
│   ├── persistence/
│   │   ├── GameRepository.java
│   │   ├── FileGameRepository.java
│   │   ├── SaveSummary.java
│   │   └── PersistenceException.java
│   └── view/
│       ├── MainView.java
│       ├── StartView.java, PlacementView.java, GameView.java
│       ├── BoardView.java, BoardPanel.java, ShipFigure.java
│       ├── OpponentPreviewDialog.java, HelpDialog.java
│       └── Alerts.java, ViewPalette.java, LegendView.java, FleetCard.java
├── src/main/resources/com/battleship/view/
│   ├── game.css
│   ├── start-view.fxml
│   ├── placement-view.fxml
│   ├── game-view.fxml
│   ├── help-dialog.fxml
│   └── opponent-preview-dialog.fxml
├── src/test/java/com/battleship/
│   ├── model/BoardTest.java, CoordinateTest.java
│   ├── model/RandomFleetPlacerTest.java, HuntTargetShotStrategyTest.java
│   ├── controller/GameControllerTest.java
│   └── persistence/FileGameRepositoryTest.java
├── pom.xml
├── mvnw / mvnw.cmd
└── README.md
```

---

## Pruebas incluidas

- **Modelo**: colocación válida, superposición, límites, disparos, tocado,
  hundido, casilla repetida, coordenadas, colocación aleatoria de la flota y
  estrategia `HuntTargetShotStrategy`.
- **Controlador**: creación de partida, flota completa, turnos, disparo de la
  máquina, victoria/derrota y vista previa del tablero enemigo solo en
  preparación.
- **Persistencia**: guardado automático tras cada disparo, round-trip completo,
  archivo plano con nickname y hundidos, resumen, partida terminada, borrado,
  reanudación en preparación y archivo corrupto.

---

## Tecnologías

- **Java 17**
- **JavaFX 17** (controles, gráficos, FXML editable con Scene Builder y CSS)
- **Maven Wrapper**
- **JUnit 5**
- **Git / GitHub** con ramas y Pull Requests por historia de usuario

---
