# SGI Inventory (JDBC)

Aplicación de consola en Java que gestiona los **productos**, las **categorías** y los **proveedores** del Sistema de Gestión de Inventarios (SGI) de una ferretería. Se conecta a **MySQL por medio de JDBC** e implementa las cuatro operaciones CRUD: inserción, consulta, actualización y eliminación.

| | |
|---|---|
| Programa | Análisis y Desarrollo de Software (SENA) |
| Evidencia | GA7-220501096-AA2-EV01: Codificación de módulos del software |
| Aprendiz | Jorge Luis Arévalo |
| Módulo | Gestión de productos, con categorías y proveedores |

## Contenido

1. [Funcionalidades](#1-funcionalidades)
2. [Tecnologías](#2-tecnologías)
3. [Arquitectura](#3-arquitectura)
4. [Estructura del proyecto](#4-estructura-del-proyecto)
5. [Instalación y ejecución](#5-instalación-y-ejecución)
6. [Uso](#6-uso)
7. [Historias de usuario y trazabilidad](#7-historias-de-usuario-y-trazabilidad)
8. [Conexión JDBC y seguridad](#8-conexión-jdbc-y-seguridad)
9. [Estándar de codificación](#9-estándar-de-codificación)
10. [Versionamiento](#10-versionamiento)
11. [Pruebas](#11-pruebas)
12. [Decisiones técnicas](#12-decisiones-técnicas)

## 1. Funcionalidades

| Entidad | Insertar | Consultar | Actualizar | Eliminar | Adicional |
|---|---|---|---|---|---|
| Producto | Sí | Listar, por ID, por SKU, por categoría | Sí | Sí, con confirmación | Productos con stock bajo |
| Categoría | Sí | Listar, por ID | Sí | Sí, con confirmación | |
| Proveedor | Sí | Listar, por ID | Sí | Sí, con confirmación | |

Reglas que aplica el sistema:

- SKU de producto, nombre de categoría y NIT de proveedor únicos.
- Precio y stock no negativos. El precio admite hasta 2 decimales.
- La categoría y el proveedor de un producto deben existir.
- No se elimina una categoría o un proveedor con productos, ni un producto con movimientos u órdenes de compra.
- Longitudes máximas según las columnas de la base de datos y formato válido de correo.

## 2. Tecnologías

| Elemento | Versión |
|---|---|
| Java | 21 |
| Maven | 3.9 o superior |
| MySQL | 8.x |
| MySQL Connector/J (driver JDBC) | 9.7.0 |
| Git y GitHub | Versionamiento local y remoto |

## 3. Arquitectura

La aplicación está organizada en capas. Cada capa solo llama a la inferior.

```
ui (consola)  ->  service (validación y reglas)  ->  dao (JDBC)  ->  MySQL
                        \_______ model (entidades) _______/
```

| Capa | Paquete | Responsabilidad |
|---|---|---|
| Presentación | `ui` | Menús de consola y lectura segura del teclado |
| Negocio | `service` | Validaciones y reglas antes de llegar a la base de datos |
| Acceso a datos | `dao`, `dao.jdbc` | Interfaces DAO y su implementación con JDBC |
| Modelo | `model` | Entidades `Product`, `Category` y `Supplier` |
| Configuración | `config` | Creación de conexiones JDBC |
| Errores | `exception` | Excepciones propias de la aplicación |

La separación por interfaces (`ProductDao`, `CategoryDao`, `SupplierDao`) permite cambiar más adelante la implementación JDBC por Hibernate o Spring Data sin tocar la capa de negocio.

## 4. Estructura del proyecto

```
sgi-inventory-jdbc/
├── pom.xml
├── README.md
├── database/
│   ├── sgi_inventarios.sql        esquema de la base de datos (7 tablas)
│   ├── sample_data.sql            datos ficticios de ejemplo
│   └── create_user.sql            usuario de la aplicación con permisos mínimos
└── src/main/java/com/sgi/inventory/
    ├── Main.java
    ├── config/      DatabaseConnection
    ├── model/       Product, Category, Supplier
    ├── dao/         CrudDao, ProductDao, CategoryDao, SupplierDao
    │   └── jdbc/    JdbcProductDao, JdbcCategoryDao, JdbcSupplierDao, SqlExceptionTranslator
    ├── service/     ProductService, CategoryService, SupplierService
    ├── exception/   DataAccessException, DuplicateEntryException, ReferenceViolationException,
    │                NotFoundException, ValidationException
    └── ui/          MainMenu, ProductMenu, CategoryMenu, SupplierMenu, ConsoleInput
```

## 5. Instalación y ejecución

### 5.1 Base de datos

Ejecute los scripts de `database/` en MySQL Workbench con una cuenta administradora, en este orden:

1. `sgi_inventarios.sql`: crea el esquema `sgi_inventarios` y sus tablas.
2. `create_user.sql`: crea el usuario `sgi_app`. Antes de ejecutarlo, reemplace `CHANGE_ME` por una contraseña propia.
3. `sample_data.sql`: carga categorías, proveedores y productos de ejemplo.

### 5.2 Variables de entorno

Las credenciales no están en el código. La aplicación las lee de estas variables:

| Variable | Obligatoria | Valor por defecto |
|---|---|---|
| `SGI_DB_PASSWORD` | Sí | |
| `SGI_DB_USER` | No | `root` |
| `SGI_DB_URL` | No | `jdbc:mysql://localhost:3306/sgi_inventarios?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC` |

En Windows (PowerShell), para guardarlas en el usuario sin que la contraseña quede visible:

```powershell
[Environment]::SetEnvironmentVariable('SGI_DB_USER', 'sgi_app', 'User')
$secret = Read-Host 'Contraseña de sgi_app' -AsSecureString
[Environment]::SetEnvironmentVariable('SGI_DB_PASSWORD',
    [Runtime.InteropServices.Marshal]::PtrToStringAuto(
        [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secret)), 'User')
```

Cierre y vuelva a abrir la terminal para que tomen efecto.

### 5.3 Compilar y ejecutar

```powershell
chcp 65001
mvn compile
mvn -q exec:java
```

`chcp 65001` cambia la consola de Windows a UTF-8 para que las tildes se vean bien. Sin ese comando la aplicación funciona igual, pero muestra caracteres como `Conexi¾n`.

Si la conexión es correcta aparece:

```
=== SGI Inventory ===
Conexión exitosa a la base de datos: sgi_inventarios
```

Si falta la contraseña o MySQL no responde, la aplicación muestra un mensaje que indica la causa y termina.

## 6. Uso

```
=== Menú principal ===
1. Productos
2. Categorías
3. Proveedores
0. Salir
```

Menú de productos:

```
--- Productos ---
1. Registrar
2. Listar
3. Buscar por ID
4. Buscar por SKU
5. Filtrar por categoría
6. Modificar
7. Eliminar
8. Ver productos con stock bajo
0. Volver
```

Los menús de categorías y proveedores tienen las opciones Registrar, Listar, Buscar por ID, Modificar y Eliminar.

Al **modificar**, cada campo muestra su valor actual: Enter lo conserva y `-` vacía un campo opcional. Al **eliminar**, la aplicación pide confirmación (`s/n`). Si se escribe texto donde se espera un número, la pregunta se repite sin cerrar el programa. El precio acepta punto o coma decimal (`15000.50` o `15000,50`).

## 7. Historias de usuario y trazabilidad

El módulo se construyó a partir de los artefactos previos del proyecto: requisitos funcionales y casos de uso (GA4-220501095-AA2-EV02), diagrama de clases (GA4-220501095-AA2-EV04), prototipos (GA5-220501095-AA1-EV03) y base de datos (GA6-220501096-AA2-EV03).

| Historia | Descripción | CRUD | Requisito | Caso de uso | Prototipo |
|---|---|---|---|---|---|
| HU-01 | Como administrador quiero registrar un producto con SKU, nombre, precio, stock, categoría y proveedor | Insertar | RF-03 | UC-04 | P-06 |
| HU-02 | Como usuario quiero consultar el catálogo, buscar por ID o SKU y filtrar por categoría | Consultar | RF-05 | UC-06 | P-05 |
| HU-03 | Como administrador quiero modificar los datos de un producto | Actualizar | RF-04 | UC-05 | P-06 |
| HU-04 | Como administrador quiero eliminar un producto sin movimientos ni órdenes | Eliminar | RF-01 | UC-05 | P-05 |
| HU-05 | Como bodeguero quiero ver los productos con stock en el mínimo o por debajo | Consultar | RF-10 | UC-11 | P-04 |
| HU-06 | Como administrador quiero gestionar las categorías | CRUD | RF-07 | UC-08 | |
| HU-07 | Como administrador quiero gestionar los proveedores | CRUD | RF-06 | UC-07 | P-07 |

Correspondencia entre las clases del diseño, el código y las tablas:

| Diagrama de clases | Clase Java | Tabla |
|---|---|---|
| `Producto` | `Product` | `producto` |
| `CategoriaProducto` | `Category` | `categoria` |
| `Proveedor` | `Supplier` | `proveedor` |

Cada commit cita la historia de usuario o la tarea que implementa, por ejemplo `feat(product): add low stock query (HU-05, T-14)`.

## 8. Conexión JDBC y seguridad

`DatabaseConnection` abre cada conexión con `DriverManager.getConnection`. Cada DAO la usa así:

```java
try (Connection connection = databaseConnection.getConnection();
     PreparedStatement statement = connection.prepareStatement(SQL_FIND_BY_ID)) {
    statement.setInt(1, id);
    return readAll(statement).stream().findFirst();
} catch (SQLException e) {
    throw SqlExceptionTranslator.translate(e, ENTITY);
}
```

- **`PreparedStatement` en todas las consultas.** Los valores se pasan como parámetros y nunca se concatenan en el SQL, lo que evita la inyección SQL.
- **`try-with-resources`.** Cierra siempre la conexión, la sentencia y el `ResultSet`, incluso si hay errores.
- **Credenciales en variables de entorno.** El repositorio no contiene contraseñas.
- **Usuario con permisos mínimos.** `sgi_app` solo tiene `SELECT`, `INSERT`, `UPDATE` y `DELETE` sobre `sgi_inventarios`.
- **Traducción de errores.** `SqlExceptionTranslator` convierte los códigos de MySQL en mensajes claros para el usuario:

| Código MySQL | Causa | Excepción |
|---|---|---|
| 1062 | Valor único duplicado | `DuplicateEntryException` |
| 1216, 1452 | La categoría o el proveedor referenciado no existe | `ReferenceViolationException` |
| 1217, 1451 | El registro tiene otros registros asociados | `ReferenceViolationException` |
| 3819 | Se violó una restricción `CHECK` | `ValidationException` |

## 9. Estándar de codificación

El estándar adapta a Java el definido en la evidencia GA7-220501096-AA1-EV02, siguiendo las convenciones oficiales de Java.

| Elemento | Convención | Ejemplo |
|---|---|---|
| Paquetes | Minúscula, base `com.sgi.inventory` | `com.sgi.inventory.dao.jdbc` |
| Clases | PascalCase, sustantivo | `ProductService`, `JdbcProductDao` |
| Interfaces | PascalCase, sin prefijo `I` | `ProductDao`, `CrudDao` |
| Implementaciones | Prefijo de la tecnología | `JdbcProductDao` |
| Métodos | camelCase, empiezan con verbo | `findById`, `insert`, `deleteById` |
| Variables y parámetros | camelCase, descriptivos | `unitPrice`, `productId` |
| Constantes | `UPPER_SNAKE_CASE` | `MAX_SKU_LENGTH`, `SQL_INSERT` |
| Excepciones | Sufijo `Exception` | `DuplicateEntryException` |
| Sufijos por capa | `Dao`, `Service`, `Menu` | `CategoryMenu` |
| Variables de entorno | Prefijo `SGI_` | `SGI_DB_URL` |

Reglas generales:

- **Idioma.** Identificadores y Javadoc en inglés. Mensajes para el usuario en español. Los nombres de tablas y columnas de la base de datos (en español) no se modifican y solo aparecen dentro de las clases `Jdbc*Dao`.
- **Formato.** 4 espacios de indentación, llave de apertura en la misma línea, una instrucción por línea y líneas de máximo 120 caracteres.
- **Comentarios.** Javadoc en todas las clases y métodos públicos, sin código comentado.
- **Sin números mágicos.** Límites y opciones de menú como constantes (`MAX_NAME_LENGTH`, `OPTION_CREATE`).
- **Dinero con `BigDecimal`**, nunca con `double`.

Diferencias con el estándar de C# de la evidencia AA1-EV02, por convención de cada lenguaje:

| Elemento | C# (AA1-EV02) | Java (este proyecto) |
|---|---|---|
| Llaves | En una línea nueva (Allman) | En la misma línea |
| Métodos | PascalCase (`GetById`) | camelCase (`findById`) |
| Interfaces | Prefijo `I` (`IProductRepository`) | Sin prefijo (`ProductDao`) |
| Campos privados | `_camelCase` | `camelCase` |

## 10. Versionamiento

- **Git** como versionamiento local y **GitHub** como remoto.
- **Ramas.** `main` estable, y una rama por funcionalidad que se fusiona a `main` con `--no-ff`, para que la rama quede visible en el historial: `feature/jdbc-connection`, `feature/category-crud`, `feature/supplier-crud`, `feature/product-crud`, `feature/coding-standard` y `docs/readme`.
- **Mensajes de commit** con el formato de *Conventional Commits*: `tipo(ámbito): descripción (HU-xx, T-xx)`. Los tipos usados son `feat`, `fix`, `refactor`, `docs` y `chore`.
- **`.gitignore`** excluye `target/`, archivos del IDE y archivos `.env`.

## 11. Pruebas

Se ejecutaron pruebas manuales contra MySQL 8.0, una por cada criterio de aceptación de las historias de usuario. Todas pasan.

| Área | Casos | Ejemplos |
|---|---|---|
| Conexión | 3 | Conexión correcta, sin contraseña, contraseña incorrecta |
| Productos | 26 | SKU duplicado, categoría inexistente, precio negativo o con 3 decimales, filtro por categoría, stock bajo ordenado, eliminación con movimientos asociados |
| Categorías | 4 | Nombre duplicado, eliminación con productos |
| Proveedores | 5 | Correo inválido, NIT duplicado, eliminación con productos |

## 12. Decisiones técnicas

- **Java con JDBC.** Lo exige esta evidencia. El plan de trabajo de la evidencia AA1-EV01 contemplaba C#, ASP.NET Core y Azure Repos. Para esta fase se usa Java y GitHub, como indica la guía de aprendizaje 7, y se conserva el mismo diseño de datos.
- **MySQL.** Es el motor con el que se construyó la base de datos del proyecto (evidencia GA6-220501096-AA2-EV03).
- **Aplicación de consola.** El módulo es *stand-alone*. La interfaz web con servlets y JSP corresponde a la evidencia GA7-220501096-AA2-EV02.
- **`DriverManager` sin pool de conexiones.** Es suficiente para una aplicación de un solo usuario. El pool queda para la fase con Spring Boot.
