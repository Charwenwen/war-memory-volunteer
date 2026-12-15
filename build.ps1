$ErrorActionPreference = 'Stop'
$root = $PSScriptRoot

Write-Output '[1/3] 构建 Vue 前端...'
Push-Location (Join-Path $root 'frontend')
try {
    if (-not (Test-Path -LiteralPath 'node_modules')) {
        & npm.cmd install --no-audit --no-fund
        if ($LASTEXITCODE -ne 0) { throw 'npm install 失败' }
    }
    & npm.cmd run build
    if ($LASTEXITCODE -ne 0) { throw 'Vue 生产构建失败' }
} finally {
    Pop-Location
}

Write-Output '[2/3] 同步前端资源到 Spring Boot...'
$dist = Join-Path $root 'frontend\dist'
$static = Join-Path $root 'backend\src\main\resources\static'
if (Test-Path -LiteralPath $static) {
    Remove-Item -LiteralPath $static -Recurse -Force
}
New-Item -ItemType Directory -Path $static -Force | Out-Null
Copy-Item -Path (Join-Path $dist '*') -Destination $static -Recurse -Force

Write-Output '[3/3] 打包 Spring Boot 应用...'
$maven = Join-Path $root 'tools\apache-maven-3.9.9\bin\mvn.cmd'
$settings = Join-Path $root 'tools\maven-settings.xml'
if (-not (Test-Path -LiteralPath $maven)) {
    & (Join-Path $root 'scripts\ensure-maven.ps1')
    if ($LASTEXITCODE -ne 0) { throw 'Maven 准备失败' }
}
Push-Location (Join-Path $root 'backend')
try {
    & $maven -s $settings -q -DskipTests package
    if ($LASTEXITCODE -ne 0) { throw 'Maven 打包失败' }
} finally {
    Pop-Location
}

Write-Output '构建完成：backend\target\memory-site-1.0.0.jar'
