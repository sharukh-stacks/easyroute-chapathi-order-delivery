$ErrorActionPreference = 'Stop'

function ConvertFrom-SecurePrompt([string] $Prompt) {
    $secureValue = Read-Host -Prompt $Prompt -AsSecureString
    $pointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secureValue)
    try { [Runtime.InteropServices.Marshal]::PtrToStringBSTR($pointer) }
    finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($pointer) }
}

$adminEmail = Read-Host 'Email address of the active administrator'
$databasePassword = ConvertFrom-SecurePrompt 'PostgreSQL chapathi_app password'
$newPassword = ConvertFrom-SecurePrompt 'New administrator password (minimum 12 characters)'
$confirmPassword = ConvertFrom-SecurePrompt 'Confirm new administrator password'
if ($newPassword -ne $confirmPassword) { throw 'The new passwords do not match.' }
if ($newPassword.Length -lt 12) { throw 'The new administrator password must contain at least 12 characters.' }

$env:DB_URL = 'jdbc:postgresql://localhost:5433/chapathi_orders'
$env:DB_USERNAME = 'chapathi_app'
$env:DB_PASSWORD = $databasePassword
$env:RESET_ADMIN_EMAIL = $adminEmail
$env:RESET_ADMIN_PASSWORD = $newPassword

try {
    Push-Location (Join-Path $PSScriptRoot '..\backend')
    mvn -q -DskipTests compile dependency:build-classpath "-Dmdep.outputFile=target\admin-reset-classpath.txt"
    if ($LASTEXITCODE -ne 0) { throw 'Could not prepare the local password reset tool.' }

    $dependencyClasspath = (Get-Content -Raw 'target\admin-reset-classpath.txt').Trim()
    $classpath = "target\classes;$dependencyClasspath"
    java -cp $classpath com.easyroute.chapathidelivery.user.tool.AdminPasswordResetTool
    if ($LASTEXITCODE -ne 0) { throw 'Administrator password reset failed. Review the message above.' }
} finally {
    Pop-Location
    foreach ($name in 'DB_PASSWORD', 'RESET_ADMIN_EMAIL', 'RESET_ADMIN_PASSWORD') {
        Remove-Item "Env:$name" -ErrorAction SilentlyContinue
    }
    $databasePassword = $null
    $newPassword = $null
    $confirmPassword = $null
}
