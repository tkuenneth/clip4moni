& {
    $ErrorActionPreference = 'Stop'
    $ProgressPreference = 'SilentlyContinue'

    $url = 'https://github.com/tkuenneth/clip4moni/releases/latest/download/clip4moni_windows_portable.zip'

    $programs = (New-Object -ComObject Shell.Application).NameSpace('shell:UserProgramFiles').Self.Path
    if (-not $programs) {
        $programs = Join-Path $env:LOCALAPPDATA 'Programs'
    }
    $target = Join-Path $programs 'Clip4Moni'
    $exe = Join-Path $target 'Clip4Moni.exe'

    $shell = New-Object -ComObject WScript.Shell
    $policy = Get-ItemProperty 'HKLM:\SYSTEM\CurrentControlSet\Control\CI\Policy' -ErrorAction SilentlyContinue
    $useJava = $policy.VerifiedAndReputablePolicyState -eq 1
    if ($useJava) {
        $candidates = @()
        if ($env:JAVA_HOME) {
            $candidates += "$env:JAVA_HOME\bin\javaw.exe"
        }
        $candidates += Get-Command javaw.exe -All -ErrorAction SilentlyContinue | ForEach-Object { $_.Source }
        $javaw = $candidates | Where-Object { (Test-Path $_) -and (Get-Item $_).VersionInfo.FileMajorPart -ge 21 } | Select-Object -First 1
        if (-not $javaw) {
            $message = "Clip4Moni needs Java 21 or newer, but it was not found on this PC.`n`nPlease install Java, for example from https://adoptium.net. Then open a new PowerShell window and paste the line again."
            $shell.Popup($message, 0, 'Clip4Moni', 4144) | Out-Null
            return
        }
    }

    $running = Get-CimInstance Win32_Process -Filter "Name='Clip4Moni.exe' OR Name='javaw.exe'" |
        Where-Object { $_.Name -eq 'Clip4Moni.exe' -or "$($_.CommandLine)".Contains($target) }
    if ($running) {
        $shell.Popup('Clip4Moni is running. Please close it and paste the line again.', 0, 'Clip4Moni', 4144) | Out-Null
        return
    }

    $temp = Join-Path ([IO.Path]::GetTempPath()) ([Guid]::NewGuid())
    New-Item -ItemType Directory -Path $temp | Out-Null
    try {
        Write-Host 'Downloading Clip4Moni...'
        $zip = Join-Path $temp 'clip4moni.zip'
        Invoke-WebRequest -Uri $url -OutFile $zip -UseBasicParsing
        Expand-Archive -Path $zip -DestinationPath $temp

        $installer = New-Object -ComObject WindowsInstaller.Installer
        foreach ($product in $installer.RelatedProducts('{9EA9EC7C-F067-3598-85F3-2E308D117D0F}')) {
            Write-Host 'Removing the previous Clip4Moni installation. Windows will ask for your permission.'
            $uninstall = Start-Process msiexec.exe -ArgumentList '/uninstall', $product, '/passive', '/norestart' -Wait -PassThru
            if ($uninstall.ExitCode -notin 0, 3010) {
                $shell.Popup('The previous Clip4Moni installation could not be removed. Please uninstall it under "Installed apps" and paste the line again.', 0, 'Clip4Moni', 4144) | Out-Null
                return
            }
        }

        New-Item -ItemType Directory -Path $programs -Force | Out-Null
        if (Test-Path $target) {
            Remove-Item -Path $target -Recurse -Force
        }
        Copy-Item -Path (Join-Path $temp 'Clip4Moni') -Destination $target -Recurse
    } finally {
        Remove-Item -Path $temp -Recurse -Force
    }

    $menu = Join-Path ([Environment]::GetFolderPath('Programs')) 'Clip4Moni.lnk'
    $shortcut = $shell.CreateShortcut($menu)
    if ($useJava) {
        $app = Join-Path $target 'app'
        $config = Get-Content (Join-Path $app 'Clip4Moni.cfg')
        $options = $config -match '^java-options=' -replace '^java-options=' | ForEach-Object { '"' + $_.Replace('$APPDIR', $app) + '"' }
        $mainClass = $config -match '^app\.mainclass=' -replace '^app\.mainclass='
        $shortcut.TargetPath = $javaw
        $shortcut.Arguments = "$options -cp `"$app\*`" $mainClass"
    } else {
        $shortcut.TargetPath = $exe
    }
    $shortcut.IconLocation = "$exe,0"
    $shortcut.WorkingDirectory = $target
    $shortcut.Save()

    $autostart = Join-Path ([Environment]::GetFolderPath('Startup')) 'Clip4Moni.lnk'
    if ($shell.Popup('Do you want Clip4Moni to start automatically when you sign in to Windows?', 0, 'Clip4Moni', 4132) -eq 6) {
        Copy-Item -Path $menu -Destination $autostart -Force
    } elseif (Test-Path $autostart) {
        Remove-Item -Path $autostart
    }

    Write-Host "Clip4Moni is installed in $target. You can start it from the Start menu."
}
