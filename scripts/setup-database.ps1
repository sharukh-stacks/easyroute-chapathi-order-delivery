$ErrorActionPreference = 'Stop'
$psql = 'C:\Program Files\PostgreSQL\18\bin\psql.exe'
if (-not (Test-Path $psql)) { throw "PostgreSQL 18 psql client was not found at $psql" }
$sqlFile = Join-Path $PSScriptRoot '..\database\setup.sql'
& $psql -h localhost -p 5433 -U postgres -d postgres -W -f $sqlFile
if ($LASTEXITCODE -ne 0) { throw 'PostgreSQL setup did not finish successfully. Review the psql message above.' }
