## Sincronización Backend <-> Frontend (Android)

Este documento resume los endpoints públicos del backend, los DTOs esperados (request/response), reglas de validación y recomendaciones para integrar desde Android (Retrofit/Gson/Moshi). Entregar esto al equipo de frontend para mantener ambos lados sincronizados.

---

Base URL (ejemplo):

- `http://{HOST}:{PORT}/api`

---

## Autenticación

- Endpoint: `POST /api/auth/login`
  - Request: `LoginDTO` { username, password }
  - Response: JSON con campos `success`, `message`, `usuario`, `token`.
  - Uso en Android: incluir header `Authorization: Bearer {token}` en requests autenticados.

- Endpoint: `POST /api/auth/register`
  - Request: `RegisterDTO`
  - Response: objeto con `success`, `message` y `usuario` (UsuarioDTO)

### Formatos y convenciones
- Long / Integer / BigDecimal -> number
- String -> string
- Boolean -> boolean
- LocalDate / LocalDateTime -> ISO-8601 string (p.ej. `2025-10-19T15:30:00`)
- Todos los endpoints devuelven JSON
- Validaciones declaradas vía `jakarta.validation`. Mostrar errores cuando backend responda 400 con mensaje

---

## Endpoints principales

### 1) Autenticación
- POST `/api/auth/login`
  - Request: `LoginDTO`
    ```json
    {
      "username": "string",
      "password": "string"
    }
    ```
  - Response 200 (ejemplo):
    ```json
    {
      "success": true,
      "message": "Login exitoso",
      "usuario": { /* UsuarioDTO */ },
      "token": "temporal-token-1"
    }
    ```

- POST `/api/auth/register`
  - Request: `RegisterDTO`
    ```json
    {
      "username":"juan",
      "email":"juan@ejemplo.com",
      "password":"123456",
      "nombre":"Juan",
      "apellido":"Perez",
      "telefono":"123456789",
      "tipoUsuario":"ADMIN"
    }
    ```
  - Response 201: objeto con `success`, `message` y `usuario` (UsuarioDTO)

### 2) Clientes
- GET `/api/clientes` -> lista de `ClienteDTO`
- GET `/api/clientes/activos` -> lista de `ClienteDTO` activos
- GET `/api/clientes/{id}` -> `ClienteDTO` o 404
- GET `/api/clientes/documento/{documento}` -> `ClienteDTO` o 404
- GET `/api/clientes/buscar?q={term}` -> lista de `ClienteDTO`
- POST `/api/clientes` -> Crear `ClienteDTO` (Request body: ClienteDTO sin id)
- PUT `/api/clientes/{id}` -> Actualizar ClienteDTO
- DELETE `/api/clientes/{id}` -> Eliminación lógica (desactiva)
- PATCH `/api/clientes/{id}/activar` -> Activa cliente
- GET `/api/clientes/estadisticas` -> `{ totalClientesActivos: number }`

ClienteDTO (campos relevantes)
- id: number
- nombre: string (required)
- apellido: string (required)
- documento: string
- telefono: string
- email: string
- direccion: string
- activo: boolean
- totalMascotas: number

### 3) Mascotas
- GET `/api/mascotas` -> lista de `MascotaDTO`
- GET `/api/mascotas/activas` -> lista activas
- GET `/api/mascotas/{id}` -> `MascotaDTO`
- GET `/api/mascotas/cliente/{clienteId}` -> lista por cliente
- GET `/api/mascotas/buscar?q={term}` -> lista
- GET `/api/mascotas/especies` -> lista de strings
- GET `/api/mascotas/razas/{especie}` -> lista de strings
- POST `/api/mascotas` -> Crear `MascotaDTO`
- PUT `/api/mascotas/{id}` -> Actualizar
- DELETE `/api/mascotas/{id}` -> Eliminar lógico
- PATCH `/api/mascotas/{id}/activar` -> Activar mascota
- GET `/api/mascotas/estadisticas` -> `{ totalMascotasActivas: number }`

MascotaDTO (campos relevantes)
- id: number
- nombre: string (required)
- especie: string (required)
- raza: string
- sexo: string
- fechaNacimiento: string (ISO-8601 date, p.ej. "2020-05-01")
- peso: number (decimal)
- color: string
- observaciones: string
- activo: boolean
- clienteId: number (required)
- clienteNombre: string
- edad: number

### 4) Citas (si está disponible)
- POST `/api/citas` (si existe en backend)

CitaDTO (campos relevantes)
- id: number
- fechaHora: string (ISO-8601 datetime)
- estado: string
- motivo: string
- observaciones: string
- costo: number
- clienteId: number (required)
- mascotaId: number (required)
- veterinarioId: number
- clienteNombre, mascotaNombre, veterinarioNombre

---

## Errores y códigos HTTP comunes
- 200 OK (operación exitosa)
- 201 Created (recurso creado)
- 400 Bad Request (validación falló) — el cuerpo puede contener `message` con detalle
- 401 Unauthorized (credenciales inválidas o token ausente)
- 404 Not Found (recurso no encontrado)
- 500 Internal Server Error (problema servidor)

---

## Recomendaciones para Android (Retrofit)
- Usar Retrofit + OkHttp + Moshi o Gson.
- Registrar un interceptor que añada `Authorization: Bearer {token}` cuando esté disponible.
- Serializadores: añadir soporte para java.time (LocalDate/LocalDateTime). Con Moshi usar adapters (ThreeTenBP o java.time via kotlinx.serialization) o con Gson usar `GsonBuilder.registerTypeAdapter` para LocalDateTime.
- Manejar respuestas con envoltorio (wrapper) que contienen `success` y `message`.

Ejemplo rápido de Interceptor (Kotlin pseudo):

```
// Interceptor añade Authorization si token existe
val authInterceptor = Interceptor { chain ->
  val req = chain.request().newBuilder()
  token?.let { req.addHeader("Authorization", "Bearer $it") }
  chain.proceed(req.build())
}
```

---

## Notas sobre versiones y el upgrade a Spring 3.5 / Spring Security 3.5
- Estado actual: Spring Boot 3.4.x en el backend.
- Recomendación: si se va a actualizar a Spring Boot 3.5.x, verificar compatibilidad de Java (17/21) y ejecutar pruebas.

---

## Roles y compatibilidad
- El backend expone roles como strings en mayúsculas: `CLIENTE`, `VETERINARIO`, `ADMIN`.
- Al enviar peticiones de registro o actualización, usar los nombres enum en mayúsculas.

---

Fecha: 2025-10-20
Autor: Equipo Backend
