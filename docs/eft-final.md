# EFT final - Pedidos360

## Arquitectura implementada

1. Angular inicia sesión con Keycloak mediante OAuth 2.0/OIDC Authorization Code + PKCE.
2. Nginx entrega la SPA y reenvía `/api/**` al API Gateway.
3. El API Gateway valida firma, emisor y audiencia del JWT antes de enrutar al backend.
4. El backend vuelve a validar el token y persiste pedidos en PostgreSQL.
5. RabbitMQ procesa el flujo operacional y Kafka distribuye eventos a reportería y auditoría.

## Alta disponibilidad académica

- RabbitMQ: dos nodos unidos en un clúster.
- RabbitMQ: tres colas principales, cada una con su DLQ.
- Exchanges: `pedidos.direct`, `pedidos.topic` y `pedidos.dlx`.
- Kafka: tres brokers y dos tópicos.
- Cada tópico: tres particiones, factor de replicación 3 y `min.insync.replicas=2`.

## Despliegue en EC2

```bash
cp .env.example .env
sed -i 's/IP_PUBLICA_EC2/35.153.106.5/g' .env
sudo docker compose down
sudo docker compose up -d --build
sudo docker compose ps
```

Si cambia la IP pública, reemplaza `35.153.106.5` por la nueva IP antes de levantar el entorno.

## Pruebas para la defensa

Salud pública del gateway:

```bash
curl -i http://localhost:8087/api/health
```

Sin JWT, una ruta protegida debe responder `401 Unauthorized`:

```bash
curl -i http://localhost:8087/api/productos
```

Estado del clúster RabbitMQ:

```bash
sudo docker compose exec rabbitmq rabbitmqctl cluster_status
sudo docker compose exec rabbitmq rabbitmqctl list_queues name messages
sudo docker compose exec rabbitmq rabbitmqctl list_exchanges name type
```

Configuración Kafka:

```bash
sudo docker compose exec kafka kafka-topics --bootstrap-server kafka:29092 --describe --topic pedidos.eventos
sudo docker compose exec kafka kafka-topics --bootstrap-server kafka:29092 --describe --topic pedidos.auditoria
```

Resultados asíncronos:

```bash
curl http://localhost:8083/api/reportes/metricas
curl http://localhost:8084/api/auditoria/eventos
```

## Accesos para la demostración

- Aplicación: `http://35.153.106.5:8081`
- API Gateway: `http://35.153.106.5:8087`
- Keycloak: `http://35.153.106.5:8088`
- RabbitMQ Management: `http://35.153.106.5:15672`
- Kafka UI: `http://35.153.106.5:8086`
