package playground.shell

import playground.samples.base.RuntimeHooksSample
import playground.samples.base.SliderStylingSample
import playground.samples.baseui.*
import playground.samples.dateio.DateIoUtilsSample
import playground.samples.icons.IconsSample
import playground.samples.lab.MasonrySample
import playground.samples.material.*
import playground.samples.pickers.PickersClassesSample
import playground.samples.pickers.PickersSectionListSample
import playground.samples.system.ResponsiveSample
import playground.samples.system.SpacingSample
import playground.samples.system.SystemFactoriesSample
import playground.samples.system.ThemeWithoutDefaultSample
import playground.samples.treeview.ConsumerTreeViewSample
import playground.samples.treeview.RichTreeViewLoadingSample
import playground.samples.treeview.RichTreeViewSelectionSample
import playground.samples.treeview.SimpleTreeViewSample

object Libraries {
    val Material = Library(
        id = "material",
        title = "Material UI",
        kotlinPackage = "mui.material",
        npmPackage = "@mui/material",
    )

    val Icons = Library(
        id = "icons",
        title = "Material Icons",
        kotlinPackage = "mui.icons.material",
        npmPackage = "@mui/icons-material",
    )

    val System = Library(
        id = "system",
        title = "MUI System",
        kotlinPackage = "mui.system",
        npmPackage = "@mui/system",
    )

    val Lab = Library(
        id = "lab",
        title = "MUI Lab",
        kotlinPackage = "mui.lab",
        npmPackage = "@mui/lab",
    )

    val Base = Library(
        id = "base",
        title = "MUI Base (legacy)",
        kotlinPackage = "mui.base",
        npmPackage = "@mui/base",
        note = "legacy, frozen @mui/base — see docs/plans/base-ui.md",
    )

    val BaseUi = Library(
        id = "baseui",
        title = "Base UI",
        kotlinPackage = "baseui",
        npmPackage = "@base-ui/react",
    )

    val Pickers = Library(
        id = "pickers",
        title = "MUI X Date Pickers",
        kotlinPackage = "muix.pickers",
        npmPackage = "@mui/x-date-pickers",
    )

    val TreeView = Library(
        id = "treeview",
        title = "MUI X Tree View",
        kotlinPackage = "muix.tree.view",
        npmPackage = "@mui/x-tree-view",
    )

    val DateIo = Library(
        id = "dateio",
        title = "date-io",
        kotlinPackage = "dateio.core",
        npmPackage = "@date-io/core",
    )

    val all: List<Library> = listOf(Material, Icons, System, Lab, Base, BaseUi, Pickers, TreeView, DateIo)
}

// Display order. Adding a sample = a new `<Subject>Sample.kt` under samples/<library>/ + one line here.
val samples: List<Sample> = listOf(
    // material
    AutocompleteSample,
    SvgIconSample,
    TableCellSample,
    TextFieldSlotPropsSample,
    OwnSlotPropsSample,
    LiteralUnionsSample,
    GridSample,
    ThemeFocusVisibleSample,
    ThemeTypingSample,
    TooltipPlacementSample,
    TransitionPropsSample,
    MaterialV9Sample,
    RuntimeImportsSample,
    SnackbarSample,
    PopperSample,

    // icons
    IconsSample,

    // system
    ResponsiveSample,
    SystemFactoriesSample,
    SpacingSample,
    ThemeWithoutDefaultSample,

    // lab
    MasonrySample,

    // base (legacy)
    SliderStylingSample,
    RuntimeHooksSample,

    // baseui
    MenuSample,
    SliderSample,
    FieldSample,
    FormSample,
    FieldsetSample,
    SwitchSample,
    CheckboxSample,
    AccordionSample,
    NumberFieldSample,
    ToastSample,
    SeparatorSample,
    ButtonSample,
    CSPProviderSample,
    CheckboxGroupSample,
    MenubarSample,
    AvatarSample,
    TabsSample,
    CollapsibleSample,
    InputSample,
    ToolbarSample,
    MeterSample,
    ProgressSample,
    ScrollAreaSample,
    OTPFieldSample,
    RadioGroupSample,
    ToggleGroupSample,
    DirectionProviderSample,
    UseMediaQuerySample,
    UseRenderSample,
    MergePropsSample,
    DialogSample,
    AlertDialogSample,
    DrawerSample,
    PopoverSample,
    TooltipSample,
    PreviewCardSample,
    ContextMenuSample,
    NavigationMenuSample,
    SelectSample,
    ComboboxSample,
    BaseAutocompleteSample,

    // pickers
    PickersClassesSample,
    PickersSectionListSample,

    // treeview
    SimpleTreeViewSample,
    RichTreeViewSelectionSample,
    RichTreeViewLoadingSample,
    ConsumerTreeViewSample,

    // dateio
    DateIoUtilsSample,
)

fun samplesOf(library: Library): List<Sample> =
    samples.filter { it.library === library }

fun findSample(libraryId: String, sampleId: String): Sample? =
    samples.find { it.library.id == libraryId && it.id == sampleId }
