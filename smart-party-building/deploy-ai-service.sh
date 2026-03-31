#!/bin/bash
set -euo pipefail

# Configuration
LOG_FILE="/tmp/deploy.log"
CHECKPOINT_FILE="/tmp/deploy_checkpoint"
COMPOSE_FILE="docker-compose.dev.yml"
SERVICE_NAME="ai-service"

log() {
    echo "[$(date +'%Y-%m-%d %H:%M:%S')] $1" | tee -a "$LOG_FILE"
}

check_checkpoint() {
    if grep -q "$1" "$CHECKPOINT_FILE" 2>/dev/null; then
        log "Skipping step: $1 (Already completed)"
        return 0
    fi
    return 1
}

set_checkpoint() {
    echo "$1" >> "$CHECKPOINT_FILE"
    log "Checkpoint reached: $1"
}

# 0. Pre-flight Check
if ! docker info >/dev/null 2>&1; then
    log "ERROR: Docker is not running!"
    exit 1
fi

# 1. Resource Release
if ! check_checkpoint "RESOURCE_RELEASE"; then
    log "Starting Resource Release..."
    
    docker system prune -af
    docker volume prune -f
    
    # Check Memory (Linux specific, might need adjustment for Windows/Mac)
    if [ -f /proc/meminfo ]; then
        mem_total=$(grep MemTotal /proc/meminfo | awk '{print $2}')
        mem_free=$(grep MemAvailable /proc/meminfo | awk '{print $2}')
        usage=$(( (mem_total - mem_free) * 100 / mem_total ))
        
        if [ "$usage" -gt 90 ]; then
            log "High memory usage ($usage%). Stopping non-essential containers..."
            docker stop $(docker ps -q) || true
        fi
    fi
    
    set_checkpoint "RESOURCE_RELEASE"
fi

# 2. Phased Build
if ! check_checkpoint "BUILD_PHASE"; then
    log "Starting Build Phase..."
    
    docker pull python:3.9-slim
    
    log "Building $SERVICE_NAME..."
    if ! docker-compose -f "$COMPOSE_FILE" build --no-cache "$SERVICE_NAME" > build-ai-service.log 2>&1; then
        log "ERROR: Build failed. See build-ai-service.log"
        exit 1
    fi
    
    set_checkpoint "BUILD_PHASE"
fi

# 3. Dependency Check
if ! check_checkpoint "DEPENDENCY_CHECK"; then
    log "Running Dependency Check..."
    
    # Smoke Test
    if ! docker-compose -f "$COMPOSE_FILE" run --rm --entrypoint "python -c 'import torch; print(\"Torch OK\")'" "$SERVICE_NAME"; then
        log "ERROR: Smoke test failed"
        exit 1
    fi
    
    set_checkpoint "DEPENDENCY_CHECK"
fi

# 4. Start Phase
if ! check_checkpoint "START_PHASE"; then
    log "Starting Service..."
    
    docker-compose -f "$COMPOSE_FILE" up -d --no-deps "$SERVICE_NAME"
    
    log "Waiting 60s for stability..."
    sleep 60
    
    if docker ps --format "{{.Status}}" --filter "name=smart-party-ai" | grep -q "Restarting"; then
        log "ERROR: Container is restarting!"
        docker logs smart-party-ai --tail 20
        exit 1
    fi
    
    log "Service stable. Starting remaining stack..."
    docker-compose -f "$COMPOSE_FILE" up -d
    
    set_checkpoint "START_PHASE"
fi

log "Deployment Successful!"
