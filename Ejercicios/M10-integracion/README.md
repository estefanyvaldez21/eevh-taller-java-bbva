# Módulo 10 · Integración y evaluación final — solución

## Qué hay aquí

Esta carpeta muestra **cómo debe quedar tu proyecto `trabajo/cuentas-api/` al terminar la práctica guiada del módulo 10**, antes del proyecto final. No se entrega al inicio: el instructor la comparte después de la evaluación, junto con las soluciones de los demás módulos.

Es la solución del módulo 9 más el material base del módulo 10 (el esqueleto de `CuentaResourceTest`) con sus pruebas escritas. El proyecto final de cada participante no está aquí: lo construye cada una, sobre su propio proyecto, durante la evaluación.

| Archivo | Estado |
|---|---|
| `src/test/java/mx/taller/cuentas/resource/CuentaResourceTest.java` | **Nuevo** (material base + demo + guiada): seis pruebas del recurso con Mockito, sin servidor |
| Todo lo demás (código, `application.properties`, pruebas anteriores y colección de Postman) | **Igual que en el módulo 9, sin tocar** |

## Qué se resolvió

| Momento | Qué se hizo | Qué se comprueba |
|---|---|---|
| Demo | `consultar` con el servicio mockeado | 200 con la misma cuenta que devuelve el mock; una cuenta inexistente lanza `CuentaNoEncontradaException` (`assertThrows`) |
| Guiada | `abrir` y `cerrar` | `abrir`: 201, `Location` igual a `/cuentas/1` y `verify` de la llamada al servicio · `cerrar`: 204 y `verify` |
| Opcional | `listar` y cerrar con saldo | La lista del mock; `CuentaConSaldoException` sale del recurso (`doThrow` + `assertThrows`) |

Detalles que conviene revisar contra tu proyecto:

- **El recurso es una clase Java más:** `@InjectMocks` lo crea con el `CuentaService` simulado y la prueba llama a sus métodos directamente. No hay servidor, ni HTTP, ni Spring (no hay `@SpringBootTest`).
- **El `ExceptionMapper` no participa:** lo llama Jersey cuando atiende una petición real. En la prueba unitaria la excepción sale del método tal cual; por eso el caso "no encontrado" se comprueba con `assertThrows`, y el 404 con su `ErrorDto`, en Postman.
- **`getLocation()` devuelve un `URI`:** `Response.created(URI.create("/cuentas/1"))` lo deja tal cual, relativo, porque no hay servidor que lo complete con `http://localhost:8081`. Se compara con `URI.create("/cuentas/1")`; compararlo con el `String` falla (`expected: java.lang.String@…</cuentas/1> but was: java.net.URI@…</cuentas/1>`).
- **Los argumentos del `when(…)` deben ser iguales a los del DTO:** con `new BigDecimal("100")` en el `when` y `"100.00"` en el DTO, Mockito lanza `PotentialStubbingProblem` (`Strict stubbing argument mismatch`), porque los dos `BigDecimal` no son `equals`.
- **`cerrar` del servicio es `void`:** no necesita `when(…)`; para el caso con saldo se usa `doThrow(…).when(cuentaService).cerrar(1L)`, como en el módulo 6.

## Cómo comprobarlo

```bash
mvn test
```

**Debes ver:** `Tests run: 45, Failures: 0, Errors: 0, Skipped: 0` y `BUILD SUCCESS`: las 39 del módulo 9, sin cambios, más las 6 de `CuentaResourceTest`. Una participante que hizo solo lo obligatorio tiene 41 (37 + 4); con las extensiones del módulo 9, 43.

La aplicación y la colección de Postman (14 peticiones) responden igual que en el módulo 9.

## Historial esperado

```text
CuentaResourceTest con Mockito
```

Después, el proyecto final de cada una (sus commits durante los 90 minutos y `Entrega del proyecto final`) con el tag `m10-final`.

## Si te atrasaste

1. Copia esta carpeta completa como `taller-java/trabajo/cuentas-api/` (sin `target/`).
2. Comprueba con `mvn test`.
3. Haz un commit "Agrega cuentas-api del módulo 10".
