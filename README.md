# ProyectoMPOO

Sistema de mensajería desarrollado en Java 25, con almacenamiento en memoria, consola interactiva y API REST mediante Spring Boot.

## Requisitos

- JDK 25.
- Maven 3.9 o posterior.
- Para ejecutar los ejemplos HTTP desde VS Code: extensión REST Client (opcional).

Comprueba las versiones desde PowerShell:

```powershell
java -version
mvn -version
```

La versión activa de Java debe ser 25 para compilar y ejecutar la configuración oficial del proyecto.

## Compilación y pruebas automatizadas

Desde la carpeta raíz del repositorio:

```powershell
mvn clean compile
```

Para compilar y ejecutar las pruebas JUnit:

```powershell
mvn clean test
```

Para ejecutar el ciclo de verificación de Maven, que incluye pruebas y empaquetado:

```powershell
mvn clean verify
```

Un resultado correcto termina con `BUILD SUCCESS`. Maven muestra el número de pruebas ejecutadas y cualquier fallo; un fallo en pruebas produce `BUILD FAILURE`.

El proyecto está configurado para Java 25 en `pom.xml`. Si temporalmente solo tienes JDK 21, puedes comprobar compilación y pruebas con:

```powershell
mvn "-Djava.version=21" clean verify
```

Este override solo sirve para una verificación local con Java 21; no confirma compatibilidad con Java 25 ni reemplaza la compilación oficial.

## Ejecutar la consola interactiva

La consola interactiva permite utilizar las funciones principales del sistema mediante un menú en terminal.

Primero genera el JAR:

```powershell
mvn clean verify
```

Después ejecuta:

```powershell
java -jar target\mensajeria-1.0.0.jar --consola
```

El menú permite:

1. Registrar usuarios.
2. Listar usuarios.
3. Agregar contactos.
4. Listar contactos de un usuario.
5. Crear chats individuales.
6. Crear grupos.
7. Listar chats de un usuario.
8. Enviar mensajes de texto.
9. Consultar mensajes visibles de un chat.
0. Salir.

Para terminar la ejecución, selecciona la opción `0`.

La consola utiliza repositorios en memoria. Sus datos son independientes de los utilizados por la API REST.

## Demostración automática de consola

El proyecto también conserva `ConsolaDemostracion`, que ejecuta un flujo de ejemplo sin interacción del usuario.

Desde la raíz, compila las clases principales y ejecuta:

```powershell
mvn clean compile
java -cp target\classes com.mpoo.mensajeria.ConsolaDemostracion
```

La demostración crea usuarios, un contacto, un chat individual y un grupo; envía mensajes y muestra un resumen. Utiliza repositorios en memoria y termina al completar el flujo.

### Ejecutar los ejecutores manuales de `src/test/java`

Los ejecutores `PruebaUsuarioContacto`, `PruebaChatMensajeria` y `PruebaIntegracionMensajeria` tienen su propio `main`. Maven los compila, pero no los ejecuta como pruebas JUnit.

Para lanzar los tres desde `EjecutorGeneralPruebas`:

```powershell
mvn test-compile
java -cp "target\test-classes;target\classes" com.mpoo.mensajeria.EjecutorGeneralPruebas
```

Si una comprobación falla, el ejecutor lanza un error y el proceso termina con una excepción; si todas pasan, imprime mensajes `CORRECTO` y `TODAS LAS PRUEBAS ... PASARON`.

## Ejecutar la API REST

La aplicación también puede ejecutarse como servidor HTTP.

### Con Maven

Inicia el servidor desde la raíz:

```powershell
mvn spring-boot:run
```

Por defecto escucha en `http://localhost:8080`.

Para cambiar el puerto en PowerShell:

```powershell
$env:SERVER_PORT = "8081"
mvn spring-boot:run
```

En otra terminal, comprueba que responde:

```powershell
curl.exe -i http://localhost:8080/api/usuarios
```

Debe responder `HTTP/1.1 200` y un arreglo JSON (vacío al iniciar). También puedes ejecutar la secuencia de solicitudes de [`docs/pruebas/pruebas.http`](docs/pruebas/pruebas.http) con REST Client en VS Code. Inicia la aplicación antes de enviar las solicitudes.

Para repetir esa secuencia desde cero, detén y vuelve a iniciar la aplicación: los datos se guardan en memoria y los IDs de ejemplo empiezan nuevamente en 1.

### Ejecutar el JAR empaquetado

El comando `mvn clean verify` genera `target\mensajeria-1.0.0.jar`.

Para iniciar la API REST directamente con el JAR:

```powershell
java -jar target\mensajeria-1.0.0.jar
```

Para usar otro puerto:

```powershell
$env:SERVER_PORT = "8081"
java -jar target\mensajeria-1.0.0.jar
```

## Modos de ejecución

El mismo JAR permite iniciar dos modos independientes:

| Modo | Comando |
| --- | --- |
| Consola interactiva | `java -jar target\mensajeria-1.0.0.jar --consola` |
| API REST | `java -jar target\mensajeria-1.0.0.jar` |

Los dos modos utilizan repositorios en memoria independientes. Los usuarios y mensajes registrados en uno no se comparten con el otro.

## Endpoints principales

| Método | Ruta | Acción |
| --- | --- | --- |
| `POST` | `/api/usuarios` | Registrar usuario |
| `GET` | `/api/usuarios` | Listar usuarios |
| `GET` | `/api/usuarios/{idUsuario}` | Consultar usuario |
| `GET` / `POST` | `/api/usuarios/{idPropietario}/contactos` | Listar y agregar contactos |
| `GET` | `/api/usuarios/{idPropietario}/contactos/{idContacto}` | Consultar contacto |
| `PUT` / `DELETE` | `/api/usuarios/{idPropietario}/contactos/{idContacto}` | Editar y eliminar contacto |
| `POST` / `DELETE` | `/api/usuarios/{idPropietario}/contactos/{idContacto}/fijado` | Fijar y desfijar contacto |
| `POST` / `DELETE` | `/api/usuarios/{idPropietario}/contactos/{idContacto}/grupos` | Agregar y eliminar grupos de contacto |
| `POST` | `/api/chats/individual` | Crear chat individual |
| `POST` | `/api/chats/grupos` | Crear grupo |
| `GET` | `/api/chats/{idChat}?idUsuario={id}` | Consultar chat |
| `GET` | `/api/usuarios/{idUsuario}/chats` | Listar chats del usuario |
| `POST` | `/api/chats/{idChat}/mensajes` | Enviar mensaje de texto |
| `GET` | `/api/chats/{idChat}/mensajes?idUsuario={id}` | Listar mensajes visibles |
| `GET` | `/api/chats/{idChat}/mensajes/{idMensaje}?idUsuario={id}` | Consultar mensaje visible |
| `PATCH` | `/api/chats/{idChat}/mensajes/{idMensaje}/lectura` | Marcar mensaje como leído |
| `DELETE` | `/api/chats/{idChat}/mensajes/{idMensaje}?idUsuario={id}` | Ocultar mensaje para usuario |
| `POST` / `DELETE` | `/api/chats/{idChat}/participantes` | Agregar o eliminar participante (requiere administrador) |
| `POST` | `/api/chats/{idChat}/administradores` | Promover administrador |

Las operaciones que reciben datos usan JSON. Las solicitudes inválidas responden con un objeto `codigo` y `mensaje`; consulta los códigos HTTP y respuestas en la respuesta del servidor.

## Docker (opcional)

La imagen compila con Maven y JDK 25 y ejecuta con JRE 25:

```powershell
docker build -t mensajeria .
docker run --rm -p 8080:8080 mensajeria
```

Comprueba el contenedor desde otra terminal con:

```powershell
curl.exe -i http://localhost:8080/api/usuarios
```

Los datos no son persistentes: al detener o reiniciar la aplicación se pierden.