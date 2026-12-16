$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$frontend = Join-Path $root 'frontend'
$src = Join-Path $frontend 'src'
$pagesSrc = Join-Path $frontend 'pages'
$docs = Join-Path $root 'docs'
New-Item -ItemType Directory -Force -Path $docs | Out-Null

function Reset-Directory([string]$Target) {
  if (-not (Test-Path -LiteralPath $Target)) { New-Item -ItemType Directory -Force -Path $Target | Out-Null; return }
  $resolvedRoot = (Resolve-Path -LiteralPath $docs).Path
  $resolvedTarget = (Resolve-Path -LiteralPath $Target).Path
  if (-not $resolvedTarget.StartsWith($resolvedRoot, [System.StringComparison]::OrdinalIgnoreCase)) {
    throw "Refuse to clean path outside docs: $resolvedTarget"
  }
  Remove-Item -LiteralPath $resolvedTarget -Recurse -Force
  New-Item -ItemType Directory -Force -Path $Target | Out-Null
}

$assetsDir = Join-Path $docs 'assets'
$vendorDir = Join-Path $docs 'vendor'
Reset-Directory $assetsDir
Reset-Directory $vendorDir
Copy-Item -Path (Join-Path $src 'assets\*') -Destination $assetsDir -Recurse -Force
Copy-Item -Path (Join-Path $frontend 'vendor\*') -Destination $vendorDir -Recurse -Force

$css = Get-Content -Raw -Encoding UTF8 (Join-Path $src 'styles.css')
$cssAdd = @(
  '',
  '',
  '/* GitHub Pages 静态演示标识 */',
  '.pages-demo-badge{position:fixed;right:18px;bottom:18px;z-index:80;display:flex;align-items:center;gap:8px;padding:9px 14px;border-radius:999px;background:rgba(16,46,41,.92);color:#fff;font-size:12px;line-height:1;box-shadow:0 12px 30px rgba(16,46,41,.25);backdrop-filter:blur(8px)}',
  '.pages-demo-badge a{color:#f6d978;font-weight:700}',
  '.pages-demo-badge i{width:7px;height:7px;border-radius:50%;background:#f29b73;display:inline-block}',
  '@media(max-width:600px){.pages-demo-badge{left:12px;right:12px;bottom:12px;justify-content:center;font-size:11px}}'
) -join "`n"
Set-Content -LiteralPath (Join-Path $docs 'styles.css') -Value ($css + $cssAdd) -Encoding utf8

$app = Get-Content -Raw -Encoding UTF8 (Join-Path $src 'app.js')
$app = $app.Replace("'/assets/", "'./assets/")
Set-Content -LiteralPath (Join-Path $docs 'app.js') -Value $app -Encoding utf8

$html = Get-Content -Raw -Encoding UTF8 (Join-Path $src 'index.html')
$html = $html.Replace('class="stray-uploader" action="/api/upload/image"', 'class="stray-uploader" action="#" :http-request="mockUpload"')
$html = $html.Replace('placeholder="/assets/', 'placeholder="./assets/')
$html = $html.Replace('<script src="./app.js?v=20261216f"></script>', '<script src="./mock-api.js?v=20261216"></script>' + "`n" + '<script src="./app.js?v=20261216f"></script>')
$html = $html.Replace('</body>', '  <div class="pages-demo-badge"><i></i><span>GitHub Pages 静态演示 · 数据刷新后恢复</span><a href="https://github.com/wine1133/pet-home" target="_blank" rel="noopener">源码仓库</a></div>' + "`n" + '</body>')
Set-Content -LiteralPath (Join-Path $docs 'index.html') -Value $html -Encoding utf8

Copy-Item -LiteralPath (Join-Path $pagesSrc 'mock-api.js') -Destination (Join-Path $docs 'mock-api.js') -Force
Set-Content -LiteralPath (Join-Path $docs '.nojekyll') -Value '' -Encoding ascii
Write-Host "GitHub Pages static site generated: $docs"
