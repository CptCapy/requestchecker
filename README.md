# Request Checker

[![Java](https://img.shields.io/badge/Java-25%20LTS-orange?logo=openjdk)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-6DB33F?logo=springboot)](https://spring.io/projects/spring-boot)
[![Gradle](https://img.shields.io/badge/Gradle-9.9.4-02303A?logo=gradle)](https://gradle.org/)
[![Docker](https://img.shields.io/badge/Docker-ready-2496ED?logo=docker)](https://www.docker.com/)
[![Docker Gradle Plugin](https://img.shields.io/badge/BMuschko%20Docker%20Plugin-10.0.0-02303A)](https://bmuschko.github.io/gradle-docker-plugin/current/user-guide/)

A small REST service that checks HTTP and HTTPS URLs and reports their response status codes. Each URL is evaluated independently, so an invalid or unavailable target does not interrupt the remaining checks.

## Features

- Batch-check up to 50 URLs in one request.
- Uses `HEAD` requests and falls back to `GET` when `HEAD` is unsupported.
- Returns the HTTP status code and a reachability flag for every URL.
- Configurable connection and request timeouts.
- Rejects non-HTTP(S) URLs, embedded credentials, localhost and private/reserved network addresses.
- Does not follow redirects, preventing a redirect from bypassing the target validation.
- Runs as a non-root user in a read-only Docker container.

## Requirements

- Java 25 (LTS) and Gradle 9.9.4 for local development.
- Docker Engine with the Compose plugin for containerized execution.

Spring Boot 4.2.0 requires Java 17 or newer. This project targets Java 25.

## Run locally

```bash
gradle bootRun
```

The service listens on `http://localhost:8080` by default.

## Docker tasks with Gradle

The [BMuschko Docker Remote API plugin](https://bmuschko.github.io/gradle-docker-plugin/current/user-guide/) provides Gradle tasks to build and manage the application container directly. Make sure the Docker daemon is running before invoking these tasks.

Build the image:

```bash
gradle dockerBuildImage
```

Create and start the container:

```bash
gradle dockerRun
```

The application is available at `http://localhost:8081`.

Stop and remove the container:

```bash
gradle dockerDown
```

Available tasks:

| Task | Description |
|---|---|
| `dockerBuildImage` | Builds `requestchecker:1.0.0` from the repository Dockerfile. |
| `dockerCreateContainer` | Creates the container and publishes host port `8081` to container port `8080`. |
| `dockerStartContainer` | Starts the created container. |
| `dockerStopContainer` | Stops the created container. |
| `dockerRemoveContainer` | Removes the stopped container. |
| `dockerRun` | Runs the build, create, and start tasks in the correct order. |
| `dockerDown` | Stops and removes the container. |

The Gradle tasks use the Docker daemon configured by the BMuschko plugin (by default, the local Docker socket on Unix). The image build uses the existing multi-stage `Dockerfile`; Docker Compose remains available as an alternative.

Run `gradle dockerDown` before running `gradle dockerRun` again if the named container already exists.

## Run with Docker Compose

Build and start the service:

```bash
docker compose up --build -d
```

The API is then available at `http://localhost:8081`.

Stop the service:

```bash
docker compose down
```

## API

### Health

`GET /api/v1/health`

Example response:

```json
{
  "status": "UP"
}
```

### Check URLs

`POST /api/v1/check`

Content type: `application/json`

Request:

```json
{
  "urls": [
    "https://example.com",
    "https://www.springframework.org",
    "https://example.com/missing"
  ]
}
```

Example response:

```json
{
  "results": [
    {
      "url": "https://example.com",
      "reachable": true,
      "statusCode": 200,
      "error": null
    },
    {
      "url": "https://www.springframework.org",
      "reachable": true,
      "statusCode": 200,
      "error": null
    },
    {
      "url": "https://example.com/missing",
      "reachable": false,
      "statusCode": 404,
      "error": null
    }
  ]
}
```

A URL is considered reachable when the target returns a status code in the `2xx` or `3xx` range. Redirects are reported as returned by the target; they are not followed. For validation or connection errors, `statusCode` is `null` and `error` contains a short explanation.

### Request limits

| Constraint | Limit |
|---|---:|
| URLs per request | 50 |
| URL length | 2,048 characters |
| Default connection timeout | 3 seconds |
| Default request timeout | 5 seconds |

Requests exceeding the input limits receive HTTP `400 Bad Request`.

## Configuration

Configuration can be supplied through environment variables:

| Variable | Default | Description |
|---|---|---|
| `SERVER_PORT` | `8080` | HTTP server port |
| `REQUEST_CHECKER_CONNECT_TIMEOUT` | `3s` | Connection timeout |
| `REQUEST_CHECKER_REQUEST_TIMEOUT` | `5s` | Per-request timeout |

## Tests

Run the complete test suite:

```bash
gradle clean test
```

The tests cover URL validation, network-target rejection, result mapping, batch isolation, API validation and application startup.

## Security notes

The service is intended for checking public URLs. It blocks localhost and common private, link-local, loopback, multicast and reserved address ranges after DNS resolution. Redirects are disabled so a public URL cannot redirect the checker to an internal address.

As with any application that resolves hostnames before opening a separate network connection, DNS rebinding cannot be eliminated completely by application-level pre-validation alone. For deployments exposed to untrusted callers, enforce outbound network restrictions at the container, host or network-policy level as an additional security boundary.

Do not expose this service publicly without appropriate rate limiting and access control. The API intentionally has no built-in authentication.

## License

No license has been specified for this repository.
