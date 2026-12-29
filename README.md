# Welcome to Clip4Moni

Clip4Moni manages text snippets. Text snippets are frequently used pieces of text. Instead of countless re-typing, for example, a greeting message, legal information or your address,
just choose it from a menu. The corresponding text is put on the system clipboard. Use *PASTE* in the destination application to insert the text or phrase. 

The app is released under the Apache License 2.0. You can download native installers for Windows and macOS from the [Releases](https://github.com/tkuenneth/clip4moni/releases/latest) section.

If Windows blocks the installer, open PowerShell and paste this line:

```
irm https://raw.githubusercontent.com/tkuenneth/clip4moni/main/install.ps1 | iex
```

It installs the latest version for your user account and replaces an older one. To remove Clip4Moni again, delete the folder `%LOCALAPPDATA%\Programs\Clip4Moni` and its Start menu entry.

## Development

- Run the tests: `./gradlew jvmTest`
- Renew the list of open source licenses after a library change (needs the GitHub CLI): `./gradlew exportLibraryDefinitions -Pgithub.pat=$(gh auth token)`
- Regenerate the app and tray icons (macOS, needs Inkscape): `python3 artwork/render_app_icon.py`
- Regenerate the GitHub social media preview (needs librsvg and ImageMagick): `python3 artwork/render_github_preview.py`
- Regenerate the DMG background (needs librsvg and ImageMagick): `python3 artwork/render_dmg_background.py`
