# Release archive: Reflux 0.9.0-beta.3 store assets

As for Beta 2 (DECISIONS.md, "Beta 2 release"), the generated media of this release (captures, store exports, previews: 105 PNG files) are kept **outside Git**: `.gitignore` already ignores `store-assets/**/*.png`, so committing this folder adds only the text that explains, checks and regenerates them.

| | |
| --- | --- |
| Archive | `Reflux-0.9.0-beta.3-store-assets.zip` (the whole release folder except this file: 152 files, stored, paths from the repository root) |
| Size | 102,730,849 bytes |
| SHA-256 | `0ca8490092a65535f52bd5679af317e0a1ddd8f327d20e7c3a044a7533ca3537` |
| Where | **Made, not yet filed:** written to the session's temporary folder on the development PC on 2026-12-02. To keep it, the owner moves it to `Documents/Reflux-release-archives/` (beside Beta 2's) and, if wanted, attaches it to a draft GitHub release as Beta 2's was. Nothing was uploaded. If the temporary copy is gone, re-make it from this folder with the same rule (every file but ARCHIVE.md); its hash will then differ. |
| To restore | Unzip at the repository root: the files land in their places here; then `validate_assets.py store-assets/release-0.9.0-beta.3 --final` and `captures.py verify` work again |

## What the archive holds that Git does not

| Folder | PNG files | Bytes |
| --- | --- | --- |
| `source-screenshots/` (33 captures: 26 emulator, 7 physical Fire TV) | 33 | 59,062,668 |
| `google-play/` (25 exports and graphics) | 25 | 22,631,156 |
| `amazon-appstore/` (10 exports and graphics) | 10 | 6,699,676 |
| `previews/` (contact sheet, store-scale sheet, 35 thumbnails) | 37 | 14,054,067 |

Each export's size and SHA-256 are in README.md, "Asset manifest"; each capture's SHA-256 in `source-screenshots/captures.json`.

## Kept in Git

Every other file of this folder (47 files, about 0.25 MB): the READMEs, `release.json`, `capability-report.md`, `project-profile.md`, `capture-plan.md`, `design-system.md`, `validation-report.md`, `source-screenshots/captures.json` (provenance, with each capture's SHA-256 and the removed captures' reasons), and `working/` (the storyboard generator `build.py`, `campaign.css`, every composition's HTML, the brand SVGs and Manrope with its licence).
