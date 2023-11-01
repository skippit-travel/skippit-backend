## Build with Docker

```bash
docker compose build
```

## Deploy with Docker

Staging

```bash
docker run \
  --name skippit-back-staging -d \
  --publish 8081:8080 \
  --add-host=host.docker.internal:host-gateway \
  -v /web-pub/staging/logs:/web-pub/logs \
  -v /web-pub/staging/uploads:/web-pub/uploads \
  -e SPRING_PROFILES_ACTIVE=stag \
  skippit/back:latest
```

Production

```bash
docker run \
  --name skippit-back-production -d \
  --publish 8080:8080 \
  --add-host=host.docker.internal:host-gateway \
  -v /web-pub/production/logs:/web-pub/logs \
  -v /web-pub/production/uploads:/web-pub/uploads \
  skippit/back:latest
```