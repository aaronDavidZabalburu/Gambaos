# 🗺️ ETHAZI · Gambaos (Reto 03)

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

---

## 📌 Descripción

**Gambaos** es una plataforma web multitenant desarrollada con **Spring Boot** y **Thymeleaf** para la gestión ágil de retos ETHAZI. Permite a los equipos de ciclo gestionar sus proyectos: dividirlos en tareas, repartir responsabilidades y detectar bloqueos a tiempo en espacios de trabajo aislados.

Cada reto se organiza en un tablero Kanban donde el estado de la tarea se calcula en tiempo real mediante un historial inmutable de seguimientos, eliminando estados estáticos y desincronizaciones. La aplicación está pensada para ser **testeada de forma colaborativa por el alumnado de DAW y ASIR**, tanto durante el desarrollo como en su despliegue en red local.

Para garantizar la paridad entre entornos de desarrollo y producción, la capa de persistencia (base de datos MySQL) se orquesta mediante contenedores Docker.

Proyecto desarrollado como reto formativo del ciclo DAW2 por **Equipo #1 (Aaron, David, Irati, Inez)**.

---

## ✨ Características principales

* 🔐 **Autenticación OAuth2 / OIDC**: Integración de Spring Security con Google Workspace (`@zabalburu.org`), aprovisionamiento automático de usuarios en el primer inicio de sesión (*Just-In-Time Provisioning*) y asignación dinamica de roles (`ALUMNO` y `PROFESOR`).
* 🏢 **Aislamiento Multitenant**: Modelo de base de datos que permite a múltiples equipos trabajar simultáneamente en el mismo reto general sin mezclar datos, utilizando claves compuestas.
* 🧩 **Asignación Granular de Tareas**: Separación lógica entre el creador de la tarea (autorización de borrado) y el responsable de ejecución (asignación visual en el Kanban).
* 🔄 **Trazabilidad Absoluta (Zero-State)**: El estado Kanban de las tareas no es estático; se deduce automáticamente consultando el registro más reciente en la bitácora de seguimiento, permitiendo medir cuellos de botella.
* 🛑 **Control de Bloqueos (Diario de Aprendizaje)**: El sistema fuerza el registro de notas técnicas explicativas cuando una tarea pasa a estado bloqueado o finalizado.
* 🛡️ **Seguridad de Datos (Patrón DTO y Mappers)**: Uso de Java `records` inmutables para la transferencia de datos y clases Mapper para aislar la lógica de transformación, protegiendo las entidades de base de datos.
* 🖱️ **Interactividad Frontend**: Cambio visual de estado de las tareas mediante JavaScript Vanilla sin recargar la página y diseño responsive con Bootstrap.
* 🐳 **Infraestructura Dockerizada y Perfiles**: Uso de Docker Compose para la base de datos y perfiles YAML (`dev` / `prod`) para separar configuraciones de desarrollo y despliegue.

---

## 🏗️ Arquitectura del proyecto

El proyecto sigue una arquitectura por capas (MVC) estricta, integrando el patrón DTO y Mappers para una separación total de responsabilidades:
    ┌─────────────────────────────────────────┐
    │        VISTAS (Thymeleaf + Bootstrap)   │  ← Presentación y Panel Kanban
    │        + JavaScript Vanilla (script.js) │
    ├─────────────────────────────────────────┤
    │              CONTROLLERS                │  ← Peticiones web (Reciben y envían DTOs)
    │   Reto/Tarea/Tablero Controller         │
    ├─────────────────────────────────────────┤
    │              SERVICE LAYER              │  ← Lógica de negocio (@Transactional)
    │   Valida reglas de negocio y permisos   │
    ├─────────────────────────────────────────┤
    │              MAPPER LAYER               │  ← Capa de Transformación
    │   Convierte: DTOs <───> Domain Entities │
    ├─────────────────────────────────────────┤
    │            REPOSITORY LAYER             │  ← Acceso a datos (Query Methods)
    │   Interfaces Spring Data JPA            │
    ├─────────────────────────────────────────┤
    │              DOMAIN LAYER               │  ← Entidades del dominio (Mutables)
    │   Equipo / Usuario / Reto / Solucion /  │
    │   Tarea / Fase / Seguimiento            │
    ├─────────────────────────────────────────┤
    │          INFRAESTRUCTURA (Docker)       │  ← Persistencia Aislada
    │        Contenedor MySQL Relacional      │
    └─────────────────────────────────────────┘

---

## 🛠️ Stack tecnológico

| Categoría                | Tecnología                                       |
| ------------------------ | ------------------------------------------------ |
| **Lenguaje**             | Java 17+ (Uso de `records` nativos)              |
| **Framework Base**       | Spring Boot 3.x                                  |
| **Build & Dependencias** | Apache Maven 3.x                                 |
| **Persistencia**         | Spring Data JPA (Hibernate)                      |
| **Seguridad**            | Spring Security (OAuth2 Client / OpenID Connect) |
| **Motor de plantillas**  | Thymeleaf                                        |
| **Base de datos**        | MySQL encapsulado en Docker                      |
| **Contenedorización**    | Docker Engine & Docker Compose                   |
| **UI**                   | Bootstrap 5.x                                    |
| **Cliente**              | JavaScript Vanilla (ES6+)                        |
| **Testing**              | JUnit Jupiter 5.x                                |

---

## 🗂️ Modelo de datos

El diseño relacional se compone de 7 entidades principales y 2 enumerados, optimizados para evitar redundancias y proteger el aislamiento de datos:

* **EQUIPO**: Agrupación del alumnado.
* **USUARIO**: Gestiona la autenticación. Vinculado a un equipo (nulo para el rol docente).
* **RETO**: Catálogo maestro de proyectos propuestos.
* **SOLUCION (Tabla Pivote N:N)**: Entidad que cruza Equipos y Retos mediante una clave primaria compuesta (`SolucionId`). Representa el espacio de trabajo único para un equipo en un reto concreto.
* **TAREA (Entidad Débil)**: Tarjetas del Kanban. Heredan la clave compuesta de la Solución. Registran al usuario creador y al usuario responsable.
* **FASE**: Catálogo maestro de columnas del tablero (Pendiente, En Proceso, Bloqueado, Finalizado).
* **SEGUIMIENTO**: Bitácora histórica que cruza Tareas y Fases. Es la fuente única de la verdad para conocer el estado actual y el tiempo transcurrido, albergando también las notas de bloqueo.
* **ENUMERADOS**: `RolUsuario` (ALUMNO/PROFESOR) y `PrioridadTarea` (BAJA/MEDIA/ALTA).

---

## 📁 Estructura del proyecto

El esqueleto de la aplicación aísla cada responsabilidad: las entidades en `domain`, el transporte de datos en `dto`, la traducción en `mapper` y las consultas automatizadas en `repository`.
gambaos/
├── src/main/java/com/gambaos/
│   ├── config/                          # Capa de Configuración Global
│   │   └── DataInitializer.java         # Semilla de Fases del Kanban
│   │
│   ├── security/                        # Capa de Seguridad OAuth2 / OIDC
│   │   ├── SecurityConfig.java          # Configuración de rutas y OAuth2 Login
│   │   └── CustomOAuth2UserService.java  # Sincronización JIT (Google -> MySQL)
│   │
│   ├── controller/                      # Capa de Controladores HTTP
│   │   ├── TableroController.java       # Recibe peticiones HTTP, responde con DTOs
│   │   ├── TareaController.java         
│   │   └── GlobalExceptionHandler.java  
│   │
│   ├── domain/                          # Capa de Dominio (Entidades @Entity)
│   │   ├── keys/                        
│   │   │   └── SolucionId.java          # Clave embebible (id_equipo + id_reto)
│   │   ├── enums/                       
│   │   │   ├── RolUsuario.java          
│   │   │   └── PrioridadTarea.java      
│   │   ├── Equipo.java                  
│   │   ├── Usuario.java                 
│   │   ├── Reto.java                    
│   │   ├── Solucion.java                
│   │   ├── Tarea.java                   
│   │   ├── Fase.java                    
│   │   └── Seguimiento.java             
│   │
│   ├── dto/                             # Data Transfer Objects (Records inmutables)
│   │   ├── request/                     # Datos que ENTRAN (desde JS / formularios)
│   │   │   ├── TareaCreacionDTO.java    
│   │   │   └── TareaMovimientoDTO.java  
│   │   └── response/                    # Datos que SALEN (hacia Thymeleaf / JS)
│   │       ├── TareaKanbanDTO.java      
│   │       └── UsuarioPublicoDTO.java   
│   │
│   ├── mapper/                          # Capa de Transformación (El puente)
│   │   ├── TareaMapper.java             # Traduce TareaCreacionDTO -> Tarea
│   │   └── UsuarioMapper.java           
│   │
│   ├── repository/                      # Capa de Acceso a Datos (@Repository)
│   │   ├── UsuarioRepository.java       # Vital para Spring Security
│   │   ├── SolucionRepository.java
│   │   ├── TareaRepository.java         # Uso de Query Methods
│   │   └── SeguimientoRepository.java   # Uso de Query Methods
│   │
│   └── service/                         # Capa de Lógica de Negocio
│       ├── AutorizacionService.java     
│       ├── TableroService.java          # Coordina Repositories y Mappers
│       └── TareaSeguimientoService.java 
│
├── src/main/resources/
│   ├── templates/                       # Vistas Thymeleaf (.html)
│   ├── static/                          
│   │   ├── css/
│   │   │   └── styles.css        
│   │   ├── js/
│   │   │   └── script.js          
│   │   └── img/
│   ├── application.yml                  # Configuración base (define el perfil activo)
│   ├── application-dev.yml              # Perfil DESARROLLO (credenciales locales y Google OAuth2)
│   └── application-prod.yml             # Perfil PRODUCCIÓN (credenciales MV y Google OAuth2)
│
├── docker-compose.yml                   # Orquestación del contenedor MySQL
├── src/test/java/                       
├── pom.xml                              
└── README.md

---

## 🚀 Instalación y ejecución

### Prerrequisitos

* Java 17+
* Apache Maven 3.x
* Docker y Docker Compose instalados en la máquina anfitriona.

### 1. Preparación de la Base de Datos (Docker Compose)

Clonar el repositorio. En la raíz del proyecto se encuentra el archivo `docker-compose.yml`. Mediante las herramientas de Docker, se orquesta el inicio del motor de base de datos MySQL en segundo plano, aislándolo del sistema operativo base y montando volúmenes para la persistencia de datos.

### 2. Configuración de Entornos (Perfiles YAML)

El proyecto utiliza archivos YAML para una configuración jerárquica y limpia. El archivo principal `application.yml` determina qué entorno se va a cargar mediante la propiedad `spring.profiles.active`:

* **Perfil `dev` (`application-dev.yml`)**: Diseñado para el desarrollo local. Se conecta al contenedor Docker local en el puerto 3306 y utiliza políticas de autogeneración de esquemas (ej. `update`).
* **Perfil `prod` (`application-prod.yml`)**: Destinado al despliegue en la Máquina Virtual.
* **Credenciales de Google OAuth2**: Los archivos `application-dev.yml` y `application-prod.yml` requieren la configuración de las credenciales de la consola de Google Cloud (`client-id` y `client-secret`) para permitir el flujo de autenticación corporativo.

### 3. Compilación y Despliegue

Mediante Maven, se compila el código fuente y se empaquetan los recursos estáticos y plantillas Thymeleaf en un único archivo JAR ejecutable. Al ejecutar este JAR, el servidor web Tomcat embebido levantará la aplicación, permitiendo el acceso a través del navegador web.

---

## 🖥️ Despliegue en Máquina Virtual local

El proyecto está diseñado para funcionar en un entorno de red real:

1. Creación de una Máquina Virtual (Linux/Windows Server) en VirtualBox/VMware.
2. Configuración de la interfaz de red en modo **Puente (Bridge)** para obtener una IP visible en la red del centro.
3. Transferencia del archivo JAR empaquetado y el archivo `docker-compose.yml` mediante SSH/SCP hacia la MV.
4. En la MV, se levanta el contenedor de la base de datos y posteriormente se ejecuta el servidor Java forzando el perfil de producción (`java -jar app.jar --spring.profiles.active=prod`).
5. Verificación de acceso por parte de los alumnos de DAW y ASIR desde sus respectivos equipos físicos atacando a la IP de la Máquina Virtual.

*(La topología de red ha sido simulada y validada en Cisco Packet Tracer)*.

---

## 👥 Roles y funcionalidades

El sistema basa su seguridad en dos roles claramente diferenciados:

**🟢 ALUMNO (Miembro del equipo)**

* Acceso exclusivo al espacio de trabajo (Solución) de su propio equipo.
* Creación de tareas y asignación de responsables (filtrado visual por avatar).
* Movimiento de tarjetas Kanban, con obligatoriedad de adjuntar una nota técnica si la tarea se mueve a las fases de Bloqueo o Finalizado.
* Eliminación de tareas restringida únicamente al usuario creador original de la misma.

**🔵 PROFESOR (Docente)**

* Visión panóptica: No pertenece a un equipo específico, pudiendo consultar los tableros de todas las Soluciones.
* Seguimiento de bloqueos y tiempos consumidos en cada fase leyendo el registro histórico.
* Permisos administrativos absolutos para modificar o eliminar tarjetas en cualquier equipo.

---

## 🧪 Testing

Las pruebas unitarias se ejecutan con JUnit y se enfocan en la integridad de los datos. Cubren principalmente la capa *Service* para garantizar que el historial de seguimientos se genera correctamente, que las reglas de borrado por creador se cumplen y que las transacciones de base de datos hacen "rollback" si falla una actualización múltiple.

---

## ✅ Buenas prácticas aplicadas

* **Gestión de Entornos (Profiles & YAML)**: Uso de `application.yml`, `application-dev.yml` y `application-prod.yml` para separar de forma segura las configuraciones.
* **Aislamiento de Infraestructura**: Uso de `docker-compose.yml` en la raíz del proyecto para documentar y estandarizar la creación de la base de datos.
* **Arquitectura Multitenant**: Separación lógica de datos de equipos evitando vulnerabilidades de acceso cruzado.
* **Single Source of Truth**: Eliminación de estados estáticos; el estado de la tarea nace exclusivamente de su bitácora de seguimiento.
* **Patrón DTO y Mapeo Centralizado**: Uso de Java *Records* y clases *Mapper* para desacoplar el modelo de base de datos de las interfaces de usuario. Esto respeta el Principio de Responsabilidad Única (SRP).
* **Query Methods de Spring Data JPA**: Explotación de la nomenclatura inteligente de Spring (`findBy...`) para autogenerar consultas SQL, evitando sentencias manuales.
* **Manejo Centralizado de Excepciones**: Uso de `@ControllerAdvice` para evitar fugas de trazas de error al usuario final.

---

## 👨‍💻 Equipo

Proyecto desarrollado por **Equipo #1** (Aaron, David, Irati, Inez) — DAW2, Zabalburu.


