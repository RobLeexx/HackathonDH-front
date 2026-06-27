# valencia-dataspaces-hub

Demo fullstack para el Challenge 2 del hackathon: optimizacion de ultima milla con calculo de huella de carbono mediante Data Spaces.

La aplicacion muestra operadores logisticos, pedidos, vehiculos, zonas de carga/descarga, rutas actuales frente a rutas optimizadas y metricas de CO2 para una demo urbana en Valencia.

## Stack

- Backend: Spring Boot, Java 21, Maven, REST, Spring Data JPA.
- Arquitectura: hexagonal, con dominio separado de adaptadores.
- Base de datos: MySQL 8.
- Observabilidad: Spring Actuator, Prometheus y Grafana.
- Frontend: React + TypeScript + Vite.
- Mapa: Leaflet + OpenStreetMap.
- Infraestructura local: Docker Compose con MySQL, phpMyAdmin, Prometheus y Grafana.
- IA hibrida preparada: Groq y Hugging Face/ALIA con fallback local determinista.

## Estructura

```text
backend/
  src/main/java/com/valencia/dataspaces/
    domain/
    ports/
    adapters/
frontend/
  src/
infrastructure/docker/
  docker-compose.yml
  prometheus.yml
.env.example
README.md
```

## Arranque local

1. Prepara variables locales:

```bash
cp .env.example .env
```

2. Levanta infraestructura:

```bash
cd infrastructure/docker && docker compose up -d
```

3. Ejecuta backend:

```bash
cd backend && mvn spring-boot:run
```

4. Ejecuta frontend:

```bash
cd frontend && npm install && npm start
```

## URLs

- Frontend React: http://localhost:5173
- Backend REST: http://localhost:8080
- Actuator Prometheus: http://localhost:8080/actuator/prometheus
- phpMyAdmin: http://localhost:8081
- Prometheus: http://localhost:9090
- Grafana: http://localhost:3000

## Endpoints principales

- `GET /api/health`
- `GET /api/demo/scenario`
- `POST /api/deliveries/ingest`
- `POST /api/routes/optimize`
- `GET /api/routes/current`
- `GET /api/routes/optimized`
- `GET /api/loading-zones`
- `GET /api/metrics/summary`

## Variables de entorno

No se incluyen credenciales reales. `.env` esta ignorado por Git y `.env.example` contiene valores locales de ejemplo.

Variables clave:

- `MYSQL_DATABASE`, `MYSQL_USER`, `MYSQL_PASSWORD`, `MYSQL_ROOT_PASSWORD`
- `SPRING_DATASOURCE_URL`
- `PRIVACY_SALT`
- `GROQ_API_KEY`, `GROQ_MODEL`, `GROQ_ENDPOINT`
- `HF_API_KEY`, `HF_ALIA_ENDPOINT`
- `CORS_ALLOWED_ORIGINS`

## Privacidad por diseno

El backend anonimiza identificadores sensibles como operador, matricula y conductor con SHA-256 salado. La sal viene de `PRIVACY_SALT`; si falta, se usa un fallback local y se registra una advertencia. La tuberia IA nunca rompe la demo: si faltan claves de Groq o ALIA, se aplica una transformacion y validacion local determinista.

## Calculo de CO2

La formula implementada es:

```text
emissionsKg = distanceKm * emissionFactorGramsPerKm / 1000
```

Factores demo:

- `DIESEL_VAN`: 180.8 gCO2/km
- `ELECTRIC_VAN`: 0 gCO2/km directo
- `CARGO_BIKE`: 0 gCO2/km directo
- `WALKING`: 0 gCO2/km directo

## Alineacion con Challenge 2

La demo representa un Data Space logistico de ultima milla: ingesta de flujos de operadores, anonimizacion temprana, estructura inspirada en FIWARE/Smart Data Models, optimizacion colaborativa de rutas, reduccion de vehiculos y calculo de ahorro de CO2. El frontend mantiene mock data si el backend no esta disponible para que la presentacion no se rompa.
