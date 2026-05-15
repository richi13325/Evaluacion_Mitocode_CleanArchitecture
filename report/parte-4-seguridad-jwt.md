# Parte 4 — Seguridad JWT

## Preguntas Teóricas

### P1: ¿Por qué SecurityConfig no está en domain o application?

Porque SecurityConfig depende de anotaciones y clases de Spring Security, que son infraestructura de framework, no lógica de dominio. La arquitectura exige que domain y application no tengan dependencias externas — están diseñados para ser puros y testeables sin contexto de framework. SecurityConfig vive en infraestructure como adaptador de entrada que conecta la seguridad de Spring con los puertos de la aplicación.

### P2: Si un usuario envía un JWT válido pero sin ningún rol de Keycloak, ¿podría acceder a `GET /api/orders/{id}`?

Sí, podría acceder a `GET /api/orders/{id}`. Con JWT válido pero sin roles, KeycloakRoleConverter devuelve authorities vacías, pero la regla actual para `GET /api/orders/**` solo exige `.authenticated()`, no `hasRole(...)`. Si el endpoint exigiera un rol específico, ahí sí fallaría 

### P3: ¿Qué función cumple KeycloakRoleConverter y qué sucedería si no existiera?

KeycloakRoleConverter extrae los roles del claim `realm_access.roles` del JWT de Keycloak y los convierte en SimpleGrantedAuthority con prefijo `ROLE_` para que Spring Security los entienda (e.g., `"ADMIN"` → `"ROLE_ADMIN"`). Si no existiera, `JwtAuthenticationConverter` usaría el conversor por defecto, que no mapea los roles de Keycloak correctamente — cada `hasRole("USER")` buscaría `ROLE_USER` en authorities vacías, resultando en `403 Forbidden` para TODOS los usuarios autenticados, sin importar los roles que tengan en Keycloak.

### P4: Diferencia entre 401 Unauthorized y 403 Forbidden en este proyecto

- **401 Unauthorized**: El cliente no presenta credenciales o el JWT es inválido/firmado incorrectamente. Spring Security rechaza la petición antes de evaluar autorizaciones. Ocurre, por ejemplo, al enviar `GET /api/orders/{id}` sin header `Authorization: Bearer <token>`, o con un token expirado.

- **403 Forbidden**: El JWT es válido y el principal existe, pero NO tiene los roles necesarios para el recurso solicitado. Ocurre, por ejemplo, al enviar `POST /api/orders` (exige `ADMIN`) con un JWT que solo tiene rol `USER` — la autenticación succeeds pero la autorización fails.
