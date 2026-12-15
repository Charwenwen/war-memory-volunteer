$ErrorActionPreference = 'Stop'
$root = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..'))
$toolsDir = Join-Path $root 'tools'
$mavenDir = Join-Path $toolsDir 'apache-maven-3.9.9'
$mvnCmd = Join-Path $mavenDir 'bin\mvn.cmd'

if (Test-Path -LiteralPath $mvnCmd) {
    Write-Output "Maven 已就绪：$mvnCmd"
    exit 0
}

New-Item -ItemType Directory -Path $toolsDir -Force | Out-Null
$zip = Join-Path $toolsDir 'apache-maven-3.9.9-bin.zip'
$urls = @(
    'https://maven.aliyun.com/repository/public/org/apache/maven/apache-maven/3.9.9/apache-maven-3.9.9-bin.zip',
    'https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.9/apache-maven-3.9.9-bin.zip'
)

$downloaded = $false
foreach ($url in $urls) {
    try {
        Write-Output "正在下载 Maven 3.9.9：$url"
        Invoke-WebRequest -UseBasicParsing -Uri $url -OutFile $zip -TimeoutSec 180
        if ((Test-Path -LiteralPath $zip) -and ((Get-Item -LiteralPath $zip).Length -gt 1000000)) {
            $downloaded = $true
            break
        }
    } catch {
        Write-Output "下载失败，尝试下一个源：$($_.Exception.Message)"
    }
}

if (-not $downloaded) {
    throw 'Maven 3.9.9 下载失败，请检查网络后重试'
}

Expand-Archive -LiteralPath $zip -DestinationPath $toolsDir -Force
if (-not (Test-Path -LiteralPath $mvnCmd)) {
    throw 'Maven 解压后未找到 mvn.cmd'
}

Write-Output "Maven 已安装到：$mavenDir"
