$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot '_common.ps1')
$runDir = Join-Path $script:Root 'run'

function Stop-FromPidFile([string]$PidFile, [string]$Needle, [string]$Label) {
  if (-not (Test-Path -LiteralPath $PidFile)) { return }
  $raw = (Get-Content -LiteralPath $PidFile -ErrorAction SilentlyContinue | Select-Object -First 1)
  $idNum = 0
  if ([int]::TryParse(($raw -as [string]), [ref]$idNum)) {
    $p = Get-Process -Id $idNum -ErrorAction SilentlyContinue
    if ($p -and $p.ProcessName -like "*$Needle*") {
      Stop-Process -Id $idNum -Force -ErrorAction SilentlyContinue
      Write-Host "$Label 已停止（PID $idNum）"
    }
  }
  Remove-Item -LiteralPath $PidFile -Force -ErrorAction SilentlyContinue
}

Stop-FromPidFile (Join-Path $runDir 'cloudflared.pid') 'cloudflared' 'Cloudflare 公网隧道'
Stop-FromPidFile (Join-Path $runDir 'tunnelmole.pid') 'node' 'Tunnelmole 公网隧道'
Stop-FromPidFile (Join-Path $runDir 'backend.pid') 'java' '后端服务'

# 兜底：如果 8080 端口仍被本项目的 java 占用，也一起停止
$listener = Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1
if ($listener) {
  $procInfo = Get-CimInstance Win32_Process -Filter "ProcessId=$($listener.OwningProcess)" -ErrorAction SilentlyContinue
  if ($procInfo -and $procInfo.CommandLine -like '*pet-home*') {
    Stop-Process -Id $listener.OwningProcess -Force -ErrorAction SilentlyContinue
    Write-Host "后端服务已停止（PID $($listener.OwningProcess)）"
  }
}

Remove-Item -LiteralPath (Join-Path $runDir 'public-url.txt') -Force -ErrorAction SilentlyContinue
Remove-Item -LiteralPath (Join-Path $runDir 'tunnel-provider.txt') -Force -ErrorAction SilentlyContinue
Write-Host '已停止宠物之家本地服务与公网隧道。'
