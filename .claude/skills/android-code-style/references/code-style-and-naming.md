# Code Style and Naming Conventions


### Naming Conventions

```kotlin
// Classes: PascalCase
class UserListFragment
class UserListViewModel
class UserRepository

// Functions and methods: camelCase
fun loadUsers()
fun getUserById(id: String)
fun onCreateView()

// Properties (var / val without const): camelCase, private and top-level ones too
var userName: String
var isLoading: Boolean
private val userRepository: UserRepository
private var selectedTabIndex: Int = 0

// Compile-time constants (const val): UPPER_SNAKE_CASE only
// Uppercase letters, digits and underscores; no camelCase names such as ~~autoDialogWaitMs~~.
// Reason: Kotlin style guide, Detekt rule *ConstNaming*, common ktlint and IDE checks.
// Use const val only for real compiler constants (primitives, String); otherwise a camelCase val.
object Timeouts {
    private const val AUTO_DIALOG_WAIT_MS = 2500L
    const val DEFAULT_NETWORK_TIMEOUT_MS = 5000L
}
companion object {
    private const val ARG_USER_ID = "arg_user_id"
    const val MAX_RETRY_ATTEMPTS = 3
    const val DEFAULT_TIMEOUT_MS = 5000L
    const val EXTRA_USER_ID = "extra_user_id"
}

// Sealed Classes: PascalCase
sealed class UiState
sealed class NavigationEvent

// Data Classes: PascalCase
data class User(
    val id: String,
    val email: String
)

// Interfaces: PascalCase
interface UserRepository
interface ApiService

// Enums: PascalCase
enum class UserRole {
    ADMIN, USER, GUEST
}
```

### Package Structure and Folder Path

- **`package` must match the folder structure:** The `package` line must equal the directory path of the file below its source root. Every package segment is a subfolder (example: `…/com/example/app/ui/home/HomeActivity.kt` → `package com.example.app.ui.home`). The same applies to `src/test` and `src/androidTest`.
- **No package mismatch:** A class must not be declared in a package that differs from its path. When moving files, adjust the directory, the `package` declaration and affected imports.
- **Logical package layout** (feature or layer) stays and must be reflected in the folder hierarchy.

```kotlin
// ✅ Good: package structure (folder = package path)
package de.jensmuenker.cardstackview
package de.jensmuenker.cardstackview.internal
package de.jensmuenker.cardstackview.sample
package de.jensmuenker.cardstackview.sample.ui
```

### Imports

- **No unused imports:** Every `import` line must be used in the file. Run "Optimize Imports" before reviews and commits, or make sure the project tooling (for example ktlint) passes.
- **No dead imports** left over from refactorings; they confuse readers and can cause warnings or CI failures.

### No Ad-hoc Scripts in the Repository

- Loose helper and bulk-editing scripts for routine code or documentation maintenance, or as a mandatory manual step in reviews, are **forbidden**. Source and resource changes happen **directly in the IDE** or through **versioned Gradle tasks and official plugins**.
- **Do not add new** scripts of that kind. Existing ones are technical debt and should be turned into Gradle tasks or removed.
- **Exceptions** need an explicit agreement, a maintainer and documentation at the **official** build location. CI scripts under `scripts/ci/` that a workflow calls are such an exception.

### Extension Functions

```kotlin
// ✅ Good: extension functions for frequent operations
fun View.show() {
    visibility = View.VISIBLE
}

fun View.hide() {
    visibility = View.GONE
}

fun View.invisible() {
    visibility = View.INVISIBLE
}

fun Context.showToast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}

fun Fragment.showSnackbar(message: String) {
    view?.let {
        Snackbar.make(it, message, Snackbar.LENGTH_SHORT).show()
    }
}

// ✅ Good: extension functions for collections
fun <T> List<T>.secondOrNull(): T? {
    return if (size >= 2) this[1] else null
}

// ✅ Good: extension functions for String
fun String.isValidEmail(): Boolean {
    return android.util.Patterns.EMAIL_ADDRESS.matcher(this).matches()
}
```

### Null-Safety

```kotlin
// ✅ Good: safe calls and Elvis operator
val user = userRepository.findById(id)
    ?: throw IllegalArgumentException("User not found")

// ✅ Good: let with null check
userRepository.findByIdOrNull(id)?.let { user ->
    // processing
}

// ✅ Good: safe call chain
val email = user?.roles?.firstOrNull()?.name

// ✅ Good: Elvis operator with default
val displayName = user?.firstName ?: "Unknown"

// ✅ Good: not-null assertion only when absolutely certain
val user = userRepository.findById(id)!! // only when 100% certain!
```

### Constants

**Naming rule:** `const val` is always `UPPER_SNAKE_CASE` (see [Naming Conventions](#naming-conventions)). Runtime `val` values (for example from `TimeUnit.toMillis`) stay camelCase.

```kotlin
// ✅ Good: constants in a companion object
class UserListFragment : Fragment() {
    companion object {
        private const val ARG_USER_ID = "arg_user_id"
        private const val REQUEST_CODE_EDIT = 100
        
        fun newInstance(userId: String): UserListFragment {
            return UserListFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_USER_ID, userId)
                }
            }
        }
    }
}

// ✅ Good: app-wide constants
object AppConstants {
    const val DATABASE_NAME = "app_database"
    const val PREF_NAME = "app_preferences"
    const val DEFAULT_TIMEOUT_MS = 5000L
    const val MAX_RETRY_ATTEMPTS = 3
}
```

### Comments

```kotlin
// ✅ Good: comments explain WHY, not WHAT
// Room supports the offline-first strategy and performs better
@Database(entities = [User::class], version = 1)
abstract class AppDatabase : RoomDatabase()

// ✅ Good: comments for complex business logic
// Lock the account for 15 minutes after 5 failed attempts
// This stops brute-force attacks without locking users out for too long
if (failedLoginAttempts >= AppConstants.MAX_FAILED_LOGIN_ATTEMPTS) {
    accountLockedUntil = System.currentTimeMillis() + 
        AppConstants.ACCOUNT_LOCK_DURATION_MS
}

// ✅ Good: TODO comments with context
// TODO: add rate limiting per IP address (ticket #123)
// currently limited per user account only

// ❌ Bad: comments that repeat the obvious
// set the value to 5
val maxAttempts = 5

// ❌ Bad: commented-out code
// val oldValue = calculateOldValue()
```

### Class Documentation

KDoc text is written in English (DOC-02).

```kotlin
/**
 * Fragment that shows a list of users.
 *
 * Provides:
 * - the user list
 * - navigation to user details
 * - pull to refresh
 *
 * **Lifecycle**: the ViewModel survives configuration changes.
 *
 * @author CardStackView Team
 * @since 1.0.0
 * @see UserListViewModel
 * @see UserAdapter
 */
class UserListFragment : Fragment() { }
```

### Method Documentation

For every documented function:

- Give `@param` for **all** parameters.
- Always give `@return` when the function returns a value.
- Use no `@return` for `Unit`.

```kotlin
/**
 * Loads the user list from the repository.
 *
 * Shows a loading indicator while loading. On success the list is updated,
 * on failure an error message is shown.
 *
 * **Thread safety**: this method may be called from any thread. UI updates
 * are moved to the main thread automatically.
 *
 * @throws NetworkException if there is no network connection
 * @throws RepositoryException if the repository reports an error
 *
 * @param forceRefresh `true` to bypass the cache and reload from the backend.
 * @return The loaded users in the order of the repository response.
 *
 * @since 1.0.0
 */
private fun loadUsers(forceRefresh: Boolean): List<User> { TODO() }
```
