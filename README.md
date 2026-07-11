# DeepCut Distro — Plataforma de Pedidos con Arquitectura de Microservicios

## 1. Descripción del proyecto

DeepCut Distro es una plataforma de venta de vinilos desarrollada como arquitectura de microservicios sobre Spring Boot. Permite gestionar clientes, catálogo de vinilos, pedidos, pagos, despachos, inventario, notificaciones y descuentos, todo comunicado mediante un API Gateway centralizado con descubrimiento de servicios vía Eureka.

Proyecto desarrollado para la Evaluación Final Transversal (EFT) de la asignatura **DSY1103 - Desarrollo FullStack 1**, DuocUC.

## 2. Integrantes del equipo

- [COMPLETAR: Nombre Apellido]
- [COMPLETAR: Nombre Apellido]
- [COMPLETAR: Nombre Apellido]

## 3. Arquitectura general

```
                              ┌─────────────────┐
                              │  Eureka Server   │
                              │   (puerto 8761)  │
                              └────────▲─────────┘
                                       │ registro
                              ┌────────┴─────────┐
                Cliente ──────►   API Gateway     │
                              │  (puerto 8080)    │
                              └────────┬──────────┘
                                       │ enrutamiento
        ┌──────────────┬──────────────┼──────────────┬──────────────┐
        ▼              ▼              ▼               ▼              ▼
   cliente-service vinilo-service pedido-service  pago-service  despacho-service
      (8081)          (8082)         (8083)          (8084)         (8085)
                                       │
                    ┌──────────────────┼──────────────────┐
                    ▼                  ▼                  ▼
            inventario-service  notificacion-service  descuento-service
                 (8086)               (8087)               (8088)
```

Patrón aplicado en todos los servicios: **Controller → Service → Repository/Model (CSR)**, con DTOs para la comunicación entre capas y entre microservicios.

## 4. Listado de microservicios

| Microservicio | Puerto | Responsabilidad | Base de datos |
|---|---|---|---|
| `eureka-server` | 8761 | Registro y descubrimiento de servicios | — |
| `api-gateway` | 8080 | Punto de entrada único, enrutamiento hacia los microservicios | — |
| `cliente-service` | 8081 | CRUD de clientes | H2 (`cliente_service_db`) |
| `vinilo-service` | 8082 | CRUD de catálogo de vinilos | H2 (`producto_service_db`) |
| `pedido-service` | 8083 | Creación y gestión de pedidos, valida cliente y vinilo vía WebClient | H2 (`pedido_service_db`) |
| `pago-service` | 8084 | Registro de pagos asociados a un pedido, valida pedido vía WebClient | H2 (`pago_service_db`) |
| `despacho-service` | 8085 | Programación de despachos asociados a un pedido, valida pedido vía WebClient | H2 (`despacho_service_db`) |
| `inventario-service` | 8086 | Control de stock por vinilo y sucursal, valida vinilo vía WebClient | H2 (`inventario_service_db`) |
| `notificacion-service` | 8087 | Notificaciones de pedido/pago/despacho, valida pedido vía WebClient | H2 (`notificacion_service_db`) |
| `descuento-service` | 8088 | Cupones y validación de vigencia de descuentos | H2 (`descuento_service_db`) |

## 5. Tecnologías utilizadas

- **Java 21**
- **Spring Boot 3.5.8**
- **Spring Cloud 2025.0.1** (Eureka, Gateway, LoadBalancer, WebClient)
- **Spring Data JPA + Hibernate**
- **Flyway** (migraciones de base de datos)
- **H2 Database** (persistencia en memoria)
- **Bean Validation (JSR 380)**
- **JUnit 5 + Mockito** (pruebas unitarias)
- **Springdoc OpenAPI / Swagger UI** (documentación de API)
- **Docker y Docker Compose**
- **Maven** (multi-módulo)
- **Render** (despliegue remoto, PaaS)

## 6. Requisitos previos

- JDK 21
- Maven 3.9+
- Docker Desktop (o equivalente)
- Cuenta en [Render](https://render.com) para despliegue remoto (opcional)
- Postman u otro cliente REST

## 7. Ejecución en modo local con Docker

Desde la raíz del proyecto:

```bash
docker-compose up --build
```

Esto levanta los 10 microservicios + Eureka, todos registrándose automáticamente. Verifica el registro en:

```
http://localhost:8761
```

Todas las peticiones a la API pasan por el Gateway en `http://localhost:8080`.

Para apagar todo:
```bash
docker-compose down
```

## 8. Ejecución en modo local sin Docker (IDE / Maven directo)

Compilar todo el proyecto:
```bash
mvn clean install
```

Levantar un servicio puntual (ejemplo `inventario-service`):
```bash
mvn -pl inventario-service -am spring-boot:run
```

Orden recomendado de arranque manual: `eureka-server` → `api-gateway` → resto de los microservicios (en cualquier orden).

## 9. Ejecución en modo local con `docker-compose.render-local.yml` (sin Eureka)

Simula el modo de despliegue de Render pero corriendo en tu máquina, sin descubrimiento de servicios (usa URLs fijas por variable de entorno):

```bash
docker-compose -f docker-compose.render-local.yml up --build
```

## 10. Despliegue remoto en Render

El proyecto incluye un Blueprint (`render.yaml`) que despliega los 10 microservicios como Web Services de Docker en Render.

1. Conecta el repositorio de GitHub a Render.
2. Render detecta automáticamente `render.yaml` y crea los 9 servicios de negocio + el Gateway.
3. Espera a que cada servicio termine su build (puede tardar varios minutos por servicio, al ser build multistage con Maven).

URLs desplegadas: [COMPLETAR con las URLs reales entregadas por Render, ejemplo `https://demo-fullstack-gateway.onrender.com`]

> Nota: los servicios corren en instancias gratuitas de Render, que se suspenden tras 15 minutos sin tráfico y tardan cerca de un minuto en reactivarse con la siguiente petición. Se recomienda "despertarlos" con una petición simple unos minutos antes de la defensa técnica.

## 11. Rutas principales del API Gateway

Todas las peticiones se hacen a través de `http://localhost:8080` (local) o la URL del gateway en Render.

| Recurso | Ruta |
|---|---|
| Clientes | `/api/clientes/**` |
| Vinilos | `/api/vinilos/**` |
| Pedidos | `/api/pedidos/**` |
| Pagos | `/api/pagos/**` |
| Despachos | `/api/despachos/**` |
| Inventario | `/api/inventarios/**` |
| Notificaciones | `/api/notificaciones/**` |
| Descuentos | `/api/descuentos/**` |

## 12. Documentación Swagger / OpenAPI

Cada microservicio expone su propia documentación interactiva en su puerto directo (no agregada a través del Gateway):

- Clientes: `http://localhost:8081/swagger-ui.html`
- Vinilos: `http://localhost:8082/swagger-ui.html`
- Pedidos: `http://localhost:8083/swagger-ui.html`
- Pagos: `http://localhost:8084/swagger-ui.html`
- Despachos: `http://localhost:8085/swagger-ui.html`
- Inventario: `http://localhost:8086/swagger-ui.html`
- Notificaciones: `http://localhost:8087/swagger-ui.html`
- Descuentos: `http://localhost:8088/swagger-ui.html`

En Render, reemplaza `http://localhost:PUERTO` por la URL pública de cada servicio.

## 13. Pruebas

### 13.1 Pruebas unitarias

Ejecutar todas las pruebas del proyecto (los 10 módulos):
```bash
mvn clean test
```

Ejecutar pruebas de un solo módulo:
```bash
mvn -pl inventario-service -am clean test
```

### 13.2 Pruebas de integración (Postman)

Se incluyen dos colecciones de Postman en la raíz del proyecto:
- `postman_gateway_8080.json` — pruebas contra el Gateway en modo local, cubre los 10 microservicios (clientes, vinilos, pedidos, pagos, despachos, inventario, notificaciones, descuentos).
- `postman_render_online.json` — pruebas contra el despliegue remoto en Render.

[COMPLETAR: adjuntar capturas o video de las pruebas ejecutadas exitosamente, como evidencia de respaldo]

## 14. Base de datos

Todos los microservicios usan **H2 en memoria** con modo de compatibilidad MySQL (`MODE=MySQL`), inicializada mediante migraciones **Flyway** ubicadas en `src/main/resources/db/migration` de cada módulo. Los datos se reinician cada vez que el servicio se reinicia.

Consola H2 disponible (modo local) en cada servicio: `http://localhost:PUERTO/h2-console`
- JDBC URL: `jdbc:h2:mem:NOMBRE_db` (ver tabla de la sección 4 para el nombre exacto de cada base)
- Usuario: `sa`
- Contraseña: (vacía)

## 15. Estructura del repositorio

```
DEEPCUTDISTROFINAL/
├── eureka-server/
├── api-gateway/
├── cliente-service/
├── vinilo-service/
├── pedido-service/
├── pago-service/
├── despacho-service/
├── inventario-service/
├── notificacion-service/
├── descuento-service/
├── render/
│   └── docker/                      # Dockerfiles multistage para despliegue en Render
├── scripts/
├── docker-compose.yml                # Modo local con Eureka
├── docker-compose.render-local.yml   # Modo local simulando Render (sin Eureka)
├── render.yaml                       # Blueprint de despliegue en Render
├── postman_gateway_8080.json         # Colección Postman - modo local
├── postman_render_online.json        # Colección Postman - modo remoto
├── pom.xml                           # POM padre (multi-módulo Maven)
└── README.md
```

## 16. Notas de control de versiones

Cada microservicio se desarrolló siguiendo el patrón CSR (Controller-Service-Repository), con commits progresivos y distribuidos entre los integrantes del equipo, gestionados en GitHub. El seguimiento de tareas y avance del equipo se llevó en [COMPLETAR: Trello / herramienta usada — adjuntar link del tablero].
