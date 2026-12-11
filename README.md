# Taller Mecánico MotorSur — Sistema de Gestión de Vehículos y Propietarios

Aplicación de escritorio desarrollada en **Java 21**, **JavaFX** y **MySQL (JDBC)** bajo el patrón arquitectónico **MVC + DAO**, diseñada para administrar el ingreso, seguimiento y entrega de vehículos y propietarios del taller mecánico **MotorSur**.

## Integrantes
* **Tomás Salazar** — Arquitectura POO (herencia y polimorfismo), conexión JDBC, capa de persistencia DAO transaccional.
* **Rodrigo Aguirre** — Diseño de base de datos relacional (`motorsur_db`), vistas gráficas JavaFX (FXML), controlador y validaciones de negocio.

---

## Tecnologías Utilizadas
* **Lenguaje:** Java 21 (JDK 21)
* **Interfaz Gráfica:** JavaFX 21 (FXML)
* **Gestor de Dependencias:** Apache Maven
* **Base de Datos:** MySQL / MariaDB (`motorsur_db`)
* **Conectividad:** JDBC (`mysql-connector-j`)

---

## Arquitectura del Proyecto

* `src/main/java/cl/duoc/motorsur/`
    * `conexion/ConexionBD.java` — Configuración de conexión JDBC a MySQL.
    * `model/` — Entidades del dominio (`Propietario`, clase abstracta `Vehiculo`, y subclases `Auto`, `Motocicleta` y `Camion`).
    * `dao/` — Interfaces y clases de persistencia (`PropietarioDAO`, `SQLPropietarioDAO`, `VehiculoDAO`, `SQLVehiculoDAO`, `PersistenciaException`).
    * `controller/MainController.java` — Lógica de interfaz, filtros dinámicos y validaciones de negocio.
    * `HelloApplication.java` y `Launcher.java` — Arranque de la aplicación JavaFX.
* `src/main/resources/cl/duoc/motorsur/view/main-view.fxml` — Interfaz gráfica con pestañas de Vehículos y Propietarios.
* `scripts/motorsur_db.sql` — Script de creación de base de datos, tablas y datos iniciales de prueba.

---

## Reglas de Negocio Implementadas
1. **Herencia y Polimorfismo:** La clase abstracta `Vehiculo` se especializa en `Auto`, `Motocicleta` y `Camion`, reflejando su estructura en tablas padre-hija con claves foráneas y eliminación en cascada (`ON DELETE CASCADE`).
2. **Transaccionalidad JDBC:** El registro, actualización y eliminación de vehículos opera mediante transacciones explícitas (`setAutoCommit(false)`, `commit()`, `rollback()`) garantizando integridad entre la tabla `vehiculo` y su subtipo.
3. **Límite de Vehículos Activos:** Un propietario puede tener como máximo **3 vehículos activos** simultáneamente en el taller (estados distintos a `ENTREGADO`).
4. **Filtros Dinámicos y CRUD Completo:** Búsqueda en tiempo real por patente, marca, modelo o propietario, además de filtros combinados por tipo de vehículo y estado de reparación.

---

## Instrucciones de Ejecución

### 1. Configurar la Base de Datos
1. Iniciar el servicio de **MySQL / MariaDB** (por ejemplo mediante XAMPP o MySQL Workbench).
2. Importar o ejecutar el script **`scripts/motorsur_db.sql`**, el cual crea automáticamente la base de datos `motorsur_db`, sus tablas y registros iniciales de prueba.
3. Verificar las credenciales en `src/main/java/cl/duoc/motorsur/conexion/ConexionBD.java` (por defecto: usuario `root`, contraseña vacía `""`, puerto `3306`).

### 2. Ejecutar la Aplicación en IntelliJ IDEA
1. Abrir el proyecto como proyecto **Maven** y sincronizar dependencias (`Reload All Maven Projects`).
2. Verificar que el SDK del proyecto esté configurado en **Java 21**.
3. Ejecutar la clase **`cl.duoc.motorsur.Launcher`**.