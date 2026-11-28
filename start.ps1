$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    if (-not (Get-Command docker -ErrorAction SilentlyContinue)) {
        throw 'Docker is required. Install and start Docker Desktop first.'
    }
    docker info --format '{{.ServerVersion}}' | Out-Null
    if ($LASTEXITCODE -ne 0) { throw 'Docker Engine is not available.' }

    if (-not (Test-Path -LiteralPath '.env')) {
        $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
        try {
            $appBytes = New-Object byte[] 32
            $rootBytes = New-Object byte[] 32
            $rng.GetBytes($appBytes)
            $rng.GetBytes($rootBytes)
            $appPassword = ([BitConverter]::ToString($appBytes)).Replace('-', '').ToLowerInvariant()
            $rootPassword = ([BitConverter]::ToString($rootBytes)).Replace('-', '').ToLowerInvariant()
            $content = "MYSQL_USER=vipgolf`nMYSQL_PASSWORD=$appPassword`nMYSQL_ROOT_PASSWORD=$rootPassword`n"
            $stream = [System.IO.File]::Open((Join-Path $PSScriptRoot '.env'), [System.IO.FileMode]::CreateNew)
            try {
                $bytes = [System.Text.Encoding]::ASCII.GetBytes($content)
                $stream.Write($bytes, 0, $bytes.Length)
            }
            finally { $stream.Dispose() }
        }
        finally { $rng.Dispose() }
        Write-Host 'Created local .env with generated database credentials.'
    }
    else {
        Write-Host 'Using existing .env without changes.'
    }

    docker compose up --build -d
    if ($LASTEXITCODE -ne 0) { throw 'Docker Compose startup failed. Review the output above.' }
    Write-Host 'Containers started. Check startup with: docker compose logs -f vip-golf-app'
}
finally { Pop-Location }
