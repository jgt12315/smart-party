# AI Service Deployment Scripts

This directory contains automated deployment scripts for the AI Service, designed to handle resource constraints and potential interruptions.

## Scripts

1.  **`deploy-ai-service.ps1`** (Recommended for Windows PowerShell)
    *   **Usage**: Run `.\deploy-ai-service.ps1` in PowerShell.
    *   **Features**:
        *   Checks Docker status.
        *   Prunes system and volumes to free space.
        *   Checks memory usage and stops non-essential containers if usage > 90%.
        *   Performs a phased build (pull base image -> build service -> smoke test).
        *   Starts service in isolation, waits 60s for stability check.
        *   Uses `deploy_checkpoint.txt` to resume from interruptions.

2.  **`deploy-ai-service.sh`** (For Git Bash / WSL / Linux)
    *   **Usage**: Run `./deploy-ai-service.sh`.
    *   **Features**: Similar to the PowerShell script, adapted for bash environments.

## Troubleshooting

*   **Docker Connection Error**: If you see `//./pipe/dockerDesktopLinuxEngine`, ensure Docker Desktop is running.
*   **Build Failures**: Check `build-ai-service.log` for detailed error messages.
*   **Checkpoint Reset**: To force a full re-deploy, delete `deploy_checkpoint.txt`.
