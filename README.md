# Contents
- [Prerequisites](#prerequisites)
- [Installation instructions](#installation-instructions)
    - [Configurations](#configurations)
    - [Initialize Databases](#initialize-databases)
- [Build & Deploy](#build--deploy)
  - [Build with Docker](#build-with-docker)
  - [Deploy with Docker](#deploy-with-docker)


# Prerequisites
- JDK 17
- Postgresql 12.15 (or you can use the docker provided one)
- Maven 3 (or you can use the maven wrapper provided)


# Installation instructions

## Configurations

1. Copy and rename `application-dev.yml` to `application-local.yml`
2. Setup in `application-local.yml` credentials to database (if you are using the docker provided you can leave this as is)

    ```properties
    spring.datasource.url=jdbc:postgresql://localhost:5432/skippit
    spring.datasource.username=skippit
    spring.datasource.password=skippit
    ```

3. Setup local paths for uploads
    1. Create upload directories
    ```bash
    mkdir -p /<path_on_your_system>/uploads/docs
    mkdir -p /<path_on_your_system>/uploads/images
    ```
    2. Set the paths in `application-local.yml`
    ```properties
    skippit.paths.upload.docs=/<path_on_your_system>/uploads/docs
    skippit.paths.upload.images=/<path_on_your_system>/uploads/images
    ```

4. Setup email server credentials (optional)

    ```properties
    # ===============================
    # =    SMTP EMAIL
    # ===============================
    spring.mail.host=localhost
    spring.mail.username=mailUser
    spring.mail.password=mailPass
    spring.mail.port=9999
    ```

## Initialize databases

You can run the provided docker postgres.

Change to directory `dev_setup` and run:
```bash
docker compose --env-file .env.local up -d
```

This will initialize all needed common vocabularies/terminologies, as well as create users for

an admin account:
```
username: admin@skippit.com
password: skippit
```
a business account:
```
username: business@skippit.com
password: skippit
```
and a user account:
```
username: user@skippit.com
password: skippit
```


# Build & Deploy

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