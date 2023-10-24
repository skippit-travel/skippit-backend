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
  -v /web-pub/staging/uploads:/uploads \
  --add-host=host.docker.internal:host-gateway \
  -e SPRING_PROFILES_ACTIVE=stag \
  skippit/back:latest
```

Production

```bash
docker run \
  --name skippit-back-production -d \
  --publish 8080:8080 \
  -v /web-pub/production/uploads:/uploads \
  --add-host=host.docker.internal:host-gateway \
  -e SPRING_PROFILES_ACTIVE=prod \
  skippit/back:latest
```