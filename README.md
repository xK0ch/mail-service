# mail-service

A small Spring Boot service that sends emails over SMTP. The contact form of the landing page uses it, and internal services can use it to send transactional emails.

## Requirements

| Tool | Version |
| ---- | ------- |
| JDK  | 25      |

## Structure

```
src/
├── main/
│   ├── java/
│   │   └── de/
│   │       └── fynnkoch/
│   │           └── mailservice/
│   │               ├── config/       API key check for /api/send, OpenAPI info
│   │               ├── exception/    JSON error responses
│   │               └── mail/         Endpoints, mail sending, request bodies
│   └── resources/
│       └── application.yml           SMTP settings and their environment variables
└── test/                             Controller and service tests
Dockerfile                            Builds the JAR and the runtime image
docker-compose-mail-service.yml       Container, networks and environment
Jenkinsfile                           Deployment pipeline
```

## Configuration

All settings are environment variables. `application.yml` and `docker-compose-mail-service.yml` define the same defaults.

| Variable        | Purpose                        | Default               |
| --------------- | ------------------------------ | --------------------- |
| `MAIL_HOST`     | SMTP host                      | `smtp.example.com`    |
| `MAIL_PORT`     | SMTP port                      | `465`                 |
| `MAIL_USERNAME` | SMTP user and `From` address   | `noreply@example.com` |
| `MAIL_PASSWORD` | SMTP password                  | `changeme`            |
| `MAIL_API_KEY`  | API key for `POST /api/send`   | `changeme`            |

- To run locally, export the variables in your shell before `./gradlew bootRun`.
- To run with Docker Compose, put the variables in a `.env` file next to the compose file. Git ignores `.env`.
- If you deploy, always set `MAIL_API_KEY`. Anyone who knows the default key can send emails to any address.

The service connects to SMTP over SSL (`mail.smtp.ssl.enable` in `application.yml`). If your server uses STARTTLS on port 587, change these properties.

### Endpoints

| Endpoint            | Access                      |
| ------------------- | --------------------------- |
| `POST /api/contact` | Public                      |
| `POST /api/send`    | Header `X-Api-Key` required |

The Swagger UI documents the request bodies and responses.

## Run locally

| Command             | Effect                                                                  |
| ------------------- | ----------------------------------------------------------------------- |
| `./gradlew bootRun` | Starts the service, Swagger UI at http://localhost:8080/swagger-ui.html |
| `./gradlew test`    | Runs the tests                                                          |
| `./gradlew bootJar` | Builds the JAR in `build/libs/`                                         |

Sending an email only works locally if you set the variables of a real SMTP server. With the defaults, both endpoints return `503`.

## Deployment

The service runs as a Docker container behind the reverse proxy. It exposes no host port and listens on port `8080` inside the container.

1. Create the Docker network `proxy-net` once on the server: `docker network create proxy-net`.
2. Add the Jenkins credentials `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD` and `MAIL_API_KEY`.
3. Run the Jenkins pipeline. It builds the image and starts the container with `docker compose -f docker-compose-mail-service.yml up --build -d`.

The landing page nginx forwards only `POST /api/contact` from the internet. Internal services call `http://mail-service:8080/api/send` over the Docker network `mail-net`.

## Decisions

**Fixed contact recipient.** `MailService` hard-codes the recipient of `/api/contact`. A caller cannot change it, so the public endpoint cannot be used as an open relay.

**API key for `/api/send`.** This endpoint sends to any address, so a shared API key protects it. The check compares the key in constant time to prevent timing attacks.
