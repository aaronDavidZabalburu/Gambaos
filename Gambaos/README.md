# ⚙️ Gambaos · Documentación Técnica (Backend)

Este documento contiene la información técnica exclusiva del proyecto Spring Boot. Está dirigido al equipo de desarrollo (DAW) para comprender las decisiones de arquitectura, configuración y ejecución del código fuente.

---

## 🛠️ Entorno de Desarrollo y Requisitos

Para trabajar en este proyecto necesitas:

* **Java:** JDK 17 o superior (necesario para el uso de `records`).
* **Maven:** 3.8+ (o utilizar el Wrapper `mvnw` incluido).
* **Docker:** Docker Desktop o Docker Engine para levantar la persistencia.
* **IDE Recomendado:** Spring Tool Suite (STS) con el *Spring Boot Extension Pack*.

---

## 🚀 Cómo empezar (Guía de ejecución local)

### 1. Levantar la Base de Datos

El proyecto no utiliza una base de datos local instalada en tu sistema operativo. Dependemos de Docker para garantizar que todo el equipo trabaja con la misma versión de MySQL.

Abre una terminal en la raíz del proyecto y ejecuta:

```bash
docker-compose up -d
```

*Esto levantará un contenedor llamado `mysql-db` exponiendo el puerto `3306`.*

### 2. Configuración de Perfiles (Profiles)

El proyecto utiliza perfiles de Spring Boot para no mezclar credenciales de desarrollo con las de producción.

* **`application.yml`**: Define la configuración base y el perfil activo por defecto.
* **`application-dev.yml`**: Apunta al `localhost:3306` (tu Docker) y tiene la propiedad `spring.jpa.hibernate.ddl-auto=update` para crear/actualizar las tablas automáticamente mientras programas.
* **`application-prod.yml`**: Contiene las variables para desplegar en la Máquina Virtual. Usa `ddl-auto=validate` por seguridad.

### 3. Ejecutar la Aplicación

Desde tu IDE, simplemente ejecuta la clase `GambaosApplication.java`.
Por terminal, puedes usar Maven forzando el perfil de desarrollo:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

La aplicación estará disponible en: `http://localhost:8080`

---

## 🏗️ Guía de Arquitectura de Código

Hemos implementado patrones avanzados para cumplir con los requisitos de 2º de DAW. Si vas a crear una nueva entidad o controlador, ten en cuenta estas reglas:

### 1. La Clave Compuesta (`SolucionId`)

La tabla intermedia `Solucion` usa una clave compuesta para garantizar el aislamiento *multitenant*.

* En Java, esto se modela creando la clase `SolucionId` dentro de `com.gambaos.domain.keys`.
* **¡Importante!** `SolucionId` debe estar anotada con `@Embeddable`, debe implementar la interfaz `Serializable` y debe tener sobreescritos los métodos `equals()` y `hashCode()`.
* En la clase `Solucion`, se inyecta usando `@EmbeddedId`.

### 2. Zero-State: El fin de `estado` en Tarea

La clase `Tarea` **no tiene ningún atributo de estado** (ni String, ni Enum). 
Para saber en qué columna del Kanban está una tarea, leemos su historial usando JPA. En `Tarea.java` encontrarás algo como:

```java
@OneToMany(mappedBy = "tarea", cascade = CascadeType.ALL)
@OrderBy("fechaEntrada DESC") // ordena el historial del más nuevo al más viejo
private List<Seguimiento> seguimientos;
```

*Para obtener el estado actual en el Service o Mapper, simplemente pedimos `tarea.getSeguimientos().get(0).getFase()`.*

### 3. Entidades Mutables vs DTOs Inmutables

**Prohibido devolver objetos de la carpeta `domain` a los Controllers.**

* **Capa `domain`**: Son clases `@Entity` tradicionales (mutables, con Getters/Setters y constructor vacío). Obligatorio para que el *Dirty Checking* de Hibernate funcione.
* **Capa `dto`**: Usamos `record` de Java 17. Son inmutables. Si un usuario envía un formulario para crear una tarea, el Controller recibe un `TareaCreacionDTO`. 
* **Capa `mapper`**: Es el único lugar donde se transforman DTOs a Entidades y viceversa. Mantiene nuestros Servicios (`@Service`) limpios y dedicados únicamente a la lógica de negocio.

### 4. Transaccionalidad (`@Transactional`)

Cualquier método en la carpeta `service` que modifique la base de datos (ej. mover una tarea, lo que implica actualizar la tarea y crear un nuevo seguimiento) debe estar anotado con `@Transactional`. 
*Si hay un error al crear la nota de bloqueo, el rollback automático deshará el movimiento de la tarea, garantizando la integridad referencial.*

---

## 📦 Comandos Útiles de Maven

| Acción         | Comando             | Descripción                                                                                                      |
|:-------------- |:------------------- |:---------------------------------------------------------------------------------------------------------------- |
| **Limpiar**    | `mvn clean`         | Borra la carpeta `/target` de compilaciones anteriores.                                                          |
| **Testear**    | `mvn test`          | Ejecuta las pruebas unitarias de JUnit con la base de datos en memoria H2.                                       |
| **Empaquetar** | `mvn clean package` | Compila y genera el archivo `.jar` ejecutable para la Máquina Virtual. Ignora los tests añadiendo `-DskipTests`. |

### 🛡️ Autenticación y Autorización (OAuth2 / OIDC)

La seguridad se ha delegado en el proveedor de identidad de Google para restringir el acceso exclusivamente a cuentas de la institución.

- **Flujo de Acceso**: Autenticación mediante el protocolo OAuth 2.0 / OpenID Connect.
- **Aprovisionamiento Just-In-Time (JIT)**: El servicio `CustomOAuth2UserService` intercepta el token devuelto por Google al iniciar sesión. Si el usuario no existe en la base de datos MySQL, se registra automáticamente leyendo su correo y nombre.
- **Seguridad de Datos**: Se eliminan las contraseñas locales en favor de tokens JWT/OIDC gestionados externamente.
- **Validación de Dominio y Roles**: Se verifica que la cuenta pertenezca al dominio corporativo (`@zabalburu.org`) y se asigna el rol (`PROFESOR` o `ALUMNO`) según las reglas de negocio establecidas.
