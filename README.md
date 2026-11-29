# TaskFlow

Full Stack Project Management Application.

## Technologies

* Java 21
* Spring Boot
* React
* PostgreSQL
* Git and GitHub

## Description

TaskFlow is a web application designed to
manage projects, tasks, users and teams.



\## Backend



API REST para gestionar tareas, construida con Java 21 y Spring Boot.

Utiliza PostgreSQL para guardar los datos.



\### Requisitos



\- JDK 21

\- PostgreSQL en ejecución

\- Una base de datos llamada `taskflow`



\### Configuración



El backend espera estas variables de entorno:



\- `DB\_USERNAME`: usuario de PostgreSQL.

\- `DB\_PASSWORD`: contraseña del usuario.



La conexión está configurada para `localhost:5432/taskflow`.

Estas variables pueden configurarse en la ejecución de IntelliJ.

No incluyas contraseñas reales en este archivo.



\### Ejecución



Abre la carpeta `Backend` en IntelliJ, configura el JDK 21 y las

variables de entorno, y ejecuta `BackendApplication`.



\### Endpoints de tareas



\- `GET /api/tasks`: consultar todas las tareas.

\- `GET /api/tasks/{id}`: consultar una tarea.

\- `POST /api/tasks`: crear una tarea.

\- `PUT /api/tasks/{id}`: actualizar su título.

\- `DELETE /api/tasks/{id}`: eliminarla.



Ejemplo de cuerpo JSON para POST y PUT:



```json

{

&#x20; "title": "Diseñar el tablero de TaskFlow"

}

