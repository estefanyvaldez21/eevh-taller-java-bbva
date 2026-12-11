# Módulo 9 · Persistencia de datos con Spring Data JPA — solución

## Qué hay aquí

Esta carpeta muestra **cómo debe quedar tu proyecto `trabajo/cuentas-api/` al cerrar el módulo 9**. No se entrega al inicio: el instructor la comparte al cierre del módulo si hace falta, para que compares tu resultado o te pongas al día.

Es la solución del módulo 8 más el incremento del módulo 9. El módulo 9 no trae material base: JPA y H2 ya estaban en tu `pom.xml` desde el módulo 3, excluidos en `application.properties`.

| Archivo | Estado |
|---|---|
| `src/main/resources/application.properties` | **Cambia** (demo): sin la exclusión (se van las dos clases de JPA y la propiedad entera) y con `spring.datasource.url=jdbc:h2:mem:cuentasdb` y `spring.jpa.hibernate.ddl-auto=create-drop` |
| `src/main/java/mx/taller/cuentas/repository/CuentaInMemoryRepository.java` | **Se elimina** |
| `src/main/java/mx/taller/cuentas/model/Cuenta.java` | **Cambia**: ahora es una entidad (`@Entity`, `@Table`, `@Id`, `@GeneratedValue`, `@Column`, `@Enumerated`, constructor sin argumentos protegido). La lógica de dominio no cambia |
| `src/main/java/mx/taller/cuentas/repository/CuentaRepository.java` | **Cambia**: extiende `JpaRepository<Cuenta, Long>`, sin sus cuatro declaraciones, y agrega `findByNumero` y `findByTitularContainingIgnoreCase` |
| `src/test/java/mx/taller/cuentas/repository/CuentaRepositoryTest.java` | **Nuevo** (reto): seis pruebas con `@DataJpaTest` |
| Todo lo demás (servicio, recurso, mappers, `SecurityConfig`, pruebas de dominio y del servicio…) | **Igual que en el módulo 8, sin tocar** |

## Qué se resolvió

| Momento | Qué se hizo | Qué se comprueba |
|---|---|---|
| Demo | Retirar la exclusión y configurar H2; convertir `Cuenta` en entidad y `CuentaRepository` en `JpaRepository` | La app arranca con `HikariPool-1 … url=jdbc:h2:mem:cuentasdb` y `Found 1 JPA repository interface` |
| Guiada | Replicar el flujo en tu proyecto, en el orden de abajo | 33 pruebas en verde **sin cambiar ninguna**; la colección de 14 peticiones responde igual |
| Reto | `CuentaRepositoryTest` con `@DataJpaTest` | 4 pruebas obligatorias en verde (guardar, buscar por id, buscar por número, eliminar) |
| Opcional | Dos pruebas más: `findByTitularContainingIgnoreCase` y el número duplicado | 6 pruebas en verde |

**El orden de la migración importa:**

1. `application.properties`: retirar la exclusión y agregar la base de datos.
2. **Eliminar** `CuentaInMemoryRepository`. Si se conserva y `CuentaRepository` ya extiende `JpaRepository`, no compila: `CuentaInMemoryRepository is not abstract and does not override abstract method findByTitularContainingIgnoreCase(java.lang.String)`.
3. `Cuenta` como entidad.
4. `CuentaRepository` extiende `JpaRepository`.
5. `mvn test` (las 33 de antes) y la colección de Postman.

Detalles que conviene revisar contra tu proyecto:

- **Las cuatro declaraciones de `CuentaRepository` se borran:** `save`, `findById`, `findAll` y `deleteById` ya vienen en `JpaRepository`. Por eso `CuentaServiceImpl` y su prueba con mocks no cambian.
- **`@NoArgsConstructor(access = AccessLevel.PROTECTED)`:** JPA necesita un constructor sin argumentos para armar la entidad al leerla de la base. Sin él la app **arranca** (solo aparece un `INFO` con `HHH000182: No default (no-argument) constructor`) y **falla después**, al leer: `InstantiationException: No default constructor for entity`. El constructor de dominio (`numero`, `titular`, `saldoInicial`) y `setId` se conservan: los usan el servicio y sus pruebas.
- **`@Column(precision = 15, scale = 2)` en `saldo`:** fija los centavos. Sin ello, Hibernate crea `numeric(38,2)` por omisión y redondea a dos decimales de todos modos; así queda explícito. Al abrir una cuenta con `saldoInicial: 5` la respuesta dice `5`, y al consultarla después, `5.00`: es la escala de la base.
- **`@Column(unique = true)` en `numero`:** la base rechaza dos cuentas con el mismo número (`DataIntegrityViolationException`). Con un `Mock` esto no se podía probar.
- **`@Enumerated(EnumType.STRING)`:** `estatus` se guarda como texto (`ACTIVA`), no como posición. Si se agrega un estado nuevo, los datos viejos no cambian de significado.
- **El JSON cambió de orden:** ahora sale `{"id":1,"numero":"1000000001",…}` (el orden de los atributos de la entidad). Para JSON el orden no importa.
- **`CuentaRepositoryTest` usa `flush()` y `clear()`:** `@DataJpaTest` mantiene una memoria de entidades; sin `clear()`, `findById` devuelve el mismo objeto que acabas de guardar **sin leer la base**, y la prueba pasa aunque falle el mapeo (por ejemplo, sin el constructor sin argumentos las seis pruebas pasan en verde con la prueba mal escrita).
- **`spring-boot-h2console` está en el `pom.xml` desde el módulo 3 (lo agrega Initializr con H2) y el taller no usa la consola web de H2:** las comprobaciones se hacen con pruebas y Postman.
- **`@DataJpaTest` usa su propia base H2** con nombre aleatorio: no toca `cuentasdb`.
- **Los datos aún se pierden al reiniciar:** `jdbc:h2:mem` vive en memoria y `create-drop` borra las tablas al detener la app. Con una base en archivo los datos sobrevivirían, pero el generador de números del módulo 4 (`NumeroCuentaServiceImpl`) volvería a empezar en `1000000000` y la siguiente cuenta chocaría con `numero` único (500). Persistir también ese contador queda fuera del alcance del taller.

## Cómo comprobarlo

```bash
mvn test
```

**Debes ver:** `Tests run: 39, Failures: 0, Errors: 0, Skipped: 0` y `BUILD SUCCESS` (las 33 del módulo 8, sin cambios, más las 6 de `CuentaRepositoryTest`).

```bash
mvn spring-boot:run
```

**Debes ver:** `Found 1 JPA repository interface`, `HikariPool-1 - Added connection … url=jdbc:h2:mem:cuentasdb`, `Tomcat started on port 8081` y `cuentas-api iniciada`. **No** debe aparecer `Using generated security password`.

Con la app recién arrancada, importa `postman/cuentas-api.postman_collection.json` y envía las 14 peticiones **en orden**: responden lo mismo que en el módulo 8 (200, 201, 201, 400, 200, 404, 200, 400, 404, 409, 204, 404, 401, 401).

Detén la app con Ctrl+C. Si vuelves a enviar la colección, reinicia antes: la base se vacía al detener la app, y los ids vuelven a empezar en 1.

## Historial esperado

```text
Activa H2 y retira la exclusión de JPA
Cuenta como entidad y CuentaRepository como JpaRepository
CuentaRepositoryTest con @DataJpaTest
```

## Si te atrasaste

1. Copia esta carpeta completa como `taller-java/trabajo/cuentas-api/` (sin `target/`).
2. Comprueba con `mvn test` y con la colección en Postman.
3. Haz un commit "Agrega cuentas-api del módulo 9" y el tag `m09`.
