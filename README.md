# Welcome to Clip4Moni

Clip4Moni manages text snippets. Text snippets are frequently used pieces of text. Instead of countless re-typing, for example, a greeting message, legal information or your address,
just choose it from a menu. The corresponding text is put on the system clipboard. Use *PASTE* in the destination application to insert the text or phrase. 

The app is released under the Apache License 2.0. You can download native installers for Windows and macOS from the [Releases](https://github.com/tkuenneth/clip4moni/releases/latest) section.

Some Windows 11 PCs block the installer, because a security feature called Smart App Control is turned on. You can still install Clip4Moni:

1. Install Java 21 or newer, for example from [Adoptium](https://adoptium.net).
2. Open PowerShell from the Start menu, paste this line and press Enter:

   ```
   irm https://raw.githubusercontent.com/tkuenneth/clip4moni/main/install.ps1 | iex
   ```

3. Start Clip4Moni from the Start menu.

To update Clip4Moni later, paste the line again. To remove it, delete the folder `%LOCALAPPDATA%\Programs\Clip4Moni` and the Start menu entry. If Clip4Moni starts automatically, also press Windows+R, enter `shell:startup` and delete its entry there.

## Development

- Run the tests: `./gradlew jvmTest`
- Renew the list of open source licenses after a library change (needs the GitHub CLI): `./gradlew exportLibraryDefinitions -Pgithub.pat=$(gh auth token)`
- Regenerate the app and tray icons (macOS, needs Inkscape): `python3 artwork/render_app_icon.py`
- Regenerate the GitHub social media preview (needs librsvg and ImageMagick): `python3 artwork/render_github_preview.py`
- Regenerate the DMG background (needs librsvg and ImageMagick): `python3 artwork/render_dmg_background.py`
