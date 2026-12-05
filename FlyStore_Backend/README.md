# FlyStore Backend

Backend Java 21 y Spring Boot 3.2.5, separado en cinco proyectos Maven. Cada proyecto tiene su propio pom.xml, fuentes y JAR. API es el único proyecto ejecutable; la interfaz visual permanece en el frontend existente.

| Proyecto | Clases y responsabilidades |
| --- | --- |
| Persistencia | Entidades JPA, enums persistidos, conexión y pool, configuración de BD, DAO e interfaces, repositorios Spring Data |
| Negocio | BO e interfaces, mappers, resultados internos, excepciones de negocio y contrato de autenticación externa |
| Infraestructura | Adaptador Supabase Auth, DTOs externos, RestClient y propiedades del proveedor |
| DTOs | Solicitudes y respuestas públicas de la API |
| API | Controladores REST, seguridad HTTP, cookies, traducción de errores y arranque |

La dependencia principal es API → Negocio → Persistencia. Negocio usa las interfaces DAO de Persistencia y transforma entidades a resultados/DTO mediante sus mappers. Persistencia no depende de Negocio, API ni Infraestructura. Infraestructura implementa el contrato de autenticación externa definido en Negocio; API la incorpora con alcance runtime.

El antiguo proyecto Entidades fue integrado en Persistencia. No hay un artefacto de entidades separado. Los cinco proyectos se compilan desde el POM raíz y cada uno genera su JAR.

Paquetes principales:

- Persistencia: com.flystore.persistencia.entidades, dao, dao.interfaces, repositorios y conexion.
- Negocio: com.flystore.modulos.autenticacion.aplicacion, sus subpaquetes modelo y puertos, com.flystore.modulos.catalogo.aplicacion y sus mappers, y com.flystore.dominio.excepcion.
- Infraestructura: adaptador Supabase y configuración de su cliente HTTP.
- API: presentación REST y com.flystore.presentacion.seguridad.

ProductoMapper y CatalogoMapper viven en Negocio. ProductoBO y CatalogoBO implementan el catálogo de los diagramas. La autenticación anterior se conserva; se retiraron UsuarioBO y los mappers de autenticación agregados durante la refactorización. Los tokens se entregan mediante cookies HttpOnly.

ConexionBD construye el DataSource Hikari en Persistencia. Las propiedades JDBC/JPA viven en Persistencia/src/main/resources/persistencia-prod.properties; el perfil prod de API las importa desde el classpath. Las credenciales se reciben mediante variables de entorno y no están escritas en el repositorio. Se conservan los IDs Long de persistencia y se exponen como String en los DTO. El catálogo requiere la migración manual Persistencia/migraciones/001_catalogo.sql para agregar clave y permitir imágenes sin color. Esta migración no se ejecuta automáticamente.

## Catálogo implementado

Ver [CATALOGO.md](CATALOGO.md) para las rutas, el contrato de alta, la migración pendiente y las reglas aplicadas. El backend del catálogo sigue los cuatro diagramas adjuntos; el frontend existente no fue modificado.

## Relación con los diagramas

Se revisaron `../StarUml/flyStore.mdj` y `../StarUml/diagramFly.mdj`. Contienen modelos de análisis y diseño con variantes; no deben implementarse todas las clases repetidas como entidades nuevas. Ver [la guía de implementación](ARQUITECTURA.md).

## Compilación y ejecución

Para una base Supabase nueva, ejecutar primero [el esquema inicial con datos de prueba](Persistencia/migraciones/000_esquema_inicial.sql) desde SQL Editor. Incluye 30 tablas y tres productos; ver [las instrucciones](Persistencia/migraciones/LEEME.md). El inicial ya incorpora la migración de catálogo. No ejecutarlo sobre una base existente.

Requisitos: JDK 21 y Maven 3.9 o superior.

```powershell
mvn clean verify
java -jar API/target/API-1.0-SNAPSHOT.jar --spring.profiles.active=prod
```

Abrir el `pom.xml` raíz en el IDE para cargar todos los proyectos. Para verificar una capa y sus dependencias, usar por ejemplo `mvn -pl Negocio -am clean verify` o `mvn -pl Persistencia -am clean verify`. Los cuatro proyectos de biblioteca generan JAR normales; el ejecutable de API incluye esos JAR como dependencias.

Configurar las siguientes variables de entorno antes de arrancar con el perfil `prod`:

```text
SPRING_DATASOURCE_URL=jdbc:postgresql://<host>:5432/<database>
SPRING_DATASOURCE_USERNAME=<usuario>
SPRING_DATASOURCE_PASSWORD=<contraseña>
SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_ISSUER_URI=https://<proyecto>.supabase.co/auth/v1
SUPABASE_JWKS_URL=https://<proyecto>.supabase.co/auth/v1/.well-known/jwks.json
SUPABASE_URL=https://<proyecto>.supabase.co
SUPABASE_PUBLISHABLE_KEY=<clave-publicable>
SUPABASE_SECRET_KEY=<clave-servidor>
APP_BACKEND_URL=http://localhost:8080
APP_FRONTEND_URL=http://localhost:5173
APP_COOKIE_SECURE=false
```

En producción usar HTTPS y `APP_COOKIE_SECURE=true`. `APP_COOKIE_DOMAIN` es opcional. Las cookies conservan `SameSite=Strict`: frontend y backend deben desplegarse en el mismo sitio para que funcione la sesión. La política CSRF existente continúa desactivada; revisar esa decisión si se cambia a cookies entre sitios.

Las rutas `/api/auth/**` validan credenciales y tokens dentro del caso de uso. `/health` es una sonda pública del proceso, no de conexión a la base. `/api/admin/**` requiere ADMIN o EMPLEADO; las demás rutas requieren autenticación. Al incorporar consultas públicas de catálogo hay que declararlas explícitamente en `SecurityConfig`.

## Administración de la tienda

Rutas del panel (`/admin` en el frontend). Todas exigen sesión de personal; Empleados es solo del administrador.

| Sección | Rutas | Quién |
| --- | --- | --- |
| Clientes | `GET /api/admin/clientes`, `GET /api/admin/clientes/{id}`, `PATCH .../{id}/tipo`, `PATCH .../{id}/estado` | ADMIN y EMPLEADO |
| Empleados | `GET /api/admin/empleados`, `POST /api/admin/empleados` (invitación), `PATCH .../{id}/estado` | ADMIN |
| Marcas | `GET/POST /api/admin/marcas`, `PUT/DELETE /api/admin/marcas/{id}` (multipart «marca» + «logo») | ADMIN y EMPLEADO |
| Subcategorías | `GET/POST /api/admin/subcategorias`, `PUT/DELETE /api/admin/subcategorias/{id}`; con productos no se borra ni cambia de línea | ADMIN y EMPLEADO |
| Códigos de descuento | `GET/POST /api/admin/codigos-descuento`, `PUT .../{id}`, `PATCH .../{id}/estado` | ADMIN y EMPLEADO |
| Contenido del sitio | `/api/admin/contenido/banners`, `/lineas`, `/secciones`, `/textos` (y `/orden` para reordenar) | ADMIN y EMPLEADO |
| Configuración · cuentas bancarias | `GET/POST /api/admin/configuracion/cuentas-bancarias`, `PUT/DELETE .../{id}`; CLABE con dígito verificador, una sola activa (la del checkout) | ADMIN |
| Combos | `GET/POST /api/admin/combos`, `PUT /api/admin/combos/{id}` (multipart «combo» + «imagen»), `DELETE /{id}` borra si ningún pedido registrado lo tiene y si no lo desactiva | ADMIN y EMPLEADO |
| Combos en la tienda | `GET /api/contenido/combos`, `GET /api/contenido/combos/{id}` (solo activos, vigentes y con piezas a la venta) | público |
| Combos en el carrito | `POST /api/ventas/pedido-en-curso/combos` `{comboId, cantidad}`, `PATCH /api/ventas/pedido-en-curso/combos/cantidad` (0 lo quita) | CLIENTE |

La tienda lee el contenido sin sesión en `GET /api/contenido/inicio` (carrusel, tarjetas promocionales, filas de productos y textos) y `GET /api/contenido/sitio` (textos del pie). Requiere `Persistencia/migraciones/006_contenido_sitio.sql`.

Desactivar un cliente o un empleado bloquea su inicio de sesión en Supabase (`ban_duration`) y, mientras su token siga vigente, `SupabaseJwtConverter` responde 401. Desactivar una marca oculta sus productos de la tienda sin cambiar su estado.

Las plantillas de correo de Supabase (Authentication → Emails) no usan `{{ .ConfirmationURL }}`: ese enlace confirma en Supabase pero no pasa por el backend, así que no se crea el cliente ni se abre la sesión. El enlace de **Confirm signup** es `{{ .SiteURL }}/auth/confirmar?token_hash={{ .TokenHash }}&type=email`. **Reset password** usa `type=recovery` y **Change email address** usa `type=email_change`. Site URL debe ser la URL del front. Si una cuenta quedó confirmada sin pasar por ahí, el login completa al cliente con los datos del registro.

La invitación de empleados usa la clave `SUPABASE_SECRET_KEY`. En Supabase → Authentication → Emails → **Invite user**, el enlace debe apuntar al frontend igual que las demás plantillas: `{{ .SiteURL }}/auth/confirmar?token_hash={{ .TokenHash }}&type=invite`. El empleado abre el enlace, crea su contraseña y entra al panel.

Las pruebas de negocio y mapeo de registro viven en Negocio, las de conexión y mapeo JPA en Persistencia y las de REST, seguridad y arquitectura en API. Verifican también la ubicación física de las clases y las dependencias entre POM. Se ejecutan sin una base ni un proyecto Supabase y no sustituyen las pruebas de integración contra el esquema real. Docker compila todos los proyectos con `mvn clean verify` y utiliza `/health` como sonda.
