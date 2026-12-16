# Legacy Java Application Migration to Docker

## Project Overview

This project demonstrates the containerization of a legacy Java application using Docker. The objective is to package the application into a Docker image, control its resource consumption, externalize configuration files, and configure automatic container restarts.

## Objectives

- Containerize a Java application using a Dockerfile.
- Apply CPU and memory resource restrictions.
- Use Docker bind mounts for external configuration files.
- Configure Docker restart policies for failure recovery.

## Technology Stack

- Java 17
- Docker
- Eclipse Temurin JRE 17
- Windows 11
- PowerShell

## Project Structure

```text
Docker-Legacy-Migration/
│
├── src/
│   └── Main.java
│
├── config/
│   └── application.properties
│
├── screenshots/
│
├── Dockerfile
├── app.jar
├── .gitignore
└── README.md
```

## Dockerfile

```dockerfile
FROM eclipse-temurin:17-jre

WORKDIR /app

COPY app.jar app.jar

EXPOSE 8080

CMD ["java", "-jar", "app.jar"]
```

## Implementation

### 1. Build the Docker Image

```powershell
docker build -t java-legacy-app .
```

### 2. Run the Container with Resource Restrictions

```powershell
docker run -d `
  --name java-app `
  --memory="1g" `
  --cpus="1.0" `
  -p 8080:8080 `
  --mount "type=bind,source=$((Get-Location).Path)\config,target=/app/config,readonly" `
  java-legacy-app
```

### 3. External Configuration Using Bind Mounts

The application configuration is maintained outside the container in:

`config/application.properties`

The configuration directory is mounted inside the container at `/app/config` using a read-only bind mount.

This allows configuration files to remain outside the Docker image.

### 4. Docker Resource Monitoring

Check container resource consumption:

```powershell
docker stats --no-stream java-app
```

Verify the memory limit:

```powershell
docker inspect --format '{{.HostConfig.Memory}}' java-app
```

Verify the CPU limit:

```powershell
docker inspect --format '{{.HostConfig.NanoCpus}}' java-app
```

Configured limits:

- Memory: 1 GiB
- CPU: 1.0 CPU equivalent

### 5. Configure Docker Restart Policy

```powershell
docker update --restart=on-failure:5 java-app
```

Verify the restart policy:

```powershell
docker inspect --format '{{.HostConfig.RestartPolicy.Name}}' java-app
```

Verify maximum retry count:

```powershell
docker inspect --format '{{.HostConfig.RestartPolicy.MaximumRetryCount}}' java-app
```

The `on-failure:5` policy allows Docker to retry restarting the container up to five times when its main process exits with a non-zero status.

## Application Verification

Access the application through:

`http://localhost:8080`

Verify the HTTP response:

```powershell
Invoke-WebRequest http://localhost:8080 -UseBasicParsing
```

Expected HTTP response:

`200 OK`

## Results

The implementation successfully demonstrates:

- Successful Java application containerization.
- Docker image creation and container execution.
- CPU and memory restrictions.
- External configuration through read-only bind mounts.
- Automatic restart behaviour using Docker restart policies.
- Successful application response through port 8080.

## Screenshots

Implementation screenshots are available in the `screenshots/` directory.

## Conclusion

The project demonstrates how Docker can simplify the deployment of a legacy Java application through containerization. Resource restrictions help control container resource consumption, bind mounts provide external configuration management, and restart policies improve recovery from application process failures.

This implementation provides a practical demonstration of Docker-based application migration and container management.