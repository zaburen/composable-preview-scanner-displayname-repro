# ComposablePreviewScanner: inherited / non-null `getDisplayName` is not resolved

Minimal reproduction: [`ComposablePreview.previewIndexDisplayName`](https://github.com/sergio-sastre/ComposablePreviewScanner) is `null` unless the `@PreviewParameter` provider declares `getDisplayName(index: Int)` **directly on the concrete class** with an **exactly nullable** `String?` return type.

Upstream: issue [sergio-sastre/ComposablePreviewScanner#135](https://github.com/sergio-sastre/ComposablePreviewScanner/issues/135) · fix PR [sergio-sastre/ComposablePreviewScanner#136](https://github.com/sergio-sastre/ComposablePreviewScanner/pull/136)

> ✅ **Fixed in [0.9.1](https://github.com/sergio-sastre/ComposablePreviewScanner/releases/tag/0.9.1)** (released 2026-07-06). The default build still pins 0.9.0 to keep demonstrating the bug; `-Pfixed` now resolves the official 0.9.1 from Maven Central and all 4 tests pass.

## The bug

`ComposablePreviewWithPreviewParameterMapper` ([source](https://github.com/sergio-sastre/ComposablePreviewScanner/blob/master/core/src/main/java/sergio/sastre/composable/preview/scanner/core/preview/mappers/ComposablePreviewWithPreviewParameterMapper.kt)) resolves the provider's `getDisplayName` via:

```kotlin
val getDisplayNameMethod =
    providerInstance::class.declaredMemberFunctions.getDisplayNameFunction()
```

Two independent limitations:

1. **`declaredMemberFunctions` excludes inherited members.** A `getDisplayName` implemented as an interface default or on an abstract superclass is never found — even though a plain virtual call on the provider instance would resolve it.
2. **The matcher only accepts a nullable `String?` return.** Narrowing the return type to non-null `String` (a legal covariant override) also makes the function invisible:

```kotlin
// : String?
func.returnType.let { type ->
    type.classifier == String::class && type.isMarkedNullable
}
```

Either miss silently yields `previewIndexDisplayName == null`, so consumers (e.g. screenshot-test filename builders) fall back to the bare parameter index.

## The matrix

[`app/src/main/.../Previews.kt`](app/src/main/java/com/example/previewdisplayname/Previews.kt) defines four providers whose previews should all expose display names `first` / `second`. [`PreviewIndexDisplayNameTest`](app/src/test/java/com/example/previewdisplayname/PreviewIndexDisplayNameTest.kt) asserts exactly that.

| Case | Provider shape | On 0.9.0 |
|---|---|---|
| A (control) | declares `getDisplayName(Int): String?` directly | ✅ `first`, `second` |
| B | declares non-null `getDisplayName(Int): String` directly | ❌ `null`, `null` |
| C | inherits `getDisplayName` from an interface default | ❌ `null`, `null` |
| D | inherits `getDisplayName` from an abstract superclass | ❌ `null`, `null` |

## Reproduce (JDK 17)

```
./gradlew :app:testDebugUnitTest
```

Actual output against `io.github.sergio-sastre.ComposablePreviewScanner:android:0.9.0`:

```
PreviewIndexDisplayNameTest > B - getDisplayName declared directly with non-null String return is resolved FAILED
PreviewIndexDisplayNameTest > C - getDisplayName inherited from an interface default is resolved FAILED
PreviewIndexDisplayNameTest > D - getDisplayName inherited from an abstract superclass is resolved FAILED

java.lang.AssertionError: expected:<[first, second]> but was:<[null, null]>
```

## Verify the fix

The proposed fix (two lines in `getDisplayNameFunction()` / its call site):

- `declaredMemberFunctions` → `memberFunctions` — kotlin-reflect returns the most-derived override, and the function is invoked on the instance anyway, so inherited implementations resolve correctly.
- Drop the `isMarkedNullable` constraint on the return type — accept non-null `String` as well.

### Option 1 — the official 0.9.1 release

```
./gradlew :app:testDebugUnitTest -Pfixed
```

This resolves `io.github.sergio-sastre.ComposablePreviewScanner:android:0.9.1` — the release containing the fix — from Maven Central. (Before 0.9.1 existed, the same was verified against the JitPack build of the fix commit: `-PfixedCoordinates=com.github.zaburen.ComposablePreviewScanner:android:10b2f9015b`.)

### Option 2 — build the fix locally

```
git clone https://github.com/zaburen/ComposablePreviewScanner
cd ComposablePreviewScanner
git checkout 10b2f9015b
./gradlew publishToMavenLocal

cd ../composable-preview-scanner-displayname-repro
./gradlew :app:testDebugUnitTest -Pfixed -PfixedCoordinates=sergio.sastre.composable.preview.scanner:android:0.9.0
```

(`sergio.sastre.composable.preview.scanner` is the group the library's own `maven-publish` config uses; it cannot collide with the Maven Central artifact.)

Either way: **all 4 tests pass**, including the control — the matcher still rejects a same-name decoy overload like `getDisplayName(index: Int?)`.

## Real-world motivation

A codebase with **~124 `@PreviewParameter` providers** implements `getDisplayName` once, as an interface default with a non-null `String` return, to give every parameterized preview a readable screenshot name. Both limitations bite at once: `previewIndexDisplayName` is `null` for every single provider, and golden filenames degrade to bare indices — there is no way to benefit from the property short of hand-declaring an override in all ~124 classes.
