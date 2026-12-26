param([int]$TimeoutSeconds = 60)
$ErrorActionPreference = "Stop"

docker compose up -d
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

$deadline = (Get-Date).AddSeconds($TimeoutSeconds)
while ((Get-Date) -lt $deadline) {
    try {
        $resp = Invoke-RestMethod -Uri "http://localhost:4444/status" -TimeoutSec 3
        if ($resp.value.ready -eq $true) {
            Write-Output "Selenium Grid is ready. Nodes: $($resp.value.nodes.Count)"
            exit 0
        }
    } catch { }
    Start-Sleep -Seconds 2
}

Write-Error "Selenium Grid did not become ready within $TimeoutSeconds seconds."
exit 1
