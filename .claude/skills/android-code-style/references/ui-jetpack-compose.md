# Jetpack Compose

**Scope:** all UI built with `@Composable`, `setContent { }`, Material 3 and the Compose runtime. XML views do not exist in this project (pure Compose, see AGENTS.md).

**Library vs. sample:** the library depends on Compose Foundation only (see `.claude/rules/android-core.md`). Rules about ViewModels, navigation, themes and Material 3 apply to the sample app or to app code.

**Design system (binding for Material UI):** changes to Material UI **MUST** follow [Material Design 3 Expressive](https://m3.material.io/) and be checked against the [material-3 SKILL.md](../../material-3/SKILL.md) before merging ([CMP-18](#cmp-18-material-design-3-expressive-and-design-compliance)).

**Less duplication:** structurally repeated UI **SHOULD** be centralized following [CMP-19](#cmp-19-reusable-compose-ui-and-structural-duplicates).

**Layout basis:** `Column`/`Row`/`Box`, `Modifier`, alignment and constraints **SHOULD** follow [CMP-20](#cmp-20-compose-layout-basics) and the [official layout basics](https://developer.android.com/develop/ui/compose/layouts/basics).

Levels: **MUST** / **SHOULD** / **MUST NOT**.

---

## CMP-00: Gradle, compiler and dependencies

| ID | Rule |
|----|------|
| CMP-00.1 | **MUST** align Compose versions through the **Compose BOM**, not by mixing single library versions. |
| CMP-00.2 | **MUST** enable the Kotlin **Compose compiler plugin** (`org.jetbrains.kotlin.plugin.compose`) matching the Kotlin version. |
| CMP-00.3 | **MUST** set `buildFeatures { compose = true }` in every module with composables. |
| CMP-00.4 | **MUST** use `androidx.lifecycle:lifecycle-runtime-compose` for ViewModel integration and prefer **`collectAsStateWithLifecycle()`**. |
| CMP-00.5 | **MUST** use Material 3 (`androidx.compose.material3:material3`) for Material UI; **MUST NOT** start new UI with `androidx.compose.material` (M2). |
| CMP-00.6 | **SHOULD** load images with **Coil**. |

Versions live in `gradle/libs.versions.toml`:

```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.compose.ui.tooling.preview)
    debugImplementation(libs.compose.ui.tooling)
}
```

---

## CMP-01: Architecture and layers

| ID | Rule |
|----|------|
| CMP-01.1 | **MUST** follow [unidirectional data flow](https://developer.android.com/develop/ui/compose/architecture): state flows **down**, events flow **up**. |
| CMP-01.2 | **MUST NOT** call repositories, DAOs, network clients or use cases inside `@Composable` functions. |
| CMP-01.3 | **MUST** keep screen-level state in a **ViewModel** (`StateFlow` plus immutable `UiState`). |
| CMP-01.4 | **MUST** obtain ViewModels through the project's standard factory (`viewModel()` or the DI equivalent). |
| CMP-01.5 | **SHOULD** keep a consistent package structure per feature; shared composables go into a `common` package ([CMP-19](#cmp-19-reusable-compose-ui-and-structural-duplicates)). |
| CMP-01.6 | **MUST** separate "dumb" UI composables (`XxxContent`) from "smart" screen composables (`XxxScreen`). |
| CMP-01.7 | **SHOULD**, when two screens share a UI structure, first check for an existing shared composable before duplicating code. |

```kotlin
@Composable
fun SampleScreen(viewModel: SampleViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SampleContent(state = uiState, onRefresh = viewModel::refresh)
}

@Composable
fun SampleContent(state: SampleUiState, onRefresh: () -> Unit) {
    when {
        state.isLoading -> CircularProgressIndicator()
        else -> LazyColumn {
            items(state.items, key = { it.id }) { item -> SampleRow(item) }
        }
    }
}
```

---

## CMP-02: State, what belongs where

| ID | Rule |
|----|------|
| CMP-02.1 | **MUST** implement every input field with bound `value` plus `onValueChange`. |
| CMP-02.2 | **MUST** keep state that affects **business logic** in the ViewModel, not in `remember`. |
| CMP-02.3 | **MAY** use `remember`/`mutableStateOf` only for **purely local UI state** (dropdown open, animation phase). |
| CMP-02.4 | **MUST** use `rememberSaveable` for state that has to survive **rotation**. |
| CMP-02.5 | **MUST NOT** use `ArrayList`, `mutableListOf()` or `var` properties in data classes as Compose state without the snapshot API. |
| CMP-02.6 | **SHOULD** hoist state: the composable gets `value` plus `onValueChange`, the parent owns the state. |
| CMP-02.7 | **MUST** import `getValue`/`setValue` from `androidx.compose.runtime` for `by remember { mutableStateOf() }`. |

| State | Location |
|-------|----------|
| Item list, loading and error status | ViewModel `StateFlow` |
| Search text (survives rotation) | `rememberSaveable` or ViewModel |
| Whether a bottom sheet is expanded | `remember` |
| Form after successful save | ViewModel (navigation event) |

---

## CMP-03: Events and one-time effects

| ID | Rule |
|----|------|
| CMP-03.1 | **MUST** model navigation, snackbar and toast as **one-time events** from the ViewModel (`SharedFlow`, `Channel`). |
| CMP-03.2 | **MUST** consume one-time events in a `LaunchedEffect` with **one** collector, not in every child composable. |
| CMP-03.3 | **SHOULD** deduplicate consumed events (`Channel`, or `SharedFlow` with `replay = 0`). |
| CMP-03.4 | **MUST NOT** pass a `NavController` deep into leaf composables without explicit callbacks. |

---

## CMP-04: Side effects, mandatory APIs

**MUST NOT** run network, database, `startActivity`, listener registration, `while(true)` or heavy computation in the composable body without an effect API.

| API | Use for | Not for |
|-----|---------|---------|
| `LaunchedEffect(key)` | Suspending jobs bound to `key` (loading, animation) | Replacing the ViewModel for business state |
| `rememberCoroutineScope()` | Short coroutine from `onClick` | Long work without cancellation |
| `rememberUpdatedState` | Keeping a callback current inside a long effect | |
| `DisposableEffect` | Listeners and observers with `onDispose` | Use without `onDispose` |
| `SideEffect` | Non-Compose APIs after successful recomposition | Loading data |
| `produceState` | External source to `State<T>` | Cases a ViewModel or flow covers |
| `derivedStateOf` | State derived from frequently changing raw state | Simple one-off calculations |

---

## CMP-05: Lifecycle, identity, lists

| ID | Rule |
|----|------|
| CMP-05.1 | **MUST** give `items` in `LazyColumn`/`LazyRow` a stable **`key`**. |
| CMP-05.2 | **MUST** wrap items built in a `for` loop in **`key(item.id) { … }`**. |
| CMP-05.3 | **MUST NOT** use `items(list)` without `key` for lists with inserts or reorders. |
| CMP-05.4 | **SHOULD** use `LazyColumn` instead of `Column` plus `verticalScroll` for large lists. |
| CMP-05.5 | **SHOULD** keep list entries lean. |

---

## CMP-06: Recomposition and performance

| ID | Rule |
|----|------|
| CMP-06.1 | **MUST** cache expensive calculations with `remember(keys) { … }`. |
| CMP-06.2 | **MUST** read frequently changing layout values through **lambda modifiers** (`Modifier.offset { … }`, `graphicsLayer { … }`) where recommended. |
| CMP-06.3 | **MUST NOT** write to state after reading it in the same composable (backwards write). |
| CMP-06.4 | **MUST** measure performance problems in a **release build with R8**, not only in debug. |
| CMP-06.5 | **SHOULD** add a **baseline profile** for critical paths, see [baseline profiles](https://developer.android.com/develop/ui/compose/performance/baseline-profiles). |
| CMP-06.6 | **SHOULD** check recomposition counts in the Layout Inspector when the UI stutters. |

Reviewers need to understand the three phases composition, layout and draw; the goal is to skip unnecessary ones, see [phases](https://developer.android.com/develop/ui/compose/phases).

---

## CMP-07: Stability (compiler)

| ID | Rule |
|----|------|
| CMP-07.1 | **MUST** pass UI models to composables as **immutable** `data class` with `val`. |
| CMP-07.2 | **MUST NOT** use `var` in UI models used as Compose parameters. |
| CMP-07.3 | **SHOULD** use `List<T>` with a stable, immutable `T`, `@Immutable` or kotlinx immutable collections. |
| CMP-07.4 | **SHOULD** generate compiler stability reports for skipping problems and fix them. |
| CMP-07.5 | **MUST** treat types from modules **without** the Compose compiler as unstable. |

---

## CMP-08: Material 3 and theme

Theme and Material 3 basics. Expressive design compliance is in [CMP-18](#cmp-18-material-design-3-expressive-and-design-compliance).

| ID | Rule |
|----|------|
| CMP-08.1 | **MUST** wrap the root composable of an app in its theme (`MaterialTheme { }` with project color scheme, typography and shapes). |
| CMP-08.2 | **MUST** take colors and typography from `MaterialTheme.*`; **MUST NOT** hardcode `Color(0xFF…)` in feature composables (theme definitions excepted). |
| CMP-08.3 | **MUST** annotate experimental M3 APIs with `@OptIn(ExperimentalMaterial3Api::class)` and justify it briefly in the PR. |
| CMP-08.4 | **SHOULD** use [Material Theme Builder](https://m3.material.io/theme-builder) for consistent color roles. |
| CMP-08.5 | **MUST** use Material 3 `TopAppBar`, `Scaffold`, `FloatingActionButton` and similar components instead of rebuilding them. |
| CMP-08.6 | **MUST NOT** set a **fixed height** on M3 buttons whose label can wrap; the content gets clipped. |
| CMP-08.7 | **SHOULD** let content define button height; optionally `heightIn(min = …)`. |
| CMP-08.8 | **SHOULD** stack several buttons with long localized labels in a `Column` with `fillMaxWidth()` instead of narrow `weight(1f)` columns. |
| CMP-08.9 | **MUST** configure the app theme with **`MotionScheme.expressive()`**; **MUST NOT** fall back to standard motion without a reason. |
| CMP-08.10 | **MUST** use expressive APIs (`ExperimentalMaterial3ExpressiveApi`) with `@OptIn` and a short justification in the PR. |
| CMP-08.11 | **MUST** define color, typography and shape tokens centrally in `ui/theme/`; feature composables read only through `MaterialTheme.*`. |
| CMP-08.12 | **SHOULD** offer dynamic color on Android 12+ if the design calls for it. |

```kotlin
// ❌ Text gets clipped: fixed height, narrow column, wrapping
Row {
    FilledTonalButton(modifier = Modifier.weight(1f).height(46.dp), onClick = {}) {
        Text("Hide for one month", maxLines = 2)
    }
}

// ✅ Full width, height grows with the text
Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    FilledTonalButton(modifier = Modifier.fillMaxWidth(), onClick = {}) {
        Text("Hide for one month", maxLines = 2, textAlign = TextAlign.Center)
    }
}
```

---

## CMP-09: CompositionLocal

| ID | Rule |
|----|------|
| CMP-09.1 | **MAY** use `CompositionLocal` only for **cross-cutting** values. |
| CMP-09.2 | **MUST NOT** hide ViewModels or repositories behind a `CompositionLocal`. |
| CMP-09.3 | **MUST** name own locals `LocalXxx` and give a **sensible default**. |
| CMP-09.4 | **SHOULD** use `staticCompositionLocalOf` if the value never changes. |

---

## CMP-10: Navigation

| ID | Rule |
|----|------|
| CMP-10.1 | **MUST** use Navigation Compose or a deliberately chosen Navigation 3 for Compose-only features, not an unplanned mix. |
| CMP-10.2 | **MUST** keep routes and arguments typed. |
| CMP-10.3 | **SHOULD** evaluate [Navigation 3](https://developer.android.com/guide/navigation/navigation-3) for large screens and foldables. |
| CMP-10.4 | **MUST NOT** keep parallel back stack logic without documentation. |

---

## CMP-11: View and Compose interoperability

| ID | Rule |
|----|------|
| CMP-11.1 | **MUST** embed legacy views with **`AndroidView { factory }`** and Compose in XML with **`ComposeView`**. |
| CMP-11.2 | **MUST** update `AndroidView` through the `update` block with a stable `factory`. |
| CMP-11.3 | **SHOULD** migrate incrementally, leaves first, see [migration](https://developer.android.com/develop/ui/compose/migrate). |

---

## CMP-12: `@Preview` and development

| ID | Rule |
|----|------|
| CMP-12.1 | **MUST** give every UI composable file at least one **`@Preview`** with representative state (light and dark recommended). **Exception:** a thin `*Screen`. |
| CMP-12.2 | **MUST** wrap previews in the app theme. |
| CMP-12.3 | **SHOULD** provide light and dark previews (`@Preview(uiMode = …)`). |
| CMP-12.4 | **MUST NOT** use a ViewModel in a preview without a fake or parameter overload. |

---

## CMP-13: Compose UI tests

| ID | Rule |
|----|------|
| CMP-13.1 | **SHOULD** test critical screens with `createComposeRule()` or `createAndroidComposeRule()`. |
| CMP-13.2 | **MUST** set `Modifier.testTag("…")` for stable selectors. |
| CMP-13.3 | **MUST** use `onNodeWithTag` or semantics; **MUST NOT** test internal layout details. |
| CMP-13.4 | **SHOULD** test through public `Content` composables with test state. |

---

## CMP-14: Naming and structure

| ID | Rule |
|----|------|
| CMP-14.1 | **MUST** name composables in **PascalCase** without a `compose` prefix. |
| CMP-14.2 | **MUST** use the suffixes `Screen`, `Content`, `Row`/`Item` consistently. |
| CMP-14.3 | **MUST NOT** return values other than `Unit` from composables (documented wrappers such as `rememberX` excepted). |
| CMP-14.4 | **SHOULD** make `modifier` the first optional parameter after required ones. |
| CMP-14.5 | **SHOULD** prefix app-wide building blocks consistently and put them into the `common` package; feature composables stay unprefixed. |
| CMP-14.6 | **MUST** keep exactly **one** UI composable per `.kt` file in app code; the file name matches the composable. Helpers count too; preview functions do not. |

---

## CMP-15: Compose code review checklist

- [ ] BOM and Compose compiler plugin correct
- [ ] Unidirectional data flow; ViewModel for screen state
- [ ] `collectAsStateWithLifecycle()` for flows
- [ ] No repository or use case in composables
- [ ] Inputs with bound state; `rememberSaveable` where needed
- [ ] Side effects only through effect APIs
- [ ] `Lazy*` with `key`; `key { }` in loops
- [ ] Layout basics ([CMP-20](#cmp-20-compose-layout-basics))
- [ ] Immutable UI models; stability considered
- [ ] Theme tokens; no scattered hardcoded colors
- [ ] `MotionScheme.expressive()` in the theme (CMP-08.9)
- [ ] [CMP-18.5](#cmp-185-expressive-design-checklist) fully ticked (Material UI)
- [ ] [material-3 SKILL.md](../../material-3/SKILL.md) checked for affected components
- [ ] Buttons: no fixed height for multiline labels (CMP-08.6–08.8)
- [ ] Official M3 components, no imitations (CMP-18.3)
- [ ] 8 dp spacing; semantic tokens (CMP-18.2)
- [ ] No ViewModel in a CompositionLocal
- [ ] One UI composable per file (CMP-14.6)
- [ ] Previews except for thin `*Screen` (CMP-12.1)
- [ ] Performance: `remember`, release build and baseline profile where needed
- [ ] Structural duplicates checked against [CMP-19](#cmp-19-reusable-compose-ui-and-structural-duplicates)

---

## CMP-16: Anti-patterns

| Anti-pattern | Instead |
|--------------|---------|
| `runBlocking` or database access in a composable | ViewModel plus `StateFlow` |
| `LaunchedEffect(true)` endless loop without exit | Keys, `isActive`, clear exit condition |
| Global singleton state for UI | ViewModel or `rememberSaveable` |
| Huge domain object as parameter | UI model with few fields |
| State without observability | `mutableStateOf` or flow |
| Material 2 for new UI | Material 3 Expressive |
| Fixed button height with multiline text | `fillMaxWidth()`, content-defined height (CMP-08.6–08.8) |
| Own components instead of M3 | Official components (CMP-18.3) |
| Hardcoded colors, typography, shapes | `MaterialTheme.*` tokens (CMP-18.2) |
| Same top bar or list item copied per feature | Shared composable ([CMP-19](#cmp-19-reusable-compose-ui-and-structural-duplicates)) |
| "God composable" with ViewModel, navigation and layout | Split screen and content (CMP-01.6) |
| Several UI composables in one file | One file per composable (CMP-14.6) |
| Premature abstraction | Extract only from the **second** concrete duplicate (CMP-19.2) |
| `showIcon`, `isCompact` and many booleans in shared UI | Slots or separate composables (CMP-19.6.2) |
| One `Modifier` passed to several children | Root modifier only (CMP-19.6.3) |
| Style parameters drilled through many levels | Theme (CMP-19.6.5) |

---

## CMP-19: Reusable Compose UI and structural duplicates

**Goal:** less code and consistent behaviour without violating YAGNI or [CMP-18](#cmp-18-material-design-3-expressive-and-design-compliance).

| Category | Examples | Reuse |
|----------|----------|-------|
| **Structure and chrome** (content neutral) | Top bar with back action, scaffold with scroll and max width, navigation list item | **SHOULD** be centralized |
| **Screen content** | Body text, images, forms, screen-specific actions | **MUST** stay in the feature `XxxContent` |
| **Business logic** | ViewModel state, repositories, special-case intents | **MUST NOT** move into shared composables |

### CMP-19.1: Binding rules

| ID | Rule |
|----|------|
| CMP-19.1.1 | **SHOULD** extract identical or near-identical structure into a shared composable from the **second** occurrence on. |
| CMP-19.1.2 | **MUST** parameterize shared composables by content (`title`, `onClick`, `modifier`, test tags); **MUST NOT** inject ViewModels, `NavController` or repositories. |
| CMP-19.1.3 | **MUST** pass callbacks and strings from outside; no fixed screen texts in generic composables. |
| CMP-19.1.4 | **MUST** bundle `@OptIn` for experimental APIs **once** in the shared composable. |
| CMP-19.1.5 | **SHOULD** leave feature composables noticeably leaner after extraction. |
| CMP-19.1.6 | **MUST NOT** violate CMP-18.3.3 for the sake of reuse; shared composables wrap official APIs. |

### CMP-19.2: When to extract and when not

| Situation | Recommendation |
|-----------|----------------|
| 15+ copied lines of top bar, scaffold or list item in a second screen | **Extract** |
| One special screen with a different layout | **Do not** force it |
| Three optional parameters, one caller | **Not yet** (YAGNI) |
| Different business events, same row | Shared **UI** composable; events stay with the caller |
| Different visual semantics | **Separate** composables, not a universal row |

### CMP-19.3: Location, naming, verification

| ID | Rule |
|----|------|
| CMP-19.3.1 | **SHOULD** keep shared composables in one `common` or `components` package per module. |
| CMP-19.3.2 | **SHOULD** name them with a consistent prefix plus role (CMP-14.5). |
| CMP-19.3.3 | **MUST** document them with light and dark previews (CMP-12). |
| CMP-19.3.4 | **SHOULD** offer optional test tag parameters if features test the same structure. |

### CMP-19.4: Typical candidates

| Building block | Contains | Does **not** contain |
|----------------|----------|----------------------|
| Top app bar | Title, back action | Menu actions, search |
| Info scaffold | Top bar, scroll, max width, padding | Feature overlays |
| Navigation list item | Icon, title, subtitle, chevron | Data loading |

Activity helpers (for example identical intents) are not composables but may be moved into utilities if CMP-04 is respected.

### CMP-19.5: Extraction checklist

- [ ] The duplicate is **structure**, not just similar text
- [ ] At least **two** real callers
- [ ] No ViewModel or repository in the shared package
- [ ] CMP-18 satisfied inside the shared composable
- [ ] Light and dark preview
- [ ] Old private copies removed
- [ ] PR explains why a deliberate duplicate was **not** extracted
- [ ] Slots, one root modifier, no config flag smell (CMP-19.6)

### CMP-19.6: Compose design patterns, reuse without over-engineering

| ID | Rule |
|----|------|
| CMP-19.6.1 | **SHOULD** limit reuse to **UI primitives**; **MUST NOT** extract whole screens or flows into shared code. |
| CMP-19.6.2 | **SHOULD** prefer **slots** over boolean or enum flags. |
| CMP-19.6.3 | **MUST** have exactly one outer `modifier: Modifier = Modifier` per reusable composable, applied to the **top layout node**. |
| CMP-19.6.4 | **SHOULD** hoist state only if at least two external owners coordinate; purely visual state **MAY** stay inside. |
| CMP-19.6.5 | **SHOULD** provide app-wide values through the theme and `CompositionLocal` only if needed; no drilling of design tokens. |
| CMP-19.6.6 | **SHOULD** use the **compound component pattern** (parent with slots) instead of one composable with 10+ parameters. |
| CMP-19.6.7 | **SHOULD** encapsulate complex local UI state in **`@Stable` state holders** with `rememberXxxState()`; no ViewModel or domain state there. |
| CMP-19.6.8 | **SHOULD** use `LocalInspectionMode` in previews when side effects would break them. |

```kotlin
// ✅ Layout and interaction in the shared composable, content from the feature
@Composable
fun InfoCard(
    modifier: Modifier = Modifier,
    title: @Composable () -> Unit,
    content: @Composable () -> Unit,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Card(modifier = modifier) {
        Column {
            Box(Modifier.padding(16.dp)) { title() }
            HorizontalDivider()
            Box(Modifier.padding(16.dp)) { content() }
            Row(Modifier.padding(8.dp)) { actions() }
        }
    }
}
```

### CMP-19.7: Layer model

| Layer | Reuse |
|-------|-------|
| Design system and theme | App-wide, no feature logic |
| Shared Compose UI | Structural chrome wrapping M3 |
| Feature UI | Screen content filling slots |
| Smart screens | State, events, navigation; never in shared code |

| ID | Rule |
|----|------|
| CMP-19.7.1 | **SHOULD** create new screens as `XxxScreen` plus `XxxContent`; move shared parts only per CMP-19.2. |
| CMP-19.7.2 | **SHOULD** consider module boundaries as an app grows and keep reusable UI in one place. |
| CMP-19.7.3 | **MUST NOT** import data or domain layers into shared UI. |

---

## CMP-20: Compose layout basics

Composables **describe** the UI; Compose **measures and places** children based on the parent's **constraints**. Based on the official [layout basics](https://developer.android.com/develop/ui/compose/layouts/basics), [modifiers](https://developer.android.com/develop/ui/compose/modifiers) and the [basic layouts codelab](https://developer.android.com/codelabs/jetpack-compose-layouts). On conflict with CMP-18 or CMP-19, this document wins.

### CMP-20.1: Standard layout components

| Layout | Behaviour | Typical use |
|--------|-----------|-------------|
| `Column` | Children **vertical** | Forms, scaffold content |
| `Row` | Children **horizontal** | Toolbars, icon and text rows |
| `Box` | Children **stacked** | Overlays, badges |

| ID | Rule |
|----|------|
| CMP-20.1.1 | **MUST** use `Column` or `Row` for linear arrangement, not nested `Box`es. |
| CMP-20.1.2 | **SHOULD** use `Box` only for overlays or explicit alignment. |
| CMP-20.1.3 | **SHOULD** use `Spacer` or `Arrangement.spacedBy` on an 8 dp grid. |

### CMP-20.2: Alignment and arrangement

| Container | Horizontal axis | Vertical axis |
|-----------|-----------------|---------------|
| `Row` | `horizontalArrangement` | `verticalAlignment` |
| `Column` | `horizontalAlignment` | `verticalArrangement` |
| `Box` | `contentAlignment` | `contentAlignment` |

| ID | Rule |
|----|------|
| CMP-20.2.1 | **SHOULD** use `Arrangement.spacedBy(8.dp / 16.dp / 24.dp)` instead of many spacers. |
| CMP-20.2.2 | **SHOULD** center content with `horizontalAlignment` on the column plus `fillMaxWidth()`. |
| CMP-20.2.3 | **MUST NOT** use `SpaceBetween`/`SpaceAround` without a UX reason. |

### CMP-20.3: Modifier chain

[Modifier](https://developer.android.com/develop/ui/compose/modifiers) order matters: each call changes the result of the previous one.

| ID | Rule |
|----|------|
| CMP-20.3.1 | **MUST** offer `modifier: Modifier = Modifier` on reusable composables and apply it to the **outermost layout node**. |
| CMP-20.3.2 | **SHOULD** chain in logical order: behaviour (`clickable`), layout (`padding`, size), appearance (`clip`, `background`). |
| CMP-20.3.3 | **SHOULD** use `padding` for spacing, `size`/`widthIn`/`heightIn` for explicit dimensions, `fillMaxWidth()` for full width. |
| CMP-20.3.4 | **SHOULD** use `heightIn(min = …)` instead of a fixed height where content may grow. |
| CMP-20.3.5 | **MAY** use `Modifier.weight` only inside `RowScope`/`ColumnScope`. |
| CMP-20.3.6 | **MUST NOT** pass the same modifier instance to several siblings. |

### CMP-20.4: Constraints, flexible size and scrolling

| ID | Rule |
|----|------|
| CMP-20.4.1 | **MUST** respect parent constraints; no fixed pixel widths for whole screens. |
| CMP-20.4.2 | **SHOULD** limit content on tablets and foldables with `widthIn(max = 840.dp)`. |
| CMP-20.4.3 | **SHOULD** use `Column` plus `verticalScroll` for short, bounded content. |
| CMP-20.4.4 | **MUST** use `LazyColumn`/`LazyRow` with `key` for long or dynamic lists. |
| CMP-20.4.5 | **SHOULD** use `BoxWithConstraints` only when the layout explicitly depends on available size. |

### CMP-20.5: Material layouts

| ID | Rule |
|----|------|
| CMP-20.5.1 | **MUST** frame screens with `Scaffold` and its slots. |
| CMP-20.5.2 | **SHOULD** reuse a shared scaffold for recurring screen types. |
| CMP-20.5.3 | **SHOULD** use `LazyRow` for horizontal lists and `LazyColumn` for main lists. |
| CMP-20.5.4 | **SHOULD** expose flexible areas as slots (CMP-19.6.2). |

### CMP-20.6: Layout anti-patterns

| Anti-pattern | Instead |
|--------------|---------|
| `Column` with `verticalScroll` for large lists | `LazyColumn` with `key` |
| Fixed `width(360.dp)` at the screen root | `fillMaxWidth()` plus `widthIn(max = …)` |
| `weight(1f)` in a narrow row with long labels | `Column` plus `fillMaxWidth()` |
| Modifier only on an inner `Text` | Root modifier |
| Deep `Box` nesting without overlay meaning | `Column`/`Row` |

### CMP-20.7: Short layout checklist

- [ ] Right primitive: `Column`, `Row`, `Box`, `Lazy*`
- [ ] Alignment and arrangement set deliberately
- [ ] One outer modifier with a sensible chain
- [ ] 8 dp spacing
- [ ] `verticalScroll` only for short content
- [ ] `widthIn(max = 840.dp)` on tablets where useful
- [ ] `Scaffold` for screens

---

## CMP-18: Material Design 3 Expressive and design compliance

> Token, component and layout details are not duplicated here: the [`material-3` skill](../../material-3/SKILL.md) and its references are authoritative. This section defines only the project bindings.

**Scope:** every change to Material UI. **Before merge:** compare against the [material-3 SKILL.md](../../material-3/SKILL.md) and [its references](../../material-3/references/).

Principles: **personal** (color roles from `ColorScheme`), **adaptive** (layouts react to window sizes), **expressive** (rounded shapes, tonal surfaces, spring motion).

### CMP-18.1: Reference and verification

| ID | Rule |
|----|------|
| CMP-18.1.1 | **MUST** consult the relevant sections of the material-3 skill for each Material UI PR. |
| CMP-18.1.2 | **MUST** check component, variant and token use against the [component catalog](../../material-3/references/component-catalog.md). |
| CMP-18.1.3 | **MUST** walk through the [MD3 compliance audit](../../material-3/SKILL.md#md3-compliance-audit) for larger UI changes. |
| CMP-18.1.4 | **MUST NOT** change Material UI without ticking CMP-15 and CMP-18.5. |

### CMP-18.2: Design tokens

| ID | Rule |
|----|------|
| CMP-18.2.1 | **MUST** take colors only from semantic roles in `MaterialTheme.colorScheme`, see [color system](../../material-3/references/color-system.md). |
| CMP-18.2.2 | **MUST** set text with the MD3 type scale, see [typography and shape](../../material-3/references/typography-and-shape.md). |
| CMP-18.2.3 | **MUST** control corner radii through `MaterialTheme.shapes`. |
| CMP-18.2.4 | **MUST** align spacing to the **8 dp grid**; other values need a reason. |
| CMP-18.2.5 | **MUST** create depth mainly with **tonal surfaces**, never with shadows alone. |
| CMP-18.2.6 | **MUST NOT** hardcode colors, font sizes or radii in feature composables. |

### CMP-18.3: Components and variants

| ID | Rule |
|----|------|
| CMP-18.3.1 | **MUST** use official Material 3 Compose components. |
| CMP-18.3.2 | **MUST** pick the **correct variant** according to MD3 semantics. |
| CMP-18.3.3 | **MUST NOT** imitate M3 components (`Box` plus `clickable` instead of `Button`). |
| CMP-18.3.4 | **SHOULD** prefer expressive components where available and fitting. |
| CMP-18.3.5 | **MUST** keep touch targets at least **48 dp**. |

### CMP-18.4: Layout, navigation and motion

| ID | Rule |
|----|------|
| CMP-18.4.1 | **MUST** structure screens with `Scaffold` and correct slots. |
| CMP-18.4.2 | **SHOULD** consider window size classes, see [layout and responsive](../../material-3/references/layout-and-responsive.md). |
| CMP-18.4.3 | **MUST** choose navigation by window width, see [navigation patterns](../../material-3/references/navigation-patterns.md). |
| CMP-18.4.4 | **MUST** use `MotionScheme.expressive()` for component motion and MD3 easing for transitions. |
| CMP-18.4.5 | **MUST NOT** use fixed phone-only layouts when adaptive alternatives exist. |
| CMP-18.4.6 | **SHOULD** limit content to a readable maximum width on large displays. |

### CMP-18.5: Expressive design checklist

- [ ] material-3 skill and matching references consulted
- [ ] Theme used; no hardcoded colors, typography or shapes
- [ ] `MotionScheme.expressive()` active
- [ ] Official M3 component and correct variant
- [ ] Color roles semantically correct
- [ ] Type scale respected
- [ ] 8 dp spacing
- [ ] Tonal elevation instead of shadows only
- [ ] Touch targets at least 48 dp; semantics for TalkBack
- [ ] Light and dark preview
- [ ] Adaptive layout checked for tablets and foldables

### CMP-18.6: Common violations

| Violation | Fix |
|-----------|-----|
| Material 2 | Material 3 |
| Own button or app bar imitations | M3 components |
| `Color(0xFF…)` in feature composables | `MaterialTheme.colorScheme.*` |
| Shadows without tonal surface | `Surface(tonalElevation = …)` |
| No motion scheme | `MotionScheme.expressive()` |
| Arbitrary font sizes | `MaterialTheme.typography.*` |
| Fixed-width phone layout | Window size class or `widthIn(max = …)` |
| Large list in a scrolling `Column` | `LazyColumn` |

---

## CMP-17: Further references

On conflict, **this document** wins.

| Topic | Link |
|-------|------|
| Material 3 Expressive (project, binding) | [material-3 SKILL.md](../../material-3/SKILL.md) |
| Material 3 (official) | [m3.material.io](https://m3.material.io/) |
| Architecture and UDF | [developer.android.com](https://developer.android.com/develop/ui/compose/architecture) |
| State | [developer.android.com](https://developer.android.com/develop/ui/compose/state) |
| Side effects | [developer.android.com](https://developer.android.com/develop/ui/compose/side-effects) |
| Lifecycle | [developer.android.com](https://developer.android.com/develop/ui/compose/lifecycle) |
| Performance | [developer.android.com](https://developer.android.com/develop/ui/compose/performance) |
| Stability | [developer.android.com](https://developer.android.com/develop/ui/compose/performance/stability) |
| Layering | [developer.android.com](https://developer.android.com/develop/ui/compose/layering) |
| CompositionLocal | [developer.android.com](https://developer.android.com/develop/ui/compose/compositionlocal) |
| Material 3 in Compose | [developer.android.com](https://developer.android.com/develop/ui/compose/designsystems/material3) |
| Custom design systems | [developer.android.com](https://developer.android.com/develop/ui/compose/designsystems/custom) |
