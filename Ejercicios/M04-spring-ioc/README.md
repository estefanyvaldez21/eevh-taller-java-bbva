# Módulo 4 · Fundamentos de Spring Framework: inversión de control — solución

## Qué hay aquí

Esta carpeta muestra **cómo debe quedar tu proyecto `trabajo/cuentas-api/` al cerrar el módulo 4**. No se entrega al inicio: el instructor la comparte al cierre del módulo si hace falta, para que compares tu resultado o te pongas al día.

Es la solución del módulo 3 más el incremento del módulo 4 (este módulo no trae material base).

| Archivo | Estado |
|---|---|
| `src/main/java/mx/taller/cuentas/service/NumeroCuentaService.java` | **Nuevo** (guiada, paso 1) |
| `src/main/java/mx/taller/cuentas/service/impl/NumeroCuentaServiceImpl.java` | **Nuevo** (guiada, paso 2) |
| `src/main/java/mx/taller/cuentas/config/InicioRunner.java` | **Modificado** (guiada, paso 3) |
| `src/test/java/mx/taller/cuentas/service/impl/NumeroCuentaServiceImplTest.java` | **Nuevo** (autónoma, prueba unitaria) |
| `src/test/java/mx/taller/cuentas/service/NumeroCuentaServiceContextTest.java` | **Nuevo** (autónoma, prueba de contexto) |
| Todo lo demás (`pom.xml`, `application.properties`, `CuentasApiApplication`, `CuentasApiApplicationTests`…) | Igual que en el módulo 3 |

## Qué se resolvió

| Momento | Archivo | Qué se resolvió |
|---|---|---|
| Guiada | `NumeroCuentaService` | Interfaz con un método: `String siguiente()` |
| Guiada | `NumeroCuentaServiceImpl` | `@Service`; `AtomicLong` desde `1_000_000_000L`; `siguiente()` devuelve `String.valueOf(contador.getAndIncrement())` |
| Guiada | `InicioRunner` | Atributo `final` de la **interfaz** y constructor escrito a mano (sin `@Autowired` ni Lombok); `run` agrega `Número de cuenta de ejemplo: …` |
| Autónoma | `NumeroCuentaServiceImplTest` | Sin Spring: 10 dígitos (`matches("\\d{10}")`) y números consecutivos |
| Autónoma | `NumeroCuentaServiceContextTest` | `@SpringBootTest`: el bean existe y es `NumeroCuentaServiceImpl`; devuelve 10 dígitos. Recibe el bean por constructor con `@Autowired` |

Detalles que conviene revisar contra tu proyecto:

- **Tipo del atributo:** `InicioRunner` depende de la interfaz `NumeroCuentaService`, no de `NumeroCuentaServiceImpl`.
- **El primer número es `1000000000`** en cada arranque: el contador está en memoria.
- **El `@Autowired` del constructor de la prueba** es necesario en clases de prueba de JUnit; en `InicioRunner` no hace falta.

## Cómo comprobarlo

```bash
mvn test
```

**Debes ver:** `Tests run: 5, Failures: 0, Errors: 0, Skipped: 0` y `BUILD SUCCESS` (1 generada por Initializr, 2 unitarias y 2 de contexto).

```bash
mvn spring-boot:run
```

**Debes ver:** `Started CuentasApiApplication`, `cuentas-api iniciada` y, en la línea siguiente, `Número de cuenta de ejemplo: 1000000000`. Se detiene con Ctrl+C.

## Si te atrasaste

1. Copia esta carpeta completa como `taller-java/trabajo/cuentas-api/` (sin `target/`).
2. Comprueba con `mvn test` y `mvn spring-boot:run`.
3. Haz el commit y el tag `m04` como indica el `README` del ejercicio.
