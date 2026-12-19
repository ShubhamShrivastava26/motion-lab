package io.github.shubhamshrivastava26.motionlab.ui.components

/** The real UI pieces a spec can be tried on. */
enum class PreviewComponent(val label: String, val itemCount: Int = 1, val staggerMillis: Long = 0L) {
    Card("Card"),
    Sheet("Sheet"),
    Button("Button"),
    Switch("Switch"),
    List("List", itemCount = 4, staggerMillis = 70L),
}
