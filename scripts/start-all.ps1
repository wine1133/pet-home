param(
  [switch]$NoTunnel,
  [switch]$OpenBrowser,
  [int]$Port = 8080,
  [ValidateSet('auto','cloudflared','tunnelmole')]
  [string]$TunnelProvider = 'auto'
)
$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot '_common.ps1')

$runDir = Join-Path $script:Root 'run'
$logDir = Join-Path $script:Root 'logs'
$uploadDir = Join-Path $script:Root 'uploads'
New-Item -ItemType Directory -Force -Path $runDir, $logDir, $uploadDir | Out-Null

$jar = Join-Path $script:Root 'backend\target\pet-home-1.0.0.jar'
if (-not (Test-Path -LiteralPath $jar)) { throw "找不到后端程序：$jar，请先运行 scripts\build-all.ps1 或确认项目完整。" }

# ---- 启动后端 ----
$backendPidFile = Join-Path $runDir 'backend.pid'
if (Test-Backend $Port) {
  Write-Host "后端已在运行：http://127.0.0.1:$Port"
} else {
  Write-Host '正在启动后端服务 ...'
  $out = Join-Path $logDir 'backend.out.log'
  $err = Join-Path $logDir 'backend.err.log'
  $proc = Start-Process -FilePath 'java' -ArgumentList @('-jar', $jar) -WorkingDirectory $script:Root -WindowStyle Hidden -RedirectStandardOutput $out -RedirectStandardError $err -PassThru
  Set-Content -LiteralPath $backendPidFile -Value $proc.Id -Encoding ascii
  $ready = $false
  for ($i = 0; $i -lt 45; $i++) {
    Start-Sleep -Milliseconds 1000
    if (Test-Backend $Port) { $ready = $true; break }
    if ($proc.HasExited) { break }
  }
  if (-not $ready) {
    Write-Host '后端启动失败，最近日志：'
    Get-Content -LiteralPath $out -Tail 10 -ErrorAction SilentlyContinue
    Get-Content -LiteralPath $err -Tail 10 -ErrorAction SilentlyContinue
    throw '后端没有在 45 秒内就绪。请检查 MySQL 是否已启动、8080 端口是否被占用。'
  }
  Write-Host "后端已启动：http://127.0.0.1:$Port"
}

# ---- 公网隧道 ----
function Stop-SavedTunnelProcess([string]$PidFile) {
  if (Test-Path -LiteralPath $PidFile) {
    try {
      $oldId = [int](Get-Content -LiteralPath $PidFile -ErrorAction SilentlyContinue | Select-Object -First 1)
      $oldProc = Get-Process -Id $oldId -ErrorAction SilentlyContinue
      if ($oldProc) { Stop-Process -Id $oldId -Force -ErrorAction SilentlyContinue }
    } catch {}
  }
}

function Save-Tunnel([string]$Provider, [int]$ProcessId, [string]$Url) {
  Set-Content -LiteralPath (Join-Path $runDir 'public-url.txt') -Value $Url -Encoding ascii
  Set-Content -LiteralPath (Join-Path $runDir 'tunnel-provider.txt') -Value $Provider -Encoding ascii
  $pidFile = if ($Provider -eq 'cloudflared') { 'cloudflared.pid' } else { 'tunnelmole.pid' }
  Set-Content -LiteralPath (Join-Path $runDir $pidFile) -Value $ProcessId -Encoding ascii
}

function Start-CloudflareTunnel {
  $cloudflared = ''
  foreach ($c in @('C:\Program Files (x86)\cloudflared\cloudflared.exe', 'C:\Program Files\cloudflared\cloudflared.exe')) {
    if (Test-Path -LiteralPath $c) { $cloudflared = $c; break }
  }
  if (-not $cloudflared) {
    $cmd = Get-Command cloudflared.exe -ErrorAction SilentlyContinue
    if ($cmd) { $cloudflared = $cmd.Source }
  }
  if (-not $cloudflared) { return $null }

  $cfOut = Join-Path $logDir 'cloudflared.out.log'
  $cfErr = Join-Path $logDir 'cloudflared.err.log'
  Remove-Item -LiteralPath $cfOut, $cfErr -Force -ErrorAction SilentlyContinue
  $cfProc = Start-Process -FilePath $cloudflared -ArgumentList @('tunnel', '--url', "http://127.0.0.1:$Port", '--no-autoupdate') -WorkingDirectory $script:Root -WindowStyle Hidden -RedirectStandardOutput $cfOut -RedirectStandardError $cfErr -PassThru
  $url = ''
  for ($i = 0; $i -lt 18; $i++) {
    Start-Sleep -Milliseconds 1000
    $text = (Read-SharedFile $cfOut) + "`n" + (Read-SharedFile $cfErr)
    $m = [regex]::Match($text, 'https://[a-z0-9-]+\.trycloudflare\.com')
    if ($m.Success) { $url = $m.Value; break }
    if ($cfProc.HasExited) { break }
    if ($text -match '429|provisioning failed|failed with status') { break }
  }
  if ($url) {
    Save-Tunnel 'cloudflared' $cfProc.Id $url
    Write-Host "Cloudflare 公网地址已生成：$url"
    return $url
  }
  if (-not $cfProc.HasExited) { Stop-Process -Id $cfProc.Id -Force -ErrorAction SilentlyContinue }
  return $null
}

function Start-TunnelmoleTunnel {
  $globalRoot = ''
  try { $globalRoot = (& npm.cmd root -g 2>$null | Select-Object -First 1).Trim() } catch {}
  $tmJs = if ($globalRoot) { Join-Path $globalRoot 'tunnelmole\dist\bin\tunnelmole.js' } else { '' }
  if (-not $tmJs -or -not (Test-Path -LiteralPath $tmJs)) {
    Write-Host '正在准备免费公网通道组件 ...'
    & npm.cmd install -g tunnelmole@2.4.4 --silent
    if ($globalRoot) { $tmJs = Join-Path $globalRoot 'tunnelmole\dist\bin\tunnelmole.js' }
  }
  if (-not $tmJs -or -not (Test-Path -LiteralPath $tmJs)) { throw '没有找到可用的公网隧道组件。请检查网络与 Node.js 环境。' }

  $tmOut = Join-Path $logDir 'tunnelmole.out.log'
  $tmErr = Join-Path $logDir 'tunnelmole.err.log'
  Remove-Item -LiteralPath $tmOut, $tmErr -Force -ErrorAction SilentlyContinue
  $tmProc = Start-Process -FilePath 'node' -ArgumentList @($tmJs, "$Port") -WorkingDirectory $script:Root -WindowStyle Hidden -RedirectStandardOutput $tmOut -RedirectStandardError $tmErr -PassThru
  $url = ''
  for ($i = 0; $i -lt 40; $i++) {
    Start-Sleep -Milliseconds 1000
    $text = (Read-SharedFile $tmOut) + "`n" + (Read-SharedFile $tmErr)
    $m = [regex]::Match($text, 'https://[a-z0-9-]+\.tunnelmole\.net')
    if ($m.Success) { $url = $m.Value; break }
    if ($tmProc.HasExited) { break }
  }
  if (-not $url) {
    if (-not $tmProc.HasExited) { Stop-Process -Id $tmProc.Id -Force -ErrorAction SilentlyContinue }
    Write-Host 'Tunnelmole 日志：'
    Get-Content -LiteralPath $tmErr -Tail 10 -ErrorAction SilentlyContinue
    throw '没有在 40 秒内获得公网地址。请稍后重试或检查网络。'
  }
  Save-Tunnel 'tunnelmole' $tmProc.Id $url
  Write-Host "Tunnelmole 公网地址已生成：$url"
  return $url
}

$publicUrl = ''
if (-not $NoTunnel) {
  $urlFile = Join-Path $runDir 'public-url.txt'
  $reuse = $false
  if (Test-Path -LiteralPath $urlFile) {
    foreach ($pf in @('cloudflared.pid', 'tunnelmole.pid')) {
      $pfile = Join-Path $runDir $pf
      if (Test-Path -LiteralPath $pfile) {
        try {
          $oldId = [int](Get-Content -LiteralPath $pfile -ErrorAction SilentlyContinue | Select-Object -First 1)
          $oldProc = Get-Process -Id $oldId -ErrorAction SilentlyContinue
          if ($oldProc -and ($oldProc.ProcessName -like 'cloudflared*' -or $oldProc.ProcessName -like 'node*')) {
            $candidate = (Get-Content -Raw -LiteralPath $urlFile -ErrorAction SilentlyContinue).Trim()
            if ($candidate) { $publicUrl = $candidate; $reuse = $true; break }
          }
        } catch {}
      }
    }
  }
  if ($reuse) {
    Write-Host "公网隧道已在运行：$publicUrl"
  } else {
    Write-Host '正在建立公网访问地址 ...'
    if ($TunnelProvider -eq 'auto' -or $TunnelProvider -eq 'cloudflared') {
      $publicUrl = Start-CloudflareTunnel
    }
    if (-not $publicUrl -and ($TunnelProvider -eq 'auto' -or $TunnelProvider -eq 'tunnelmole')) {
      if ($TunnelProvider -eq 'auto') { Write-Host 'Cloudflare 临时通道繁忙，自动切换到 Tunnelmole ...' }
      $publicUrl = Start-TunnelmoleTunnel
    }
    if (-not $publicUrl) { throw '无法建立公网隧道，请检查网络或使用 -NoTunnel 仅本地启动。' }
  }
}

Write-Host ''
Write-Host '=============================================='
Write-Host "本地地址：http://127.0.0.1:$Port"
if ($publicUrl) {
  Write-Host "公网地址：$publicUrl"
  try { Set-Clipboard -Value $publicUrl } catch {}
}
Write-Host '演示账号：admin / 123456（管理员）'
Write-Host '           zhangsan / 123456（普通用户）'
Write-Host '停止服务：双击 一键停止.bat，或运行 scripts\stop-all.ps1'
Write-Host '=============================================='

if ($OpenBrowser) {
  $openUrl = if ($publicUrl) { $publicUrl } else { "http://127.0.0.1:$Port" }
  Start-Process $openUrl
}
