# Forwards public HTTPS to local Tomcat. After it starts, copy the "Forwarding" https URL.
param(
    [int] $TomcatHttpPort = 8080
)

Write-Host ""
Write-Host "Tomcat HTTP port: $TomcatHttpPort"
Write-Host "After ngrok shows a URL like https://xxxx.ngrok-free.app :"
Write-Host "  sms.publicBaseUrl = https://xxxx.ngrok-free.app/<YOUR-WAR-CONTEXT>"
Write-Host "  (no trailing slash; include context path if not deployed as ROOT)"
Write-Host "Then: set sms.mediaSharedSecret (32+ chars), rebuild WAR, restart Tomcat."
Write-Host ""
if (-not (Get-Command ngrok -ErrorAction SilentlyContinue)) {
    Write-Error "ngrok not found in PATH. Install from https://ngrok.com/download"
    exit 1
}
& ngrok http $TomcatHttpPort
