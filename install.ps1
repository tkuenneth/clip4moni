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

    if (Get-Process -Name Clip4Moni -ErrorAction SilentlyContinue) {
        throw 'Clip4Moni is running. Please close it and try again.'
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
                throw 'The previous Clip4Moni installation could not be removed. Please uninstall it under "Installed apps" and try again.'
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
    $shortcut = (New-Object -ComObject WScript.Shell).CreateShortcut($menu)
    $shortcut.TargetPath = $exe
    $shortcut.WorkingDirectory = $target
    $shortcut.Save()

    Write-Host "Clip4Moni is installed in $target. You can start it from the Start menu."
}
