# CI / CD — GitHub Actions → GHCR → Helm → Argo CD

Pipelines follow `CICDTechStack.md`.

## Workflows

| Workflow | File | Trigger | What it does |
|----------|------|---------|--------------|
| CI | `.github/workflows/ci.yml` | PR / push to `main`/`develop` | Compile → tests + JaCoCo → SonarQube → OWASP Dependency-Check → Docker build + Trivy |
| CD | `.github/workflows/cd.yml` | push to `main`, tags `v*`, manual | Test → build/push GHCR → Trivy → bump Helm `image.tag` → Argo CD syncs |
| Observability | `.github/workflows/observability.yml` | PRs touching obs configs | Validate compose + kustomize |

## Required secrets / vars

| Name | Where | Purpose |
|------|-------|---------|
| `SONAR_TOKEN` | secret | SonarQube analysis |
| `SONAR_HOST_URL` | secret | SonarQube Community Build URL |
| `NVD_API_KEY` | secret | Faster OWASP NVD lookups (optional) |
| `SONAR_ENABLED` | variable | Set `false` to skip Sonar job |

`GITHUB_TOKEN` is enough for GHCR push (package write permission on the workflow).

## Local parity

```bash
./scripts/ci-local.sh              # compile + test + jacoco
./scripts/ci-local.sh --owasp      # + dependency-check
./scripts/docker-build.sh          # local image
./scripts/observability-up.sh      # LGTM stack
./scripts/k8s-deploy.sh gateway    # apply gateway kustomize
```

## GitOps

1. Argo CD Applications live under `k8s/argocd/`.
2. CD updates `helm/gateway-service/values.yaml` image tag.
3. Argo CD watches the repo and syncs the cluster.

Update `repoURL` in the Application manifests to your real GitHub remote before applying.
