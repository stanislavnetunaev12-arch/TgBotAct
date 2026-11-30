$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$mavenCommand = Get-Command mvn -ErrorAction SilentlyContinue

if ($mavenCommand) {
    $maven = $mavenCommand.Source
} else {
    # Запасной вариант для машин без Maven в PATH (установка IntelliJ IDEA).
    $maven = Join-Path ${env:ProgramFiles} "JetBrains\IntelliJ IDEA Community Edition 2025.2.2\plugins\maven\lib\maven3\bin\mvn.cmd"
    $javaHome = Join-Path ${env:ProgramFiles} "JetBrains\IntelliJ IDEA Community Edition 2025.2.2\jbr"
    if (Test-Path $javaHome) {
        $env:JAVA_HOME = $javaHome
    }
}

if (-not $maven -or -not (Test-Path $maven)) {
    throw "Не найден Maven. Установите Maven и добавьте его в PATH."
}

$envFile = Join-Path $projectRoot ".env"
$mavenSettings = Join-Path $projectRoot "maven-settings.xml"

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

Push-Location $projectRoot
try {
    if ($args -contains "test") {
        & $maven -s $mavenSettings test
    } else {
        & $maven -s $mavenSettings compile exec:java "-Dexec.mainClass=Main"
    }
} finally {
    Pop-Location
}
