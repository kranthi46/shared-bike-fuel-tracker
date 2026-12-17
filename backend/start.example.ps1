$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot
$env:GOOGLE_APPLICATION_CREDENTIALS = "C:\Secrets\fuel.json"
$env:ADMIN_UID = "paste-your-Firebase-UID"
$env:CLOUDINARY_URL = "cloudinary://API_KEY:API_SECRET@CLOUD_NAME"
$env:BREVO_KEY = "replace"
$env:BREVO_SENDER = "replace@example.com"
$env:FRONTEND_URL = "http://localhost:5173"
mvn clean test
if ($LASTEXITCODE -eq 0) { mvn spring-boot:run }
