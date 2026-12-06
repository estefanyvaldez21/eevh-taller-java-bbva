# Módulo 2 · Entorno y herramientas de trabajo — solución

## Qué hay aquí

Esta carpeta muestra **cómo debe quedar tu trabajo al cerrar el módulo 2**. No se entrega al inicio: el instructor la comparte al cierre del módulo si hace falta, para que compares tu resultado o te pongas al día.

| Archivo | Qué es |
|---|---|
| `hola-maven/` | El proyecto `hola-maven` ya corregido: con la dependencia `commons-lang3` y **3 pruebas en verde** |
| `README.md` | Este archivo: el estado esperado de `hola-maven` y de tu repositorio `taller-java`, y cómo ponerte al día si te atrasaste |

La lista de verificación del entorno, la depuración en VS Code y la colección de Postman no tienen solución en código: se revisan con el instructor en el cierre, con tu lista de cotejo.

## `hola-maven` resuelto

Es el mismo proyecto que recibiste en `ejercicios/M02-entorno/hola-maven/`, con **tres cambios**, los de los pasos 5 y 6 de la práctica de Maven:

| Archivo | Cambio |
|---|---|
| `pom.xml` | En `<dependencies>`, la dependencia `org.apache.commons:commons-lang3:3.17.0`, con `<version>` y **sin** `<scope>` (la usa el código de `Saludo`, no solo las pruebas) |
| `Saludo.java` | `import org.apache.commons.lang3.StringUtils;` y `saludar` devuelve `"Hola, " + StringUtils.capitalize(nombre.strip()) + ". Bienvenida al taller."` |
| `SaludoTest.java` | La tercera prueba, `saludarNormalizaElNombre`, copiada del `README` del ejercicio |

El orden importa: **primero `strip()`, después `capitalize`**. Si lo haces al revés, `capitalize("  ana ")` intenta poner en mayúscula el primer carácter, que es un espacio, y el resultado sigue siendo `"ana"` con minúscula.

Las dos pruebas originales siguen en verde porque `"Ana"` y `"María López"` no tienen espacios al inicio ni al final y ya empiezan con mayúscula: `strip` y `capitalize` las dejan igual.

### Cómo comprobarlo

```bash
cd hola-maven
mvn test
```

**Debes ver:** `Tests run: 3, Failures: 0, Errors: 0, Skipped: 0` y `BUILD SUCCESS`.

### Por qué `App` sin nombre ahora dice "Mundo"

Antes de la dependencia, `App` sin argumento imprimía `Hola, mundo. Bienvenida al taller.`. Ahora imprime:

```
Hola, Mundo. Bienvenida al taller.
```

`App` no cambió: sigue pasando `"mundo"` a `saludar`. Lo que cambió es `saludar`, que ahora normaliza **cualquier** nombre que recibe, también el valor por omisión: `capitalize("mundo")` devuelve `"Mundo"`.

Para verlo, ejecuta `App` desde VS Code (el triángulo ▷ *Run* sobre `main`), que arma el *classpath* con las dependencias de Maven. Con `java -cp target/hola-maven-1.0.0.jar ...` ya no funciona: falla con `NoClassDefFoundError: org/apache/commons/lang3/StringUtils`, porque ese JAR trae solo tus clases (lo viste en el *Ojo* del paso 6).

## Tu repositorio al cerrar el módulo

Al terminar la práctica de Git (`practica-git.md` de tu carpeta `ejercicios/M02-entorno/`), tu repositorio `https://github.com/<tu-usuario>/taller-java` debe estar así.

**Historia.** `git log --oneline --decorate` muestra **4 commits, todos tuyos** (los códigos serán otros). Se leen de abajo arriba: el primero que hiciste está abajo.

```
e30f4a1 (HEAD -> main, tag: m02, origin/main) Completa mis datos
2d97cd5 Agrega mi hola-maven corregido
b0047cd Agrega mi M01 resuelto
03e45f4 Primer commit
```

- `tag: m02` está sobre `Completa mis datos`, tu último commit.
- `origin/main` está en la misma línea que `HEAD -> main`: GitHub tiene todo lo que tú tienes.
- No aparece `Prueba en una rama`: ese commit vivía solo en la rama `prueba`, que borraste.

**Ramas.** `git branch` muestra solo `* main`.

**Remoto.** `git remote -v` muestra solo `origin`, con **tu** usuario:

```
origin	https://github.com/<tu-usuario>/taller-java.git (fetch)
origin	https://github.com/<tu-usuario>/taller-java.git (push)
```

**Estado.** `git status` dice:

```
On branch main
Your branch is up to date with 'origin/main'.

nothing to commit, working tree clean
```

**Archivos en GitHub.**

| Dónde | Cómo debe estar |
|---|---|
| Raíz | `.gitignore` y `README.md` (los del ZIP del módulo 1) |
| `ejercicios/M02-entorno/participante.md` | Con tu nombre completo, tu usuario de GitHub, la URL de tu repositorio y la fecha; sin ningún `_____` |
| `ejercicios/M01-repaso-poo/` | Tu M01 resuelto: `pom.xml`, `README.md` y `src`; `mvn test` da **36** pruebas en verde |
| `ejercicios/M02-entorno/hola-maven/` | Igual que el `hola-maven` de esta carpeta: `mvn test` da **3** pruebas en verde |
| Cualquier carpeta | **Sin** `target/`: en GitHub no aparece ninguna carpeta `target` (el `.gitignore` la excluye) |

**Entrega.** En GitHub, en el selector de ramas → pestaña **Tags**, aparece **`m02`**. El instructor tiene registrados tu usuario y la URL de tu repositorio.

## Si te atrasaste: cómo ponerte al día

Trabajas siempre en tu carpeta `taller-java/` (por ejemplo `~/Documents/taller-java`). Lo que hagas depende de dónde te quedaste. En los comandos, `<soluciones>` es la carpeta donde descomprimiste lo que te entrega el instructor.

**Si no terminaste el M01 o `hola-maven`, y todavía no haces sus commits** (pasos 5 y 6 de la práctica de Git): copia la solución sobre tu carpeta **antes** del commit correspondiente.

```bash
cd ~/Documents/taller-java
# M01, antes del paso 5:
cp -r <soluciones>/M01-repaso-poo/src ejercicios/M01-repaso-poo/
# hola-maven, antes del paso 6:
cp <soluciones>/M02-entorno/hola-maven/pom.xml ejercicios/M02-entorno/hola-maven/
cp -r <soluciones>/M02-entorno/hola-maven/src ejercicios/M02-entorno/hola-maven/
```

Copia solo `src` (y en `hola-maven` también `pom.xml`), nunca una carpeta `target/`. Comprueba con `mvn test` en cada proyecto (36 y 3 pruebas en verde) y sigue la práctica de Git en el paso donde ibas: tus commits quedan con los mismos nombres y en el mismo orden.

**Si ya hiciste el commit (o el `push`) con el M01 o `hola-maven` incompleto:** no reescribas tu historia. Copia la solución como arriba, revisa qué cambió y agrega un commit más:

```bash
git add ejercicios/M01-repaso-poo          # o ejercicios/M02-entorno/hola-maven
git diff --staged --stat
git commit -m "Termina mi M01"             # o "Termina mi hola-maven"
git push
```

`git diff --staged --stat` debe listar solo archivos de `src` (y `pom.xml` en `hola-maven`). Tendrás un commit más que los cuatro de la práctica; avísale al instructor para que lo sepa al revisar tu repositorio. Si ya habías creado el tag `m02`, avísale también antes de moverlo.

**Si no terminaste la práctica de Git:** retómala en el paso donde te quedaste. Para saber dónde ibas:

| Comando | Si ves… | Sigues en el paso |
|---|---|---|
| `git status` | `fatal: not a git repository` | 3 (`git init`) |
| `git log --oneline` | `fatal: your current branch 'main' does not have any commits yet` | 4 |
| `git log --oneline` | 1, 2 o 3 commits | El siguiente commit que falte (5, 6 o 7) |
| `git remote -v` | Nada | 8 |
| `git status` | `Your branch is ahead of 'origin/main' by 1 commit.` | Falta el `push` del paso 9 |
| `git tag` | Nada | 12 |

Aunque copies la solución, **lee qué cambió** (`git diff --staged` sin `--stat` muestra el detalle): en el módulo 3 empiezas `cuentas-api` sobre este mismo entorno y con estos mismos comandos.

## Qué sigue

En el módulo 3 creas `cuentas-api`, el proyecto que crece hasta el final del taller, en `trabajo/cuentas-api/` de tu mismo repositorio `taller-java`, ya trabajando en pareja (cada una en su propio repositorio). Desde ahí entregas cada módulo con su tag (`m03`, `m04`, …), igual que hoy con `m02`.
