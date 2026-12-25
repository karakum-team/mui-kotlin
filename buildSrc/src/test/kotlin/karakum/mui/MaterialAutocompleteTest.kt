package karakum.mui

import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MaterialAutocompleteTest {
    @Test
    fun derivesAutocompletePropsAndReasonsFromTheMaterialHook() {
        val directory = createTempDirectory("material-autocomplete-test-").toFile()
        try {
            val definition = directory.resolve("Autocomplete.d.ts").apply { writeText(COMPONENT) }
            val converted = convertDefinitions(
                definition,
                preprocess = { adaptMaterialAutocomplete(it, MATERIAL_HOOK) },
                knownTypes = MATERIAL_AUTOCOMPLETE_KNOWN_TYPES,
                jsPlainObject = ::isMaterialAutocompletePlainObject,
            )
            val main = converted.main.replace(Regex("\\s+"), "")

            assertContains(main, "externalinterfaceAutocompleteProps<Value>:UseAutocompleteProps<Value>,")
            assertContains(main, "externalvalAutocomplete:react.FC<AutocompleteProps<*>>")
            assertFalse("mui.base" in main)
            assertFalse("baseui" in main)
            assertContains(main, "varoptions:ReadonlyArray<Value>")
            assertContains(main, "varmultiple:Boolean?")
            assertContains(main, "varresetHighlightOnMouseLeave:Boolean?")
            assertContains(main, "vargetOptionValue:((option:Value)->AutocompleteMappedValue)?")
            assertContains(main, "vargetOptionKey:((option:Value)->Any")
            assertContains(main, "varisOptionEqualToValue:((option:Value,value:Any?)->Boolean)?")
            assertContains(main, "value:Any?,reason:AutocompleteChangeReason,details:AutocompleteChangeDetails<Value>?")
            assertContains(main, "event:react.dom.events.SyntheticEvent<*,*>?,value:String,reason:AutocompleteInputChangeReason")
            assertContains(main, "varrenderValue:((value:Any,getItemProps:AutocompleteRenderValueGetItemProps,ownerState:AutocompleteOwnerState<Value>)->react.ReactNode)?")
            assertContains(main, "@JsPlainObjectexternalinterfaceFilterOptionsState<Value>{valinputValue:String")
            assertContains(main, "@JsPlainObjectexternalinterfaceAutocompleteChangeDetails<Value>{valoption:Value")
            assertFalse("MappedValue>" in main)

            val reasonSource = converted.extensions.joinToString("\n")
            assertTrue("val createOption: AutocompleteInputChangeReason" in reasonSource)
            assertTrue("val keyboard: AutocompleteHighlightChangeReason" in reasonSource)
            assertFalse("val auto: AutocompleteHighlightChangeReason" in reasonSource)
            assertTrue("@JsRawValue(\"true\")" in reasonSource)
        } finally {
            directory.deleteRecursively()
        }
    }
}

private val COMPONENT = """
    export type AutocompleteOwnerState<Value> = AutocompleteProps<Value>;
    export interface AutocompleteProps<Value, Multiple extends boolean | undefined, DisableClearable extends boolean | undefined, FreeSolo extends boolean | undefined, MappedValue extends AutocompleteMappedValue | undefined = undefined> extends UseAutocompleteProps<Value, Multiple, DisableClearable, FreeSolo, MappedValue>, StandardProps<React.HTMLAttributes<HTMLDivElement>, 'defaultValue' | 'onChange' | 'children'> {
      disabled?: boolean | undefined;
      readOnly?: boolean | undefined;
      renderValue?: ((value: AutocompleteRenderValue<AutocompleteResolvedValue<Value, MappedValue>, Multiple, FreeSolo>, getItemProps: AutocompleteRenderValueGetItemProps<Multiple>, ownerState: AutocompleteOwnerState<Value, Multiple, DisableClearable, FreeSolo, ChipComponent, MappedValue>) => React.ReactNode) | undefined;
    }
    export default function Autocomplete<Value>(props: AutocompleteProps<Value, false, false, false>): React.JSX.Element;
""".trimIndent()

private val MATERIAL_HOOK = """
    export interface UseAutocompleteProps<Value, Multiple extends boolean | undefined, DisableClearable extends boolean | undefined, FreeSolo extends boolean | undefined, MappedValue extends AutocompleteMappedValue | undefined = undefined> {
      blurOnSelect?: 'touch' | 'mouse' | true | false | undefined;
      disabled?: boolean | undefined;
      getOptionKey?: ((option: Value | AutocompleteFreeSoloValueMapping<FreeSolo>) => string | number) | undefined;
      getOptionValue?: ((option: Value) => Exclude<MappedValue, undefined>) | undefined;
      isOptionEqualToValue?: ((option: Value, value: AutocompleteValueOrFreeSoloValueMapping<AutocompleteResolvedValue<Value, MappedValue>, FreeSolo>) => boolean) | undefined;
      multiple?: Multiple | undefined;
      onChange?: ((event: React.SyntheticEvent, value: AutocompleteValue<AutocompleteResolvedValue<Value, MappedValue>, Multiple, DisableClearable, FreeSolo>, reason: AutocompleteChangeReason, details?: AutocompleteChangeDetails<Value>) => void) | undefined;
      onInputChange?: {
        bivarianceHack(event: React.SyntheticEvent | null, value: string, reason: AutocompleteInputChangeReason): void;
      }['bivarianceHack'] | undefined;
      options: ReadonlyArray<Value>;
      readOnly?: boolean | undefined;
      resetHighlightOnMouseLeave?: boolean | undefined;
    }
    export interface FilterOptionsState<Value> {
      inputValue: string;
      getOptionLabel: (option: Value) => string;
    }
    export interface AutocompleteChangeDetails<Value = string> {
      option: Value;
    }
    export type AutocompleteHighlightChangeReason = 'keyboard' | 'mouse' | 'touch';
    export type AutocompleteChangeReason = 'createOption' | 'selectOption' | 'removeOption' | 'clear' | 'blur';
    export type AutocompleteCloseReason = 'createOption' | 'toggleInput' | 'escape' | 'selectOption' | 'removeOption' | 'blur';
    export type AutocompleteInputChangeReason = 'input' | 'reset' | 'clear' | 'blur' | 'selectOption' | 'removeOption' | 'createOption';
""".trimIndent()
