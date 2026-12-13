# A library written by the published Beta 3

Makes `library/src/jvmTest/resources/beta-3/library.db.gz` (QA-01): the library every change of the library's format has to bring through. It is written by the published application's own classes, not by this source tree's, so it has what that version really leaves behind.

Made on 2026-12-13 with `reflux-0.9.0-beta.3-windows-x64.zip` from the GitHub release, whose SHA-256 matched the release's `SHA256SUMS`, and Jellyfin 12.4.0 in a container. It does not have to be made again: a later format is tested by migrating this file.

## What is in it

Two profiles (Alex; Sam, with a PIN), two folders, a Jellyfin server on which each profile has its own account, a library left out of one of them, a film that is in two of the server's libraries, six films and two shows, history for both profiles, favorites, three collections (one of them smart), a corrected match, a pinned version, two finished downloads, recent searches and one setting.

The titles, people and pictures are invented, the media is generated, the server was a throwaway at `127.0.0.1`, and connections are stored as references (`fixture:<source>`), never as a token. `Beta3Library.kt` reads the file in tests.

## Making it again

1. Unpack the published archive and check it against `SHA256SUMS`.
2. Generate short media under the names `MakeLibrary.kt` expects, set `FIXTURE_PASSWORD` to anything, start a Jellyfin container on `127.0.0.1:8096` with it mounted under `/media`, and run `python server.py`.
3. `../../../gradlew -p . run -Pbeta3=<the unpacked archive>`; the arguments are in `MakeLibrary.kt`.

Source, item and server identifiers change with each run, so a new file also means new constants in `Beta3Library.kt`.
