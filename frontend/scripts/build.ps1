$ErrorActionPreference = 'Stop'
$frontend = Split-Path -Parent $PSScriptRoot
$root = Split-Path -Parent $frontend
$src = Join-Path $frontend 'src'
$static = Join-Path $root 'backend\src\main\resources\static'
$staticAssets = Join-Path $static 'assets'
New-Item -ItemType Directory -Force -Path $static,(Join-Path $static 'vendor') | Out-Null
if (Test-Path -LiteralPath $staticAssets) {
  $resolvedRoot = (Resolve-Path -LiteralPath $static).Path
  $resolvedAssets = (Resolve-Path -LiteralPath $staticAssets).Path
  if (-not $resolvedAssets.StartsWith($resolvedRoot, [System.StringComparison]::OrdinalIgnoreCase)) {
    throw "拒绝清理静态资源目录之外的路径：$resolvedAssets"
  }
  Remove-Item -LiteralPath $resolvedAssets -Recurse -Force
}
New-Item -ItemType Directory -Force -Path $staticAssets | Out-Null
foreach ($f in @('index.html','app.js','styles.css')) {
  Copy-Item -LiteralPath (Join-Path $src $f) -Destination (Join-Path $static $f) -Force
}
Copy-Item -Path (Join-Path $src 'assets\*') -Destination $staticAssets -Recurse -Force
Copy-Item -Path (Join-Path $frontend 'vendor\*') -Destination (Join-Path $static 'vendor') -Recurse -Force
Write-Host "Frontend built to $static"
