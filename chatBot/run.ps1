$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$maven = "C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.2\plugins\maven\lib\maven3\bin\mvn.cmd"
$javaHome = "C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.2\jbr"
$envFile = Join-Path $projectRoot ".env"
$mavenSettings = Join-Path $projectRoot "maven-settings.xml"

if (-not (Test-Path $maven)) {
    throw "Не найден Maven по пути $maven"
}

if (-not (Test-Path $javaHome)) {
    throw "Не найден JAVA_HOME по пути $javaHome"
}

Push-Location $projectRoot
try {
    if (Test-Path $envFile) {
        Get-Content $envFile | ForEach-Object {
            $line = $_.Trim()
            if (-not $line -or $line.StartsWith("#")) {
                return
            }

            $separatorIndex = $line.IndexOf("=")
            if ($separatorIndex -le 0) {
                return
            }

            $name = $line.Substring(0, $separatorIndex).Trim()
            $value = $line.Substring($separatorIndex + 1).Trim().Trim("'`"")
            Set-Item -Path "Env:$name" -Value $value
        }
    }

    Set-Item -Path Env:JAVA_HOME -Value $javaHome

    if ($args.Count -gt 0 -and $args[0] -eq "test") {
        & $maven --% -q -s $mavenSettings -Dexec.mainClass=SimpleTest -Dexec.classpathScope=test test-compile exec:java
    } else {
        & $maven --% -q -s $mavenSettings -DskipTests -Dexec.mainClass=Main -Dexec.classpathScope=runtime compile exec:java
    }
} finally {
    Pop-Location
}
