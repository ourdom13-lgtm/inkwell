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
