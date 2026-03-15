# CI/CD Pipeline with Jenkins

Full CI/CD pipeline for a Java Spring Boot application: build, containerization, push to Docker Hub and automated deployment on AWS EC2.

> Project built as a hands-on exercise during the [DevOps Bootcamp by TechWorld with Nana](https://www.techworld-with-nana.com/) (2025).
> Implementation, documentation and improvements are my own work.

---

## Pipeline Architecture

```mermaid
graph LR
    A[Git Push] --> B[Jenkins]
    B --> C[Increment Version]
    C --> D[Build JAR - Maven]
    D --> E[Build Docker Image]
    E --> F[Push Docker Hub]
    F --> G[Deploy EC2 via SSH]
    G --> H[Commit Version Bump]

    style B fill:#D24939,color:#fff
    style E fill:#2496ED,color:#fff
    style G fill:#FF9900,color:#fff
```

### Pipeline Stages

| Stage | Action | Tools |
|-------|--------|-------|
| **Increment Version** | Automatically increments the patch version in `pom.xml` | Maven `build-helper` + `versions` plugins |
| **Build JAR** | Compiles the application and creates the executable JAR | Maven (`mvn package`) |
| **Build Image** | Builds the Docker image with the JAR | Docker (multi-stage build) |
| **Push Image** | Pushes the image to Docker Hub with a versioned tag | Docker Hub |
| **Deploy EC2** | Copies `docker-compose.yaml` and deploys via SSH | SSH Agent, `scp`, `docker-compose` |
| **Commit Version** | Commits the version bump back to the repo | Git |

## Infrastructure

```mermaid
graph TB
    subgraph "CI/CD"
        J[Jenkins Server]
    end

    subgraph "Registry"
        DH[Docker Hub]
    end

    subgraph "AWS"
        EC2[EC2 Instance]
        SG[Security Group]
        EC2 --- SG
    end

    J -->|docker push| DH
    J -->|SSH deploy| EC2
    EC2 -->|docker pull| DH
```

## Project Files

```
.
├── Jenkinsfile              # Declarative Jenkins pipeline (5 stages)
├── Dockerfile               # Optimized multi-stage build
├── docker-compose.yaml      # Production stack (app + postgres)
├── deploy.sh                # EC2 deployment script
├── jenkins-shared-library/
│   ├── vars/
│   │   ├── buildJar.groovy      # Wrapper for mvn package
│   │   ├── buildImage.groovy    # Wrapper for docker build
│   │   ├── dockerLogin.groovy   # Docker Hub login via credentials
│   │   └── dockerPush.groovy    # Push image to registry
│   └── src/com/example/
│       └── Docker.groovy        # Reusable class for Docker operations
└── README.md
```

## Jenkinsfile

The pipeline uses a **Jenkins Shared Library** to reuse Docker functions across all projects. This avoids duplicating build/push logic in every Jenkinsfile.

Credentials (Docker Hub, SSH, Git) are managed through the **Jenkins Credentials Store** — never hardcoded.

## Dockerfile

```dockerfile
# Stage 1: Build
FROM maven:3.9-amazoncorretto-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn package -DskipTests

# Stage 2: Runtime
FROM amazoncorretto:17-alpine
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
USER appuser
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### Technical Decisions (Dockerfile)

- **Multi-stage build**: The `build` stage contains Maven and the full JDK (~400MB). The `runtime` stage only has the Alpine JRE (~120MB). The final image is 3x lighter.
- **Non-root user**: `appuser` instead of `root` to limit damage in case of container compromise.
- **`-DskipTests`**: Tests are already run in the Jenkins stage. No need to re-run them during the Docker build.

## EC2 Deployment

Deployment is done via SSH using the Jenkins `sshagent` plugin:

1. Jenkins copies `docker-compose.yaml` and `deploy.sh` to the EC2 instance via `scp`
2. Jenkins executes `deploy.sh` via `ssh`
3. The script runs `docker-compose up -d` which pulls the new image from Docker Hub

### EC2 Instance Prerequisites

- Docker and Docker Compose installed
- Security Group: ports 22 (SSH), 8080 (app), 5432 (postgres — internal only)
- SSH key configured in Jenkins Credentials

## What I Learned

- Structuring a Jenkins pipeline into logical, reusable stages
- Using Jenkins Shared Libraries to factorize code across pipelines
- Managing credentials securely (Jenkins Credentials Store)
- Automating versioning with Maven plugins
- Deploying via SSH from Jenkins to AWS EC2
- The importance of multi-stage builds for optimizing Docker image size

## What I Would Change in Production

- Replace SSH deployment with **Kubernetes** or **ECS** for scalability
- Add **integration tests** and **security scanning** stages (Trivy)
- Use **AWS ECR** instead of Docker Hub to keep images in the same cloud
- Implement **blue-green deployment** for zero downtime
- Add **Slack notifications** for pipeline status

---
