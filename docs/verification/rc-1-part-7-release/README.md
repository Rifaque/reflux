# RC 1 Part 7: the candidate's evidence

Records of the `1.0.0-rc.1` candidate (run 48641121371, commit `77f4aac`) and its checks. Narrative: [RC1-REHEARSAL.md](../../history/RC1-REHEARSAL.md#part-7-qualification-and-release-preparation-baseline). The candidate's files themselves are not in the repository.

| File | What |
| --- | --- |
| `SHA256SUMS`, `manifest.json` | The candidate's own records, as built |
| `release-notes.md`, `store-whats-new.txt` | The notes the workflow stored with the candidate (identical to a fresh `release.py notes` render); the GitHub body and the 452-character store text |
| `attestations.txt` | Independent checksum, `release.py verify`, attestation and certificate checks |
| `apk-badging.txt`, `apk-signature.txt` | The APK's package, versions, permissions and signature (`aapt2`, `apksigner`) |
| `windows-zip-smoke.txt` | The Windows zip's version resources, signing state and a scratch-profile launch |
| `linux-checks.txt` | The `.deb`'s control data, the apt simulation, lintian, and the tarball launch in the Ubuntu QA VM |
