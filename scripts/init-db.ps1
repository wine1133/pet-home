param(
  [string]$MySqlExe = '',
  [string]$User = 'root',
  [string]$Password = 'root'
)
$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot '_common.ps1')

$candidates = @()
if ($MySqlExe) { $candidates += $MySqlExe }
$candidates += @(
  'D:\phpstudy_pro\Extensions\MySQL8.0.12\bin\mysql.exe',
  'C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe',
  'C:\Program Files\MySQL\MySQL Server 5.7\bin\mysql.exe',
  'C:\xampp\mysql\bin\mysql.exe'
)
$cmd = Get-Command mysql.exe -ErrorAction SilentlyContinue
if ($cmd) { $candidates += $cmd.Source }
$mysql = $candidates | Where-Object { $_ -and (Test-Path -LiteralPath $_) } | Select-Object -First 1
if (-not $mysql) { throw '没有找到 mysql.exe。请安装 MySQL，或运行：.\scripts\init-db.ps1 -MySqlExe "你的mysql.exe路径"' }

$sqlPath = Join-Path $script:Root 'database\pet_home.sql'
if (-not (Test-Path -LiteralPath $sqlPath)) { throw "找不到数据库脚本：$sqlPath" }

Write-Host "正在导入数据库 pet_home ..."
$oldPwd = $env:MYSQL_PWD
$oldOutputEncoding = $OutputEncoding
try {
  if ($Password) { $env:MYSQL_PWD = $Password }
  # Windows PowerShell 5.1 默认把管道输出转成 ASCII，这里必须显式设为 UTF-8，避免中文变成问号
  $OutputEncoding = New-Object System.Text.UTF8Encoding($false)
  $content = Get-Content -Raw -Encoding UTF8 -LiteralPath $sqlPath
  $content | & $mysql -u $User --default-character-set=utf8mb4
  if ($LASTEXITCODE -ne 0) { throw "数据库导入失败，返回码 $LASTEXITCODE" }
} finally {
  $OutputEncoding = $oldOutputEncoding
  if ($null -eq $oldPwd) { Remove-Item Env:MYSQL_PWD -ErrorAction SilentlyContinue } else { $env:MYSQL_PWD = $oldPwd }
}
Write-Host '数据库已重置为演示初始数据：10 张表已就绪。'

