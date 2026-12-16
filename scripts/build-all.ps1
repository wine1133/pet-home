$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot '_common.ps1')

$frontend = Join-Path $script:Root 'frontend'
$backend = Join-Path $script:Root 'backend'
$jar = Join-Path $backend 'target\pet-home-1.0.0.jar'

Write-Host '[1/2] 构建前端并复制到 Spring Boot 静态目录 ...'
Push-Location $frontend
try { & npm.cmd run build } finally { Pop-Location }
if ($LASTEXITCODE -ne 0) { throw '前端构建失败' }

Write-Host '[2/2] 使用 Maven 打包后端 ...'
$oldJava = $env:JAVA_HOME
if (Test-Path -LiteralPath 'D:\java\jdk-17') {
  $env:JAVA_HOME = 'D:\java\jdk-17'
  $env:Path = "$env:JAVA_HOME\bin;$env:Path"
}
Push-Location $backend
try { & mvn.cmd -q -DskipTests package } finally { Pop-Location }
if ($LASTEXITCODE -ne 0) { throw '后端 Maven 打包失败' }
if ($null -eq $oldJava) { Remove-Item Env:JAVA_HOME -ErrorAction SilentlyContinue } else { $env:JAVA_HOME = $oldJava }

Get-Item -LiteralPath $jar | Select-Object FullName, Length, LastWriteTime
Write-Host '构建完成。'
