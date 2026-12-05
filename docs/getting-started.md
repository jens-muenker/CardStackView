# Getting started

## 1. Add the dependency

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories { maven("https://jitpack.io") }
}

// module build.gradle.kts
dependencies {
    implementation("com.github.jens-muenker:CardStackView:4.0.0")
}
```

## 2. Show a stack

```kotlin
val state = rememberCardStackState()

CardStack(
    items = spots,
    state = state,
    key = { _, spot -> spot.id },
    modifier = Modifier.fillMaxSize(),
) { spot, index ->
    SpotCard(spot)
}
```

`state.currentIndex` is the index of the top card. When it equals `items.size`, the stack is empty.

## 3. Control it from code

`swipe()` and `rewind()` are suspend functions and return `false` if the action is not possible (busy, empty, or forbidden by `SwipeableMethod`).

```kotlin
val scope = rememberCoroutineScope()
Button(onClick = { scope.launch { state.swipe(Direction.Left) } }) { Text("Skip") }
```

## 4. Next steps

- [Configuration](configuration.md)
- [Overlays, paging and callbacks](guides/usage.md)
