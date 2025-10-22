# Resumen para frontend (Android)

Este documento resume los cambios y el contrato actual del backend para que el equipo frontend lo use al integrar la app Android.

## Endpoints relevantes

- POST /api/auth/register
  - Registra un usuario nuevo.
  - Body (JSON) requerido:
    {
      "username": "juan",
      "email": "juan@mail.com",
      "password": "secreto",
      "nombre": "Juan",
      "apellido": "Pérez",
      "telefono": "999999999",
      "tipoUsuario": "CLIENTE"
    }
  - Nota: Opcionalmente se puede enviar `roleId` (Long) cuando la migración a IDs de rol esté activa.

- POST /api/auth/login
  - Inicia sesión.
  - Body:
    {
      "username": "juan",
      "password": "secreto"
    }
  - Respuesta incluye `usuario` (UsuarioDTO) y un `token` temporal (más adelante será JWT real).

## UsuarioDTO (formato devuelto)
Los campos principales que el frontend verá y puede usar:
- id: Long
- username: String
- email: String
- nombre: String
- apellido: String
- telefono: String
- tipoUsuario: String  // valores esperados: "CLIENTE", "VETERINARIO", "ADMIN"
- roleId: Long | null  // campo añadido; puede venir null mientras no se complete la migración
- activo: Boolean

Ejemplo de UsuarioDTO devuelto:

{
  "id": 123,
  "username": "juan",
  "email": "juan@mail.com",
  "nombre": "Juan",
  "apellido": "Pérez",
  "telefono": "999999999",
  "tipoUsuario": "CLIENTE",
  "roleId": null,
  "activo": true
}

## Cómo manejar roles desde el frontend
- Por ahora: sigan usando `tipoUsuario` (string) al crear usuarios. Es el método que actualmente funciona en producción.
  - Valores textuales: "CLIENTE", "VETERINARIO", "ADMIN".
- Opcional: si quieren empezar a usar `roleId`, pueden enviar `roleId` en el payload de registro. Avisadme y preparo la migración para que quede todo consistente.

## Rutas de documentación / swagger
- Swagger UI: `/swagger-ui/index.html`
- API docs: `/v3/api-docs`
- Server por defecto en dev: `http://localhost:8081`

## Notas importantes
- Previamente añadí una migración (Flyway) y cambios para mapear `Usuario.role` a una entidad `Roles`. Esa migración causó un error al arrancar (Flyway no era compatible con la versión de Postgres de su entorno), así que **se removió Flyway temporalmente** para no romper el despliegue.
- En la práctica actual el backend mantiene `tipoUsuario` (String). No es necesario que el frontend cambie nada ahora.
- Si el equipo quiere migrar a `roleId` (referencia por FK en la base de datos), haré lo siguiente bajo coordinación:
  1. Preparar un SQL de migración que cree/llene la tabla `roles` (CLIENTE, VETERINARIO, ADMIN).
  2. Añadir columna `role_id` a `usuarios` y poblarla desde `tipoUsuario`.
  3. Establecer la FK y, si todo está bien, dejar `roleId` en los DTOs y retirar `tipoUsuario` si lo desean.

## Ejemplos prácticos que podéis copiar
- Registro (cliente):

Request POST /api/auth/register

```json
{
  "username":"maria",
  "email":"maria@mail.com",
  "password":"miPass",
  "nombre":"María",
  "apellido":"González",
  "telefono":"987654321",
  "tipoUsuario":"CLIENTE"
}
```

Response 201 (simplificada):

```json
{
  "success": true,
  "message": "Usuario registrado exitosamente",
  "usuario": {
    "id": 124,
    "username": "maria",
    "email": "maria@mail.com",
    "nombre": "María",
    "apellido": "González",
    "telefono":"987654321",
    "tipoUsuario": "CLIENTE",
    "roleId": null,
    "activo": true
  }
}
```

- Login:

Request POST /api/auth/login

```json
{
  "username":"maria",
  "password":"miPass"
}
```

Response 200 (simplificada):

```json
{
  "success": true,
  "message": "Login exitoso",
  "usuario": { /* UsuarioDTO */ },
  "token": "temporal-token-124"
}
```

## Contacto / siguiente coordinación
- Si queréis que prepare la migración a `roleId` y la pruebe, decidme:
  - ¿Preferís que entregue SQL manual para que lo apliquen en BD, o que reintentemos con Flyway (yo escogeré una versión compatible con su Postgres)?
- También puedo limpiar y revertir los cambios de código que agregué si preferís volver exactamente al estado anterior.

---
Documento generado para el equipo frontend. Si queréis que lo adapte (más breve, más técnico, o en inglés), lo actualizo rápido.