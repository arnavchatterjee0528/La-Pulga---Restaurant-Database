# Creates src/main/resources/sms.local.properties from the example if missing.
$root = Split-Path -Parent $PSScriptRoot
$example = Join-Path $root "src\main\resources\sms.local.properties.example"
$dest = Join-Path $root "src\main\resources\sms.local.properties"

if (-not (Test-Path $example)) {
    Write-Error "Missing: $example"
    exit 1
}

if (Test-Path $dest) {
    Write-Host "Already exists (edit manually): $dest"
    exit 0
}

Copy-Item -Path $example -Destination $dest
Write-Host "Created: $dest"
Write-Host "1) Run Tomcat, then: ngrok http <your-port>"
Write-Host "2) Set sms.publicBaseUrl to https://<ngrok-host>/<context-path> (no trailing slash)"
Write-Host "3) Set sms.mediaSharedSecret to a long random string"
Write-Host "4) Set sms.mmsReceiptImage=true if Twilio From supports MMS"
Write-Host "5) mvn package (or redeploy) and set Twilio keys in sms.properties or this file"
