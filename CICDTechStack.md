# Continuous Integration

## Source Control

- Git
- GitHub

## CI

- GitHub Actions

## Pipeline

```text
Git Push / Pull Request ↓ Compile ↓ Unit Tests ↓ Integration Tests ↓ Code Quality — SonarQube ↓ Dependency / Vulnerability Scan ↓ Build Docker Image ↓ Push Image to Registry
```

## CI Tools

| Purpose             | Tool                      |
|---------------------|---------------------------|
| Source Control      | Git / GitHub              |
| CI                  | GitHub Actions            |
| Build               | Gradle                    |
| Unit Testing        | JUnit 5                   |
| Mocking             | Mockito                   |
| Integration Testing | Testcontainers            |
| Code Quality        | SonarQube Community Build |
| Dependency Scan     | OWASP Dependency-Check    |
| Container Scan      | Trivy                     |
| Container Build     | Docker                    |
| Container Registry  | GitHub Container Registry |

# Continuous Delivery/Deployment

## Kubernetes Deployment

- Kubernetes
- Helm
- Argo CD
- GitOps

```text
GitHub ↓ GitHub Actions ↓ Build & Test ↓ SonarQube ↓ Security Scan ↓ Docker Image ↓ GitHub Container Registry ↓ Update Helm Values ↓ Git Repository ↓ Argo CD ↓ Kubernetes
```

| Purpose            | Tool                      |
|--------------------|---------------------------|
| Containerization   | Docker                    |
| Container Registry | GitHub Container Registry |
| Orchestration      | Kubernetes                |
| Packaging          | Helm                      |
| GitOps CD          | Argo CD                   |

## AWS — Optional

```text
AWS │ ├── EKS │ └── Kubernetes │ ├── ECR │ └── Docker Images │ ├── RDS │ └── PostgreSQL │ ├── ElastiCache │ └── Redis │ ├── MSK │ └── Kafka │ ├── S3 │ └── Object Storage │ └── IAM └── Authentication / Authorization
```

## Complete Architecture

```text
                            Kubernetes Cluster
                                    │
                 ┌──────────────────┼────────────────-──┐
                 │                  │                   │
            API Gateway       Microservices       Infrastructure
                 │                  │                   │
                 │          ┌───────┼───────┐           │
                 │          │       │       │           │
                 │       User    Payment  Merchant      │
                 │       Service  Service  Service      │
                 │                                      │
                 └──────────────────────────────────────┘
                                    │
                             Observability
                                    │
               ┌────────────────────┼────────────────────┐
               │                    │                    │
           Prometheus              Loki                Tempo
               │                    │                    │
               └────────────────────┼────────────────────┘
                                    │
                                  Grafana
```

# How Triggers Work

## Workflow Triggers

| Workflow          | File                | Triggers on push? | When                                                                                                          |
|-------------------|---------------------|-------------------|---------------------------------------------------------------------------------------------------------------|
| **CI**            | `ci.yml`            | ✅ Yes             | Push (or PR) to `main` or `develop`                                                                           |
| **CD**            | `cd.yml`            | ✅ Yes             | Push to `main`, tags like `v1.0.0`, or manual run                                                             |
| **Observability** | `observability.yml` | ⚠️ Only on PRs    | Only if files under `docker/observability/`, `docker-compose.yml`, or `k8s/observability/` change (or manual) |

---

## What Runs When

| Action                      | Trigger | Workflows Run              |
|-----------------------------|---------|----------------------------|
| Push to `main`              | ✅       | CI + CD                    |
| Push to `develop`           | ✅       | CI only                    |
| Push to other branches      | ❌       | Nothing (unless PR opened) |
| Open PR to `main`/`develop` | ✅       | CI runs                    |
| Manual workflow dispatch    | ✅       | Runs selected workflow     |
| Push tag like `v1.0.0`      | ✅       | CD runs                    |

---

## Important Notes

### 🔁 CD Loop Prevention

CD **skips re-running** when the commit message contains: `chore(cd): bump`

This prevents the Helm-tag bot commit from triggering an infinite loop.

### 📂 Requirements

Workflows only run if:

- The repository is hosted on **GitHub**
- **GitHub Actions** is enabled
- The `.github/workflows/` YAML files are committed on the branch you push to

---

## Summary Diagram

```text
Push to main           → CI + CD
Push to develop        → CI only
Push to other branch   → Nothing (unless PR)
Open PR to main/dev    → CI runs
Manual trigger         → Selected workflow
Tag push (v*)          → CD runs
Commit "chore(cd): bump" → CD skips (prevents loop)