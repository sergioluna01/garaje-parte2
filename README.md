# Proyecto: Sistema de Gestión de Vehículos (GarageApp) Sergio Luna

## Descripción 
Este proyecto es una aplicación web sencilla para gestionar los vehículos registrados en un garaje que permite **listar, agregar, actualizar y eliminar** vehículos, aplicando ciertas **reglas de negocio** que validan la información antes de guardar o modificar los datos.

El sistema está hecho con **Jakarta EE**, **JSP**, **Servlets**, y **JDBC**, desplegado en **GlassFish** con conexión a una base de datos **MySQL**.

---

## Tecnologías utilizadas

- **Java SE 11+**
- **Jakarta EE 9**
- **GlassFish Server 6.x**
- **MySQL 8.0**
- **JDBC** para conexión a base de datos
- **JSP + JSTL** para vistas
- **Git & GitHub** para control de versiones

---

## Arquitectura del proyecto

El proyecto sigue una estructura **MVC (Modelo - Vista - Controlador)** dividida en tres capas principales:

```
src/
└── java/
    └── com/
        └── garage/
            ├── model/          # Entidades del sistema (Vehiculo)
            ├── persistence/    # Acceso a datos (VehiculoDAO)
            ├── facade/         # Reglas de negocio (VehiculoFacade)
            └── controller/     # Controlador web (VehiculoServlet)
web/
└── vehiculos.jsp               # Interfaz de usuario
```

**Descripción de cada capa:**

- **Model:** contiene las clases que representan los objetos de la base de datos.  
- **DAO:** maneja todas las consultas SQL y operaciones CRUD.  
- **Facade:** aplica las reglas de negocio antes de usar el DAO.  
- **Controller:** recibe las solicitudes del usuario y redirige a la vista correcta.  
- **View (JSP):** muestra la información en tablas y formularios simples.

## Cómo ejecutar el sistema

1. Abrir el proyecto en **NetBeans**.  
2. Configurar el **pool de conexión en GlassFish**:
   - Nombre del recurso: `jdbc/garageDB`
   - Nombre del pool: `MySQLGaragePool`
   - Base de datos: `garaje`
3. Desplegar el proyecto en el servidor GlassFish.
4. Abrir el navegador en: `http://localhost:8080/VehicleApp2/vehiculos`
5. Desde allí podemos:
   - Agregar vehículos.  
   - Actualizarlos o eliminarlos.  
   - Ver los registros ya existentes.

## Convenciones de nombres

- Clases → `Vehiculo`, `VehiculoDAO`, `VehiculoFacade`, `VehiculoServlet`  
- Métodos → en **camelCase** (`listarVehiculos()`, `buscarPorId()`, etc.)  
- Atributos → en minúsculas (`marca`, `modelo`, `color`)  
- Ramas de Git → `feature/nueva_funcionalidad`, `bugfix/correccion`, `docs/documentacion`


## Estructura de branches en Git

El desarrollo se organizó en las siguientes ramas temáticas:

|             Branch          |                   Descripción                   |
|-----------------------------|-------------------------------------------------|
| `main`                      | Versión final integrada y lista para producción |
| `feature/modelo_vehiculo`   | Implementación de la clase modelo Vehiculo      |
| `feature/dao_crud`          | Capa de acceso a datos (VehiculoDAO)            |
| `feature/facade_reglas`     | Lógica de negocio y validaciones                |
| `feature/controlador_web`   | Servlet para manejo de peticiones HTTP          |
| `feature/migracion_jakarta` | Migración de javax a Jakarta EE 9               |
| `feature/vistas_jsp`        | Interfaces de usuario (JSP)                     | 
| `bugfix/conexion_bd`        | Corrección de configuración del DataSource      |
| `docs/readme_final`         | Documentación completa del proyecto             |

## Uso de Git y ramas

Durante el desarrollo se usó Git y GitHub para el control de versiones.  
Cada parte nueva del código se hizo en una **rama separada** siguiendo la convención solicitada por el docente:

- `feature/`--- nuevas funcionalidades
- `bugfix/` --- corrección de errores  
- `docs/` ----- documentación

Cada commit incluye un mensaje descriptivo que explica los cambios realizados.
Finalmente, todas las ramas fueron integradas en `main` que contiene la versión final del proyecto.

## Reglas de negocio implementadas

Cada regla está **documentada como comentario** dentro de la clase `VehiculoFacade`, justo en los métodos donde se aplican.  

|                 Regla                   |                  Descripción                             |                     Qué pasa si se viola                         |
|-----------------------------------------|----------------------------------------------------------|------------------------------------------------------------------|
| **Propietario con mínimo 5 caracteres** | El nombre del propietario no puede ser muy corto.        | Muestra error: "El propietario debe tener al menos 5 caracteres."|
| **Marca con mínimo 3 caracteres**       | Evita registros con marcas inválidas.                    | Lanza error de negocio.                                          |
| **Modelo con mínimo 3 caracteres**      | Controla que el modelo tenga un valor válido.            | Se bloquea el registro.                                          |
| **Placa con mínimo 3 caracteres**       | Evita placas incompletas.                                | Muestra mensaje de error.                                        |
| **Color permitido**                     | Solo se aceptan "Rojo, Blanco, Negro, Azul o Gris".      | Muestra mensaje: "Color no permitido."                           |
| **Antigüedad máxima: 20 años**          | No se permiten vehículos demasiado antiguos.             | Muestra error "El vehículo tiene más de 20 años de antigüedad."  |
| **Placa duplicada**                     | No se puede registrar un vehículo con la misma placa.    | Muestra mensaje: "La placa ya existe en el sistema."             |
| **Eliminar vehículo de Administrador**  | No se puede borrar si el propietario es "Administrador". | Lanza error de negocio.                                          |
| **Notificación especial "Ferrari"**     | Si se registra un Ferrari, imprime alerta en consola.    | Solo muestra advertencia, no impide el registro.                 |

---

## Reglas de negocio test manuales

A continuación **casos de prueba manuales** que se usaron para validar las reglas:

### Caso 1: Propietario con menos de 5 caracteres
```
DADO que ingreso un vehículo con propietario "Ana"
CUANDO intento guardar el registro
ENTONCES el sistema debe mostrar error: "El propietario debe tener al menos 5 caracteres"
Y el vehículo no se registra en la base de datos
```

### Caso 2: Marca con menos de 3 caracteres
```
DADO que ingreso un vehículo con marca "AB"
CUANDO intento guardar el registro
ENTONCES el sistema debe mostrar error: "La marca debe tener al menos 3 caracteres"
Y el vehículo no se registra en la base de datos
```

### Caso 3: Modelo con menos de 3 caracteres
```
DADO que ingreso un vehículo con modelo "20"
CUANDO intento guardar el registro
ENTONCES el sistema debe mostrar error: "El modelo debe tener al menos 3 caracteres"
Y el vehículo no se registra en la base de datos
```
### Caso 4: Placa con menos de 3 caracteres
```
DADO que ingreso un vehículo con placa "AB"
CUANDO intento guardar el registro
ENTONCES el sistema debe mostrar error: "La placa debe tener al menos 3 caracteres"
Y el vehículo no se registra en la base de datos
```
### Caso 5: Color no permitido
```
DADO que ingreso un vehículo con color "Verde"
CUANDO intento guardar el registro
ENTONCES el sistema debe mostrar error: "Color no permitido. Solo: Rojo, Blanco, Negro, Azul o Gris"
Y el vehículo no se registra en la base de datos
```
### Caso 6: Modelo demasiado antiguo
```
DADO que ingreso un vehículo con modelo "1995"
CUANDO intento guardar el registro
ENTONCES el sistema debe mostrar error: "El vehículo tiene más de 20 años de antigüedad"
Y el vehículo no se registra en la base de datos
```

### Caso 7: Placa duplicada
```
DADO que existe un vehículo con placa "EXISTE123" en la base de datos
CUANDO intento registrar otro vehículo con la misma placa "EXISTE123"
ENTONCES el sistema debe mostrar error: "La placa ya existe en el sistema"
Y el nuevo vehículo no se registra en la base de datos
```

### Caso 8: Eliminar vehículo del Administrador
```
DADO que existe un vehículo con propietario "Administrador"
CUANDO intento eliminar ese vehículo
ENTONCES el sistema debe mostrar error: "No se puede eliminar un vehículo del Administrador"
Y el vehículo permanece en la base de datos
```
### Caso 9: Notificación especial para Ferrari
```
DADO que ingreso un vehículo con marca "Ferrari"
CUANDO guardo el registro exitosamente
ENTONCES el sistema debe registrar el vehículo normalmente
Y debe aparecer en consola el mensaje: "¡Atención! Se ha registrado un Ferrari"

```
## Diagrama UML



## Documentación en código

- Todas las clases (`Vehiculo`, `VehiculoDAO`, `VehiculoFacade`, `VehiculoServlet`) tienen comentarios de clase y de método.  
- Las reglas están documentadas dentro de `VehiculoFacade` en los métodos correspondientes.  .
<img width="2887" height="2765" alt="diagrama uml garage 2" src="https://github.com/user-attachments/assets/85c82391-61f7-4b12-993f-0d9ff5816a89" />

## Autor
**Sergio Luna**  
Estudiante de Tecnologia en Desarrollo de Sistemas Informaticos
UTS – 2025
