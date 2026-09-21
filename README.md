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

`application.yml` holds the shared defaults. `application-stag.yml` and
`application-prod.yml` hold the non-sensitive values of those environments.
Secrets are never committed: supply them as environment variables using
Spring's own names, which always win over the yml files (see `.env.example`).

For local development:

1. Copy `application-dev.yml` to `application-local.yml` (gitignored; `local`
   is the default active profile).
2. Adjust the database credentials if you are not using the provided docker
   postgres.
3. Create the upload directories and set their paths in `application-local.yml`
   ```bash
   mkdir -p /<path_on_your_system>/uploads/docs
   mkdir -p /<path_on_your_system>/uploads/images
   ```
4. Add the secrets listed at the top of `application-dev.yml` to
   `application-local.yml`. The JWT secret and the three social secrets are
   required for startup.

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

One image serves every environment. The profile selects the non-sensitive
values and the env file supplies the secrets (see `.env.example`).

## Build with Docker

```bash
docker compose build
```

## Run with Docker

```bash
docker run \
  --name skippit-back-production -d \
  --publish 127.0.0.1:8080:8080 \
  --add-host=host.docker.internal:host-gateway \
  -e SPRING_PROFILES_ACTIVE=prod \
  --env-file /web-pub/production/back.env \
  -v /web-pub/production/uploads:/web-pub/uploads \
  skippit/back:latest
```

Staging uses `SPRING_PROFILES_ACTIVE=stag`, port 8081 and `/web-pub/staging`.
A new destination needs no profile: put every value in the env file.

Logs go to standard output; read them with `docker logs <container>`.
