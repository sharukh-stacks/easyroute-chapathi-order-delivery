$ErrorActionPreference = 'Stop'

function ConvertFrom-SecurePrompt([string] $Prompt) {
    $secureValue = Read-Host -Prompt $Prompt -AsSecureString
    $pointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secureValue)
    try { [Runtime.InteropServices.Marshal]::PtrToStringBSTR($pointer) }
    finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($pointer) }
}

$databasePassword = ConvertFrom-SecurePrompt 'PostgreSQL chapathi_app password'
$adminEmail = Read-Host 'First administrator email'
$adminPassword = ConvertFrom-SecurePrompt 'First administrator password (minimum 12 characters)'
if ($adminPassword.Length -lt 12) { throw 'Administrator password must contain at least 12 characters.' }

$jwtSecretPath = Join-Path $PSScriptRoot '..\.jwt-secret'
if (Test-Path $jwtSecretPath) {
    $jwtSecret = (Get-Content -Raw $jwtSecretPath).Trim()
} else {
    $jwtBytes = New-Object byte[] 32
    $rng = [Security.Cryptography.RandomNumberGenerator]::Create()
    try { $rng.GetBytes($jwtBytes) } finally { $rng.Dispose() }
    $jwtSecret = [Convert]::ToBase64String($jwtBytes)
    Set-Content -Path $jwtSecretPath -Value $jwtSecret -NoNewline
    [Array]::Clear($jwtBytes, 0, $jwtBytes.Length)
}

$env:DB_URL = 'jdbc:postgresql://localhost:5433/chapathi_orders'
$env:DB_USERNAME = 'chapathi_app'
$env:DB_PASSWORD = $databasePassword
$env:JWT_SECRET = $jwtSecret
$env:BOOTSTRAP_ADMIN_EMAIL = $adminEmail
$env:BOOTSTRAP_ADMIN_PASSWORD = $adminPassword

try {
    Push-Location (Join-Path $PSScriptRoot '..\backend')
    mvn spring-boot:run
} finally {
    Pop-Location
    foreach ($name in 'DB_PASSWORD', 'JWT_SECRET', 'BOOTSTRAP_ADMIN_PASSWORD', 'BOOTSTRAP_ADMIN_EMAIL') {
        Remove-Item "Env:$name" -ErrorAction SilentlyContinue
    }
    $databasePassword = $null
    $adminPassword = $null
    $jwtSecret = $null
}
