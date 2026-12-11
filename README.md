# CoWorkHub

Aplicacion web para gestionar una red de coworking: miembros, salas, planes de membresia y reservas. Evita reservas duplicadas, controla las horas que consume cada miembro, aplica una regla uniforme de cobro por cancelacion y limita cada rol a lo que le corresponde.

## Integrantes

Camila Salazar (trabajo individual)

## Tecnologias

Java 21, Spring Boot 4.1, Spring Security con JWT, Spring Data JPA, MySQL 8, Maven, springdoc (Swagger UI), JUnit y Mockito. Frontend con HTML, CSS y JavaScript sin frameworks.

## Requisitos previos

JDK 21, Maven 3.9 o superior (o IntelliJ), y MySQL 8 instalado o Docker.

## Instrucciones de instalacion

    git clone https://github.com/CamilaSalazar851/coworkhub.git
    cd coworkhub

## Preparar MySQL

Opcion A, MySQL instalado: crea la base `coworkhub` y un usuario `coworkhub` con clave `coworkhub` y permisos sobre ella.

Opcion B, Docker:

    docker run -d --name coworkhub-mysql -e MYSQL_DATABASE=coworkhub -e MYSQL_USER=coworkhub -e MYSQL_PASSWORD=coworkhub -e MYSQL_ROOT_PASSWORD=root -p 3306:3306 -v coworkhub-datos:/var/lib/mysql mysql:8.4

Espera a que `docker logs coworkhub-mysql` muestre `ready for connections`. Los datos de prueba (`src/main/resources/import.sql`, copia en `migration.sql`) se cargan solos en cada arranque.

## Variables de entorno (opcionales)

| Variable | Valor por defecto |
|---|---|
| DB_URL | jdbc:mysql://localhost:3306/coworkhub?... |
| DB_USER | coworkhub |
| DB_PASSWORD | coworkhub |
| JWT_SECRET | clave de desarrollo (minimo 32 caracteres) |

## Ejecucion

Backend y frontend arrancan juntos:

    mvn spring-boot:run

- Frontend: http://localhost:8080/
- Estado del servicio: http://localhost:8080/actuator/health
- Swagger UI: http://localhost:8080/doc/swagger-ui.html

Pruebas: `mvn test`.

## Roles y usuarios de prueba

| Rol | Que puede hacer | Usuario |
|---|---|---|
| ADMIN | Todo; es el unico que crea, modifica o elimina catalogos | admin / admin123 |
| RECEPTIONIST | Gestiona miembros y todas las reservas | recepcion / recep123 |
| MEMBER | Consulta catalogos y disponibilidad; crea, ve y cancela solo sus reservas y ve su consumo | ana / ana123, luis / luis123 |

Inicia sesion en `POST /auth/login` y usa el token en el boton Authorize de Swagger.

## Pruebas de los endpoints

- Coleccion de Postman con los 14 escenarios: `postman/CoWorkHub.postman_collection.json` (ejecutar en orden, con la aplicacion recien arrancada).
- Escenario 13 (solicitudes simultaneas): `docs/concurrencia.sh`.
- Documentacion OpenAPI: `docs/openapi.json` (se genera con `docs/exportar-openapi.sh`).

## Evidencias de funcionamiento

Capturas en `docs/evidencias/`: Swagger UI, frontend, resultado de `mvn test` y ejecucion de la coleccion de Postman.
