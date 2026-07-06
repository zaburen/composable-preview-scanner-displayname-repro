package com.example.previewdisplayname

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider

// ---------------------------------------------------------------------------------------------
// Four providers whose previews should all resolve previewIndexDisplayName to "first"/"second".
// On ComposablePreviewScanner 0.9.0 only case A does; B, C and D resolve to null.
// ---------------------------------------------------------------------------------------------

// A (control): getDisplayName declared directly on the provider, with AndroidX's exact
// signature (nullable String return) -> resolved on 0.9.0
class DeclaredNullableProvider : PreviewParameterProvider<String> {
    override val values = sequenceOf("first", "second")
    override fun getDisplayName(index: Int): String? = values.elementAt(index)
}

// B: declared directly, but the return type is narrowed to non-null String (legal covariant
// override) -> NOT resolved on 0.9.0: the matcher only accepts a nullable String? return
class DeclaredNonNullProvider : PreviewParameterProvider<String> {
    override val values = sequenceOf("first", "second")
    override fun getDisplayName(index: Int): String = values.elementAt(index)
}

// C: getDisplayName implemented once as an interface default; concrete providers inherit it
// -> NOT resolved on 0.9.0: declaredMemberFunctions does not see inherited members
interface NamedValueProvider : PreviewParameterProvider<String> {
    override fun getDisplayName(index: Int): String? = values.elementAt(index)
}

class InterfaceInheritedProvider : NamedValueProvider {
    override val values = sequenceOf("first", "second")
}

// D: getDisplayName implemented on an abstract superclass; subclasses inherit it
// -> NOT resolved on 0.9.0, for the same reason as C
abstract class NamedValueBaseProvider : PreviewParameterProvider<String> {
    override fun getDisplayName(index: Int): String? = values.elementAt(index)
}

class SuperclassInheritedProvider : NamedValueBaseProvider() {
    override val values = sequenceOf("first", "second")
}

// ---------------------------------------------------------------------------------------------
// One preview per provider, each in its own group so the test can assert them independently
// ---------------------------------------------------------------------------------------------

@Composable
fun Label(text: String) {
    Text(text)
}

@Preview(group = "declared-nullable")
@Composable
fun DeclaredNullablePreview(
    @PreviewParameter(DeclaredNullableProvider::class) value: String
) {
    Label(value)
}

@Preview(group = "declared-non-null")
@Composable
fun DeclaredNonNullPreview(
    @PreviewParameter(DeclaredNonNullProvider::class) value: String
) {
    Label(value)
}

@Preview(group = "interface-inherited")
@Composable
fun InterfaceInheritedPreview(
    @PreviewParameter(InterfaceInheritedProvider::class) value: String
) {
    Label(value)
}

@Preview(group = "superclass-inherited")
@Composable
fun SuperclassInheritedPreview(
    @PreviewParameter(SuperclassInheritedProvider::class) value: String
) {
    Label(value)
}
