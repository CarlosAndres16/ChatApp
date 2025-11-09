ChatApp (Servidor Spring Boot + Cliente Angular)

Estructura
- server/  Servidor Java (Spring Boot, MVC + WebSocket)
- client/  Cliente web Angular (UI sencilla)
- db/      Esquema MySQL de referencia

Requisitos
- Java 17, Maven 3.9+ (NetBeans puede manejarlo)
- MySQL 8 con BD `chatapp` (ver `db/mysql-schema.sql`)
- Node 18+ y Angular CLI para el cliente

Configuración del servidor
1) Crear BD (si no existe): ejecutar `db/mysql-schema.sql` en MySQL Workbench.
2) Ajustar credenciales en `server/src/main/resources/application.properties` o usar variables de entorno:
   - `SPRING_DATASOURCE_URL` (por defecto `jdbc:mysql://localhost:3306/chatapp?...`)
   - `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`.
3) Ejecutar el servidor desde NetBeans o con `mvn spring-boot:run` en `server/`.

API y flujo
- Registro: `POST /api/auth/register` {username,password}
- Login: `POST /api/auth/login` -> devuelve {token, pending}. El servidor toma IP remota y marca ACTIVO.
- WebSocket: conectar a `ws://localhost:8080/ws/chat` y enviar `{"type":"AUTH","token":"..."}`.
- Enviar a usuario: `{"type":"MSG_USER","to":"destino","text":"hola"}`.
- Enviar a grupo:  `{"type":"MSG_GROUP","groupId":1,"text":"hola grupo"}`.
- Entrantes: mensajes `{"type":"MSG","from":"nick","text":"...","groupId":null|ID}`.
- Al conectar por WS, el servidor entrega pendientes (no leídos) y los marca `entregado=true`.

Contactos y grupos (REST usando header `X-Auth: <token>`)
- Listar contactos: `GET /api/contacts`
- Agregar contacto: `POST /api/contacts` {username}
- Listar grupos:   `GET /api/groups`
- Crear grupo:     `POST /api/groups` {nombre, miembros:["user1","user2"]}

Notas de diseño
- Si el destinatario está ACTIVO, el mensaje se entrega en tiempo real por WS sin persistir.
- Si está INACTIVO, se guarda en `mensajes` para entrega al reconectar.
- Para mensajes a grupos, se entrega en tiempo real a conectados y se persiste como 1:1 para miembros desconectados (usando `para_usuario`).

Cliente Angular (sugerido)
1) Crear proyecto: `ng new chat-web --routing=false --style=css`
2) Reemplazar/añadir archivos según `client/angular-snippets/`.
3) Ejecutar: `cd chat-web && ng serve`.

Limitaciones y simplificaciones
- Autenticación simple con token en memoria (no JWT). Reiniciar servidor invalida sesiones.
- Sin control de autorización robusto; apto para entrega académica.

