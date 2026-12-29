# Just Poetry

An Android app for reading classic poetry: more than a hundred poets, a new poem every day,
and a page designed for verse.

| Today | Poets | Poet | Reading |
|---|---|---|---|
| <img src="docs/screenshots/today.png" width="220" alt="Poem of the day"> | <img src="docs/screenshots/poets.png" width="220" alt="African, Black and Modern Voices above a grid of poet portraits"> | <img src="docs/screenshots/poet.png" width="220" alt="John Keats with his biography and poems"> | <img src="docs/screenshots/reader.png" width="220" alt="We Wear the Mask with a Listen button"> |

| African Voices | Black Voices | Modern Voices |
|---|---|---|
| <img src="docs/screenshots/african-voices.png" width="220" alt="Winternag in Afrikaans with its English translation"> | <img src="docs/screenshots/black-voices.png" width="220" alt="Poems by Black poets with their portraits"> | <img src="docs/screenshots/modern-voices.png" width="220" alt="Films of modern poets to watch in the app"> |

| Today, dark | Reading, dark | Saved, dark |
|---|---|---|
| <img src="docs/screenshots/today-dark.png" width="220" alt="Poem of the day in dark mode"> | <img src="docs/screenshots/reader-dark.png" width="220" alt="A poem in dark mode"> | <img src="docs/screenshots/saved-dark.png" width="220" alt="Saved poems and poets in dark mode"> |

## Features

- A poem of the day, short enough to read in one sitting
- Portraits and short biographies of the poets
- African Voices: 20 poems from nine languages, many with the original beside the English
- Black Voices: 15 poems by Black poets of the Americas, from slavery to the Harlem Renaissance
- Modern Voices: 29 films of poets from Langston Hughes to Koleka Putuma, played in the app
- Listen: human recordings for ten poems, and the phone's own voice for the rest
- Search by title or poet, and African Voices by language too
- Continue reading: Today offers the last unfinished poem, opened where you stopped
- Share a poem as text, or one verse as a picture
- A home screen widget with the poem of the day
- Save poems and poets; anything you've opened can be read offline
- Adjustable text size, light and dark appearance

## How it's built

Kotlin, Jetpack Compose with Material 3, Dagger Hilt, coroutines and Flow, Room, DataStore,
Retrofit, kotlinx.serialization and Coil.

```
ui/      Compose screens, each with a ViewModel exposing one immutable UI state
domain/  The models screens work with
data/    Repositories over Room (source of truth), PoetryDB and the bundled poet catalogue
di/      Hilt modules
```

Screens observe the database and the network only fills it, so offline is the normal path
rather than a special case. The [design notes](docs/superpowers/specs/2026-12-22-kotlin-compose-rewrite-design.md)
explain the decisions.

## Building

You need JDK 17 or newer and Android SDK platform 37.

```bash
./gradlew :app:installDebug
```

```bash
./gradlew :app:testDebugUnitTest :app:lintDebug
```

Portraits and biographies come from `app/src/main/assets/poets.json`. To rebuild it:

```bash
python3 tools/build_poet_catalog.py
```

## History

This began in 2017 as a Java project I wrote as a junior developer. Version 2.0 rebuilds it
from scratch, keeping the idea, the ink-and-gold logo and existing users' favourite poets.
The original is in this repository's history, up to commit `51910f7`.

## Credits

Poems from [PoetryDB](https://poetrydb.org). Every poem that ships with the app lists its source, and the
notes on [African Voices](docs/african-voices.md) and [Black Voices](docs/black-voices.md) cover rights and the texts still to be checked.
Modern poems are in copyright, so the app holds none of their text: films play in YouTube's own player, and most
are published by the [Adrian Brinkerhoff Poetry Foundation](https://www.brinkerhoffpoetry.org).
Recordings are by the volunteers of [LibriVox](https://librivox.org), in the public domain. Biographies from Wikipedia, under
[CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Portraits from Wikimedia
Commons; those that require attribution are credited on the poet's page.
