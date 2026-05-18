# Endereza2-PentaByte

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
### Jakarta Bean Validation
Esta capa de validación actúa como una primera barrera de seguridad, garantizando que el Service y el Repository solo reciban datos válidos. (spring-boot-starter-validation)
## Repositorios (carpeta repository)
Los repository sirven como "puente" entre la app y la bdd.
Maneja el CRUD sin necesidad de escribir las consultas a mano


