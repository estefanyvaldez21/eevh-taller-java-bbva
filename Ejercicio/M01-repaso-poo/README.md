# Módulo 1 · Repaso de programación orientada a objetos — solución

## Qué hay aquí

Esta carpeta muestra **cómo debe quedar tu proyecto `catalogo-poo` al cerrar el módulo 1**. No se entrega al inicio: el instructor la comparte al cierre del módulo si hace falta, para que compares tu resultado o te pongas al día.

| Archivo | Qué es |
|---|---|
| `pom.xml` | El mismo del ejercicio, sin cambios |
| `src/main/java/mx/taller/catalogo/` | Las siete clases, ya resueltas |
| `src/test/java/mx/taller/catalogo/` | Las mismas cinco clases de prueba del ejercicio, sin cambios: **36 pruebas en verde** |
| `README.md` | Este archivo: qué se resolvió en cada momento del módulo y cómo ponerte al día |

## Qué se resolvió

`Producto` (salvo `equals`, `hashCode` y `toString`), `Enviable` y `DatosCatalogo` llegaron completos y no cambian. Lo demás es lo que se resolvió en la sesión:

| Momento | Clase | Qué se resolvió | Pruebas en verde |
|---|---|---|---|
| Demo | `ProductoFisico` | `costoEnvio()` = `COSTO_BASE_ENVIO` + `COSTO_POR_KG` × `pesoKg`; `precioFinal()` = precio base + `costoEnvio()` | `ProductoFisicoTest` (7) |
| Demo | `ProductoDigital` | `precioFinal()` = precio base | `ProductoDigitalTest` (5) |
| Guiada | `Producto` | `equals` y `hashCode` solo con `sku`; `toString` con el nombre real de la clase, el `sku` y el `nombre` | `ProductoTest` (9) |
| Guiada | `ProductoSuscripcion` | `precioFinal()` = precio base × `meses`, por `FACTOR_CON_DESCUENTO` (0.90) si `meses >= MESES_PARA_DESCUENTO` (12) | `ProductoSuscripcionTest` (8) |
| Autónoma | `Catalogo` | `totalInventario()` con `map` + `reduce` desde `BigDecimal.ZERO`; `nombresEnviables()` con `filter(p -> p instanceof Enviable)` + `map` + `toList()`; `masCarosQue(limite)` con `filter` y `compareTo(limite) > 0` | `CatalogoTest` (7) |

Detalles que conviene revisar contra tu código:

- **`equals` con *pattern matching*:** `if (!(o instanceof Producto otro)) return false;` cubre también el caso `o == null`.
- **`toString` polimórfico:** usa `getClass().getSimpleName()`, así que un `ProductoDigital` se imprime como `ProductoDigital[sku=DIG-001, nombre=Curso de Java]`, no como `Producto[...]`.
- **`precioBase` es `private` en `Producto`:** las subclases lo leen con `getPrecioBase()`.
- **Comparar importes:** con `BigDecimal` se usa `compareTo`, no `>`. En `masCarosQue`, `> 0` deja fuera el producto que cuesta justo el límite.
- **Con `DatosCatalogo`:** `totalInventario()` da **8650**, y `nombresEnviables()` da `Teclado`, `Monitor` y `Silla ergonómica`, en ese orden.

### Cómo comprobarlo

En VS Code, panel *Testing* → **Run Tests**: 36 en verde. O en la terminal, desde esta carpeta:

```bash
mvn test
```

**Debes ver:** `Tests run: 36, Failures: 0, Errors: 0, Skipped: 0` y `BUILD SUCCESS`.

## Si te atrasaste: cómo ponerte al día

Trabajas siempre en tu carpeta `taller-java/` (por ejemplo `~/Documents/taller-java`). En los comandos, `<soluciones>` es la carpeta donde descomprimiste lo que te entrega el instructor.

Copia **solo** `src/main` sobre tu proyecto; las pruebas no cambian y `target/` nunca se copia:

```bash
cd ~/Documents/taller-java
cp -r <soluciones>/M01-repaso-poo/src/main ejercicios/M01-repaso-poo/src/
```

Comprueba con *Run Tests* (o `mvn test`) que tienes 36 en verde. Antes de seguir, **compara** cada clase con la que tenías: lo que copias hoy es la base de los módulos siguientes (`BigDecimal`, `equals`/`hashCode`, interfaces y Streams vuelven en `cuentas-api`).

Si ya hiciste en el M02 el commit "Agrega mi M01 resuelto" con el M01 incompleto, sigue el apartado "Si te atrasaste" de la solución del módulo 2: no reescribas tu historia, agrega un commit más.

## Qué sigue

En el módulo 2 tu carpeta `taller-java/`, con este M01 resuelto, se convierte en tu repositorio de Git y se sube a tu propio repositorio `taller-java` en GitHub.
