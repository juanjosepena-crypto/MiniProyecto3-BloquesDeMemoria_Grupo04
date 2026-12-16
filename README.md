# Bloques de Memoria — Grupo 04

Miniproyecto 3 de **Fundamentos de Programación Orientada a Eventos (FPOE)**, Universidad del Valle.

Juego de memoria para un jugador hecho en JavaFX. El tablero tiene bloques ocultos con símbolos que aparecen por parejas; el jugador voltea dos bloques por turno hasta encontrar todas las parejas. La partida se puede **guardar en un archivo binario**, cerrar el programa y **continuarla** después con el mismo tablero.

---

## 1. Requisitos

| Herramienta | Versión |
|---|---|
| Java (JDK) | **17** o superior |
| Maven | No hace falta instalarlo: el proyecto trae el *wrapper* (`mvnw` / `mvnw.cmd`) |
| JavaFX | 21.0.6 (Maven lo descarga solo) |
| IntelliJ IDEA (opcional) | Cualquier versión reciente |

Comprobar Java: `java -version`.

## 2. Cómo levantar el juego

### Opción A — Terminal (macOS / Linux)

```bash
./mvnw clean javafx:run
```

> Si sale `permission denied`, dar permiso una vez: `chmod +x mvnw` (o ejecutar `sh mvnw clean javafx:run`).

### Opción B — Terminal (Windows)

```bat
mvnw.cmd clean javafx:run
```

### Opción C — IntelliJ IDEA

1. `File → Open…` y elegir la carpeta del proyecto (la que contiene `pom.xml`). IntelliJ lo importa como proyecto Maven.
2. Abrir `src/main/java/co/edu/univalle/poe/mvc/Launcher.java` y pulsar **Run** (▶).
   También se puede usar la pestaña *Maven → Plugins → javafx → javafx:run*.

## 3. Cómo se juega

1. Elegir el **Nivel** en la lista y pulsar **Nueva partida**.
2. Hacer clic en un bloque `?` para voltearlo; después, en un segundo bloque.
   - **Iguales:** quedan visibles en verde con ✓.
   - **Distintos:** se ven durante **1 segundo** y se vuelven a ocultar. Durante esa pausa el tablero ignora los clics.
   - Volver a pulsar el mismo bloque o uno ya emparejado **no cuenta** como jugada.
3. Cada par de bloques volteados suma **un intento**. Al encontrar todas las parejas aparece un mensaje de logro con el total de intentos.

| Nivel | Tablero | Bloques | Parejas |
|---|---|---|---|
| Fácil | 2 × 4 | 8 | 4 |
| Intermedio | 4 × 4 | 16 | 8 |
| Avanzado | 4 × 6 | 24 | 12 |

Arriba se muestran el nivel actual, los intentos y las parejas encontradas frente al total (por ejemplo, `1 de 4`).

### Guardar y continuar

- **Guardar partida** solo está habilitado **entre intentos**: hay una partida en curso, no hay un primer bloque esperando pareja y no está corriendo la pausa de 1 segundo. Cada guardado reemplaza al anterior y solo se confirma («Partida guardada») si el archivo se escribió completo.
- **Continuar partida** lee el archivo y reconstruye el mismo tablero: mismo nivel, cada símbolo en su posición, las parejas encontradas visibles, el resto oculto y el mismo número de intentos. El jugador sigue con el siguiente intento.
- La partida se guarda en `~/bloques_memoria.dat`, en la carpeta personal del usuario, así se encuentra sin importar desde dónde se ejecute el juego.
- Si **no hay archivo**, se muestra «No hay una partida guardada».
- Si el guardado, la lectura o la validación fallan (por ejemplo, un archivo dañado), se informa el problema y aparece un diálogo con **Volver al menú** o **Nueva partida**.

## 4. Cómo funciona (arquitectura MVC)

```
src/main/java/co/edu/univalle/poe/mvc/
├── Launcher.java                  Punto de entrada (main)
├── BloquesMemoriaApplication.java Carga la vista VJuego.fxml
├── controller/
│   └── CJuego.java                Controlador: eventos de la vista → modelo → actualiza la vista
├── model/                         Lógica del juego, sin nada de JavaFX
│   ├── MNivelDificultad.java      Niveles (filas, columnas, parejas)
│   ├── MBloque.java               Un bloque: posición, símbolo y estado   (Serializable)
│   ├── MEstadoBloque.java         OCULTO / VOLTEADO / EMPAREJADO
│   ├── MResultadoJugada.java      Resultado de cada clic
│   ├── MJuegoMemoria.java         Reglas: mezclar, voltear, comparar, pausa, fin
│   ├── MEstadoPartida.java        Lo que se guarda en el archivo         (Serializable)
│   ├── MGestorPersistencia.java   Guarda y lee el archivo binario
│   └── MPersistenciaException.java Errores de archivo (NO_EXISTE, ERROR_ESCRITURA, ERROR_LECTURA, ARCHIVO_INVALIDO)
└── tests/                         Pruebas por consola (ver sección 5)

src/main/resources/co/edu/univalle/poe/mvc/view/
├── VJuego.fxml                    Vista (ComboBox, botones, etiquetas y GridPane)
└── estilos.css
```

El diagrama de clases está en `Files/diagrama.puml`.

- **Vista (`VJuego.fxml`)**: solo define los controles. Cada bloque es un `Button` que el controlador crea dentro del `GridPane`.
- **Controlador (`CJuego`)**: recibe los clics, llama al modelo e interpreta el `MResultadoJugada` para actualizar textos, estilos y botones. La pausa de 1 segundo es un `PauseTransition` que, al terminar, llama a `modelo.finalizarPausaDesacierto()`.
- **Modelo (`MJuegoMemoria`)**: contiene todas las reglas y no conoce JavaFX, por eso se puede probar sin abrir ventanas.

### Qué se serializa y cómo se recupera

`MEstadoPartida implements Serializable` guarda:

| Dato | Tipo |
|---|---|
| Nivel | `MNivelDificultad` (enum) |
| Símbolo y estado de cada bloque en su posición | `MBloque[][]` (copia del tablero; `MBloque` también es `Serializable`) |
| Parejas encontradas | `int` |
| Intentos | `int` |

- **Guardar:** `MJuegoMemoria.exportarEstado()` crea un `MEstadoPartida`. `MGestorPersistencia.guardarPartida()` lo escribe con `ObjectOutputStream` dentro de un `try` con recursos, primero en un archivo temporal que después reemplaza al definitivo. Así, si algo falla, la partida guardada anterior no se daña.
- **Continuar:** `MGestorPersistencia.cargarPartida()` lee con `ObjectInputStream` (también con `try` con recursos) y **comprueba el tipo** con `instanceof MEstadoPartida` antes de usarlo. Luego `validar()` revisa que el tablero corresponda al nivel, que cada símbolo esté dos veces, que las parejas coincidan con el tablero, etc. Si todo está bien, `MJuegoMemoria.cargarDesdeEstado()` reconstruye la partida.

## 5. Pruebas

### Pruebas automáticas (JUnit 5): modelo, persistencia e interfaz

```bash
./mvnw test          # Windows: mvnw.cmd test
```

Están en `src/test/java`:

- `model/MJuegoMemoriaTest`: parejas y niveles, y reglas de cada clic.
- `model/MGestorPersistenciaTest`: guardar y recuperar, y archivos problemáticos. Usa una carpeta temporal y **no toca** la partida guardada del jugador.
- `controller/CJuegoTest`: carga el `VJuego.fxml` real con `CJuego` y pulsa sus botones como lo haría el jugador. Incluye la espera real de la pausa de 1 segundo, y los diálogos se responden automáticamente.

### Pruebas por consola (sin JUnit)

Ejecutar `src/main/java/co/edu/univalle/poe/mvc/Tests.java` desde IntelliJ (▶). Imprime los niveles, un tablero de cada nivel y el resultado `[OK]` / `[FALLO]` de las pruebas de persistencia.

### Resultado de las pruebas mínimas

Resultado de `./mvnw test`: **32 pruebas, 0 fallos, 0 errores** (`BUILD SUCCESS`).

| Prueba mínima (enunciado) | Cómo se verifica | Resultado |
|---|---|---|
| Cada símbolo aparece dos veces (3 niveles) | `MJuegoMemoriaTest.cadaSimboloApareceDosVeces` | ✅ |
| Se puede completar cada tablero (3 niveles) | `MJuegoMemoriaTest.sePuedeCompletarCadaTablero` | ✅ |
| Dos símbolos iguales | `MJuegoMemoriaTest.dosSimbolosIguales`, `CJuegoTest.jugarEnLaInterfaz` | ✅ |
| Dos símbolos distintos (visibles 1 s y se ocultan) | `MJuegoMemoriaTest.dosSimbolosDistintos`, `CJuegoTest.jugarEnLaInterfaz` | ✅ |
| Clic repetido sobre el mismo bloque | `MJuegoMemoriaTest.clicRepetidoMismoBloque`, `CJuegoTest.jugarEnLaInterfaz` | ✅ |
| Tercer clic durante la pausa | `MJuegoMemoriaTest.tercerClicDurantePausa`, `CJuegoTest.jugarEnLaInterfaz` | ✅ |
| Mensaje de logro con el total de intentos | `CJuegoTest.jugarEnLaInterfaz` | ✅ |
| Guardar solo entre intentos | `MJuegoMemoriaTest.momentoDeGuardado`, `CJuegoTest.jugarEnLaInterfaz` | ✅ |
| Recuperación tras reiniciar: nivel, posiciones, parejas visibles e intentos; completar la partida recuperada | `MGestorPersistenciaTest.recuperacionTrasReiniciar` (3 niveles), `CJuegoTest.recuperacionTrasReiniciar` | ✅ |
| Cada guardado reemplaza el anterior | `MGestorPersistenciaTest.cadaGuardadoReemplazaAlAnterior` | ✅ |
| Continuar sin archivo → «No hay una partida guardada» y se puede iniciar otra | `MGestorPersistenciaTest.continuarSinArchivo`, `CJuegoTest.continuarSinArchivo` | ✅ |
| Continuar con archivo inválido (texto, vacío, otro objeto, datos contradictorios) → se informa y se puede iniciar otra | `MGestorPersistenciaTest.*`, `CJuegoTest.continuarConArchivoInvalido` | ✅ |
| Si falla el guardado se informa y no se confirma | `MGestorPersistenciaTest.errorDeEscritura`, `CJuegoTest.errorAlGuardar` | ✅ |

### Prueba manual «Recuperación tras reiniciar» (para el video)

1. `./mvnw javafx:run`, elegir **Intermedio** y pulsar **Nueva partida**.
2. Encontrar una pareja y fallar un intento. Esperar a que se oculten los bloques y pulsar **Guardar partida** → «Partida guardada».
3. Cerrar la ventana.
4. Volver a ejecutar `./mvnw javafx:run` y pulsar **Continuar partida**: deben verse el nivel Intermedio, `Intentos 2`, `Parejas 1 de 8`, la pareja encontrada visible y el resto oculto.
5. Terminar la partida y comprobar el mensaje de logro.
6. Para probar un archivo inválido: cerrar el juego, sobrescribir `~/bloques_memoria.dat` con texto (`echo hola > ~/bloques_memoria.dat`), abrir el juego y pulsar **Continuar partida**. Para probar sin archivo: borrarlo (`rm ~/bloques_memoria.dat`).

## 6. Integrantes

Grupo 04 — FPOE, Universidad del Valle.
