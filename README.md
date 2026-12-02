# Pedidos360

Proyecto académico de **Desarrollo Cloud Native I (DSY1107)**. Integra Angular, Spring Boot, PostgreSQL, un clúster RabbitMQ y un clúster Apache Kafka, además de OAuth 2.0/OIDC con PKCE, Keycloak, JWT y API Gateway.

## Contenido

- `frontend/`: Angular 18, Keycloak JS, catálogo y pedidos responsive.
- `backend/`: Spring Boot 3.3, Java 17, JPA, Resource Server JWT y H2/PostgreSQL.
- `docs/`: configuración de Entra, AWS, pruebas y demostración.
- `notification-service/`: consumidor RabbitMQ para notificaciones.
- `reporting-service/`: consumidor Kafka que calcula métricas en tiempo real.
- `audit-service/`: consumidor Kafka que mantiene la trazabilidad de eventos.
- `kafka-admin-service/`: API para administrar tópicos y consumer groups.
- `api-gateway-service/`: punto de entrada que enruta `/api/**` y valida el JWT.
- `keycloak/`: tenant IDaaS reproducible, cliente OIDC y usuario académico.
- `docker-compose.yml`: entorno completo con PostgreSQL, dos nodos RabbitMQ, tres brokers Kafka, Keycloak y Kafka UI.

## Inicio del entorno final

Configura la URL pública que Keycloak incluirá en el claim `iss`:

```bash
cp .env.example .env
# Reemplaza IP_PUBLICA_EC2 por la IP pública actual.
docker compose up --build
```

Abre `http://IP_PUBLICA_EC2:8081`. El frontend inicia Authorization Code + PKCE contra Keycloak y llama al API Gateway por Nginx.

Consolas y APIs de la evaluación Kafka:

- RabbitMQ Management: `http://localhost:15672`.
- Kafka UI: `http://localhost:8086`.
- Métricas: `http://localhost:8083/api/reportes/metricas`.
- Auditoría: `http://localhost:8084/api/auditoria/eventos`.
- Administración Kafka: `http://localhost:8085/api/kafka/topics`.
- API Gateway: `http://localhost:8087/api/health`.
- Keycloak: `http://localhost:8088`.

Sin Docker, ejecuta `mvn spring-boot:run -Dspring-boot.run.profiles=local` dentro de `backend`, y `npm ci` seguido de `npm start` dentro de `frontend`.

## Seguridad

El despliegue usa autenticación obligatoria. Keycloak emite el access token, el API Gateway rechaza tokens ausentes o inválidos y el backend vuelve a validar firma, emisor y audiencia.

- Usuario académico: `bastian`.
- La contraseña de demostración está declarada en el realm para que el evaluador pueda reproducir la prueba.
- Audiencia requerida: `pedidos360-api`.
- Frontend público: `pedidos360-frontend` sin Client Secret, como corresponde a una SPA.

Consulta `docs/eft-final.md` para comandos de despliegue, pruebas JWT y evidencias.

## Verificación

```bash
cd backend && mvn test
cd ../reporting-service && mvn test
cd ../audit-service && mvn test
cd ../kafka-admin-service && mvn test
cd ../frontend && npm ci && npm run build
```

Consulta `docs/evaluacion-3-kafka.md` para la arquitectura, tópicos, endpoints y guion de demostración.

## Estado real

- Código local: implementado.
- Identificadores Entra/AWS: deben reemplazarse con los de tu cuenta.
- Despliegue cloud: debe realizarse siguiendo `docs/`.
- Evidencias: usa `docs/demo-presentacion.md`.

Nunca subas `.env`, claves AWS, contraseñas, tokens, certificados privados ni Client Secrets a GitHub.
