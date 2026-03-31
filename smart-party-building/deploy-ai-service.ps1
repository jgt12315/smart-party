# deploy-ai-service.ps1
# Automated Deployment Script for AI Service with Resource Management & Fault Tolerance

$ErrorActionPreference = "Stop"
$LogFile = "deploy.log"
$CheckpointFile = "deploy_checkpoint.txt"
$ComposeFile = "docker-compose.dev.yml"
$ServiceName = "ai-service"
$ImageName = "smart-party-ai:v1"

# Ensure we are in the script directory
Set-Location $PSScriptRoot
$PROJECT_ROOT = $PSScriptRoot
$AI_MODULE_PATH = Resolve-Path "$PROJECT_ROOT\..\AI_Module"

function Log-Message {
    param([string]$Message)
    $Timestamp = Get-Date -Format "yyyy-MM-dd HH:mm:ss"
    $LogEntry = "[$Timestamp] $Message"
    Write-Host $LogEntry -ForegroundColor Cyan
    $LogEntry | Out-File -FilePath $LogFile -Append -Encoding utf8
}

function Log-Error {
    param([string]$Message)
    $Timestamp = Get-Date -Format "yyyy-MM-dd HH:mm:ss"
    $LogEntry = "[$Timestamp] [ERROR] $Message"
    Write-Host $LogEntry -ForegroundColor Red
    $LogEntry | Out-File -FilePath $LogFile -Append -Encoding utf8
}

function Check-Checkpoint {
    param([string]$StepName)
    if (Test-Path $CheckpointFile) {
        $CompletedSteps = Get-Content $CheckpointFile
        if ($CompletedSteps -contains $StepName) {
            return $true
        }
    }
    return $false
}

function Set-Checkpoint {
    param([string]$StepName)
    $StepName | Out-File -FilePath $CheckpointFile -Append -Encoding utf8
    Log-Message "Checkpoint '$StepName' saved."
}

# 0. Check Docker Status
Log-Message "Checking Docker status..."
docker info > $null 2>&1
if ($LASTEXITCODE -ne 0) {
    Log-Error "Docker is not running. Please start Docker Desktop and try again."
    exit 1
}

# 1. Resource Release
if (-not (Check-Checkpoint "RESOURCE_RELEASE")) {
    Log-Message "Starting Resource Release..."
    
    # Prune System (Optional, can be aggressive)
    Log-Message "Pruning Docker build cache and stopped containers..."
    try {
        docker system prune -f > $null 2>&1
    } catch {
        Log-Message "WARNING: Failed to prune system. Continuing..."
    }
    
    Set-Checkpoint "RESOURCE_RELEASE"
}

# 2. Build Phase
$ImageExists = docker images -q $ImageName
if (-not (Check-Checkpoint "BUILD_PHASE") -or -not $ImageExists) {
    Log-Message "Starting Build Phase..."
    Log-Message "Building image $ImageName from $AI_MODULE_PATH..."
    
    if (-not (Test-Path $AI_MODULE_PATH)) {
        Log-Error "AI Module path not found: $AI_MODULE_PATH"
        exit 1
    }

    try {
        # Execute Docker Build
        $BuildCmd = "docker build -t $ImageName -f `"$AI_MODULE_PATH\Dockerfile`" `"$AI_MODULE_PATH`""
        Log-Message "Executing: $BuildCmd"
        Invoke-Expression $BuildCmd
        
        if ($LASTEXITCODE -ne 0) { throw "Build command failed with exit code $LASTEXITCODE" }
        
        # Verify image was created
        if (-not (docker images -q $ImageName)) {
            throw "Image $ImageName was not found after build."
        }
        
    } catch {
        Log-Error "Build failed: $_"
        exit 1
    }
    
    Set-Checkpoint "BUILD_PHASE"
} else {
    Log-Message "Skipping Build Phase (Checkpoint exists and image found)."
}

# 3. Start Phase
Log-Message "Starting Services..."

try {
    # Check if mysql is running, if not start it first to avoid timeouts
    Log-Message "Ensuring database is ready..."
    docker-compose -f $ComposeFile up -d mysql
    
    # Start AI Service
    Log-Message "Recreating $ServiceName..."
    docker-compose -f $ComposeFile up -d --no-deps --force-recreate $ServiceName
    
    if ($LASTEXITCODE -ne 0) { throw "Failed to start $ServiceName" }
    
    Log-Message "Waiting 10s for service initialization..."
    Start-Sleep -Seconds 10
    
    # Check status
    $status = docker inspect --format="{{.State.Status}}" smart-party-ai
    if ($status -ne "running") {
        Log-Error "Container smart-party-ai is in state: $status"
        Log-Error "Recent logs:"
        docker logs --tail 20 smart-party-ai
        exit 1
    }
    
    Log-Message "$ServiceName is running. Starting full stack..."
    docker-compose -f $ComposeFile up -d
    
} catch {
    Log-Error "Start phase failed: $_"
    exit 1
}

Log-Message "Deployment Completed Successfully!"
