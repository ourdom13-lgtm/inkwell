# Roadmap

Ordered by what stops a writer finishing a manuscript, not by what is fun to build.

## v0.1 — shipped
- Library of books, per-book word goals and progress
- Chapters: create, rename, reorder, delete, per-chapter word counts
- Writing surface: serif manuscript, fading chrome, live count, read time
- Autosave (debounced, atomic write), snapshots with restore
- Export book/chapter as `.txt` or `.md`
- Khmer + English, light/dark/system

## v0.2 — shipped
- **Characters and places**: name, role, one line to read mid-chapter, longer notes;
  reachable from a tab in the book *and* from the writing screen
- **Outline**: a synopsis per chapter, draft/revised/done status, reorder
- **Find & replace** across a book, case optional, with a snapshot of every chapter it
  changes before it changes it
- **DOCX and EPUB export** written directly as zip+XML, with tests that unzip the
  output and check what readers require

## v0.3 — the front page (shipped)
- **Overview tab**: the book opens on what it is about, where the work stands (words,
  chapters done, read time) and a sun card that returns to the last chapter touched
- Chapters folded into that overview rather than living behind their own tab
- Colour labels on characters and places, drawn from the three colours we already had
- Book-level synopsis, separate from each chapter's outline line

Structure informed by reading how Fortelling organises a project. Their visual
language was not taken: the cream palette, DM Sans and the manuscript type stay ours.

## v0.3 next — shape
- Beat templates (three-act, Save the Cat, Hero's journey) as optional scaffolds
- Drag to reorder chapters (currently up/down), on the outline board
- Scene breakdown inside a chapter (a chapter is rarely one scene)
- Search inside the library and inside a book's text

## v1.0 — the plotting suite (shipped)
- **Bible**: characters, extras, props, themes and places in one place, with a plus on
  every section
- **Timeline**: events in story time, free-text time labels, reorderable, pinnable to
  a chapter
- **Plot**: the tension arc drawn from each chapter's own 1–5, with the outline and
  status underneath — the old Outline tab folded in here
- **Map**: the book's own map, pins dragged into place, unplaced places laid out on a
  ring so the map is never empty

## v1.1 — who is related to whom (shipped)
- **Relationship tree**: rows are generations, worked out from the parent lines; family
  edges are drawn as elbows, everything else as dashed lines coloured by kind
- Relations are typed: parent, sibling, married, lover, friend, rival, mentor, other,
  each directional or not, with a note
- Deleting a character takes their lines with them, so the tree never dangles
- The graph scrolls sideways when a generation is wider than the phone

## v1.2 — settings that do something (shipped)
- **Writing**: text size (4 steps), line spacing (3), daily goal, auto-snapshot cadence
  (off / 10 / 30 / 60 min), keep the screen awake, hide the toolbar while typing
- **Appearance**: theme and a reduce-motion override (system / always / reduced)
- **Your words**: back up the whole library to one file, restore from one, clear
  snapshots, delete every book — the last two ask first
- **About**: what's new, privacy, licences, share, open source, version from the build
- A live line of the manuscript sits under the type settings, so they are not abstract

## v1.3 — finish and ship
- Print-ready PDF via Android's print framework
- Scene breakdown inside a chapter (a chapter is rarely one scene)
- Drag to reorder chapters and bible entries (up/down today)
- Front matter: title page, dedication, copyright
- Cover image per book
- Typesetting options: measure width, line spacing, paragraph style, justified text

## v0.5 — habit
- Writing sprints (timer + words in the sprint)
- Daily goal, streaks, words-per-day chart
- Session log: what you wrote, when

## Deliberately not doing
- Accounts, sync, or a server. The manuscript is a file on the device you can copy.
- AI writing. The value of the app is that the words are yours.
- Typewriter-scroll hacks that fight the Android keyboard; revisit only with a device.
