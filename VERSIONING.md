# Version numbers

Inkwell uses `MAJOR.MINOR.PATCH`, and each number means one thing.

| Position | Changes when | Examples |
|---|---|---|
| **1**.2.3 | A major update or change — the app is not the same app afterwards | v0.3 → v1.0 the plotting suite; a redesign; new foundations |
| 1.**2**.3 | A feature, or a few of them | character relations, the settings screen, a new icon |
| 1.2.**3** | Bug fixes and issues only | dark-mode contrast, a crash, a wrong word count |

Rules of thumb:

- **Bump the major** when a writer has to learn something new, or when the shape of
  the app changes. Major versions are rare; going 1.0 → 2.0 should be a moment.
- **Bump the minor** for anything a writer would call "new". If the release notes say
  "new" or "now", it is a minor bump — even when it is small.
- **Bump the patch** when the release notes are only "fixed". A patch release must not
  contain a single new thing, so it is always safe to install.

Two of these go together: a release with both a new thing and fixes is a **minor**
bump, because the patch position is reserved for fixes alone.

## How it is applied

The git tag is the version. `v1.2.3` builds an APK called `inkwell-1.2.3.apk` that
reports version name `1.2.3` and version code `10203`
(`MAJOR × 10000 + MINOR × 100 + PATCH`). The build refuses to publish a release from a
tag that is not `vX.Y.Z`.

## History under this rule

| Version | What it was | Correct? |
|---|---|---|
| v0.1.0 | first build: chapters, word counts, export | minor ✓ |
| v0.1.1 | fixed screen transitions | patch ✓ |
| v0.2.0 | bible, outline, find & replace, DOCX/EPUB | minor ✓ |
| v0.3.0 | project front page, colour labels | minor ✓ |
| v1.0.0 | the plotting suite | major ✓ |
| v1.1.0 | character relations | minor ✓ |
| v1.2.0 | the settings screen | minor ✓ |
| v1.2.1 | download renamed, checksum file dropped | **should have been a minor** — it changed behaviour |
| v1.3.0 | new icon, dark-mode fix | minor ✓ (a new icon is a change; the fix rides along) |
