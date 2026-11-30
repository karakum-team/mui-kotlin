package playground.samples.baseui

import baseui.Progress
import baseui.ProgressStatus
import baseui.children
import baseui.className
import emotion.react.Global
import emotion.react.styles
import playground.shell.*
import react.FC
import react.Props
import react.ReactNode
import react.dom.html.ReactHTML.button
import react.dom.html.ReactHTML.div
import react.dom.html.ReactHTML.p
import react.dom.html.ReactHTML.section
import react.useState
import web.cssom.*
import web.cssom.LineStyle.Companion.solid
import web.dom.ElementId
import web.html.ButtonType
import web.html.button

private const val PROGRESS_MIN = 0.0
private const val PROGRESS_MAX = 100.0
private const val PROGRESS_INITIAL_VALUE = 37.5

private fun progressStatus(value: Double?): ProgressStatus = when {
    value == null -> ProgressStatus.indeterminate
    value >= PROGRESS_MAX -> ProgressStatus.complete
    else -> ProgressStatus.progressing
}

private fun progressStatusName(status: ProgressStatus): String = when {
    status == ProgressStatus.indeterminate -> "indeterminate"
    status == ProgressStatus.progressing -> "progressing"
    else -> "complete"
}

private fun progressAriaValueText(value: Double?): String =
    if (value == null) "Indeterminate progress" else "$value of 100"

val ProgressSample: Sample = Sample(
    id = "progress",
    library = Libraries.BaseUi,
    title = "Progress",
    kind = Kind.Check,
    covers = listOf(
        "Progress.Root/Track/Indicator/Value/Label (5 parts)",
        "ProgressStatus (indeterminate/progressing/complete)",
        "ProgressRootProps.ariaValueText and getAriaValueText with a nullable value",
        "ProgressValueProps.children nullable formattedValue/value callback",
        "progressbar role, label association, and nullable aria-valuenow",
    ),
    fileName = "ProgressSample.kt",
    refs = listOf(
        Ref("docs/plans/base-ui.md", "https://github.com/karakum-team/mui-kotlin/blob/main/docs/plans/base-ui.md"),
        Ref("Base UI Progress", "https://base-ui.com/react/components/progress"),
    ),
    notes = "Mounts all five Progress parts and switches one controlled task through indeterminate, " +
            "fractional progressing (37.5), and complete (100) states. The typed Value formatter handles the " +
            "nullable formatted value and raw value; the root updates its progressbar ARIA range and value text.",
    content = FC<Props> {
        var currentValue by useState<Double?>(PROGRESS_INITIAL_VALUE)
        val currentStatus = progressStatus(currentValue)
        val completedText = if (currentStatus == ProgressStatus.complete) "Backup complete" else null

        Global {
            styles {
                ".bui-progress-sample" {
                    display = Display.flex
                    alignItems = AlignItems.flexStart
                    flexDirection = FlexDirection.column
                    maxWidth = 480.px
                    padding = 16.px
                    marginBottom = 24.px
                    border = Border(1.px, solid, Color("#d0d5dd"))
                    color = Color("#182230")
                    backgroundColor = NamedColor.white
                }
                ".bui-progress-label" {
                    fontVariantNumeric = FontVariantNumeric.tabularNums
                    marginBottom = 8.px
                }
                ".bui-progress-track" {
                    width = 100.pct
                    height = 14.px
                    borderRadius = 50.pct
                    backgroundColor = Color("#eaecf0")
                    overflow = Overflow.hidden
                }
                ".bui-progress-indicator" {
                    height = 100.pct
                    borderRadius = 50.pct
                    backgroundColor = Color("#175cd3")
                }
                ".bui-progress-indicator--indeterminate" {
                    width = 32.pct
                }
                ".bui-progress-value" {
                    marginTop = 8.px
                    fontVariantNumeric = FontVariantNumeric.tabularNums
                }
                ".bui-progress-controls" {
                    display = Display.flex
                    alignItems = AlignItems.center
                    gap = 8.px
                    marginTop = 12.px
                }
                ".bui-progress-sample button" {
                    minHeight = 36.px
                    padding = 8.px
                    border = Border(1.px, solid, Color("#475467"))
                    borderRadius = 4.px
                    backgroundColor = NamedColor.white
                    color = Color("#182230")
                    cursor = Cursor.pointer
                }
                ".bui-progress-sample button:focus-visible" {
                    outline = Outline(2.px, solid, Color("#175cd3"))
                    outlineOffset = 2.px
                }
            }
        }

        section {
            id = ElementId("progress-sample")
            className = ClassName("bui-progress-sample")

            CheckList {
                id = "progress-checks"
                checks = listOf(
                    Check("Progress namespace is loaded", jsTypeOf(Progress) == "object"),
                    Check(
                        "Progress.Root is loaded",
                        jsTypeOf(Progress.Root) == "object" || jsTypeOf(Progress.Root) == "function",
                    ),
                    Check(
                        "Progress.Track is loaded",
                        jsTypeOf(Progress.Track) == "object" || jsTypeOf(Progress.Track) == "function",
                    ),
                    Check(
                        "Progress.Indicator is loaded",
                        jsTypeOf(Progress.Indicator) == "object" || jsTypeOf(Progress.Indicator) == "function",
                    ),
                    Check(
                        "Progress.Value is loaded",
                        jsTypeOf(Progress.Value) == "object" || jsTypeOf(Progress.Value) == "function",
                    ),
                    Check(
                        "Progress.Label is loaded",
                        jsTypeOf(Progress.Label) == "object" || jsTypeOf(Progress.Label) == "function",
                    ),
                    Check("Null value is indeterminate", progressStatus(null) == ProgressStatus.indeterminate),
                    Check("Fractional value is progressing", progressStatus(PROGRESS_INITIAL_VALUE) == ProgressStatus.progressing),
                    Check("Value at the maximum is complete", progressStatus(PROGRESS_MAX) == ProgressStatus.complete),
                    Check(
                        "Determinate progress value is inside the range",
                        currentValue?.let { it in PROGRESS_MIN..PROGRESS_MAX } ?: true,
                    ),
                    Check(
                        "Progress status values are distinct",
                        ProgressStatus.indeterminate != ProgressStatus.progressing &&
                                ProgressStatus.progressing != ProgressStatus.complete,
                    ),
                )
            }

            StatusLine {
                id = "progress-status"
                fields = listOf(
                    "status" to progressStatusName(currentStatus),
                    "value" to (currentValue?.toString() ?: "null"),
                    "ariaText" to (completedText ?: progressAriaValueText(currentValue)),
                )
            }

            p { +"Database backup progress:" }

            Progress.Root {
                id = ElementId("progress-root")
                className { state ->
                    ClassName("bui-progress-root bui-progress-root--${progressStatusName(state.status)}")
                }
                min = PROGRESS_MIN
                max = PROGRESS_MAX
                value = currentValue
                if (completedText != null) {
                    ariaValueText = completedText
                } else {
                    getAriaValueText = { _, value -> progressAriaValueText(value) }
                }

                Progress.Label {
                    id = ElementId("progress-label")
                    className = ClassName("bui-progress-label")
                    +"Database backup"
                }

                Progress.Track {
                    id = ElementId("progress-track")
                    className = ClassName("bui-progress-track")

                    Progress.Indicator {
                        id = ElementId("progress-indicator")
                        className { state ->
                            ClassName("bui-progress-indicator bui-progress-indicator--${progressStatusName(state.status)}")
                        }
                    }
                }

                Progress.Value {
                    id = ElementId("progress-value")
                    className = ClassName("bui-progress-value")
                    children { formattedValue, value ->
                        when {
                            value == null -> ReactNode("${formattedValue ?: "indeterminate"} progress")
                            formattedValue == null -> ReactNode("No formatted value (raw $value)")
                            else -> ReactNode("$formattedValue (raw $value)")
                        }
                    }
                }
            }

            div {
                className = ClassName("bui-progress-controls")

                button {
                    id = ElementId("progress-indeterminate")
                    type = ButtonType.button
                    disabled = currentValue == null
                    onClick = { currentValue = null }
                    +"Indeterminate"
                }

                button {
                    id = ElementId("progress-progressing")
                    type = ButtonType.button
                    disabled = currentValue == PROGRESS_INITIAL_VALUE
                    onClick = { currentValue = PROGRESS_INITIAL_VALUE }
                    +"Progress 37.5%"
                }

                button {
                    id = ElementId("progress-complete")
                    type = ButtonType.button
                    disabled = currentValue == PROGRESS_MAX
                    onClick = { currentValue = PROGRESS_MAX }
                    +"Complete"
                }
            }
        }
    },
)
