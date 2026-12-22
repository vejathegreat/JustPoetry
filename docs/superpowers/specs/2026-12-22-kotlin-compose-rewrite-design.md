# Just Poetry 2.0: Kotlin and Compose rewrite

**Why.** The 2017 app no longer builds. Bring the idea back as a polished, current
Android app that also shows good engineering practice.

**Goals.** Kotlin, Jetpack Compose, Dagger (through Hilt). A picture for every poet that
has one. Readable, beautiful poems. Works offline for anything already opened.
Installing over 1.x keeps favourite poets.

**Non-goals.** Accounts, ads, AI features, iOS or web, multi-module build.

## Approaches considered

1. *Convert the Java files in place.* Smallest diff, but keeps the races, AsyncTasks and
   XML screens that are the actual problem.
2. *Rebuild on the same architecture* (**chosen**). Keep repository + ViewModel + Room +
   Dagger, replace the implementation. `master` keeps the original.
3. *Kotlin Multiplatform.* More reach, but Hilt is Android-only and nobody asked for iOS.

## Decisions

- **Room is the source of truth.** Screens observe the database; the network only fills it.
- **Titles first, text on demand.** PoetryDB answers 503 when asked for all of Byron, while
  his 325 titles take about a second. A poem is downloaded when opened, then kept.
- **Poem identity is (author, title, occurrence).** Byron has several poems named "Stanzas".
- **Poet details ship in the app** (`poets.json`, built by `tools/build_poet_catalog.py`).
  Live lookup by name shows the wrong person for namesakes: "John Trumbull" is a painter.
  Portraits themselves load from Wikimedia and are cached.
- **Look.** The logo's ink and gold. Portraits are monochrome medallions inside the logo's
  dotted ring, which unifies paintings, engravings and photographs. Poems are set in serif
  with hanging indents, so a wrapped line is never mistaken for a new one.

## Screens

Today (poem of the day, poets to meet, saved poems) · Poets · Search · Saved ·
Poet · Reader (text size, appearance, save, share).
