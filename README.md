# Pipeline CI/CD avec Jenkins

Pipeline CI/CD complete pour une application Java Spring Boot : build, containerisation, push vers Docker Hub et deploiement automatise sur AWS EC2.

> Projet realise dans le cadre du [DevOps Bootcamp TechWorld with Nana](https://www.techworld-with-nana.com/) (2025).
> L'implementation, la documentation et les ameliorations sont mon travail personnel.

---

## Architecture du pipeline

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

### Etapes du pipeline

| Stage | Action | Outils |
|-------|--------|--------|
| **Increment Version** | Incrémente automatiquement la version patch dans le `pom.xml` | Maven `build-helper` + `versions` plugins |
| **Build JAR** | Compile l'application et crée le JAR exécutable | Maven (`mvn package`) |
| **Build Image** | Construit l'image Docker avec le JAR | Docker (multi-stage build) |
| **Push Image** | Pousse l'image vers Docker Hub avec un tag versionné | Docker Hub |
| **Deploy EC2** | Copie le `docker-compose.yaml` et déploie via SSH | SSH Agent, `scp`, `docker-compose` |
| **Commit Version** | Commite le bump de version dans le repo | Git |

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

## Fichiers du projet

```
.
├── Jenkinsfile              # Pipeline declarative Jenkins (5 stages)
├── Dockerfile               # Multi-stage build optimise
├── docker-compose.yaml      # Stack de production (app + postgres)
├── deploy.sh                # Script de deploiement sur EC2
├── jenkins-shared-library/
│   ├── vars/
│   │   ├── buildJar.groovy      # Wrapper pour mvn package
│   │   ├── buildImage.groovy    # Wrapper pour docker build
│   │   ├── dockerLogin.groovy   # Login Docker Hub via credentials
│   │   └── dockerPush.groovy    # Push image vers registry
│   └── src/com/example/
│       └── Docker.groovy        # Classe reutilisable pour les operations Docker
└── README.md
```

## Jenkinsfile

Le pipeline utilise une **Jenkins Shared Library** pour reutiliser les fonctions Docker dans tous les projets. Ca evite de dupliquer la logique de build/push dans chaque Jenkinsfile.

Les credentials (Docker Hub, SSH, Git) sont geres via le **Jenkins Credentials Store** - jamais en dur dans le code.

## Dockerfile

```dockerfile
# Stage 1 : Build
FROM maven:3.9-amazoncorretto-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn package -DskipTests

# Stage 2 : Runtime
FROM amazoncorretto:17-alpine
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
USER appuser
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### Decisions techniques (Dockerfile)

- **Multi-stage build** : Le stage `build` contient Maven et le JDK complet (~400MB). Le stage `runtime` n'a que le JRE Alpine (~120MB). L'image finale est 3x plus legere.
- **User non-root** : `appuser` au lieu de `root` pour limiter les degats en cas de compromission du container.
- **`-DskipTests`** : Les tests sont deja executes dans le stage Jenkins. Pas besoin de les relancer dans le build Docker.

## Deploiement sur EC2

Le deploiement se fait via SSH avec le plugin Jenkins `sshagent` :

1. Jenkins copie `docker-compose.yaml` et `deploy.sh` sur l'instance EC2 via `scp`
2. Jenkins execute `deploy.sh` via `ssh`
3. Le script fait un `docker-compose up -d` qui pull la nouvelle image depuis Docker Hub

### Prerequis sur l'instance EC2

- Docker et Docker Compose installes
- Security Group : ports 22 (SSH), 8080 (app), 5432 (postgres - interne uniquement)
- Cle SSH configuree dans Jenkins Credentials

## Ce que j'ai appris

- Structurer un pipeline Jenkins en stages logiques et reutilisables
- Utiliser les Jenkins Shared Libraries pour factoriser le code entre pipelines
- Gerer les credentials de maniere securisee (Jenkins Credentials Store)
- Automatiser le versioning avec les plugins Maven
- Deployer via SSH depuis Jenkins vers AWS EC2
- L'importance du multi-stage build pour optimiser la taille des images Docker

## Ce que je changerais en production

- Remplacer le deploiement SSH par **Kubernetes** ou **ECS** pour la scalabilite
- Ajouter des stages de **tests d'integration** et **security scanning** (Trivy)
- Utiliser **AWS ECR** au lieu de Docker Hub pour garder les images dans le meme cloud
- Mettre en place un **blue-green deployment** pour zero downtime
- Ajouter des **notifications Slack** pour le statut du pipeline
