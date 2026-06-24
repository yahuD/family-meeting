# 家晤后端打包脚本
# 用法: .\build.ps1           → 打包
#       .\build.ps1 -Clean    → 清理后打包

param([switch]$Clean)

$env:JAVA_HOME = "D:\Program Files\Java\jdk-17.0.15"

$mvnw = Join-Path $PSScriptRoot "mvnw.cmd"

if ($Clean) {
    & $mvnw clean package -DskipTests
} else {
    & $mvnw package -DskipTests
}
