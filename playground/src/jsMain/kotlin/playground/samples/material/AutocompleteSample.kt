package playground.samples.material

import mui.material.Autocomplete
import mui.material.AutocompleteMappedValue
import mui.material.AutocompleteProps
import mui.material.AutocompleteRenderValueItemPropsArgs
import mui.material.Chip
import mui.material.FormControlVariant
import mui.material.TextField
import playground.shell.Kind
import playground.shell.Libraries
import playground.shell.Ref
import playground.shell.Sample
import playground.shell.StatusLine
import react.FC
import react.Fragment
import react.Key
import react.Props
import react.ReactNode
import react.create
import react.useState
import web.dom.ElementId

private data class AutocompleteCity(val id: Int, val name: String)

private val cities = arrayOf(
    AutocompleteCity(101, "Oslo"),
    AutocompleteCity(202, "Riga"),
    AutocompleteCity(303, "Tallinn"),
)

val AutocompleteSample: Sample = Sample(
    id = "autocomplete",
    library = Libraries.Material,
    title = "Autocomplete",
    kind = Kind.Showcase,
    covers = listOf(
        "Autocomplete.options/disablePortal/renderInput",
        "Autocomplete.getOptionValue/isOptionEqualToValue/filterOptions/onChange/onInputChange/resetHighlightOnMouseLeave",
        "Autocomplete.multiple/renderValue and item props",
        "TextField.label/variant",
        "Props?.unaryPlus (+params)",
    ),
    fileName = "AutocompleteSample.kt",
    refs = listOf(
        Ref(
            "docs/plans/base-ui.md — Open gaps (`+props`)",
            "https://github.com/karakum-team/mui-kotlin/blob/main/docs/plans/base-ui.md#open-gaps-in-the-generated-output",
        ),
    ),
    notes = "Type to filter the options in either input. Select a city and delete its chip to compare the selected " +
            "IDs, original option in the change details, and the select/remove reasons.",
    content = FC<Props> {
        Autocomplete<AutocompleteProps<String>> {
            id = ElementId("autocomplete-plain")
            options = arrayOf("foo", "bar", "baz")
            disablePortal = true

            renderInput = { params ->
                TextField.create {
                    +params

                    label = ReactNode("Choose value")
                    variant = FormControlVariant.outlined
                }
            }
        }

        val (selectedIds, setSelectedIds) = useState(arrayOf(101))
        val (change, setChange) = useState("none")
        val (changedOption, setChangedOption) = useState("none")
        val (input, setInput) = useState("none")

        Autocomplete<AutocompleteProps<AutocompleteCity>> {
            id = ElementId("autocomplete-cities")
            options = cities
            multiple = true
            disablePortal = true
            value = selectedIds
            resetHighlightOnMouseLeave = true
            getOptionValue = { city -> AutocompleteMappedValue(city.id) }
            isOptionEqualToValue = { city, selected -> city.id == selected }
            getOptionLabel = { city -> city.name }
            filterOptions = { options, state ->
                options.filter { state.getOptionLabel(it).startsWith(state.inputValue, ignoreCase = true) }.toTypedArray()
            }
            onChange = { _, next, reason, details ->
                if (next is Array<*> && next.all { it is Int }) {
                    setSelectedIds(next.filterIsInstance<Int>().toTypedArray())
                    setChange(reason.toString())
                } else {
                    setChange("unexpected-value")
                }
                setChangedOption(details?.option?.name ?: "none")
            }
            onInputChange = { event, _, reason ->
                setInput("$reason/${if (event == null) "programmatic" else "user"}")
            }
            renderInput = { params ->
                TextField.create {
                    +params

                    label = ReactNode("Choose cities")
                }
            }
            renderValue = { selection, getItemProps, _ ->
                Fragment.create {
                    if (selection is Array<*>) {
                        selection.forEachIndexed { index, selectedId ->
                            val city = cities.firstOrNull { it.id == selectedId }
                            val itemProps = getItemProps(AutocompleteRenderValueItemPropsArgs(index = index))
                            Chip {
                                +itemProps

                                key = Key(city?.id ?: index)
                                id = ElementId("autocomplete-city-$selectedId")
                                label = ReactNode(city?.name ?: "Unknown city")
                            }
                        }
                    }
                }
            }
        }

        StatusLine {
            id = "autocomplete-status"
            fields = listOf(
                "ids" to selectedIds.joinToString(","),
                "change" to change,
                "option" to changedOption,
                "input" to input,
            )
        }
    },
)
