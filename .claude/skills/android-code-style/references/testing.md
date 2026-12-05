# Testing

## Principles

### Test pyramid

- **Mostly unit tests:** fast, isolated, one unit each. In this library they cover swipe math, transforms and configuration.
- **Fewer UI tests:** Compose tests on the JVM with Robolectric for gestures, state and callbacks.
- **Few end-to-end checks:** manual checks with the sample app.

### Arrange-Act-Assert

**Always use it** where it makes sense:

- **Arrange:** prepare test data and fakes
- **Act:** run the action under test
- **Assert:** check results and behaviour

### Documentation in tests (DOC-01)

KDoc is **MUST** in tests too: test classes, test methods and private helpers get a KDoc block (English, explaining the why). **SHOULD** mark Arrange-Act-Assert sections with comments. Details: [`code-documentation`](../../code-documentation/SKILL.md).

## Unit tests

```kotlin
@Test
fun ratio_isCappedAtOne() {
    // Arrange
    val size = IntSize(400, 800)

    // Act
    val ratio = SwipeMath.ratio(Offset(5000f, 0f), size)

    // Assert
    assertEquals(1f, ratio, 0f)
}
```

## Compose UI tests

```kotlin
@RunWith(AndroidJUnit4::class)
class CardStackTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun swipe_advancesToNextCard() {
        rule.setContent { /* CardStack with test tags */ }

        rule.onNodeWithTag("card-0").performTouchInput { swipeRight() }
        rule.waitForIdle()

        rule.onNodeWithTag("card-0").assertDoesNotExist()
    }
}
```

Robolectric runs with the SDK set in `cardstackview/src/test/resources/robolectric.properties`.

## Test doubles

**Prefer fakes over mocks.** A recording `CardStackListener` that collects events is enough for most assertions.

## Checklist

- [ ] Tests are isolated and can run in any order
- [ ] Unit tests run fast (under 1 second each)
- [ ] Test names describe the expected behaviour
- [ ] Arrange-Act-Assert structure
- [ ] Tests check behaviour, not implementation
- [ ] No shared state between test runs
- [ ] Success and error cases covered
- [ ] Stable selectors (test tags), no flaky tests

## Coverage

Line coverage of the library **MUST** stay at 80 % or higher (`./gradlew koverVerify`). The sample app is excluded.

## Mutation testing (PIT)

PIT measures **test strength**, not only line coverage. Scope: pure logic in `src/test`.

- Reference: [rogervinas/mutation-testing](https://github.com/rogervinas/mutation-testing), [pitest.org](https://pitest.org)
- **Do not** apply it to Compose UI or `androidTest`
