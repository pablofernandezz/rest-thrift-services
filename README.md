# ws-app

## Installing the development environment

- [Instructions for Unix-like operating systems (spanish)] (https://github.com/udc-fic-isd/isd-entorno/blob/main/LEEME_UNIX.md).
- [Instructions for Windows (spanish)] (https://github.com/udc-fic-isd/isd-entorno/blob/main/LEEME_WINDOWS.md).

## Initializing the database and building the project

	mvn sql:execute install

## Running the project

It requires the database server to be running.

### Running the service with Maven/Jetty

	cd ws-app-service
	mvn jetty:run

### Running the service with Tomcat

- Copy the `.war` file (`ws-app-service/target/ws-app-service.war`)
  to Tomcat's `webapps` directory.

- Start Tomcat:

      cd <TOMCAT_HOME>/bin
      startup.sh

- Shutdown Tomcat:

      shutdown.sh

### Running the client application

Configure `ws-app-client/src/main/resources/ConfigurationParameters.properties`
to specify the client implementation (REST or Thrift) to be used and
the port number of the web server in the `endpointAddress` property
(9090 for Jetty, 8080 for Tomcat)

	cd ws-app-client

- Execute the client 

      mvn exec:java -Dexec.mainClass="..." -Dexec.args="..."

# Corrección en Mensaje de Commit

Se ha identificado un error en el formato del mensaje de un commit reciente. Este documento sirve para registrar el problema y la solución correcta.

## Detalle del Error

* **ID del Commit:** 1a398a7d88b2f196d92edccdad3c2a8ef3dec180
* **Mensaje Incorrecto:** [FUNC] Corrección AppServiceTest y FechaDeRespuestaExpiradaException.
* **Problema:** El prefijo del mensaje ([FUNC]) es incorrecto y no sigue el estándar establecido.

## Formato Correcto

El formato requerido para los mensajes de commit en este proyecto es:

[FUNC-X] Descripción breve del cambio

**Cómo debería haber sido el mensaje:**

[FUNC-1] Corrección AppServiceTest y FechaDeRespuestaExpiradaException.

## Detalle del Error 2

* **ID del Commit:** 8e314150fd81225a6a7f76c25b5ace829b49d1ea
* **Mensaje Incorrecto:** [F4] Corrección creación RespuestasServlet y funcionalidad Responder
* **Problema:** El prefijo del mensaje ([F4]) es incorrecto y no sigue el estándar establecido.

## Formato Correcto 2

El formato requerido para los mensajes de commit en este proyecto es:

[FUNC-X] Descripción breve del cambio

**Cómo debería haber sido el mensaje:**

[FUNC-4] Corrección creación RespuestasServlet y funcionalidad Responder

## Detalle del Error 3

* **ID del Commit:** 5fe883659c53d33f6930d0ba8c1f2afff65943c1
* **Mensaje Incorrecto:** Merge branch 'master' of github.com:GEI-ISD-614G010232526/isd-005
* **Problema:** El mensaje es incorrecto y no sigue el estándar establecido.

## Formato Correcto 3

El formato requerido para los mensajes de commit en este proyecto es:

[VARIOS] Descripción breve del cambio

**Cómo debería haber sido el mensaje:**

[VARIOS] Fusión de cambios de la rama master