One file for each release, `beta-N.json`. The index, the release's page, its title and description, and Home's
announcement are all made from these files (`scripts/patch-notes.mjs` checks them at build time). Whether a release is
current, earlier, or not yet released comes from `release/published/`, never from these files.

Fields: `slug` (the file's name), `name`, `version`, `summary`, and where they apply `versionCode`, `releaseDate`
(YYYY-MM-DD), `overview[]`, `highlights[]`, `added[]`, `changed[]`, `fixed[]` (each `{ "title", "items": [] }`),
`removed[]`, `platformChanges[]` (`{ "platform", "items": [] }`), `knownIssues[]` (`{ "text", "kind", "fixedIn"? }`; kind `release`, `platform` or `unsupported`; `fixedIn` reads as fixed only once
that version has its publication record),
`compatibility[]`, `credits[]`.
