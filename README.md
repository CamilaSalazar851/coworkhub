# CoWorkHub

Aplicación para gestionar una red de coworking (Java 21, Spring Boot, MySQL y JavaScript).

## Base de datos (Docker)

    docker run -d --name coworkhub-mysql -e MYSQL_DATABASE=coworkhub -e MYSQL_USER=coworkhub -e MYSQL_PASSWORD=coworkhub -e MYSQL_ROOT_PASSWORD=root -p 3306:3306 -v coworkhub-datos:/var/lib/mysql mysql:8.4

## Ejecutar

    mvn spring-boot:run

Estado del servicio: http://localhost:8080/actuator/health

Variables de entorno opcionales: DB_URL, DB_USER, DB_PASSWORD.

## Usuarios de prueba

admin / admin123, recepcion / recep123, ana / ana123, luis / luis123

## Swagger

http://localhost:8080/doc/swagger-ui.html

## Roles

ADMIN: todo. RECEPTIONIST: miembros y reservas. MEMBER: solo sus reservas y su consumo.

Inicia sesion en POST /auth/login y usa el token en el boton Authorize de Swagger. Variable opcional: JWT_SECRET.

## Pruebas

    mvn test

Las pruebas de reglas de negocio no necesitan la base de datos.

## Frontend

Se sirve desde el mismo backend (HTML, CSS y JavaScript sin frameworks): http://localhost:8080/
