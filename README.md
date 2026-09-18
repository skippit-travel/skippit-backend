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

All deployment-dependent settings are read from environment variables, with
defaults declared in `src/main/resources/application.yml`. `.env.example`
lists every variable, what it does and whether it is required.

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
4. Fill in the secrets you need (JWT secret, social apps, Braintree, Nausys)
   either in `application-local.yml` or as environment variables named as in
   `.env.example`. Never commit them.
5. Email server credentials are optional; the dev defaults point at a local
   fake SMTP server on port 9999.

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

The image contains no environment-specific files. Supply the configuration at
start time with `--env-file` (see `.env.example`).

## Build with Docker

```bash
docker compose build
```

## Run with Docker

```bash
docker run \
  --name skippit-back -d \
  --publish 127.0.0.1:8080:8080 \
  --env-file /web-pub/production/back.env \
  -v /web-pub/production/uploads:/web-pub/uploads \
  skippit/back:latest
```

Use `--add-host=host.docker.internal:host-gateway` and
`SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/skippit`
when PostgreSQL runs on the same VM outside Docker.

Logs go to standard output; read them with `docker logs skippit-back`.
