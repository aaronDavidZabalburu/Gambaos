# 🗺️ ETHAZI · Mapeando el Caos (Reto 03)

## 📋 Tabla de contenidos

* [Descripción](#-descripción)
* [Características principales](#-características-principales)
* [Arquitectura del proyecto](#️-arquitectura-del-proyecto)
* [Stack tecnológico](#️-stack-tecnológico)
* [Modelo de datos](#️-modelo-de-datos)
* [Estructura del proyecto](#-estructura-del-proyecto)
* [Instalación y ejecución](#-instalación-y-ejecución)
* [Despliegue en Máquina Virtual](#️-despliegue-en-máquina-virtual-local)
* [Roles y funcionalidades](#-roles-y-funcionalidades)
* [Testing](#-testing)
* [Buenas prácticas aplicadas](#-buenas-prácticas-aplicadas)
* [Equipo](#-equipo)

* * *

## 📌 Descripción

**ETHAZI · Mapeando el Caos** es una aplicación web desarrollada con **Spring Boot** y **Thymeleaf** que permite a los equipos de ciclo gestionar sus retos: dividirlos en tareas, repartir responsabilidades y detectar bloqueos a tiempo.

Cada reto se organiza en un tablero Kanban donde cada tarea tiene un responsable, un estado de avance y un historial de notas de seguimiento. La aplicación está pensada para ser **testeada de forma colaborativa por el alumnado de DAW y ASIR**, tanto durante el desarrollo como en su despliegue en red local.

Proyecto desarrollado como reto formativo del ciclo DAW1 por **[NOMBRES DEL EQUIPO]**.

* * *

## ✨ Características principales

* 🔐 **Autenticación** con Spring Security y usuarios precargados al arrancar la aplicación
* 🛡️ **Control de acceso por roles**: permisos diferenciados para consulta y modificación
* 🧩 **Gestión de retos y tareas**: cada tarea con responsable individual, estado y notas de seguimiento
* 🔄 **Estados de tarea**: pendiente, en curso, bloqueado, finalizado
* 🖱️ **Cambio visual de estado** de las tareas mediante JavaScript Vanilla (sin recargar la página)
* 📝 **Notas de seguimiento** por tarea, consultables en un historial desplegable
* 📱 **Interfaz responsive** con Bootstrap (grid, navbar, modales, acordeones, badges y alerts)
* 🗄️ **Base de datos relacional** (MySQL / PostgreSQL), con soporte opcional para contenedor Docker
* 🧪 **Pruebas unitarias** automatizadas con JUnit
* 🚨 **Manejo global de excepciones** con `@ControllerAdvice`, sin pantallas de error no controladas
* 🖥️ **Despliegue local** sobre una Máquina Virtual accesible desde la red del centro

* * *

## 🏗️ Arquitectura del proyecto

El proyecto sigue una arquitectura por capas (MVC) con separación clara de responsabilidades:

    ┌─────────────────────────────────────────┐
    │        VISTAS (Thymeleaf + Bootstrap)   │  ← Presentación
    │        + JavaScript Vanilla (TareaUI)   │
    ├─────────────────────────────────────────┤
    │              CONTROLLERS                │  ← Peticiones web
    │   RetoController / TareaController      │
    │   GlobalExceptionHandler                │
    ├─────────────────────────────────────────┤
    │              SERVICE LAYER              │  ← Lógica de negocio
    │   RetoService / TareaService            │
    │   (métodos de escritura @Transactional) │
    ├─────────────────────────────────────────┤
    │            REPOSITORY LAYER             │  ← Acceso a datos
    │   Interfaces Spring Data JPA            │
    ├─────────────────────────────────────────┤
    │              MODEL LAYER                │  ← Entidades
    │   Usuario / Reto / Tarea / Seguimiento  │
    ├─────────────────────────────────────────┤
    │        BASE DE DATOS (MySQL/PostgreSQL) │  ← Persistencia
    └─────────────────────────────────────────┘

La capa de servicio centraliza las transacciones, garantizando la integridad de los datos en operaciones que afectan a varias entidades (crear tarea, cambiar estado, añadir nota).

* * *

## 🛠️ Stack tecnológico

| Categoría | Tecnología | Versión |
| --- | --- | --- |
| Lenguaje | Java | 17+ *(ajustar a la versión usada)* |
| Framework | Spring Boot | 3.x |
| Build | Apache Maven | 3.x |
| Persistencia | Spring Data JPA (Hibernate) | —   |
| Seguridad | Spring Security | —   |
| Motor de plantillas | Thymeleaf | —   |
| Base de datos | MySQL / PostgreSQL | —   |
| Contenedores (opcional) | Docker | —   |
| UI  | Bootstrap | 5.x |
| Cliente | JavaScript Vanilla (ES6+) | —   |
| Testing | JUnit Jupiter | 5.x |
| IDE | Spring Tool Suite · Visual Studio Code | —   |

* * *

## 🗂️ Modelo de datos

Las principales entidades del dominio son:

    Usuario
    ├── id, nombre, username, password, rol
    │
    Reto
    ├── id, titulo, descripcion, fechas
    └── Tarea[]
        ├── id, titulo, descripcion
        ├── estado              (enum EstadoTarea)
        ├── usuarioResponsable  (→ Usuario)
        └── Seguimiento[]
            └── id, nota, fecha, autor (→ Usuario)

Enumerados definidos: `EstadoTarea` (PENDIENTE · EN_CURSO · BLOQUEADO · FINALIZADO)

* * *

## 📁 Estructura del proyecto

    reto3/
    ├── src/main/java/com/zabalburu/reto3/
    │   ├── config/
    │   │   ├── SecurityConfig.java          # Autenticación y permisos por rol
    │   │   └── DataInitializer.java         # Precarga de usuarios y datos de prueba
    │   ├── controller/
    │   │   ├── RetoController.java
    │   │   ├── TareaController.java
    │   │   └── GlobalExceptionHandler.java  # @ControllerAdvice
    │   ├── model/
    │   │   ├── Usuario.java
    │   │   ├── Reto.java
    │   │   ├── Tarea.java
    │   │   ├── Seguimiento.java
    │   │   └── EstadoTarea.java
    │   ├── repository/
    │   │   ├── UsuarioRepository.java
    │   │   ├── RetoRepository.java
    │   │   ├── TareaRepository.java         # findByEstado, findByUsuarioResponsable...
    │   │   └── SeguimientoRepository.java
    │   └── service/
    │       ├── RetoService.java
    │       └── TareaService.java
    ├── src/main/resources/
    │   ├── templates/                       # Vistas Thymeleaf (tablero Kanban, modales...)
    │   ├── static/
    │   │   ├── js/                          # JavaScript Vanilla (clase TareaUI)
    │   │   └── css/
    │   └── application.properties
    ├── src/test/java/com/zabalburu/reto3/
    │   └── service/TareaServiceTest.java
    ├── pom.xml
    ├── CONTRIBUTING.md
    └── README.md

* * *

## 🚀 Instalación y ejecución

### Prerrequisitos

* Java 17+
* Apache Maven 3.x
* MySQL o PostgreSQL (o Docker para levantar la base de datos en un contenedor)

### Clonar el repositorio

    git clone https://github.com/tu-usuario/tu-repositorio.git
    cd tu-repositorio

### Configurar la base de datos

Edita `src/main/resources/application.properties` con los datos de conexión (usa variables de entorno o un `.env`, nunca subas credenciales al repositorio):

    spring.datasource.url=jdbc:mysql://localhost:3306/reto3
    spring.datasource.username=${DB_USER}
    spring.datasource.password=${DB_PASSWORD}

*(Opcional)* Levantar la base de datos con Docker:

    docker run -d --name reto3-db -e MYSQL_ROOT_PASSWORD=<tu-password> -e MYSQL_DATABASE=reto3 -p 3306:3306 mysql:8

### Compilar y empaquetar

    mvn clean package

Genera el JAR ejecutable en `/target/`.

### Ejecutar

    java -jar target/reto3-0.0.1-SNAPSHOT.jar

La aplicación estará disponible en `http://localhost:8080`.

### 👤 Usuarios precargados de prueba

| Usuario | Rol | Contraseña |
| --- | --- | --- |
| `[usuario1]` | `[rol]` | `[contraseña]` |
| `[usuario2]` | `[rol]` | `[contraseña]` |

> ⚠️ Rellenar con los usuarios definidos en `DataInitializer.java`. Solo para entorno de pruebas.

* * *

## 🖥️ Despliegue en Máquina Virtual local

1. Crear una MV (Linux o Windows Server) en VirtualBox o VMware.
2. Configurar la interfaz de red en modo **Puente (Bridge)** para obtener una IP visible en la red del centro.
3. Habilitar acceso remoto por **SSH** y transferir el JAR con **SCP/SFTP**:
  
      scp target/reto3-0.0.1-SNAPSHOT.jar usuario@IP_DE_LA_MV:/opt/reto3/
  
4. En la MV, instalar Java y la base de datos (o su contenedor Docker) y ejecutar:
  
      java -jar /opt/reto3/reto3-0.0.1-SNAPSHOT.jar
  
5. Verificar el acceso desde los equipos de DAW y ASIR en `http://IP_DE_LA_MV:8080`.

La topología de red (1 router, 1 switch, 1 servidor y 2 clientes) se ha diseñado y verificado con **Cisco Packet Tracer**.

* * *

## 👥 Roles y funcionalidades

### 🟢 Alumno / Miembro del equipo

| Funcionalidad | Descripción |
| --- | --- |
| Login | Acceso con usuario y contraseña |
| Tablero de retos | Visualización de las tareas por estado (Kanban) |
| Crear / editar tareas | Alta y edición mediante ventanas modales |
| Cambio de estado | Cambio visual e inmediato con JavaScript |
| Notas de seguimiento | Registro y consulta del historial de cada tarea |

### 🔵 Administrador / Docente *(propuesto)*

| Funcionalidad | Descripción |
| --- | --- |
| Vista global | Consulta de los proyectos de todos los equipos sin necesidad de enlaces externos |
| Gestión de usuarios | Alta y administración de usuarios y roles |
| Seguimiento del proceso | Revisión de notas y evolución de las tareas |

> Ajustar esta tabla a los roles finalmente implementados en `SecurityConfig.java`.

* * *

## 🧪 Testing

Las pruebas unitarias se ejecutan con JUnit:

    mvn test

Cubren principalmente la lógica transaccional de los servicios (`TareaServiceTest`).

* * *

## ✅ Buenas prácticas aplicadas

* **Arquitectura por capas**: Controller → Service → Repository → Model
* **Spring Data JPA**: consultas por sintaxis derivada (`findByEstado`, `findByUsuarioResponsable`)
* **Transacciones explícitas**: `@Transactional` en todos los métodos de servicio que modifican datos
* **Spring Security**: permisos mínimos según el rol y contraseñas nunca almacenadas en texto plano
* **Gestión global de errores**: `@ControllerAdvice` para una buena experiencia de usuario
* **Enumerados de dominio**: tipado fuerte para los estados de las tareas
* **Código cliente orientado a objetos**: clases JavaScript (`TareaUI`) y manipulación directa del DOM
* **Gitflow adaptado**: ramas `main` / `develop` / `feature-*` con PRs obligatorios
* **Commits semánticos**: `[feat]`, `[fix]`, `[refactor]`, `[docs]`...
* **`.gitignore` configurado**: sin archivos de build, temporales ni credenciales

Consulta las normas completas de colaboración en [CONTRIBUTING.md](CONTRIBUTING.md).

* * *

## 🗓️ Mejoras previstas (ámbito pedagógico)

* **Diario de aprendizaje**: al finalizar una tarea, campo de reflexión (¿qué problemas surgieron?, ¿cómo se resolvieron?, ¿qué se ha aprendido?)
* **Evaluación paritaria**: otro integrante del equipo valida la tarea antes de cerrarla
* **Métricas de reparto equitativo**: gráfico con el porcentaje de tareas asignadas y completadas por miembro

* * *

## 👨‍💻 Equipo

Proyecto desarrollado por **Equipo #1** (Aaron, David, Irati, Inez) — DAW1, Zabalburu.
