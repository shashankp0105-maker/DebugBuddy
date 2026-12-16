param([ValidateSet('Launch','Configure','Health','Import','Shortcut')][string]$Mode='Launch')
$ErrorActionPreference = 'Stop'
$root = $PSScriptRoot
$folder = Join-Path $env:LOCALAPPDATA 'DebugBuddy'
$config = Join-Path $folder 'settings.json'
$names = @('DEBUGBUDDY_DB_URL','DEBUGBUDDY_DB_USER','DEBUGBUDDY_DB_PASSWORD','DEBUGBUDDY_OLLAMA_MODEL')
function Set-SettingEnv($s) {
    foreach ($name in $names) { [Environment]::SetEnvironmentVariable($name,$null,'Process') }
    $env:DEBUGBUDDY_OLLAMA_MODEL = [string]$s.model
    if ($s.storage -eq 'postgres') {
        $env:DEBUGBUDDY_DB_URL = [string]$s.url
        $env:DEBUGBUDDY_DB_USER = [string]$s.user
        $secret = if ($s.secret) { ConvertTo-SecureString -String $s.secret } else { Read-Host 'Database password' -AsSecureString }
        $env:DEBUGBUDDY_DB_PASSWORD = [System.Net.NetworkCredential]::new('', $secret).Password
    }
}
try {
    Set-Location -LiteralPath $root
    if ($Mode -eq 'Shortcut') {
        $desktop=[Environment]::GetFolderPath('DesktopDirectory')
        $shell=New-Object -ComObject WScript.Shell
        $shortcut=$shell.CreateShortcut((Join-Path $desktop 'DebugBuddy.lnk'))
        $shortcut.TargetPath=Join-Path $root 'LAUNCH_DEBUGBUDDY.bat'
        $shortcut.WorkingDirectory=$root
        $shortcut.IconLocation=(Join-Path $root 'DebugBuddy.ico')+',0'
        $shortcut.Description='DebugBuddy - Laugh. Learn. Debug.'
        $shortcut.Save()
        Write-Host 'Desktop shortcut created.'; exit 0
    }
    if ($env:JAVA_HOME -and (Test-Path (Join-Path $env:JAVA_HOME 'bin\java.exe'))) { $java=Join-Path $env:JAVA_HOME 'bin\java.exe' }
    else { $java=(Get-Command java.exe -ErrorAction Stop).Source }
    if (!(Test-Path 'DebugBuddy.jar')) { throw 'DebugBuddy.jar is missing. Run BUILD_WINDOWS.bat.' }
    $s=[pscustomobject]@{storage='local';url='';user='';secret='';model='qwen2.5-coder:1.5b'}
    if (Test-Path -LiteralPath $config) { $s=Get-Content -LiteralPath $config -Raw | ConvertFrom-Json }
    if ($Mode -eq 'Configure') {
        Write-Host 'DEBUGBUDDY 5.0 - CONNECTION SETUP' -ForegroundColor Cyan
        $choice=Read-Host 'Choose 1 for PostgreSQL or 2 for local file'
        if ($choice -notin @('1','2')) { throw 'Choose 1 or 2. Settings not changed.' }
        $model=Read-Host "Ollama model [default: $($s.model)]"
        if (!$model) { $model=$s.model }; if (!$model) { $model='qwen2.5-coder:1.5b' }
        $candidate=[pscustomobject]@{storage='local';url='';user='';secret='';model=$model}
        if ($choice -eq '1') {
            $candidate.storage='postgres'
            $candidate.url='jdbc:postgresql://localhost:5432/debugbuddy'
            $candidate.user='debugbuddy_user'
            $secret=Read-Host 'Enter the password for debugbuddy_user' -AsSecureString
            $candidate.secret=ConvertFrom-SecureString -SecureString $secret
            Set-SettingEnv $candidate
            & $java -cp 'DebugBuddy.jar;lib/*' debugbuddy.ReleaseTools --health
            if ($LASTEXITCODE -ne 0) { throw 'Connection test failed. Existing settings were not changed.' }
            if ((Read-Host 'Remember password encrypted for this Windows account? (y/N)') -ne 'y') { $candidate.secret='' }
        }
        New-Item -ItemType Directory -Path $folder -Force | Out-Null
        $temp=Join-Path $folder ('settings-'+[guid]::NewGuid().ToString()+'.tmp')
        try { $candidate | ConvertTo-Json | Set-Content -LiteralPath $temp -Encoding UTF8; Move-Item -LiteralPath $temp -Destination $config -Force } finally { if(Test-Path -LiteralPath $temp){Remove-Item -LiteralPath $temp -Force} }
        Write-Host 'Settings saved outside your project. Run LAUNCH_DEBUGBUDDY.bat.' -ForegroundColor Green
        exit 0
    }
    if (!(Test-Path -LiteralPath $config)) { Write-Host 'No saved settings. Using local mode. Run SETUP_WINDOWS.bat for PostgreSQL.' }
    Set-SettingEnv $s
    if ($Mode -eq 'Health') { & $java -cp 'DebugBuddy.jar;lib/*' debugbuddy.ReleaseTools --health; exit $LASTEXITCODE }
    if ($Mode -eq 'Import') {
        if ($s.storage -ne 'postgres') { throw 'Configure PostgreSQL first.' }
        Write-Host 'Close other DebugBuddy windows first. This copies ALL local profiles and diagnostics into your configured PostgreSQL database. Local files are retained.'
        if ((Read-Host 'Type IMPORT to confirm') -cne 'IMPORT') { Write-Host 'Cancelled. No records changed.'; exit 0 }
        & $java -cp 'DebugBuddy.jar;lib/*' debugbuddy.ReleaseTools --import-confirmed; exit $LASTEXITCODE
    }
    & $java -cp 'DebugBuddy.jar;lib/*' debugbuddy.Main
    exit $LASTEXITCODE
} catch { Write-Host "Launcher error: $($_.Exception.Message)" -ForegroundColor Red; exit 1 }
finally { foreach ($name in $names) { [Environment]::SetEnvironmentVariable($name,$null,'Process') } }
