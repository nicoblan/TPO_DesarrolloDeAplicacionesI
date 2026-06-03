# SubastasApp - Segunda Entrega (50%)

## 🚀 Circuito Prioritario Implementado
Registro → Login → Ver subastas activas → Ingresar a una subasta → Ver artículo actual → Realizar una puja → Confirmación en tiempo real (WS).

## 🛠️ Tecnologías
- **Backend:** Spring Boot 3.2, Kotlin, Spring Security + JWT, JPA/Hibernate, WebSockets (STOMP).
- **Frontend:** Android Studio, Kotlin, Jetpack Compose, Retrofit, OkHttp.
- **DB:** PostgreSQL.

## 📁 Estructura del Proyecto
- `/backend`: Código fuente del servidor.
- `/frontend`: Código fuente de la app móvil.
- `/backend/sql/init.sql`: Script de creación de base de datos y datos de prueba.

## ⚙️ Instrucciones de Ejecución
1. **Base de Datos:**
   - Crear una base de datos en PostgreSQL llamada `subastasdb`.
   - Ejecutar el script `backend/sql/init.sql`.
2. **Backend:**
   - Importar como proyecto Gradle.
   - Configurar `application.properties` con tus credenciales de Postgres.
   - Ejecutar `./gradlew bootRun`.
3. **Frontend:**
   - Abrir la carpeta `/frontend` en Android Studio.
   - Sincronizar Gradle.
   - Ejecutar en un emulador o dispositivo físico.

## ⚠️ Manejo de Errores
### Validaciones de Negocio
- **Pujas:** Si el monto es menor al 1% del valor base/última puja, el servidor retorna 400 Bad Request con el mensaje "La oferta mínima es $X". El frontend muestra este error en un Snackbar.
- **Autenticación:** Si el JWT expira, el interceptor de Retrofit captura el error 401 y redirige al Login.

### Conectividad
- **WebSockets:** Implementado con reconexión automática en caso de caída del servidor durante una subasta activa.
- **API:** Uso de bloques `try-catch` en los ViewModels para capturar `IOException` y mostrar una pantalla de "Sin conexión".

### Servidor
- **GlobalExceptionHandler:** El backend captura excepciones no controladas y retorna un JSON estructurado con el código de error y un mensaje amigable.
