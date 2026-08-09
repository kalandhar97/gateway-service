# PowerShell helpers for Windows hosts (mirrors scripts/*.sh).

function Start-Observability {
  param([switch]$Down)
  Push-Location (Split-Path $PSScriptRoot -Parent)
  try {
    New-Item -ItemType Directory -Force -Path logs | Out-Null
    if ($Down) {
      docker compose --profile observability down
      Write-Host "Observability stack stopped."
      return
    }
    docker compose --profile observability up -d
    Write-Host ""
    Write-Host "Grafana     http://localhost:3000  (admin / admin)"
    Write-Host "Prometheus  http://localhost:9090"
    Write-Host "OTLP HTTP   http://localhost:4318"
  } finally {
    Pop-Location
  }
}

function Build-GatewayImage {
  param([string]$Tag = "gateway-service:local")
  Push-Location (Split-Path $PSScriptRoot -Parent)
  try {
    docker build -f Dockerfile -t $Tag .
    Write-Host "Built $Tag"
  } finally {
    Pop-Location
  }
}

function Update-HelmImage {
  param(
    [Parameter(Mandatory = $true)][string]$Repository,
    [Parameter(Mandatory = $true)][string]$Tag,
    [string]$ValuesFile = "helm/gateway-service/values.yaml"
  )
  $root = Split-Path $PSScriptRoot -Parent
  $path = Join-Path $root $ValuesFile
  $content = Get-Content $path -Raw
  $content = [regex]::Replace($content, '(?m)^(\s*repository:\s*).*$', "`${1}$Repository")
  $content = [regex]::Replace($content, '(?m)^(\s*tag:\s*).*$', "`${1}`"$Tag`"")
  Set-Content -Path $path -Value $content -NoNewline
  Write-Host "Updated $ValuesFile → ${Repository}:${Tag}"
}

Export-ModuleMember -Function Start-Observability, Build-GatewayImage, Update-HelmImage
