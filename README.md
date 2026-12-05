# CardStackView

[![](https://jitpack.io/v/jens-muenker/CardStackView.svg)](https://jitpack.io/#jens-muenker/CardStackView)

A swipeable card stack for **Jetpack Compose** with extensive customization options. Version 4 is a complete Compose rewrite of the View-based library (fork of [yuyakaido/CardStackView](https://github.com/yuyakaido/CardStackView)).

## Features

- Swipe by gesture or by code (`swipe()`), rewind with `rewind()`
- Stack, linear and carousel layouts
- Overlay slot for like/dislike indicators
- Per-direction control, swipe threshold, rotation, animations
- Listener for drag, swipe, rewind, cancel, appear and disappear events
- State survives configuration changes (`rememberCardStackState`)

## Installation

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        maven("https://jitpack.io")
    }
}

// build.gradle.kts
dependencies {
    implementation("com.github.jens-muenker:CardStackView:4.0.0")
}
```

Requirements: `minSdk` 24, Jetpack Compose, Java 21 for building.

## Quick start

```kotlin
@Composable
fun Cards(names: List<String>) {
    val state = rememberCardStackState()
    val scope = rememberCoroutineScope()

    Column {
        CardStack(
            items = names,
            state = state,
            modifier = Modifier.weight(1f),
        ) { name, _ ->
            Card(Modifier.fillMaxSize()) { Text(name) }
        }
        Button(onClick = { scope.launch { state.swipe(Direction.Right) } }) { Text("Like") }
        Button(onClick = { scope.launch { state.rewind() } }) { Text("Rewind") }
    }
}
```

## Documentation

- [Getting started](docs/getting-started.md)
- [Configuration](docs/configuration.md)
- [API reference](docs/api-reference.md)
- [Guides: overlays, paging and callbacks](docs/guides/usage.md)
- [FAQ](docs/faq.md)
- [Migration from 3.x to 4.0](docs/migration-3-to-4.md)

Version 3.x (View/RecyclerView) stays available under its tags, for example `3.2.0`.

## Development

```bash
./gradlew ktlintCheck :cardstackview:lintDebug testDebugUnitTest koverVerify :sample:assembleDebug
```

Branches: `main` (releases) and `develop` (development). A push to `main` with a release version creates the tag and the GitHub release automatically, JitPack builds from the tag. See [AGENTS.md](AGENTS.md).

## License

Apache License 2.0, see [LICENSE](LICENSE).
