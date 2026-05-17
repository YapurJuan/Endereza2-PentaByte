# Endereza2-PentaByte BackEnd

## Dependencias
### Spring Web
Herramienta necesaria para construir la API REST
### Spring Data JPA
Manejo de persistencia de datos. Permite conectar a la BDD y realizar operaciones
sin tener que escribir las consultas a mano
### MySQL Driver
"Traductor" que permite a Java comunicarse con MySQL
### Lombok
Ahorra escribir lineas de código repetitivas (como getters, setter y constructores).
Se agrega la anotación @Data arriba del nombre de la clase para Lombok lo detecte
### Spring Boot DevTools
Herramienta para que el servidor se reinicie automáticamente cada vez que
se guarda un cambio en el código
### Spring Boot Starter Security
### JJWT (Java JWT)
Libreria para fabricar, firmar y leer tokens.

## Repositorios (carpeta repository)
Los repository sirven como "puente" entre la app y la bdd.
Maneja el CRUD sin necesidad de escribir las consultas a mano

