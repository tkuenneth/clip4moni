# Welcome to Clip4Moni

Clip4Moni manages text snippets. Text snippets are frequently used pieces of text. Instead of countless re-typing, for example, a greeting message, legal information or your address,
just choose it from a menu. The corresponding text is put on the system clipboard. Use *PASTE* in the destination application to insert the text or phrase. 

The app is released under the Apache License 2.0. You can download native installers for Windows and macOS from the [Releases](https://github.com/tkuenneth/clip4moni/releases/latest) section.

## Development

- Run the tests: `./gradlew jvmTest`
- Renew the list of open source licenses after a library change (needs the GitHub CLI): `./gradlew exportLibraryDefinitions -Pgithub.pat=$(gh auth token)`
- Regenerate the app and tray icons (macOS, needs Inkscape): `python3 artwork/render_app_icon.py`
- Regenerate the GitHub social media preview (needs librsvg and ImageMagick): `python3 artwork/render_github_preview.py`
- Regenerate the DMG background (needs librsvg and ImageMagick): `python3 artwork/render_dmg_background.py`
