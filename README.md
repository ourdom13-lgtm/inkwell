# Inkwell

A writer's app: books, chapters, and a quiet place to put words. Offline, no account,
Khmer and English.

Built in the open, phased — see [ROADMAP.md](ROADMAP.md).

## Build

```
./gradlew assembleDebug     # APK at app/build/outputs/apk/debug/
./gradlew testDebugUnitTest
```

CI builds a debug APK on every push and publishes it on tags.

## What v1.0 holds

Library → book → **Overview** / **Plot** / **Bible** / **Timeline** / **Map**, and a
manuscript editor that saves on every keystroke.

- **Plot**: tension across chapters, 1–5, drawn as an arc; the chapter's one-line
  synopsis and draft/revised/done status sit under it.
- **Bible**: characters, extras (walk-ons), props, themes, places. Colour labels come
  from the three colours the app already owns.
- **Timeline**: events in story time with free-text time labels, in a reorderable rail.
- **Map**: places as pins, dragged wherever they belong on the book's own map.
- **Relations**: a family tree. Generations are read off the parent lines; family
  elbows are solid, every other kind of relation is a dashed line coloured by kind.

## Settings

Text size and line spacing apply to the page and are previewed live; auto-snapshot,
keep-awake and auto-hiding toolbar change writing behaviour; backups are one JSON file
you can restore on another phone; reduce motion can override the system. Nothing in
settings is decorative.

## Version numbers

`MAJOR.MINOR.PATCH` — major for a change to the app itself, minor for features,
patch for fixes only. See [VERSIONING.md](VERSIONING.md).

## Design notes

- **Chapters, not documents.** The chapter is the unit a novel is written in.
- **The manuscript is a serif** in both languages (Koh Santepheap, whose Latin is a
  serif). UI stays in DM Sans; the writing surface should not look like a form.
- **Khmer word counting is script-aware.** Space splitting reports 1 for a whole
  Khmer paragraph, so Khmer counts by cluster — see `data/Story.kt`.
- **Saving is invisible.** Every keystroke reaches the model; disk writes are
  debounced and atomic. The only thing the UI says is one quiet word.
- **Snapshots before sync.** Writers lose work to their own edits more often than to
  crashes.
