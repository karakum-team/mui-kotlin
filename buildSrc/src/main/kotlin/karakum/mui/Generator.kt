package karakum.mui

import karakum.mui.adapters.OWN_SLOTS_AND_SLOT_PROPS_COMPONENTS
import karakum.mui.adapters.treeview.adaptUseTreeItemAugmentations
import java.io.File

private const val GENERATOR_COMMENT = "Automatically generated - do not modify!"

private val DEFAULT_IMPORTS = listOf(
    "Modifier" to "popper.core.Modifier",

    "Promise" to "js.promise.Promise",
    "PromiseResult" to "js.promise.PromiseResult",
    "SlideDirection" to "mui.material.SlideDirection",

    "ReadonlyArray" to "js.array.ReadonlyArray",
    "ReadonlyRecord" to "js.objects.ReadonlyRecord",
    "Record<" to "js.objects.Record",
    "recordOf(" to "js.objects.recordOf",
    // Bare name, not `unsafeCast(`: a call with an explicit type argument (`unsafeCast<T>(x)`) must import it
    // too. Comment-only mentions do not keep the import — see `retainReferencedImports`.
    "unsafeCast" to "js.reflect.unsafeCast",
    ".create<" to "react.create",
    "Tuple2" to "js.array.Tuple2",
    "Void" to "js.core.Void",

    "ElementId" to "web.dom.ElementId",
    "Element" to "web.dom.Element",
    "InputType" to "web.html.InputType",
    "ButtonType" to "web.html.ButtonType",
    "Hidden?" to "web.html.Hidden",

    " ClassName" to "web.cssom.ClassName",
    "HTMLElement" to "web.html.HTMLElement",

    "BoxProps" to "mui.system.BoxProps",
    "SystemProps" to "mui.system.SystemProps",
    "Shadows" to "mui.system.Shadows",

    "JsVirtual" to "seskar.js.JsVirtual",
    "JsValue" to "seskar.js.JsValue",
    "JsRawValue" to "seskar.js.JsRawValue",
    "JsPlainObject" to "kotlinx.js.JsPlainObject",
)

// language=kotlin
private val TYPES_PROPS_WITH_COMPONENT = """
external interface PropsWithComponent : react.Props {
    var component: react.ElementType<*>?
}
""".trimIndent()

// language=kotlin
private val SYSTEM_ALIASES = """
typealias Union = String
""".trimIndent()

// language=kotlin
private val SYSTEM_SX_PROPS = """
@Suppress("UNUSED_TYPEALIAS_PARAMETER")
typealias SxProps<T> = react.CSSProperties
""".trimIndent()

// language=kotlin
private val SYSTEM_PROPS_WITH_SX = """
import react.Props    
    
external interface PropsWithSx : Props {
    var sx: SxProps<Theme>?
}
""".trimIndent()

// language=kotlin
private val SYSTEM_SX = """
import csstype.PropertiesBuilder
import js.objects.unsafeJso

inline fun PropsWithSx.sx(
    crossinline block: PropertiesBuilder.() -> Unit,
) {
    sx = unsafeJso(block)
}
""".trimIndent()

// language=kotlin
private val SYSTEM_RESPONSIVE_STYLE_VALUE = """
external interface ResponsiveStyleValue<T : Any>

inline fun <T : Any> responsive(
    value: T,
): ResponsiveStyleValue<T> =
    unsafeCast(value)

@Suppress("BOUNDS_NOT_ALLOWED_IF_BOUNDED_BY_TYPE_PARAMETER")
fun <T : Any, R> responsive(
    vararg values: Pair<Breakpoint, T>,
): R where R : T,
           R : ResponsiveStyleValue<T> =
    unsafeCast(recordOf(pairs = values))
""".trimIndent()

// language=kotlin
private val SYSTEM_STANDARD_PROPS = """
external interface StandardProps:
    react.PropsWithStyle,
    react.PropsWithClassName
""".trimIndent()

// language=kotlin
private val SYSTEM_SYSTEM_PROPS_STUB = """
@Suppress("UNUSED_TYPEALIAS_PARAMETER")
typealias SystemProps<T> = react.Props
""".trimIndent()

private val SYSTEM_BREAKPOINT = convertUnion("Breakpoint = 'xs' | 'sm' | 'md' | 'lg' | 'xl'")!!

// language=kotlin
private val SYSTEM_SHAPE = """
@JsPlainObject
external interface Shape {
    val borderRadius: web.cssom.BorderRadius
}

typealias ShapeOptions = Shape
""".trimIndent()

private val MATERIAL_PALETTE_MODE = convertUnion("PaletteMode = 'light' | 'dark'")!!
private val BASE_ORIENTATION = convertUnion("Orientation = 'horizontal' | 'vertical'")!!

// language=kotlin
private val MATERIAL_ORIENTATION = """
typealias Orientation = mui.base.Orientation
""".trimIndent()

// language=kotlin
private val STYLE_TRANSITION_CREATE_OPTIONS = """
@JsPlainObject
external interface TransitionCreateOptions {
    val duration: Number?
    val easing: String?
    val delay: Number?
}
""".trimIndent()

// language=kotlin
private val MATERIAL_SIZE = """
sealed /* union */
external interface Size {
    companion object {
        @JsValue("small")
        val small: small

        @JsValue("medium")
        val medium: medium

        @JsValue("normal")
        val normal: normal

        @JsValue("large")
        val large: large
    }

    sealed interface small : Size, BaseSize, NormalSize
    sealed interface medium : Size, BaseSize
    sealed interface normal : NormalSize
    sealed interface large : Size
}

sealed /* union */
external interface BaseSize

sealed /* union */
external interface NormalSize
""".trimIndent()

// @mui/material/transitions/types.d.ts expresses TransitionProps with indexed and mapped types.
// The template exposes the transition members from kotlin-wrappers#1412 to components and slot props.
// See docs/history/mui-v9.md for the HTMLAttributes gap and the scalar/object forms of timeout and easing.
// language=kotlin
private val TRANSITIONS_STUBS = """
typealias EnterHandler = (node: web.html.HTMLElement, isAppearing: Boolean) -> Unit

typealias ExitHandler = (node: web.html.HTMLElement) -> Unit

/**
 * The object arm of [TransitionProps.timeout] — a per-phase duration in milliseconds.
 */
@JsPlainObject
external interface TransitionTimeout {
    val appear: Double?
    val enter: Double?
    val exit: Double?
}

/**
 * The object arm of [TransitionProps.easing] — a per-phase CSS transition timing function.
 */
@JsPlainObject
external interface TransitionEasing {
    val enter: String?
    val exit: String?
}

external interface TransitionProps: react.Props {
    /**
     * Perform the enter transition when it first mounts if `in` is also `true`.
     */
    var appear: Boolean?

    /**
     * Enable or disable enter transitions.
     */
    var enter: Boolean?

    /**
     * Enable or disable exit transitions.
     */
    var exit: Boolean?

    /**
     * If `true`, the component will transition in.
     */
    var `in`: Boolean?

    /**
     * By default the child is mounted immediately along with the transition component.
     * Set to `true` to defer mounting until the first `in = true`.
     */
    var mountOnEnter: Boolean?

    /**
     * By default the child stays mounted after it reaches the exited state.
     * Set to `true` to unmount it once it finishes exiting.
     */
    var unmountOnExit: Boolean?

    /**
     * The duration for the transition, in milliseconds.
     * You may specify a single timeout for all transitions, or individually with an object.
     */
    var timeout: Any? /* Number | TransitionTimeout */

    /**
     * The transition timing function.
     * You may specify a single easing or an object containing enter and exit values.
     */
    var easing: Any? /* String | TransitionEasing */

    /**
     * Add a custom transition end trigger.
     * Use it when you need custom logic to decide when the transition has ended.
     * Note: Timeouts are still used as a fallback if provided.
     */
    var addEndListener: ((node: web.html.HTMLElement, done: () -> Unit) -> Unit)?

    /**
     * If `true`, the transition ignores `theme.motion.reducedMotion` and keeps its normal timing.
     * @default false
     */
    var disablePrefersReducedMotion: Boolean?

    /**
     * Callback fired before the "entering" status is applied.
     */
    var onEnter: EnterHandler?

    /**
     * Callback fired after the "entering" status is applied.
     */
    var onEntering: EnterHandler?

    /**
     * Callback fired after the "entered" status is applied.
     */
    var onEntered: EnterHandler?

    /**
     * Callback fired before the "exiting" status is applied.
     */
    var onExit: ExitHandler?

    /**
     * Callback fired after the "exiting" status is applied.
     */
    var onExiting: ExitHandler?

    /**
     * Callback fired after the "exited" status is applied.
     */
    var onExited: ExitHandler?
}
""".trimIndent()

// TreeViewStoreParameters & RichTreeViewStoreParameters:
//  MUI-X v9 RichTreeView / SimpleTreeView inherit their behavioral props from complex store parameter utility
//  types (UseTreeViewStoreParameters<TStore>). Restored as real interfaces so Kotlin users have full typed access to
//  items, expandedItems, selectedItems, and related handlers.
//  Hand-maintained against `internals/MinimalTreeViewStore/MinimalTreeViewStore.types.d.ts`
//  (`MinimalTreeViewParameters`) and `internals/RichTreeViewStore/RichTreeViewStore.types.d.ts`
//  (`RichTreeViewStoreParameters`). `id` is left out on purpose: `HTMLAttributes.id`, inherited by both props
//  interfaces, already carries it.
// language=kotlin
private val TREE_VIEW_STUBS = """
typealias TreeViewItemId = String

external interface TreeViewStoreParameters : react.Props {
    var disabledItemsFocusable: Boolean?
    var expandedItems: js.array.ReadonlyArray<TreeViewItemId>?
    var defaultExpandedItems: js.array.ReadonlyArray<TreeViewItemId>?
    var onExpandedItemsChange: ((event: react.dom.events.SyntheticEvent<*, *>?, itemIds: js.array.ReadonlyArray<TreeViewItemId>) -> Unit)?
    var onItemExpansionToggle: ((event: react.dom.events.SyntheticEvent<*, *>?, itemId: TreeViewItemId, isExpanded: Boolean) -> Unit)?
    var expansionTrigger: TreeViewExpansionTrigger?
    var disableSelection: Boolean?
    var selectedItems: TreeViewSelectionValue?
    var defaultSelectedItems: TreeViewSelectionValue?
    var multiSelect: Boolean?
    var checkboxSelection: Boolean?
    var selectionPropagation: TreeViewSelectionPropagation?
    var onSelectedItemsChange: ((event: react.dom.events.SyntheticEvent<*, *>?, itemIds: TreeViewSelectionValue?) -> Unit)?
    var onItemSelectionToggle: ((event: react.dom.events.SyntheticEvent<*, *>?, itemId: TreeViewItemId, isSelected: Boolean) -> Unit)?
    var onItemClick: ((event: react.dom.events.MouseEvent<*, *>, itemId: TreeViewItemId) -> Unit)?
    var onItemFocus: ((event: react.dom.events.SyntheticEvent<*, *>?, itemId: TreeViewItemId) -> Unit)?
    var itemChildrenIndentation: Any? /* string | number */
    var itemHeight: Double?
}

external interface RichTreeViewStoreParameters<R : Any> : TreeViewStoreParameters {
    var items: js.array.ReadonlyArray<R>?
    var isItemDisabled: ((item: R) -> Boolean)?
    var isItemSelectionDisabled: ((item: R) -> Boolean)?
    var getItemLabel: ((item: R) -> String)?
    var getItemId: ((item: R) -> TreeViewItemId)?
    var getItemChildren: ((item: R) -> js.array.ReadonlyArray<R>?)?
    var isItemEditable: Any? /* boolean | ((item: R) => boolean) */
    var onItemLabelChange: ((itemId: TreeViewItemId, newLabel: String) -> Unit)?
    var domStructure: TreeViewDOMStructure?
}
""".trimIndent()

// `'content' | 'iconContainer'` is spelled inline on `MinimalTreeViewParameters.expansionTrigger` (and on the
// state), never as a named alias, so the union has to be declared here for the stub to refer to it.
private val TREE_VIEW_EXPANSION_TRIGGER = convertUnion("TreeViewExpansionTrigger = 'content' | 'iconContainer'")!!

// TreeViewSelectionValue:
//  Upstream `TreeViewSelectionValue<Multiple>` is a conditional type: `TreeViewItemId[]` when `Multiple` is `true`,
//  `TreeViewItemId | null` otherwise. The props interfaces here do not carry `Multiple`, so both shapes share
//  this marker union interface (`JetBrains/kotlin-wrappers#2927`, `#2930`).
// language=kotlin
private val TREE_VIEW_SELECTION_VALUE = """
sealed /* union */
external interface TreeViewSelectionValue
""".trimIndent()

// Share the template across System and the published Tree View package.
// language=kotlin
private val SLOT_COMPONENT_PROPS = """
/**
 * The props of a slot: a props object, or a function of the slot's owner state that returns one
 * (`SlotComponentProps<Component, Overrides, OwnerState>` from `@mui/utils/types`).
 */
sealed /* union */
external interface SlotComponentProps<P : react.Props, S>

inline fun <P : react.Props, S> SlotComponentProps(
    props: P,
): SlotComponentProps<P, S> =
    unsafeCast(props)

inline fun <P : react.Props, S> SlotComponentProps(
    noinline resolve: (ownerState: S) -> P,
): SlotComponentProps<P, S> =
    unsafeCast(resolve)
""".trimIndent()

private val MATERIAL_KNOWN_TYPES = listOf("Menu", "Popover").associate { component ->
    val ownerState = "${component}OwnerState"
    val overrides = "${component}TransitionSlotPropsOverrides"
    "SlotComponentProps<React.ElementType<TransitionProps>, TransitionProps & $overrides, $ownerState>" to
            "mui.system.SlotComponentProps<$TRANSITION_PROPS, $ownerState>"
}

// RichTreeViewItems / RichTreeViewLoading:
//  `internals/components/RichTreeViewItems.d.ts` and `internals/components/RichTreeViewLoading.d.ts` declare the
//  slots RichTreeView adds over the shared `TreeViewSlots` / `TreeViewSlotProps`. Neither file is generated — their
//  component props carry a `<TProps>` generic, a `Ref<…>` and store types that do not translate, and
//  `RichTreeViewItemsOwnerState` is not even exported — so the slot interfaces are hand-written from them.
// language=kotlin
private val TREE_VIEW_RICH_TREE_VIEW_ITEMS = """
/**
 * The owner state handed to the `item` slot's props resolver.
 */
@JsPlainObject
external interface RichTreeViewItemsOwnerState {
    val itemId: TreeViewItemId
    val label: String
}

@JsPlainObject
external interface RichTreeViewItemsSlots {
    /**
     * Custom component to render a Tree Item.
     * @default TreeItem.
     */
    val item: react.ElementType<TreeItemProps>?
}

external interface RichTreeViewItemsSlotProps : react.Props {
    var item: SlotComponentProps<TreeItemProps, RichTreeViewItemsOwnerState>?
    var root: SlotComponentProps<react.dom.html.HTMLAttributes<web.html.HTMLUListElement>, RichTreeViewProps<*>>?
}
""".trimIndent()

// language=kotlin
private val TREE_VIEW_RICH_TREE_VIEW_LOADING = """
/**
 * The props of the `loading` slot: the `div` props plus the two the loading UI reads
 * (`SlotComponentProps<'div', RichTreeViewLoadingSlotOwnProps, …>` upstream).
 */
external interface RichTreeViewLoadingSlotOwnProps : react.dom.html.HTMLAttributes<web.html.HTMLDivElement> {
    /**
     * The number of loading rows to render.
     * The children of a lazily loading item use `getChildrenCount()` as the default instead.
     * @default 5
     */
    var itemsCount: Int?

    /**
     * A message describing the loading state.
     * The default loading rows do not render it.
     * It is forwarded to a custom `loading` slot component.
     */
    var message: react.ReactNode?
}

/**
 * The owner state of the `loading` slot.
 */
@JsPlainObject
external interface RichTreeViewLoadingSlotOwnerState {
    /**
     * The id of the item whose children are loading.
     * `null` while the whole tree is loading.
     */
    val itemId: TreeViewItemId?
}
""".trimIndent()

// TreeViewCancellableEvent:
//  `models/events.d.ts` types every handler the tree item calls as `TreeViewCancellableEventHandler<E>`, i.e. a
//  handler of `E & { defaultMuiPrevented?: boolean }`. `kotlinType` emits those members as plain React handlers (see
//  TREE_VIEW_CANCELLABLE_EVENT_HANDLER in KotlinType.kt); the flag itself is reached through this extension.
// language=kotlin
private val TREE_VIEW_CANCELLABLE_EVENT = """
/**
 * The flag MUI reads on the events it hands to the tree item's own handlers (`TreeViewCancellableEvent` in
 * `@mui/x-tree-view/models`). Set [defaultMuiPrevented] from a handler to keep the default Tree View behaviour
 * from running after it. Honoured by `useTreeItem` for the root `onFocus` / `onBlur` / `onKeyDown`, the content
 * `onClick` / `onMouseDown`, the icon container `onClick` and the label `onDoubleClick`; by the selection plugin
 * for the checkbox `onChange`; by the label editing plugin for the label input `onKeyDown` / `onBlur`; and by the
 * focus and keyboard navigation plugins for the Tree View root's `onFocus` / `onBlur` / `onKeyDown`.
 */
private external interface TreeViewCancellableEvent {
    var defaultMuiPrevented: Boolean?
}

/**
 * `defaultMuiPrevented` of an event received by a Tree View handler, see [TreeViewCancellableEvent].
 */
var react.dom.events.SyntheticEvent<*, *>.defaultMuiPrevented: Boolean?
    get() = unsafeCast<TreeViewCancellableEvent>(this).defaultMuiPrevented
    set(value) {
        unsafeCast<TreeViewCancellableEvent>(this).defaultMuiPrevented = value
    }
""".trimIndent()

// TreeViewPublicAPI:
//  Upstream `TreeViewPublicAPI<TStore> = ReturnType<TStore['buildPublicAPI']>` is an indexed access into the store
//  class, which a text converter cannot follow. The two shapes it resolves to are written out from
//  `internals/MinimalTreeViewStore/MinimalTreeViewStore.d.ts` and `internals/RichTreeViewStore/RichTreeViewStore.d.ts`
//  (`buildPublicAPI()`), with the destructured parameter objects as `@JsPlainObject` interfaces.
// language=kotlin
private val TREE_VIEW_PUBLIC_API = """
/**
 * The item model of a `SimpleTreeView` (`SimpleTreeViewItem` of `internals/SimpleTreeViewStore`).
 */
@JsPlainObject
external interface SimpleTreeViewItem {
    val id: TreeViewItemId
    val label: String
    val children: js.array.ReadonlyArray<SimpleTreeViewItem>?
}

@JsPlainObject
external interface SetIsItemDisabledParameters {
    val itemId: TreeViewItemId
    val shouldBeDisabled: Boolean?
}

@JsPlainObject
external interface SetItemExpansionParameters {
    val itemId: TreeViewItemId
    val event: react.dom.events.SyntheticEvent<*, *>?
    val shouldBeExpanded: Boolean?
}

@JsPlainObject
external interface SetItemSelectionParameters {
    val itemId: TreeViewItemId
    val event: react.dom.events.SyntheticEvent<*, *>?

    /**
     * If `true` the item will be selected. If `false` the item will be deselected. If not defined, the item's
     * selection status will be toggled.
     */
    val shouldBeSelected: Boolean?

    /**
     * If `true`, the other already selected items will remain selected, otherwise, they will be deselected.
     * Only relevant when `multiSelect` is `true`.
     */
    val keepExistingSelection: Boolean?
}

@JsPlainObject
external interface AddItemsParameters<R : Any> {
    /**
     * The items to add to the tree.
     */
    val items: js.array.ReadonlyArray<R>

    /**
     * The id of the item to add the items to.
     * If `null` or not defined, the items are added at the root level.
     * @default null
     */
    val parentId: TreeViewItemId?

    /**
     * The position in the parent's children at which the items are inserted.
     * If not defined, the items are appended after the existing children.
     */
    val index: Int?
}

/**
 * The object `apiRef` points at once the Tree View has rendered: the API of `MinimalTreeViewStore`, shared by
 * `SimpleTreeView` and `RichTreeView` (`TreeViewPublicAPI<TStore>` upstream).
 */
external interface TreeViewPublicAPI<out R : Any> {
    fun getItem(itemId: TreeViewItemId): R
    fun getItemDOMElement(itemId: TreeViewItemId): web.html.HTMLElement?
    fun getItemOrderedChildrenIds(itemId: TreeViewItemId?): js.array.ReadonlyArray<TreeViewItemId>
    fun getItemTree(): js.array.ReadonlyArray<R>
    fun getParentId(itemId: TreeViewItemId): TreeViewItemId?
    fun setIsItemDisabled(parameters: SetIsItemDisabledParameters)
    fun isItemExpanded(itemId: TreeViewItemId): Boolean
    fun setItemExpansion(parameters: SetItemExpansionParameters)
    fun focusItem(event: react.dom.events.SyntheticEvent<*, *>?, itemId: TreeViewItemId)
    fun getItemSelection(itemId: TreeViewItemId): TreeViewItemSelectionStatus
    fun setItemSelection(parameters: SetItemSelectionParameters)
}

/**
 * The API of `RichTreeViewStore`: everything of [TreeViewPublicAPI] plus label editing and imperative item updates.
 */
external interface RichTreeViewPublicAPI<R : Any> : TreeViewPublicAPI<R> {
    fun setEditedItem(itemId: TreeViewItemId?)
    fun updateItemLabel(itemId: TreeViewItemId, label: String)
    fun addItems(parameters: AddItemsParameters<R>)
}
""".trimIndent()

// language=kotlin
private val TREE_VIEW_USE_TREE_VIEW_API_REF = """
/**
 * Creates the ref to pass to the `apiRef` prop of the `RichTreeView` component.
 */
external fun <R : Any> useRichTreeViewApiRef(): react.RefObject<RichTreeViewPublicAPI<R>>

/**
 * Creates the ref to pass to the `apiRef` prop of the `SimpleTreeView` component.
 */
external fun useSimpleTreeViewApiRef(): react.RefObject<TreeViewPublicAPI<SimpleTreeViewItem>>
""".trimIndent()

// TreeViewCssVars / TreeItemDataAttributes:
//  Set by the runtime only — `internals/hooks/useTreeViewRootProps.js` puts `--TreeView-itemChildrenIndentation`
//  on the root's style, `useTreeItem/useTreeItem.js` (`getRootProps`) puts `--TreeView-itemDepth` / `--TreeView-itemHeight`
//  on every item root and (`getContentProps`) `data-<status>=""` on the content — so no `.d.ts` declares them. Styles
//  that read the custom properties or select on the attributes get named constants instead of string literals.
// language=kotlin
private val TREE_VIEW_CSS_VARS = """
/**
 * The CSS custom properties the Tree View sets at runtime, for styles that need to read them: the root carries
 * [itemChildrenIndentation] (`useTreeViewRootProps`), every item root carries [itemDepth] and, when the `itemHeight`
 * prop is set, [itemHeight] (`useTreeItem`). Nothing in the package declares them, so they are listed here.
 */
object TreeViewCssVars {
    /**
     * `--TreeView-itemChildrenIndentation`: the `itemChildrenIndentation` prop as a length (`24` becomes `24px`).
     */
    val itemChildrenIndentation: web.cssom.CustomPropertyName<web.cssom.Length> =
        web.cssom.CustomPropertyName("--TreeView-itemChildrenIndentation")

    /**
     * `--TreeView-itemDepth`: the zero-based depth of the item, a plain number.
     */
    val itemDepth: web.cssom.CustomPropertyName<Double> =
        web.cssom.CustomPropertyName("--TreeView-itemDepth")

    /**
     * `--TreeView-itemHeight`: the `itemHeight` prop as a length; only set when the prop is.
     */
    val itemHeight: web.cssom.CustomPropertyName<web.cssom.Length> =
        web.cssom.CustomPropertyName("--TreeView-itemHeight")
}

/**
 * The `data-*` attributes `useTreeItem` puts on the item's content element while the matching status is on
 * (`data-expanded=""`, …), for attribute selectors in styles and DOM queries.
 */
object TreeItemDataAttributes {
    const val expanded: String = "data-expanded"
    const val selected: String = "data-selected"
    const val focused: String = "data-focused"
    const val disabled: String = "data-disabled"
    const val editing: String = "data-editing"
    const val editable: String = "data-editable"
}
""".trimIndent()

// A hand-written tree-view file: `annotations` is the `@file:` line it needs, if any (a `@file:JsModule` for the
// hooks — their `external fun`s are then verified by RuntimeBindings against the package's exports).
private data class TreeViewHandWrittenFile(
    val name: String,
    val body: String,
    val annotations: String = "",
)

// Tree-view-only type overrides, consulted by `kotlinType` before every shared table (see BASE_UI_KNOWN_TYPES for
// the mechanism). Keyed by the exact upstream type string, so a mis-typed key silently falls back to `Props?` —
// check the regenerated `*.types.kt` after touching it.
private val TREE_VIEW_KNOWN_TYPES = mapOf(
    // The new loading-row component exposes this state through its public ownerState prop.
    "TreeItemLoaderOwnerState" to "TreeItemLoaderOwnerState",
    // Slot props with a non-empty owner state keep both of MUI's forms (object or resolver) through the
    // `SlotComponentProps` handles both forms; the `'div'` / `'li'` element props are its `P`.
    "SlotComponentProps<'div', RichTreeViewLoadingSlotOwnProps, RichTreeViewLoadingSlotOwnerState>" to
            "SlotComponentProps<RichTreeViewLoadingSlotOwnProps, RichTreeViewLoadingSlotOwnerState>",
    "SlotComponentProps<'li', {}, TreeItemLoaderOwnerState>" to
            "SlotComponentProps<TreeItemLoaderProps, TreeItemLoaderOwnerState>",
    // Slot props with an empty owner state (`{}`) have nothing for a resolver to read, so they are the element's
    // own props. `TreeItemSlotProps.checkbox` is deliberately not here: its component type is an inline
    // intersection, and a custom checkbox component carries its own props type anyway — `Props?` is right for it.
    "SlotComponentProps<'svg', {}, {}>" to "react.dom.svg.SVGAttributes<web.svg.SVGElement>",
    "SlotComponentProps<'div', {}, {}>" to "react.dom.html.HTMLAttributes<web.html.HTMLDivElement>",
    "SlotComponentProps<'li', {}, {}>" to "react.dom.html.LiHTMLAttributes<web.html.HTMLLIElement>",
    "SlotComponentProps<'ul', {}, {}>" to "react.dom.html.HTMLAttributes<web.html.HTMLUListElement>",
    "SlotComponentProps<'input', {}, {}>" to "react.dom.html.InputHTMLAttributes<web.html.HTMLInputElement>",
    "SlotComponentPropsFromProps<TransitionProps, {}, {}>" to "mui.material.transitions.TransitionProps",
    // `apiRef`: `React.RefObject<Partial<TreeViewPublicAPI<…Store>> | undefined>` upstream; the API object is
    // written out in TREE_VIEW_PUBLIC_API, and `R` is `RichTreeViewProps<R>`'s own parameter.
    "RichTreeViewApiRef" to "react.RefObject<RichTreeViewPublicAPI<R>>",
    "SimpleTreeViewApiRef" to "react.RefObject<TreeViewPublicAPI<SimpleTreeViewItem>>",
    // `UseTreeItemReturnValue.publicAPI`: the hook serves both components, so only the shared base is promised.
    "TreeViewPublicAPI<TStore>" to "TreeViewPublicAPI<*>",
)

// PickerValidDate:
//  MUI-X v9 opaque date model types (from @mui/x-date-pickers/models). `PickerValidDate` is a conditional
//  type (`keyof PickerValidDateLookup extends never ? any : …`) resolved by the configured date adapter via
//  module augmentation — `Any` is the faithful default. Kept as NAMED aliases so signatures read
//  `PickerValidDate` / `PickerValue`, not bare `Any`.

// PickerOwnerState:
//  Shared owner-state of every Picker subcomponent (from @mui/x-date-pickers/models). Restored as a real
//  interface so DigitalClockOwnerState / MonthButtonOwnerState / … keep extending it.
// language=kotlin
private val PICKERS_STUBS = """
typealias PickerSelectionState = String

typealias PickerOnChangeFn = (
    date: PickerValidDate?,
    selectionState: PickerSelectionState?,
) -> Unit

typealias PickerValidDate = Any

typealias PickerValue = Any?

typealias PickerVariant = String

typealias PickerOrientation = String

typealias TimeView = String /* 'hours' | 'minutes' | 'seconds' */

typealias DateView = String /* 'year' | 'month' | 'day' */

external interface PickerOwnerState {
    var isPickerValueEmpty: Boolean
    var isPickerOpen: Boolean
    var isPickerDisabled: Boolean
    var isPickerReadOnly: Boolean
    var pickerVariant: PickerVariant
    var pickerOrientation: PickerOrientation
}
""".trimIndent()

private val CALENDAR_PICKER_VIEW = convertUnion("CalendarPickerView = 'year' | 'day' | 'month'")!!
private val CLOCK_PICKER_VIEW = convertUnion("ClockPickerView = 'hours' | 'minutes' | 'seconds'")!!

private val HAS_PROP_TYPES_IN_SEPARATE_FILES = setOf(
    "NoSsr",
    "Portal",
    "TextareaAutosize",
)

private val EXCLUDED_TYPES = setOf(
    "CalendarPicker",
    "CalendarPickerSkeleton",
    "ClockPicker",
    "DatePicker",
    "DateTimePicker",
    "DesktopDatePicker",
    "DesktopDateTimePicker",
    "DesktopTimePicker",
    "LocalizationProvider",
    "MobileDatePicker",
    "MobileDateTimePicker",
    "MobileTimePicker",
    "MonthPicker",
    "PickersDay",
    "StaticDatePicker",
    "StaticDateTimePicker",
    "StaticTimePicker",
    "TimePicker",
    "YearPicker",

    "DateRangePicker",
    "DateRangePickerDay",
    "DesktopDateRangePicker",
    "MobileDateRangePicker",
    "StaticDateRangePicker",

    // TODO: fix
    "Timeline",

    // MUI-X v9: lab no longer re-exports these tree-view components cleanly — the generated lab
    // re-export points at `muix.tree.view.TreeViewProps`, which v9 x-tree-view no longer provides
    // (see docs/history/mui-v9.md).
    "TreeView",
    "TreeItem",
)

private enum class Package(
    id: String? = null,
    pkg: String? = null,
    // npm scope the declarations are imported from. Defaults to `@mui`; Base UI lives in its own
    // scope (`@base-ui/react`), so this must not be hardcoded in `moduleDeclaration`.
    val scope: String = "@mui",
) {
    types,
    base,
    material,
    materialStyles("material/styles"),
    materialTransitions,
    iconsMaterial("icons-material"),
    system,
    pickers("x-date-pickers", "muix.pickers"),
    treeView("x-tree-view", "muix.tree.view"),
    lab,

    dateioCore("", "dateio.core", scope = "@date-io"),

    // Base UI is a standalone library, not part of MUI, so it gets its own top-level package rather
    // than living under `mui.*`. `id` is empty because the npm subpath is the module name
    // (`@base-ui/react/menu`): `moduleDeclaration` is given that segment as its `subpackage` instead,
    // see `generateBaseUiDeclarations`.
    baseUi("", "baseui", scope = "@base-ui/react"),

    ;

    val id = id ?: name

    val pkg: String = pkg ?: ("mui." + name.replace(Regex("""[A-Z]""")) {
        "." + it.value.lowercase()
    })
}

fun generateKotlinDeclarations(
    nodeModulesDir: File,
    sourceDir: File,
    nodeExecutable: String,
) {
    val bindings = RuntimeBindings(nodeModulesDir, sourceDir)
    with(bindings) {
        val muiDir = nodeModulesDir.resolve("@mui")

        generateTypesDeclarations(sourceDir)
        generateBaseDeclarations(muiDir.resolve("base"), sourceDir)
        generateSystemDeclarations(muiDir.resolve("system"), sourceDir)
        generateMaterialDeclarations(muiDir.resolve("material"), sourceDir)
        generateIconsMaterialDeclarations(muiDir.resolve("icons-material"), sourceDir)
        generateStylesDeclarations(muiDir.resolve("material/styles"), sourceDir)
        generateTransitionsDeclarations(sourceDir)
        generateLabDeclarations(muiDir.resolve("lab"), sourceDir)
        generateTreeViewDeclarations(muiDir.resolve("x-tree-view"), sourceDir)
        generatePickersDeclarations(muiDir.resolve("x-date-pickers"), sourceDir)
        generateDeteioDeclarations(nodeModulesDir.resolve("@date-io/core"), sourceDir)
        generateBaseUiDeclarations(nodeModulesDir.resolve("@base-ui/react"), sourceDir)
    }
    bindings.resolve(nodeExecutable)
}

private fun RuntimeBindings.generateTypesDeclarations(
    sourceDir: File,
) {
    val targetDir = sourceDir.resolve("mui/types")
        .also { it.mkdirs() }

    targetDir.resolve("PropsWithComponent.kt")
        .writeGenerated(fileContent(body = TYPES_PROPS_WITH_COMPONENT, pkg = Package.types))
}

private fun RuntimeBindings.generateBaseDeclarations(
    typesDir: File,
    sourceDir: File,
) {
    val targetDir = sourceDir.resolve("mui/base")
        .also { it.mkdirs() }

    val directories = typesDir.listFiles { file -> file.isDirectory } ?: return

    directories.asSequence()
        .filter { it.name.isComponentName() || it.name.isHookName() }
        .filter { it.name != "ClassNameGenerator" }
        .map {
            var name = it.name
            if (name == "AutocompleteUnstyled")
                name = "useAutocomplete"

            it.resolve("$name.d.ts")
        }
        .flatMap { component ->
            val dir = component.parentFile

            val additionalFiles = if (dir.name == "TablePagination")
                dir.existed("common.types.d.ts")
            else
                emptySequence()

            val files = dir.existed(
                "${dir.name}Props.d.ts",
                "${dir.name}.types.d.ts",
                "use${dir.name}Props.d.ts",
                "use${dir.name}.types.d.ts",
                "Use${dir.name}Props.d.ts",
            ) + additionalFiles

            // TODO: Temporary skipping these hooks because there are problems in default function generation
            val ignoredHooksDefaultFiles = setOf(
                "useList",
                "useDropdown",
                "useCompoundItem",
                "useCompoundParent",
                "useCompound",
            )

            when (dir.name) {
                in ignoredHooksDefaultFiles -> files
                "Transitions" -> dir.existed(
                    "CssAnimation.d.ts",
                    "CssTransition.d.ts",
                )

                "useTransition" -> dir.existed(
                    // TODO: Fix incorrect files processing and uncomment
                    // "TransitionContext.d.ts",
                    // "useTransitionStateManager.d.ts",
                    // "useTransitionTrigger.d.ts",
                )

                else -> files + component
            }
        }
        .forEach { generate(it, targetDir, Package.base) }

    sequenceOf(
        "Orientation" to BASE_ORIENTATION,
    ).forEach { (name, body) ->
        targetDir.resolve("$name.kt")
            .writeGenerated(fileContent("", body, Package.base))
    }
}

private fun RuntimeBindings.generateSystemDeclarations(
    typesDir: File,
    sourceDir: File,
) {
    val targetDir = sourceDir.resolve("mui/system")
        .also { it.mkdirs() }

    val directories = typesDir.listFiles { file -> file.isDirectory }
        ?: return

    directories.asSequence()
        .filter { it.name.isComponentName() || it.name.isHookName() }
        // ThemeProvider is hand-written below: v9 made it generic (`ThemeProviderProps<Theme>` +
        // `function ThemeProvider<T>(…)`), which the converter can't turn into a component `val` — it
        // emitted only the props interface, dropping `external val ThemeProvider`. Mirror the material
        // ThemeProvider stub instead (see generateStyleDeclarations).
        .filter {
            it.name !in setOf(
                "useThemeProps",
                "RtlProvider",
                "DefaultPropsProvider",
                "ThemeProvider"
            )
        }
        .map { it.resolve("${it.name}.d.ts") }
        .flatMap { component ->
            val dir = component.parentFile

            dir.existed(
                dir.name + "Props.d.ts",
            ) + component
        }
        .forEach { generate(it, targetDir, Package.system) }

    typesDir.resolve("createTheme")
        .listFiles { file -> file.name.startsWith("create") && file.name.endsWith(".d.ts") }!!
        .forEach { generate(it, targetDir, Package.system) }

    // MUI v6 moved Breakpoints / BreakpointsOptions out of createTheme.d.ts into createBreakpoints/.
    typesDir.resolve("createBreakpoints")
        .takeIf { it.isDirectory }
        ?.listFiles { file -> file.name.startsWith("create") && file.name.endsWith(".d.ts") }
        ?.forEach { generate(it, targetDir, Package.system) }

    sequenceOf(
        "Breakpoint" to SYSTEM_BREAKPOINT,
        "shape" to SYSTEM_SHAPE,

        "Aliases" to SYSTEM_ALIASES,

        "SxProps" to SYSTEM_SX_PROPS,
        "PropsWithSx" to SYSTEM_PROPS_WITH_SX,
        "sx" to SYSTEM_SX,

        "ResponsiveStyleValue" to SYSTEM_RESPONSIVE_STYLE_VALUE,
        "SlotComponentProps" to SLOT_COMPONENT_PROPS,
        "StandardProps" to SYSTEM_STANDARD_PROPS,
        "SystemProps" to SYSTEM_SYSTEM_PROPS_STUB,
    ).forEach { (name, body) ->
        targetDir.resolve("$name.kt")
            .writeGenerated(fileContent(body = body, pkg = Package.system))
    }

    // v9 `@mui/system/ThemeProvider` is still exported, but as a generic function
    // (`ThemeProviderProps<Theme = DefaultTheme>` + `function ThemeProvider<T>(…)`) which the converter
    // can't recognize as a component — it emitted only the props interface and dropped the `val`. Emit a
    // minimal stub (props + val), mirroring the material ThemeProvider stub in generateStyleDeclarations.
    targetDir.resolve("ThemeProvider.kt")
        .writeGenerated(
            fileContent(
                annotations = "@file:JsModule(\"@mui/system/ThemeProvider\")",
                body = """
                    external interface ThemeProviderProps : react.PropsWithChildren {
                        /**
                         * Your component tree.
                         */
                        override var children: react.ReactNode?

                        /**
                         * The design system's unique id for getting the corresponded theme when there are multiple design systems.
                         */
                        var themeId: String?

                        /**
                         * A theme object. You can provide a function to extend the outer theme.
                         */
                        var theme: Any? /* Partial<Theme> | ((outerTheme: Theme) => Theme) */
                    }

                    @JsName("default")
                    external val ThemeProvider: react.FC<ThemeProviderProps>
                """.trimIndent(),
                pkg = Package.system,
            )
        )
}

private fun RuntimeBindings.generateMaterialDeclarations(
    typesDir: File,
    sourceDir: File,
) {
    val targetDir = sourceDir.resolve("mui/material")
        .also { it.mkdirs() }

    val directories = typesDir.listFiles { file -> file.isDirectory } ?: return

    directories.asSequence()
        .filter { it.name.isComponentName() || it.name == "internal" || it.name.isHookName() }
        .filter {
            it.name !in setOf(
                "useTouchRipple",
                "useAutocomplete",
                "DefaultPropsProvider",
                "useLazyRipple",
            )
        }
        .filter { it.name != "StyledEngineProvider" }
        // OverridableComponent is a TS type-helper utility (call signatures + conditional types
        // that don't translate). Keep it skipped — components that use it are still generated
        // via the OverridableComponent-detection heuristic in Converter.kt.
        .filter { it.name != "OverridableComponent" }
        // v6 ships Pigment-CSS variants alongside default Emotion-based components.
        // They duplicate HiddenProps/GridBaseProps in the same Kotlin package; skip them.
        .filter { !it.name.startsWith("Pigment") }
        .onEach {
            when (it.name) {
                "ButtonBase" -> {
                    val file = it.resolve("TouchRipple.d.ts")
                    generate(file, targetDir, Package.material, true)
                }

                "TablePagination" -> {
                    val file = it.resolve("${it.name}Actions.d.ts")
                    generate(file, targetDir, Package.material, true)
                }

                in HAS_PROP_TYPES_IN_SEPARATE_FILES -> {
                    val file = it.resolve("${it.name}.types.d.ts")
                    generate(file, targetDir, Package.material, true)
                }
            }
        }
        .map {
            val fileName = when (it.name) {
                "internal" -> "SwitchBase.d.ts"
                else -> "${it.name}.d.ts"
            }
            it.resolve(fileName)
        }
        .forEach { generate(it, targetDir, Package.material) }

    sequenceOf(
        MUI to MUI_BODY,
        "PaletteMode" to MATERIAL_PALETTE_MODE,
        "Size" to MATERIAL_SIZE,
        "Orientation" to MATERIAL_ORIENTATION,
        "LinkBaseProps" to MATERIAL_LINK_BASE_PROPS_STUB,
        "TablePaginationBaseProps" to MATERIAL_TABLE_PAGINATION_BASE_PROPS_STUB,
    ).forEach { (name, body) ->
        targetDir.resolve("$name.kt")
            .writeGenerated(fileContent(body = body, pkg = Package.material))
    }
}

// language=kotlin
private val MATERIAL_LINK_BASE_PROPS_STUB = """
external interface LinkBaseProps : react.Props
""".trimIndent()

// language=kotlin
private val MATERIAL_TABLE_PAGINATION_BASE_PROPS_STUB = """
external interface TablePaginationBaseProps : react.Props
""".trimIndent()

private fun RuntimeBindings.generateStylesDeclarations(
    typesDir: File,
    sourceDir: File,
) {
    val targetDir = sourceDir.resolve("mui/material/styles")
        .also { it.mkdirs() }

    fun isStyleDefinition(fileName: String): Boolean {
        val name = fileName.removeSuffix(".d.ts")
            .takeIf { it != fileName }
            ?: return false

        if (name in setOf(
                "createThemeNoVars",
                "createThemeWithVars",
                "createTheme",
                "createColorScheme",
                "ThemeProvider",
                "ThemeProviderNoVars",
                "ThemeProviderWithVars"
            )
        )
            return false

        if (name.startsWith("create"))
            return true

        return when (name) {
            "ThemeProvider",
            "responsiveFontSizes",
            "useTheme",
            "zIndex",
                -> true

            else -> false
        }
    }

    typesDir.listFiles { file -> isStyleDefinition(file.name) }!!
        .forEach { generate(it, targetDir, Package.materialStyles) }

    // The material theme (`ThemeOptions`, `BaseTheme`, `Theme`) is converted from `createThemeNoVars.d.ts`
    // once `adapters/CreateThemeNoVars.kt` collapses its CSS-variables conditional types — so members MUI
    // adds there flow in on a version bump. Types only: the factory itself is not exported; `createTheme`
    // below binds the public one.
    generate(typesDir.resolve("createThemeNoVars.d.ts"), targetDir, Package.materialStyles, typesOnly = true)

    // `export type FocusVisible = React.CSSProperties;` — the generator does not emit plain type aliases.
    targetDir.resolve("FocusVisible.kt")
        .writeGenerated(
            fileContent(
                body = """
                    /**
                     * CSS of the keyboard focus ring, spread onto the `Mui-focusVisible` state.
                     */
                    typealias FocusVisible = react.CSSProperties

                    /**
                     * The `focusVisible` theme option. `insetOverrides` holds the styles that change on components that
                     * draw the ring inside their edge.
                     */
                    external interface FocusVisibleOptions : react.CSSProperties {
                        var insetOverrides: react.CSSProperties?
                    }
                """.trimIndent(),
                pkg = Package.materialStyles,
            )
        )

    targetDir.resolve("densityScale.kt")
        .writeGenerated(
            fileContent(
                body = """
                    ${convertUnion("DensityKey = 'xxSmall' | 'xSmall' | 'small' | 'medium' | 'large' | 'xLarge' | 'xxLarge'")!!}

                    ${convertUnion("DensitySizingKey = 'touchTarget' | 'iconSize'")!!}

                    /**
                     * The scale a theme ended up with, in px numbers, for code that needs the
                     * values in JS (MUI X derives row heights from `touchTarget + small`). Written
                     * to `theme.unstable_densityScale` by `unstable_enhanceDensity`.
                     */
                    @JsPlainObject
                    external interface ResolvedDensityScale {
                        val touchTarget: Double
                        val iconSize: Double
                        val spacing: ReadonlyRecord<DensityKey, Double>
                    }

                    /**
                     * What `unstable_enhanceDensity` accepts as its second argument.
                     */
                    @JsPlainObject
                    external interface DensityScaleOverrides {
                        val touchTarget: Double?
                        val iconSize: Double?
                        val spacing: ReadonlyRecord<DensityKey, Double>?
                    }
                """.trimIndent(),
                pkg = Package.materialStyles,
            )
        )

    targetDir.resolve("enhanceDensity.kt")
        .writeGenerated(
            fileContent(
                annotations = "@file:JsModule(\"@mui/material/styles\")",
                body = """
                    /**
                     * Make every component density-aware on the one shipped scale (`scale`
                     * overrides any step). Apply LAST, on the final composed theme — later
                     * `createTheme()` wraps rebuild the vars machinery and drop the emitted scale.
                     */
                    external fun <T : Theme> unstable_enhanceDensity(
                        theme: T,
                        scale: DensityScaleOverrides = definedExternally,
                    ): T
                """.trimIndent(),
                pkg = Package.materialStyles,
            )
        )

    // `createTheme.d.ts` is skipped by `isStyleDefinition` (TS conditional types), which left the
    // material factory unreachable from Kotlin — only `mui.system.createTheme` existed, and that
    // one knows nothing about `focusVisible`. Bind the barrel export instead: the package's
    // `exports` map has no `./styles/createTheme` subpath, only `./styles`.
    targetDir.resolve("createTheme.kt")
        .writeGenerated(
            fileContent(
                annotations = "@file:JsModule(\"@mui/material/styles\")",
                body = """
                    external fun createTheme(
                        options: ThemeOptions = definedExternally,
                    ): Theme
                """.trimIndent(),
                pkg = Package.materialStyles,
            )
        )

    // ThemeProvider.d.ts uses TS conditional types (`extends X ? {...} : {}`) that confuse
    // the generator. Emit a minimal external val + props stub here.
    //
    // Bound to the `@mui/material/styles` barrel, not to `styles/ThemeProvider`: the deep path is
    // absent from the package's `exports` map (no wildcard either), so a bundler that honours
    // `exports` refuses to resolve it — Vite fails the dependency scan outright.
    targetDir.resolve("ThemeProvider.kt")
        .writeGenerated(
            fileContent(
                annotations = "@file:JsModule(\"@mui/material/styles\")",
                body = """
                    external interface ThemeProviderProps : react.PropsWithChildren {
                        override var children: react.ReactNode?
                        var theme: Any? /* Partial<Theme> | ((outerTheme: Theme) => Theme) */
                    }

                    external val ThemeProvider: react.FC<ThemeProviderProps>
                """.trimIndent(),
                pkg = Package.materialStyles,
            )
        )
}


private fun RuntimeBindings.generateTransitionsDeclarations(
    sourceDir: File,
) {
    val targetDir = sourceDir.resolve("mui/material/transitions")
        .also { it.mkdirs() }

    targetDir.resolve("Stubs.kt")
        .writeGenerated(fileContent(body = TRANSITIONS_STUBS, pkg = Package.materialTransitions))
}

private fun RuntimeBindings.generateIconsMaterialDeclarations(
    typesDir: File,
    sourceDir: File,
) {
    val targetDir = sourceDir.resolve("mui/icons/material")
        .also { it.mkdirs() }

    for ((name, body) in convertIcons(typesDir.resolve("index.d.ts"))) {
        val annotations = if (name != "SvgIconComponent") {
            moduleDeclaration(Package.iconsMaterial, null, null)
        } else ""

        targetDir.resolve("$name.kt")
            .writeGenerated(fileContent(annotations, body, Package.iconsMaterial))
    }
}

private fun RuntimeBindings.generateLabDeclarations(
    typesDir: File,
    sourceDir: File,
) {
    val targetDir = sourceDir.resolve("mui/lab")
        .also { it.mkdirs() }

    val directories = typesDir.listFiles { file -> file.isDirectory }
        ?: return

    directories.asSequence()
        .filter { !it.name.startsWith("Adapter") }
        .filter { it.name !in EXCLUDED_TYPES }
        .filter { it.name.isComponentName() }
        .filter { !it.resolve("${it.name}.d.ts").readText().startsWith("export { default } from ") }
        .map { it.resolve("${it.name}.d.ts") }
        .forEach { generate(it, targetDir, Package.lab) }
}

private fun RuntimeBindings.generateTreeViewDeclarations(
    typesDir: File,
    sourceDir: File,
) {
    val targetDir = sourceDir.resolve("muix/tree/view")
        .also { it.mkdirs() }

    val directories = typesDir.listFiles { file -> file.isDirectory }
        ?: return

    directories.asSequence()
        .filter { it.name.isComponentName() || it.name.isHookName() }
        .filter { !it.resolve("${it.name}.d.ts").readText().startsWith("export { default } from ") }
        .onEach {
            when (it.name) {
                // These components keep their props in a sibling `.types.d.ts`, which has to be generated too
                // or the emitted `FC<…Props>` has no such type. (v9.12 rewrote TreeItemProvider.d.ts's return
                // annotation to `React.JSX.Element`, which makes `findComponent` recognise it; TreeItemLoader,
                // 9.13+, likewise exports its props and owner state from a sibling file.)
                "TreeItem", "SimpleTreeView", "RichTreeView", "TreeItemLabelInput", "TreeItemProvider", "TreeItemLoader" -> {
                    val typesFile = it.resolve("${it.name}.types.d.ts")
                    generate(typesFile, targetDir, Package.treeView)
                }
            }
        }
        .map { it.resolve("${it.name}.d.ts") }
        .forEach { generate(it, targetDir, Package.treeView) }

    // MUI-X v9: type-only `internals/` slot bases that the public slot interfaces extend
    // (SimpleTreeViewSlots/RichTreeViewSlots → TreeViewSlots; TreeItemSlots → TreeItemIconSlots, …).
    // Generated with typesOnly to restore that inheritance without emitting their `declare const`
    // Context/Memo vals. See docs/history/mui-v9.md "5c".
    // NB: `internals/components/RichTreeViewItems.d.ts` and `RichTreeViewLoading.d.ts` are still NOT generated —
    // their component props drag in a `<TProps>` generic, a `Ref<…>` and store types that don't translate, and
    // `RichTreeViewItemsOwnerState` is not exported. The slot interfaces they declare are hand-written instead
    // (TREE_VIEW_RICH_TREE_VIEW_ITEMS / TREE_VIEW_RICH_TREE_VIEW_LOADING), so `RichTreeViewSlots` and
    // `RichTreeViewSlotProps` keep both of their upstream parents.
    sequenceOf(
        "internals/TreeViewProvider/TreeViewStyleContext.d.ts" to null,
        "TreeItemIcon/TreeItemIcon.types.d.ts" to null,
        // The slot own-props receive the members the selection and label-editing item plugins add by declaration
        // merging (`declare module '@mui/x-tree-view/useTreeItem'`); `adaptUseTreeItemAugmentations` splices them
        // in, see adapters/treeview/UseTreeItem.kt.
        "useTreeItem/useTreeItem.types.d.ts" to { content: String -> adaptUseTreeItemAugmentations(content, typesDir) },
    ).forEach { (rel, preprocess) ->
        val file = typesDir.resolve(rel)
        if (file.exists()) generate(file, targetDir, Package.treeView, typesOnly = true, preprocess = preprocess)
    }

    // Public model types belong in files named after their declarations, rather than `items.kt` /
    // `items.ext.kt` / `domStructure.ext.kt`. Keep the converter's union declarations separate here.
    // String/object/intersection aliases that the converter cannot emit remain covered by TREE_VIEW_STUBS
    // or fall out as before; no model declarations are hand-written for this file naming.
    sequenceOf("items", "domStructure").forEach { model ->
        val file = typesDir.resolve("models/$model.d.ts")
        if (file.exists()) {
            val (body, extensions) = convertDefinitions(
                file,
                typesOnly = true,
                knownTypes = TREE_VIEW_KNOWN_TYPES,
                jsPlainObject = { it == "TreeViewSelectionPropagation" },
            )
            (listOf(body) + extensions).filter { it.isNotBlank() }.forEach { declaration ->
                val names = Regex("""^[ \t]*(?:sealed )?external interface (\w+)""", RegexOption.MULTILINE)
                    .findAll(declaration)
                    .map { it.groupValues[1] }
                    .toList()
                check(names.size == 1) { "Expected one model type declaration in ${file.name}: $names" }
                targetDir.resolve("${names.single()}.kt")
                    .writeGenerated(fileContent(body = declaration, pkg = Package.treeView), file)
            }
        }
    }

    val handWritten = listOf(
        TreeViewHandWrittenFile("Stubs", TREE_VIEW_STUBS),
        TreeViewHandWrittenFile("TreeViewExpansionTrigger", TREE_VIEW_EXPANSION_TRIGGER),
        TreeViewHandWrittenFile("TreeViewSelectionValue", TREE_VIEW_SELECTION_VALUE),
        TreeViewHandWrittenFile("SlotComponentProps", SLOT_COMPONENT_PROPS),
        TreeViewHandWrittenFile("RichTreeViewItems", TREE_VIEW_RICH_TREE_VIEW_ITEMS),
        TreeViewHandWrittenFile("RichTreeViewLoading", TREE_VIEW_RICH_TREE_VIEW_LOADING),
        TreeViewHandWrittenFile("TreeViewCancellableEvent", TREE_VIEW_CANCELLABLE_EVENT),
        TreeViewHandWrittenFile("TreeViewPublicAPI", TREE_VIEW_PUBLIC_API),
        TreeViewHandWrittenFile("TreeViewCssVars", TREE_VIEW_CSS_VARS),
        TreeViewHandWrittenFile(
            "useTreeViewApiRef",
            TREE_VIEW_USE_TREE_VIEW_API_REF,
            annotations = moduleDeclaration(Package.treeView, "hooks", null),
        ),
    )

    handWritten.forEach { (name, body, annotations) ->
        targetDir.resolve("$name.kt")
            .writeGenerated(fileContent(annotations = annotations, body = body, pkg = Package.treeView))
    }
}

private fun RuntimeBindings.generatePickersDeclarations(
    typesDir: File,
    sourceDir: File,
) {
    val targetDir = sourceDir.resolve("muix/pickers")
        .also { it.mkdirs() }

    val directories = typesDir.listFiles { file -> file.isDirectory } ?: return

    directories.asSequence()
        .filter { !it.name.startsWith("Adapter") }
        .filter { it.name.isComponentName() }
        .filter {
            it.name !in setOf(
                "DateTimeField",
                "TimeField",
                "PickersTextField",
                "PickersShortcuts",
                "PickersLayout"
            )
        }
        .forEach {
            val file = it.resolve("${it.name}.d.ts")
            generate(file, targetDir, Package.pickers, emitClasses = false)

            if (it.name in setOf(
                    "DateCalendar",
                    "DatePicker",
                    "DateTimeField",
                    "DateTimePicker",
                    "DesktopDatePicker",
                    "DesktopDateTimePicker",
                    "DesktopTimePicker",
                    "DigitalClock",
                    "MobileDatePicker",
                    "MobileDateTimePicker",
                    "MobileTimePicker",
                    "MonthCalendar",
                    "MultiSectionDigitalClock",
                    "PickerDay",
                    "PickersCalendarHeader",
                    "PickersLayout",
                    "PickersSectionList",
                    "PickersTextField",
                    "TimeClock",
                    "TimeField",
                    "TimePicker",
                    "YearCalendar"
                )
            ) {
                val typesFile = it.resolve("${it.name}.types.d.ts")
                generate(typesFile, targetDir, Package.pickers, emitClasses = false)
            }
        }

    // MUI-X v9: type-only source files living OUTSIDE the component directories that the picker props
    // aggregate via `extends` (DayCalendar slots + day props, date-validation props, view options).
    // Generating them restores the inheritance that would otherwise be dropped. See docs/history/mui-v9.md "5c".
    // NB: `internals/hooks/useViews.d.ts` (ExportedUseViewsOptions → views/openTo) is intentionally NOT
    // generated: the sibling `UseViewsOptions.onChange` has optional function-type params
    // (`selectionState?: …`) that Kotlin function types can't express. ExportedUseViewsOptions stays in
    // INTERNAL_REJECTED_PARENTS; DateCalendar loses only `views`/`openTo`/`onViewChange`. See MUI_V9_TODO.
    // NB: `DateCalendar/DayCalendar.d.ts` is here for `ExportedDayCalendarProps` and the day slots only.
    // It used to be what made `DayCalendar.classes.kt` exist as a side effect; that file now comes from
    // [generatePickersClasses], which is also what fixes its module subpath.
    sequenceOf(
        "DateCalendar/DayCalendar.d.ts",
        "internals/models/validation.d.ts",
        "validation/validateDate.d.ts",
    ).forEach { rel ->
        val file = typesDir.resolve(rel)
        if (file.exists()) generate(file, targetDir, Package.pickers, typesOnly = true, emitClasses = false)
    }

    generatePickersClasses(typesDir, targetDir)

    sequenceOf(
        "Stubs" to PICKERS_STUBS,
        "CalendarPickerView" to CALENDAR_PICKER_VIEW,
        "ClockPickerView" to CLOCK_PICKER_VIEW,
        DATE_ADAPTER to DATE_ADAPTER_BODY,
    ).forEach { (name, body) ->
        targetDir.resolve("$name.kt")
            .writeGenerated(fileContent(body = body, pkg = Package.pickers))
    }

    DATE_ADAPTERS.forEach { (name, body) ->
        val annotations = moduleDeclaration(
            pkg = Package.pickers,
            subpackage = null,
            componentName = name
        )

        val content = fileContent(
            annotations = annotations,
            body = body,
            pkg = Package.pickers,
        )

        targetDir.resolve("$name.kt")
            .writeGenerated(content)
    }
}

// Every `*Classes.d.ts` @mui/x-date-pickers ships. Anchored on a lowercase first letter because that is
// how upstream names them (`pickersOutlinedInputClasses.d.ts`), which also keeps the `*.types.d.ts`
// siblings out.
private val PICKERS_CLASSES_FILE = Regex("""[a-z][A-Za-z0-9]*Classes\.d\.ts""")

/**
 * Emits the `<X>.classes.kt` file for every public CSS-class object `@mui/x-date-pickers` ships — all 27
 * of them, against the 11 that the component-driven rule at the tail of [generate] could reach.
 *
 * This REPLACES that rule for pickers ([generate] is called with `emitClasses = false` throughout
 * [generatePickersDeclarations]); it does not supplement it. Two reasons:
 *
 *  - **Coverage.** [generate] looks for exactly `{componentName}Classes.d.ts` beside the component's own
 *    `.d.ts`, so by construction it finds at most the one class object named after the component. But
 *    `TimeClock/` owns four (`timeClock`, `clock`, `clockNumber`, `clockPointer`), `DateCalendar/` owns
 *    four, and `PickersTextField/` owns five — one at its own root plus one in each of four nested
 *    directories. Two of the owning directories (`PickersTextField`, `PickersLayout`) are in this file's
 *    component exclusion set on top of that, so their class objects were unreachable twice over.
 *  - **Module path.** [generate] derives the `@file:JsModule` subpath from the *component* name, which is
 *    right only by coincidence. `dayCalendarClasses.d.ts` lives in `DateCalendar/`, and `./DayCalendar`
 *    is not a key of the package's `exports` map (54 keys, no wildcard) — so
 *    `@file:JsModule("@mui/x-date-pickers/DayCalendar")` was an unresolvable import for anyone who
 *    touched `dayCalendarClasses`. The subpath is the TOP-LEVEL directory under the package root, which
 *    is exactly the set of `exports` keys; each such directory's `index.d.ts` re-exports every class
 *    object below it, nested ones included (`PickersTextField/index.d.ts` does
 *    `export * from "./PickersOutlinedInput/index.js"`).
 *
 * Discovered rather than listed, so that a version bump adding a class object under an existing component
 * directory picks it up on its own — the 16-file gap this closes is what a static list costs. Requiring
 * the first path segment to be a component name is what excludes `internals/` (five more class objects,
 * deliberately out of scope: the `pickersToolbar*` trio plus `PickerPopper` and `PickersArrowSwitcher`)
 * and the bundled `node_modules/@mui/utils`, whose `composeClasses.d.ts` and `generateUtilityClasses.d.ts`
 * both match [PICKERS_CLASSES_FILE]. A class object at the package root would be dropped by that same
 * filter; upstream has never shipped one, and it would need a different binding anyway (the `.` export).
 *
 * Duplicate Kotlin filenames are rejected here. The shared [RuntimeBindings] pass validates the
 * candidate module and export name against the npm export graph, rebinding when needed.
 *
 * See docs/history/mui-v9.md "5d".
 */
private fun RuntimeBindings.generatePickersClasses(
    typesDir: File,
    targetDir: File,
) {
    val files = typesDir.walkTopDown()
        .filter { it.isFile && PICKERS_CLASSES_FILE.matches(it.name) }
        .map { it to it.relativeTo(typesDir).invariantSeparatorsPath.substringBefore("/") }
        .filter { (_, subpackage) -> subpackage.isComponentName() }
        .map { (file, subpackage) ->
            Triple(file, subpackage, file.name.removeSuffix(".d.ts").replaceFirstChar(Char::uppercase))
        }
        // `walkTopDown` yields in filesystem order, which differs between machines. Nothing downstream
        // reads the order today, but it decides who wins a filename collision — so pin it, and assert
        // that no collision exists rather than relying on the order being the desirable one.
        .sortedBy { (file, _, _) -> file.invariantSeparatorsPath }
        .toList()

    files.groupBy { (_, _, classesName) -> classesName }
        .forEach { (classesName, colliding) ->
            check(colliding.size == 1) {
                "Pickers class objects collide on $classesName.classes.kt: " +
                        colliding.joinToString { (file, _, _) -> file.invariantSeparatorsPath }
            }
        }

    // Collected before anything is written: `convertClasses` needs a candidate parent's keys both to
    // decide whether to keep it as a supertype and to mark the child's re-declarations `override`.
    val members = files.associate { (file, _, classesName) -> classesName to classesMemberNames(classesName, file) }

    files.forEach { (file, subpackage, classesName) ->
        val body = convertClasses(classesName, file, siblings = members - classesName)
        val annotation = moduleDeclaration(Package.pickers, subpackage, componentName = null)
            .takeIf { "external val" in body }
            ?: ""

        targetDir.resolve("${classesName.removeSuffix("Classes")}.classes.kt")
            .writeGenerated(fileContent(annotations = annotation, body = body, pkg = Package.pickers), file)
    }
}

// Base UI modules covered so far. Kept as an explicit allow-list rather
// than scanning the `exports` map, so that what is generated stays reviewable as the target grows.
private val BASE_UI_MODULES = setOf(
    "menu",
    "slider",
    "field",
    "fieldset",
    "switch",
    "checkbox",
    "accordion",
    "number-field",
    "toast",
    "separator",
    "button",
    "csp-provider",
    "checkbox-group",
    "menubar",
    "avatar",
    "tabs",
    "collapsible",
    "input",
    "toolbar",
    "meter",
    "progress",
    "scroll-area",
    "otp-field",
    "radio",
    "radio-group",
    "toggle",
    "toggle-group",
    "direction-provider",
    "unstable-use-media-query",
    "dialog",
    "alert-dialog",
    "drawer",
    "popover",
    "tooltip",
    "preview-card",
    "context-menu",
    "navigation-menu",
    "select",
    "combobox",
    "autocomplete",
    "form",
    "use-render",
    "merge-props",
)

/**
 * `.d.ts` generated for their declarations alone, without their module being in [BASE_UI_MODULES].
 *
 * A part can inherit from a declaration that lives in another module. Unlike the dotted namespace
 * members that [NAMESPACE_STUBS] stands in for, a bare identifier passes `isAcceptableParent`, so the
 * parent is *kept* and the generated Kotlin fails to compile against a name that was never emitted.
 *
 * Generating the file it comes from is preferable to a hand-written stub: the declaration stays the
 * upstream one, and when the module does join [BASE_UI_MODULES] the file is deduplicated by path in
 * [generateBaseUiDeclarations] rather than colliding with a stub of the same name. The file is
 * converted exactly as a part is, `.ext.kt` helpers included; what it does *not* get is the namespace
 * object, which is built per module and so needs the module itself to be listed.
 *
 * That deduplication is no longer a claim. `field/root/FieldRoot.d.ts` was the second entry here, added
 * for `slider` (`SliderRootState extends FieldRootState`) and removed when `field` joined the
 * allow-list: the generated tree is byte-identical either way, so the entry really was redundant rather
 * than merely harmless.
 *
 * `internals/useAnchorPositioning.d.ts` (moved from `utils/` in 1.8) is here for the same reason: it declares
 * `UseAnchorPositioningSharedParameters`, the 12 anchor-positioning props that all eight Positioner
 * parts inherit, and which used to be an empty hand-written stub — every menu stuck on `bottom` /
 * `center` with no way to say otherwise. It also declares `Side` and `Align`, which is why those two
 * unions are no longer hardcoded below. This is a selected dependency, not a scan of `internals/`.
 */
private val BASE_UI_EXTRA_FILES = setOf(
    "internals/useAnchorPositioning.d.ts",
    // Base UI uses UseCollapsibleRootParameters from useCollapsibleRoot in AccordionItem
    "collapsible/root/useCollapsibleRoot.d.ts",
    "number-field/utils/types.d.ts",
    "menu/filter-provider/MenuFilterProviderOptions.d.ts",
    "filter-dropdown/input/FilterDropdownInput.d.ts",
    "filter-dropdown/clear/FilterDropdownClear.d.ts",
    "filter-dropdown/empty/FilterDropdownEmpty.d.ts",
    // Only the exported validation union is emitted; typesOnly excludes the internal helper functions.
    "otp-field/utils/otp.d.ts",
)

// `Side` and `Align` are *not* here: both are declared in `internals/useAnchorPositioning.d.ts`, which
// `BASE_UI_EXTRA_FILES` now converts, so they come from upstream like every other union.
private val BASE_UI_ORIENTATION = convertUnion("Orientation = 'horizontal' | 'vertical'")!!

// `TransitionStatus` is `'starting' | 'ending' | 'idle' | undefined`. The `undefined` arm is *not* the
// optionality of the member: all six members that use the type are declared non-optional, so the `?`
// has to come from BASE_UI_KNOWN_TYPES below rather than from `?:` in the `.d.ts`.
private val BASE_UI_TRANSITION_STATUS =
    convertUnion("TransitionStatus = 'starting' | 'ending' | 'idle'")!!

/**
 * Bare names that resolve to a declaration this target generates, mapped to the Kotlin type to emit.
 * Passed to [convertDefinitions] as `knownTypes`; see [kotlinType] for where it is consulted.
 *
 * Separate from `KNOWN_TYPES` because that table is global and these names are not ours alone:
 * `@mui/material/Collapse/Collapse.d.ts` declares `state: TransitionStatus`, and an entry there would
 * resolve it against `baseui.TransitionStatus`. `Side` lived in `KNOWN_TYPES` until this map existed and
 * was safe only because no MUI declaration happens to use the bare name — luck, not design.
 *
 * `TransitionStatus?` rather than `TransitionStatus`: upstream folds `undefined` into the alias instead
 * of marking the members optional, so nothing else would make the type nullable and reading one between
 * transitions would yield `undefined` from a non-null Kotlin property.
 *
 * `Align` is deliberately absent. It resolves already, through `KNOWN_TYPE_SUFFIXES` — which is seeded
 * with the capitalized `UNION_PROPERTIES`, and `align` is one of them. Moving it here would not retire
 * that accident; only dropping `align` from `UNION_PROPERTIES` would, and that would stop
 * `findDefaultUnions` generating every MUI `<Name>Align` union.
 */
private val BASE_UI_KNOWN_TYPES = mapOf(
    "TransitionStatus" to "TransitionStatus?",
    "Side" to "Side",
    "Direction" to "Direction",
    "DirectionalChangeReason" to "DirectionalChangeReason",
    "React.HTMLAttributes<Element>['id']" to "String?",
    "React.RefObject<MenuRootActions | null>" to "react.RefObject<MenuRootActions>",
    "React.RefObject<DialogRootActions | null>" to "react.RefObject<DialogRootActions>",
    "React.RefObject<AlertDialogRootActions | null>" to "react.RefObject<AlertDialogRootActions>",
    "React.Dispatch<React.SetStateAction<string | null | undefined>>" to "react.StateSetter<String?>",
) + BASE_UI_DRAWER_KNOWN_TYPES + BASE_UI_POPOVER_KNOWN_TYPES + BASE_UI_METER_ROOT_NUMERIC_TYPES +
        BASE_UI_PROGRESS_ROOT_NUMERIC_TYPES + BASE_UI_OTP_FIELD_KNOWN_TYPES + BASE_UI_INDEXED_ACCESS_TYPES +
        BASE_UI_POSITIONER_INDEXED_TYPES

// Bounded representation of `BaseUIEvent<React.MouseEvent<T>>`, used by the known div onClick indexed
// access. The general intersection/mapped-type conversion remains deferred.
// language=kotlin
private val BASE_UI_MOUSE_EVENT = """
/**
 * A React mouse event augmented by Base UI's `WithBaseUIEvent` mapped type.
 * A plain React mouse handler can be assigned to a Base UI prop. A handler that requires these extra
 * members must be called by Base UI, which adds them to the event at runtime.
 */
external interface BaseUIMouseEvent<out T : web.dom.Element> :
    react.dom.events.MouseEvent<T, react.dom.events.NativeMouseEvent> {
    /** Prevents Base UI's internal handler from running after the current handler. */
    fun preventBaseUIHandler()

    /** Whether [preventBaseUIHandler] has been called on this event. */
    val baseUIHandlerPrevented: Boolean?
}
""".trimIndent()

// Types shared by every Base UI part that cannot be translated from their `.d.ts` and so are written
// by hand. Each one states why.
// language=kotlin
private val BASE_UI_STUBS = """
/**
 * `internals/types.d.ts`. Marker parents carrying a single prop; declared twice upstream purely to
 * document opposite defaults (`nativeButton` defaults to `true` for [NativeButtonProps] and to
 * `false` for [NonNativeButtonProps]).
 */
external interface NativeButtonProps {
    var nativeButton: Boolean?
}

external interface NonNativeButtonProps {
    var nativeButton: Boolean?
}

/**
 * `internals/createBaseUIEventDetails.d.ts`. Upstream this is a conditional type over a mapped
 * reason-to-native-event table (`Reason extends string ? BaseUIChangeEventDetail<Reason, …> : never`),
 * which has no Kotlin equivalent — so the members are spelled out here instead.
 *
 * `reason` is left as `String`: the reason sets are per-component (`MenuRootChangeEventReason` and
 * friends are `typeof REASONS.x` unions over `internals/reason-parts.d.ts`), so narrowing it here would
 * be wrong for every other component.
 */
external interface BaseUIChangeEventDetails {
    var reason: String
    var event: web.events.Event
    var isCanceled: Boolean
    var isPropagationAllowed: Boolean
    var trigger: web.dom.Element?

    fun cancel()
    fun allowPropagation()
}

external interface BaseUIGenericEventDetails {
    var reason: String
    var event: web.events.Event
}

external interface BaseUIHighlightEventDetails : BaseUIGenericEventDetails

/**
 * `floating-ui-react/components/FloatingPortal.d.ts`, where it is `interface Props<TState>` declared
 * inside the `FloatingPortal` namespace — a shape with no flat declaration to redirect to, and one
 * `floating-ui-react/` is not generated from at all. Written by hand so that `MenuPortalProps`, which
 * extends it, keeps a parent; see `resolveNamespaceStubs` in BaseUi.kt.
 *
 * Upstream it is `BaseUIComponentProps<'div', TState>` plus `container`, so extending
 * [BaseUiDivProps] reproduces the whole surface — `children` above all, without which a portal cannot
 * hold the popup it exists to move.
 */
external interface FloatingPortalProps : BaseUiDivProps {
    /**
     * A parent element to render the portal element into.
     *
     * `Any?` rather than the usual narrowing to the dominant arm: the union is
     * `HTMLElement | ShadowRoot | RefObject<HTMLElement | ShadowRoot | null> | null`, and `ShadowRoot`
     * is not an `Element` while the ref arm is not a node at all, so every candidate narrowing would be
     * wrong for two of the four.
     */
    var container: Any? /* HTMLElement | ShadowRoot | React.RefObject<HTMLElement | ShadowRoot | null> | null */
}
""".trimIndent()

// Kotlin counterpart of Base UI's `BaseUIComponentProps<ElementType, State>` — see
// `resolveComponentProps` in BaseUi.kt for why it cannot be converted from the `.d.ts`.
//
// One interface per intrinsic tag Base UI actually passes (17 in 1.6.0, `div` alone in 126 places).
// Each extends the same `react.dom.html.*` attributes the MUI target already maps tags to
// (IntrinsicType.kt) and adds the three props Base UI replaces them with:
//
//   className?: string | ((state: State) => string | undefined)
//   style?: React.CSSProperties | ((state: State) => React.CSSProperties | undefined)
//   render?: React.ReactElement | ((props: HTMLProps, state: State) => React.ReactElement)
//
// `className` and `style` widen the inherited members, so the file suppresses
// VAR_TYPE_MISMATCH_ON_OVERRIDE. They stay `Any?` because each is a value-or-callback union over the
// part's own state type, which this shared parent does not know; the generated `<Part>.ext.kt` helpers
// give the state-typed form. `render` is `Any?` for the same reason.
// language=kotlin
private val BASE_UI_ELEMENT_PROPS = sequenceOf(
    "a" to "AnchorHTMLAttributes<web.html.HTMLAnchorElement>",
    "button" to "ButtonHTMLAttributes<web.html.HTMLButtonElement>",
    "div" to "HTMLAttributes<web.html.HTMLDivElement>",
    "fieldset" to "FieldsetHTMLAttributes<web.html.HTMLFieldSetElement>",
    "form" to "FormHTMLAttributes<web.html.HTMLFormElement>",
    // h1–h6: only `h1`/`h2`/`h3` appear as a single literal tag; h4–h6 exist solely inside the
    // union-tag form (`BaseUIComponentProps<'h1' | … | 'h6', State>`), which resolves to the first arm.
    // They are declared anyway so the set is closed under that union.
    "h1" to "HTMLAttributes<web.html.HTMLElement>",
    "h2" to "HTMLAttributes<web.html.HTMLElement>",
    "h3" to "HTMLAttributes<web.html.HTMLElement>",
    "h4" to "HTMLAttributes<web.html.HTMLElement>",
    "h5" to "HTMLAttributes<web.html.HTMLElement>",
    "h6" to "HTMLAttributes<web.html.HTMLElement>",
    "img" to "ImgHTMLAttributes<web.html.HTMLImageElement>",
    "input" to "InputHTMLAttributes<web.html.HTMLInputElement>",
    "label" to "LabelHTMLAttributes<web.html.HTMLLabelElement>",
    "li" to "LiHTMLAttributes<web.html.HTMLLIElement>",
    "nav" to "HTMLAttributes<web.html.HTMLElement>",
    "output" to "HTMLAttributes<web.html.HTMLElement>",
    "p" to "HTMLAttributes<web.html.HTMLParagraphElement>",
    "span" to "HTMLAttributes<web.html.HTMLSpanElement>",
    "ul" to "HTMLAttributes<web.html.HTMLUListElement>",
).joinToString("\n\n") { (tag, attributes) ->
    val name = "BaseUi" + tag.replaceFirstChar(Char::uppercase) + "Props"

    """
    /** Base UI props for a rendered `<$tag>` element. */
    external interface $name : react.dom.html.$attributes {
        override var className: Any? /* string | ((state) => string | undefined) */
        override var style: Any? /* CSSProperties | ((state) => CSSProperties | undefined) */
        var render: Any? /* ReactElement | ((props: HTMLProps, state) => ReactElement) */
    }
    """.trimIndent()
}

internal fun baseUiRootActionsRefKnownTypes(
    file: File,
    contextMenuRoot: File?,
    navigationMenuRoot: File?,
): Map<String, String> = when (file) {
    contextMenuRoot -> BASE_UI_CONTEXT_MENU_KNOWN_TYPES
    navigationMenuRoot -> BASE_UI_NAVIGATION_MENU_ACTIONS_REF_KNOWN_TYPES
    else -> emptyMap()
}

private fun RuntimeBindings.generateBaseUiDeclarations(
    typesDir: File,
    sourceDir: File,
) {
    if (!typesDir.exists()) {
        println("Skipping Base UI generation: ${typesDir.path} not found")
        return
    }

    // One flat `baseui` package, mirroring how `mui.material` keeps its whole surface flat. Base UI's
    // own declaration names are already module-prefixed (`MenuPopupProps`, `SelectPopupProps`), so the
    // only shared name is `Separator`, which really is one component reused by several modules.
    val targetDir = sourceDir.resolve("baseui")
        .also { it.mkdirs() }

    val modules = baseUiModules(typesDir, BASE_UI_MODULES)
    validateBaseUiPublicExports(typesDir, modules)
    val metadata = baseUiMetadata(typesDir, modules)
    val menu = modules.singleOrNull { it.id == "menu" }
    val contextMenu = modules.singleOrNull { it.id == "context-menu" }
    // Context Menu checks the Menu parent and its shared positioning contract as well.
    if (contextMenu != null) validateBaseUiContextMenuPositioner(typesDir)
    else if (menu != null) validateBaseUiMenuPositioner(typesDir)
    val menuPayloadFiles = menu?.parts?.filter { it.declaredName in setOf("MenuRoot", "MenuTrigger") }
        ?.mapTo(mutableSetOf()) { it.file }.orEmpty()
    val menuSubmenuRoot = menu?.parts?.singleOrNull { it.declaredName == "MenuSubmenuRoot" }?.file
    val popupTypes = baseUiPopupDeclarations(modules, typesDir)
    val filterTypes = baseUiFilterDeclarations(modules, typesDir)
    val accordionTypes = baseUiAccordionDeclarations(modules, typesDir)
    val accordionPartNames = modules.singleOrNull { it.id == "accordion" }?.parts
        ?.associate { it.file to it.declaredName }.orEmpty()
    val collapsiblePartNames = requireNotNull(modules.singleOrNull { it.id == "collapsible" }) { "Missing Base UI Collapsible module" }
        .parts.associate { it.file to it.declaredName }
    validateBaseUiCollapsible(typesDir)
    val toastTypes = baseUiToastDeclarations(modules, typesDir)
    val toastPartNames = requireNotNull(modules.singleOrNull { it.id == "toast" }) { "Missing Base UI Toast module" }
        .parts.associate { it.file to it.declaredName }
    val filterContract = typesDir.resolve("internals/filter.d.ts").normalize()
    val popupHandleFiles = modules.filter { it.id in BASE_UI_POPUPS }
        .mapTo(mutableSetOf()) { module -> module.parts.single { it.alias == "Handle" }.file }
    val form = modules.singleOrNull { it.id == "form" }?.parts?.single { it.declaredName == "Form" }?.file
    val fieldRoot = typesDir.resolve("field/root/FieldRoot.d.ts")
    val fieldValidity = typesDir.resolve("field/validity/FieldValidity.d.ts")
    if (modules.any { it.id == "field" }) validateBaseUiFieldValidity(typesDir)
    if (form != null) validateBaseUiFieldFormTypes(fieldRoot.readText())
    val comboboxParts = modules.singleOrNull { it.id == "combobox" }?.parts.orEmpty()
    val comboboxFiles = comboboxParts.mapTo(mutableSetOf()) { it.file }
    val comboboxRoot = comboboxParts.singleOrNull { it.declaredName == "ComboboxRoot" }?.file
    val comboboxManualFiles = comboboxParts.filter {
        it.declaredName == "ComboboxRoot" || it.alias in BASE_UI_COMBOBOX_NAMESPACE_EXPORTS
    }.mapTo(mutableSetOf()) { it.file }
    val autocompleteParts = modules.singleOrNull { it.id == "autocomplete" }?.parts.orEmpty()
    val autocompleteFiles = autocompleteParts.mapTo(mutableSetOf()) { it.file }
    val autocompleteRoot = autocompleteParts.singleOrNull { it.declaredName == "AutocompleteRoot" }?.file
    val autocompleteManualFiles = autocompleteParts.filter {
        it.declaredName == "AutocompleteRoot" || it.alias in BASE_UI_AUTOCOMPLETE_NAMESPACE_EXPORTS
    }.mapTo(mutableSetOf()) { it.file }
    val functions = modules.flatMap { it.functions }
    val useRender = modules.singleOrNull { it.id == "use-render" }?.functions?.single()?.file
    val mergeProps = modules.singleOrNull { it.id == "merge-props" }?.functions?.map { it.file }?.distinct()?.single()
    val entryNames = functions.filter { it.file.name == "index.d.ts" }
        .groupBy { it.file }.mapValues { (_, exports) -> exports.first().alias }
    val mediaQueryEntry = typesDir.resolve("unstable-use-media-query/index.d.ts")

    // Filtered for existence as a module's parts are: these paths are hand-written, so they are the
    // first thing an upstream move breaks, and `buildBaseUiAliases` reads every file before `generate`
    // gets its chance to report a missing one.
    val extraFiles = BASE_UI_EXTRA_FILES
        .map { typesDir.resolve(it).normalize() }
        .filter { file ->
            file.exists()
                .also { if (!it) println("Skipping Base UI extra file: ${file.path} not found") }
        }

    val publicFunctionFiles = functions.map { it.file }.filterNot { it.startsWith(typesDir.resolve("internals")) }
    val namespaceTypeExports = baseUiTypeNamespaceExports(typesDir, modules)
    val partFiles = modules.flatMap { it.parts }.map { it.file } + publicFunctionFiles + extraFiles
    // Deduplicate shared files before filtering out the declarations with dedicated adapters.
    val files = (partFiles + namespaceTypeExports.map { it.file })
        .distinctBy { it.canonicalFile }
        // The following declarations have dedicated, validated contracts.
        .filterNot {
            it in popupHandleFiles || it in comboboxManualFiles || it in autocompleteManualFiles ||
                    toastPartNames[it] in BASE_UI_TOAST_NAMESPACE_EXPORTS ||
                    it == filterContract || it == form || it == useRender || it == mergeProps
        }

    // Built over the whole file set up front: namespace references cross files (`MenuSubmenuRoot.d.ts`
    // extends `MenuRoot.Props`), so a per-file map would leave those unresolved.
    val aliases = buildBaseUiAliases(files + listOfNotNull(form), modules, namespaceTypeExports)
    val utilityTypes = BaseUiUtilityTypes(files.map { it.readText() }, aliases)
    val harvestedTypes = harvestBaseUiExportedTypes(files)
    val baseUiKnownTypes = BASE_UI_KNOWN_TYPES + harvestedTypes + ("TextDirection" to "TextDirection")
    val scrollAreaParts = modules.singleOrNull { it.id == "scroll-area" }?.parts.orEmpty()
    val scrollAreaFiles = scrollAreaParts.mapTo(mutableSetOf()) { it.file }
    val scrollAreaRoot = scrollAreaParts.singleOrNull { it.declaredName == "ScrollAreaRoot" }?.file
    val popoverParts = modules.singleOrNull { it.id == "popover" }?.parts.orEmpty()
    val popoverRoot = popoverParts.singleOrNull { it.declaredName == "PopoverRoot" }?.file
    val popoverTrigger = popoverParts.singleOrNull { it.declaredName == "PopoverTrigger" }?.file
    val dialogPayloadNamespaces = modules.filter { it.id in BASE_UI_DIALOG_POPUPS }.flatMap { module ->
        val namespace = BASE_UI_DIALOG_POPUPS.getValue(module.id)
        module.parts.filter { it.declaredName in setOf("${namespace}Root", "${namespace}Trigger") }
            .map { it.file to namespace }
    }.toMap()
    val alertDialogParts = modules.singleOrNull { it.id == "alert-dialog" }?.parts.orEmpty()
    val alertDialogRoot = alertDialogParts.singleOrNull { it.declaredName == "AlertDialogRoot" }?.file
    val alertDialogTrigger = alertDialogParts.singleOrNull { it.declaredName == "AlertDialogTrigger" }?.file
    val navigationMenuRoot = modules.singleOrNull { it.id == "navigation-menu" }
        ?.parts?.singleOrNull { it.declaredName == "NavigationMenuRoot" }?.file
    val contextMenuRoot = contextMenu?.parts?.singleOrNull { it.declaredName == "ContextMenuRoot" }?.file
    val contextMenuPositioner = contextMenu?.parts?.singleOrNull { it.declaredName == "ContextMenuPositioner" }?.file
    val tooltip = modules.singleOrNull { it.id == "tooltip" }
    if (tooltip != null) validateBaseUiTooltipPositioner(typesDir)
    val tooltipRoot = tooltip?.parts?.singleOrNull { it.declaredName == "TooltipRoot" }?.file
    val previewCardRoot = modules.singleOrNull { it.id == "preview-card" }
        ?.parts?.singleOrNull { it.declaredName == "PreviewCardRoot" }?.file
    val selectParts = modules.singleOrNull { it.id == "select" }?.parts.orEmpty()
    val selectFiles = selectParts.mapTo(mutableSetOf()) { it.file }
    val selectRoot = selectParts.singleOrNull { it.declaredName == "SelectRoot" }?.file
    val slider = modules.singleOrNull { it.id == "slider" }
    if (slider != null) validateBaseUiSlider(typesDir)
    val sliderRoot = slider?.parts?.single { it.declaredName == "SliderRoot" }?.file
    val sliderThumb = slider?.parts?.single { it.declaredName == "SliderThumb" }?.file
    val tooltipPayloadFiles = tooltip?.parts?.filter { it.declaredName in setOf("TooltipRoot", "TooltipTrigger") }
        ?.mapTo(mutableSetOf()) { it.file }.orEmpty()
    val previewCardPayloadFiles = modules.singleOrNull { it.id == "preview-card" }
        ?.parts?.filter { it.declaredName in setOf("PreviewCardRoot", "PreviewCardTrigger") }
        ?.mapTo(mutableSetOf()) { it.file }.orEmpty()
    val navigationMenuContent = modules.singleOrNull { it.id == "navigation-menu" }
        ?.parts?.singleOrNull { it.declaredName == "NavigationMenuContent" }?.file
    val menuRootDeclaration = typesDir.resolve("menu/root/MenuRoot.d.ts").readText()
    val plainPartStates = modules.flatMap { module ->
        when (module.id) {
            "scroll-area", "dialog", "alert-dialog", "drawer", "popover", "tooltip", "preview-card", "navigation-menu",
            "collapsible", "toast" ->
                module.parts
            // These are ContextMenu's own state declarations. Its positioner state inherits the
            // non-plain MenuPositionerState and must not be annotated as a plain JS object.
            "context-menu" -> module.parts.filter { it.declaredName in setOf("ContextMenuRoot", "ContextMenuTrigger") }
            "otp-field" -> module.parts.filter { it.declaredName == "OTPFieldInput" }
            // Trigger and Label inherit the existing non-plain FieldRootState family.
            "select" -> module.parts.filter { it.declaredName !in setOf("SelectTrigger", "SelectLabel") }
            "combobox" -> module.parts.filter { it.declaredName !in BASE_UI_COMBOBOX_FIELD_STATE_PARTS }
            "autocomplete" -> module.parts.filter {
                it.declaredName !in BASE_UI_COMBOBOX_FIELD_STATE_PARTS &&
                        it.declaredName !in BASE_UI_AUTOCOMPLETE_FIELD_STATE_PARTS
            }
            else -> emptyList()
        }
    }
        .mapTo(mutableSetOf()) { "${it.declaredName}State" }
    val reasonParts = typesDir.resolve("internals/reason-parts.d.ts").readText()

    val bodiesByFile = mutableMapOf<File, String>()
    val bodies = files.mapNotNull { file ->
        val localTypes = when (file) {
            // These are pixel dimensions, coordinates and thresholds; fractional values are valid.
            scrollAreaRoot -> BASE_UI_SCROLL_AREA_KNOWN_TYPES + ("number" to "Double")
            in scrollAreaFiles -> BASE_UI_SCROLL_AREA_KNOWN_TYPES
            in accordionPartNames -> BASE_UI_ACCORDION_KNOWN_TYPES
            in toastPartNames -> baseUiToastKnownTypes(toastPartNames.getValue(file))
            in menuPayloadFiles -> BASE_UI_MENU_KNOWN_TYPES
            in tooltipPayloadFiles -> BASE_UI_TOOLTIP_KNOWN_TYPES
            in previewCardPayloadFiles -> BASE_UI_PREVIEW_CARD_KNOWN_TYPES
            popoverRoot, popoverTrigger -> baseUiPopupKnownTypes("Popover")
            in dialogPayloadNamespaces -> baseUiPopupKnownTypes(dialogPayloadNamespaces.getValue(file))
            navigationMenuContent -> BASE_UI_NAVIGATION_MENU_KNOWN_TYPES
            contextMenuPositioner -> BASE_UI_CONTEXT_MENU_POSITIONER_INDEXED_TYPES
            in selectFiles -> BASE_UI_SELECT_KNOWN_TYPES
            sliderRoot, sliderThumb -> BASE_UI_SLIDER_KNOWN_TYPES
            in comboboxFiles -> BASE_UI_COMBOBOX_KNOWN_TYPES
            in autocompleteFiles -> BASE_UI_COMBOBOX_KNOWN_TYPES
            fieldRoot -> BASE_UI_FIELD_FORM_KNOWN_TYPES + BASE_UI_FIELD_VALIDITY_KNOWN_TYPES
            fieldValidity -> BASE_UI_FIELD_VALIDITY_KNOWN_TYPES
            else -> emptyMap()
        } + baseUiRootActionsRefKnownTypes(file, contextMenuRoot, navigationMenuRoot)
        generate(
            definitionFile = file,
            targetDir = targetDir,
            pkg = Package.baseUi,
            typesOnly = true,
            outputName = entryNames[file],
            knownTypes = baseUiKnownTypes + localTypes,
            jsPlainObject = { name ->
                name in plainPartStates ||
                        (file in accordionPartNames && name in BASE_UI_ACCORDION_STATES) ||
                        ((file == fieldRoot || file == fieldValidity) && name in BASE_UI_FIELD_VALIDITY_PLAIN_OBJECTS) ||
                        (file in scrollAreaFiles && name in BASE_UI_SCROLL_AREA_PLAIN_OBJECT_TYPES) ||
                        (file == mediaQueryEntry && name in setOf("UseMediaQueryOptions", "UseMediaQueryResult", "UseMediaQueryState")) ||
                        name == "DirectionProviderState"
            },
            preprocess = {
                val content = when (file) {
                    scrollAreaRoot -> adaptScrollAreaRoot(it)
                    mediaQueryEntry -> adaptBaseUiMediaQuery(it)
                    menuSubmenuRoot -> adaptBaseUiMenuSubmenuRoot(it, menuRootDeclaration)
                    contextMenuRoot -> adaptBaseUiContextMenuRoot(it, menuRootDeclaration)
                    contextMenuPositioner -> adaptBaseUiContextMenuPositioner(it)
                    alertDialogRoot ->
                        adaptBaseUiAlertDialogRoot(it, typesDir.resolve("dialog/root/DialogRoot.d.ts").readText())
                    alertDialogTrigger -> adaptBaseUiAlertDialogTrigger(
                        it, typesDir.resolve("dialog/trigger/DialogTrigger.d.ts").readText(),
                    )
                    popoverTrigger -> adaptBaseUiPopoverTrigger(it)
                    in accordionPartNames -> adaptBaseUiAccordionPart(it, accordionPartNames.getValue(file))
                    in collapsiblePartNames -> adaptBaseUiCollapsiblePart(it, collapsiblePartNames.getValue(file))
                    in toastPartNames -> adaptBaseUiToastPart(it, toastPartNames.getValue(file), typesDir)
                    fieldRoot -> adaptBaseUiFieldValidityRoot(it)
                    fieldValidity -> adaptBaseUiFieldValidity(it)
                    selectRoot -> adaptBaseUiSelectRoot(it, reasonParts)
                    sliderRoot -> adaptBaseUiSliderRoot(it, reasonParts)
                    sliderThumb -> adaptBaseUiSliderThumb(it)
                    in comboboxFiles -> adaptBaseUiComboboxPart(it)
                    in autocompleteFiles -> adaptBaseUiAutocompletePart(it)
                    else -> it
                }
                val reasonsResolved = resolveBaseUiPopoverReasons(
                    resolveBaseUiPreviewCardReasons(
                        resolveBaseUiTooltipReasons(
                            resolveBaseUiNavigationMenuReasons(
                                resolveBaseUiContextMenuReasons(
                                    resolveBaseUiOtpFieldReasons(
                                        resolveBaseUiDirectionalReasons(content, reasonParts),
                                        reasonParts,
                                    ),
                                    menuRootDeclaration,
                                    reasonParts,
                                ),
                                reasonParts,
                            ),
                            reasonParts,
                        ),
                        reasonParts,
                    ),
                    reasonParts,
                )
                val adapted = adaptBaseUiContent(utilityTypes.project(reasonsResolved), aliases, baseUiKnownTypes)
                when (file) {
                    popoverRoot -> adaptBaseUiPopoverChangeEventDetails(adapted)
                    contextMenuRoot -> adaptBaseUiContextMenuChangeEventDetails(adapted)
                    tooltipRoot -> adaptBaseUiTooltipChangeEventDetails(adapted)
                    previewCardRoot -> adaptBaseUiPreviewCardChangeEventDetails(adapted)
                    navigationMenuRoot -> adaptBaseUiNavigationMenuChangeEventDetails(adapted)
                    selectRoot -> adaptBaseUiSelectChangeEventDetails(adapted)
                    else -> adapted
                }
            },
        )?.also { body ->
            bodiesByFile[file] = body
        }
    }

    val handWritten = listOf(
        "BaseUiDivWithoutIdProps" to """
            /** Base UI owns the relationship between this element and its label or item. */
            external interface BaseUiDivWithoutIdProps : BaseUiDivProps {
                @Deprecated("Base UI manages this id", level = DeprecationLevel.ERROR)
                override var id: web.dom.ElementId?
            }
        """.trimIndent(),
        "OffsetFunction" to baseUiOffsetDeclarations(typesDir.resolve("internals/useAnchorPositioning.d.ts")),
        "TextDirection" to baseUiTextDirection(typesDir.resolve("internals/direction-context/DirectionContext.d.ts").readText()),
        "Orientation" to BASE_UI_ORIENTATION,
        "TransitionStatus" to BASE_UI_TRANSITION_STATUS,
        "BaseUIMouseEvent" to BASE_UI_MOUSE_EVENT,
        "Stubs" to BASE_UI_STUBS,
    ) + popupTypes.filterNot { it.first == "AlertDialog.types" } + filterTypes + accordionTypes + toastTypes + listOfNotNull(
        form?.let {
            "Form.types" to baseUiFormDeclarations(
                it.readText(),
                typesDir.resolve("internals/form-context/FormContext.d.ts").readText(),
                reasonParts,
            )
        },
        form?.let { "Form.helpers" to baseUiFormExtensions() },
        useRender?.let { "UseRender.types" to baseUiUseRenderDeclarations(typesDir) },
        useRender?.let { "UseRender.helpers" to baseUiUseRenderOverloads() },
        mergeProps?.let { "MergeProps.types" to baseUiMergePropsDeclarations(typesDir) },
        mergeProps?.let { "MergeProps.helpers" to baseUiMergePropsOverloads() },
        scrollAreaRoot?.let { "ScrollAreaOverflowEdgeThreshold" to BASE_UI_SCROLL_AREA_THRESHOLD },
        tooltipRoot?.let { "TooltipTrackCursorAxis" to BASE_UI_TOOLTIP_TRACK_CURSOR_AXIS },
        navigationMenuRoot?.let { "NavigationMenuActivationDirection" to BASE_UI_NAVIGATION_MENU_ACTIVATION_DIRECTION },
        modules.singleOrNull { it.id == "drawer" }?.let {
            "DrawerSwipeDirection" to baseUiDrawerSwipeDirection(
                typesDir.resolve("drawer/root/DrawerRootContext.d.ts").readText(),
                typesDir.resolve("utils/useSwipeDismiss.d.ts").readText(),
            )
        },
        popoverRoot?.let { "PopoverRootChangeEventBase" to BASE_UI_POPOVER_CHANGE_EVENT_BASE },
        contextMenuRoot?.let { "ContextMenuRootChangeEventBase" to BASE_UI_CONTEXT_MENU_CHANGE_EVENT_BASE },
        tooltipRoot?.let { "TooltipRootChangeEventBase" to BASE_UI_TOOLTIP_CHANGE_EVENT_BASE },
        previewCardRoot?.let { "PreviewCardRootChangeEventBase" to BASE_UI_PREVIEW_CARD_CHANGE_EVENT_BASE },
        navigationMenuRoot?.let { "NavigationMenuRootChangeEventBase" to BASE_UI_NAVIGATION_MENU_CHANGE_EVENT_BASE },
        selectRoot?.let { "SelectRootChangeEventBase" to BASE_UI_SELECT_CHANGE_EVENT_BASE },
        selectRoot?.let { "SelectRoot.types" to BASE_UI_SELECT_ROOT_TYPES },
        sliderRoot?.let { "SliderRoot.helpers" to BASE_UI_SLIDER_HELPERS },
        selectRoot?.let { "SelectRoot.helpers" to BASE_UI_SELECT_ROOT_HELPERS },
        selectRoot?.let {
            "SelectSide" to baseUiSelectSide(typesDir.resolve("internals/useAnchorPositioning.d.ts").readText())
        },
        comboboxRoot?.let { root ->
            validateBaseUiComboboxFunctions(
                typesDir.resolve("combobox/root/utils/useFilter.d.ts").readText(),
                typesDir.resolve("combobox/root/utils/useFilteredItems.d.ts").readText(),
                typesDir.resolve("combobox/items/createItems.d.ts").readText(),
                typesDir.resolve("combobox/items/itemCollection.d.ts").readText(),
            )
            "ComboboxRoot" to baseUiComboboxRootDeclarations(
                root.readText(),
                typesDir.resolve("combobox/root/AriaCombobox.d.ts").readText(),
                reasonParts,
            )
        },
        comboboxRoot?.let { "ComboboxRoot.helpers" to baseUiComboboxRootExtensions() },
        autocompleteRoot?.let { root ->
            validateBaseUiAutocompleteFunctions(
                typesDir.resolve("combobox/root/utils/useFilter.d.ts").readText(),
                typesDir.resolve("combobox/root/utils/useFilteredItems.d.ts").readText(),
            )
            "AutocompleteRoot" to baseUiAutocompleteRootDeclarations(
                root.readText(),
                typesDir.resolve("combobox/root/AriaCombobox.d.ts").readText(),
                reasonParts,
            )
        },
        autocompleteRoot?.let { "AutocompleteRoot.helpers" to baseUiAutocompleteRootExtensions() },
    )

    handWritten.forEach { (name, body) ->
        targetDir.resolve("$name.kt")
            .writeGenerated(fileContent(body = body, pkg = Package.baseUi))
    }

    targetDir.resolve("ElementProps.kt")
        .writeGenerated(
            fileContent(
                annotations = "@file:Suppress(\"VAR_TYPE_MISMATCH_ON_OVERRIDE\")",
                body = BASE_UI_ELEMENT_PROPS,
                pkg = Package.baseUi,
            )
        )

    for (stub in unusedBaseUiStubs(bodies, BASE_UI_STUBS))
        println("Base UI: nothing referred to the $stub stub — has its upstream declaration changed?")

    // The namespace objects are what makes the types above renderable, and go last: a part is exposed
    // only if its props type is among the ones just written.
    val declaredTypes = baseUiDeclaredTypes(
        bodies + handWritten.map { (_, body) -> body } + BASE_UI_ELEMENT_PROPS
    )
    // Several dedicated adapters already emit reason unions in extension files or
    // named aliases in the hand-written bodies. Only complete the remaining public names.
    val existingReasons = targetDir.listFiles().orEmpty().filter { it.extension == "kt" }
        .flatMap { file ->
            Regex("""(?:external interface|typealias) (\w+EventReason)\b""")
                .findAll(file.readText()).map { it.groupValues[1] }
        }.toSet()
    val reasons = baseUiEventAliases(typesDir, modules, aliases, existingReasons, reasonParts)
    if (reasons.isNotEmpty())
        targetDir.resolve("EventReasons.kt").writeGenerated(fileContent(body = reasons, pkg = Package.baseUi))

    val functionTypes = declaredTypes.associateWith { it } + baseUiKnownTypes

    for (parent in unresolvedParents(bodies, declaredTypes))
        println("Base UI: '$parent' is named as a parent but not generated — add its file to BASE_UI_EXTRA_FILES?")

    modules.singleOrNull { it.id == "alert-dialog" }?.let { module ->
        targetDir.resolve("AlertDialog.types.kt").writeGenerated(
            fileContent(
                body = listOf(
                    popupTypes.single { it.first == "AlertDialog.types" }.second,
                    baseUiAlertDialogTypeAliases(module, declaredTypes, aliases),
                ).joinToString("\n\n"),
                pkg = Package.baseUi,
            ),
        )
    }

    modules.singleOrNull { it.id == "autocomplete" }?.let { module ->
        targetDir.resolve("Autocomplete.types.kt").writeGenerated(
            fileContent(body = baseUiAutocompleteTypeAliases(module, declaredTypes), pkg = Package.baseUi),
        )
    }

    contextMenuRoot?.let { root ->
        targetDir.resolve("ContextMenu.types.kt").writeGenerated(
            fileContent(
                body = baseUiContextMenuTypeAliases(root.readText(), aliases, declaredTypes),
                pkg = Package.baseUi,
            ),
        )
    }

    modules.forEach { module ->
        val namespace = module.namespace
        if (namespace != null) {
            val body = baseUiNamespaceObject(module, declaredTypes, reportDiagnostic = { error(it) })
                ?: return@forEach

            targetDir.resolve("$namespace.kt")
                .writeGenerated(
                    fileContent(
                        // `Package.baseUi.id` is empty and `generate` derives no subpackage for it, so the
                        // module segment has to be passed here — otherwise the annotation would come out as
                        // `@file:JsModule("@base-ui/react")` and resolve to the package root.
                        annotations = moduleDeclaration(
                            pkg = Package.baseUi,
                            subpackage = module.id,
                            componentName = null,
                        ),
                        body = body,
                        pkg = Package.baseUi,
                    )
                )
        } else {
            val directExports = baseUiDirectExports(module, declaredTypes, reportDiagnostic = { error(it) }) + module.functions.map { function ->
                BaseUiDirectExport(function, baseUiFunctionDeclaration(function, module.id, aliases, functionTypes))
            }
            val exportsByFile = directExports.groupBy { it.part.file }

            exportsByFile.forEach { (file, exports) ->
                val originalBody = bodiesByFile[file]
                val baseAnnotations = listOfNotNull(
                    moduleDeclaration(
                        pkg = Package.baseUi,
                        subpackage = module.id,
                        componentName = null,
                    ),
                    "@file:Suppress(\n\"VIRTUAL_MEMBER_HIDDEN\",\n\"VAR_TYPE_MISMATCH_ON_OVERRIDE\",\n)"
                        .takeIf { originalBody != null },
                ).joinToString("\n\n")

                val updatedBody = (listOfNotNull(originalBody) + exports.map { it.declaration }).joinToString("\n\n")
                val outputName = when {
                    originalBody == null -> exports.first().part.alias
                    else -> entryNames[file] ?: file.name.removeSuffix(".d.ts")
                }
                val targetFile = targetDir.resolve("$outputName.kt")
                check(originalBody != null || !targetFile.exists()) { "Base UI export would overwrite $targetFile" }

                targetFile.writeGenerated(
                    fileContent(annotations = baseAnnotations, body = updatedBody, pkg = Package.baseUi),
                    file,
                )
            }
        }
    }

    // Check the whole batch before writing: metadata must neither replace another generated file nor
    // redeclare a type emitted within a component's file. Its plain Kotlin objects request no JS imports.
    metadata.forEach { declaration ->
        require(declaration.name !in declaredTypes && !targetDir.resolve("${declaration.name}.kt").exists()) {
            "Base UI metadata would overwrite a generated declaration: ${declaration.name}"
        }
    }
    metadata.forEach { declaration ->
        targetDir.resolve("${declaration.name}.kt")
            .writeGenerated(fileContent(body = declaration.body, pkg = Package.baseUi), declaration.file)
    }
}

private fun RuntimeBindings.generateDeteioDeclarations(
    typesDir: File,
    sourceDir: File,
) {
    val targetDir = sourceDir.resolve("dateio/core")
        .also { it.mkdirs() }

    generate(
        definitionFile = typesDir.resolve("IUtils.d.ts"),
        targetDir = targetDir,
        pkg = Package.dateioCore,
        preprocess = ::preprocessDateIo,
    )
}

private fun String.isComponentName(): Boolean {
    if ("_" in this)
        return false

    val char = get(0)
    @Suppress("DEPRECATION")
    return char == char.uppercaseChar() && char != char.lowercaseChar()
}

private fun String.isHookName(): Boolean {
    return startsWith("use")
}

private fun moduleDeclaration(
    pkg: Package,
    subpackage: String?,
    componentName: String?,
): String {
    // Candidate only. RuntimeBindings verifies/rebinds every emitted value using its original source
    // and the npm export graph before the staged tree can replace the committed declarations.
    val moduleName = sequenceOf(
        pkg.scope,
        pkg.id,
        subpackage,
        componentName,
    ).filter { !it.isNullOrEmpty() }
        .joinToString("/")

    return "@file:JsModule(\"$moduleName\")"
}


/**
 * Converts one `.d.ts` into the `<Component>.kt` (plus `.ext.kt` / `.classes.kt`) files it yields.
 *
 * Returns the declaration body that was written, or `null` when nothing was — the source is missing, or
 * it converted to no declarations at all. Callers that need to know which types now exist use it;
 * everyone else ignores it.
 */
private fun RuntimeBindings.generate(
    definitionFile: File,
    targetDir: File,
    pkg: Package,
    fullPath: Boolean = false,
    typesOnly: Boolean = false,
    outputName: String? = null,
    preprocess: ((String) -> String)? = null,
    // Whether this call also emits the component's `<Component>.classes.kt`. Off for pickers, which own
    // that emission in [generatePickersClasses] — the rule at the tail of this function cannot reach 16
    // of their 27 class objects and gets `dayCalendarClasses`' module subpath wrong.
    emitClasses: Boolean = true,
    knownTypes: Map<String, String>? = null,
    jsPlainObject: ((String) -> Boolean)? = null,
): String? {
    // MUI v6 sometimes ships only `<Component>/index.d.ts` (e.g. useMediaQuery, OverridableComponent).
    // Fall back to it when the standard `<Component>.d.ts` is missing.
    val actualFile = if (!definitionFile.exists()) {
        val indexFallback = definitionFile.parentFile?.resolve("index.d.ts")
        if (indexFallback != null && indexFallback.exists()) indexFallback else definitionFile
    } else definitionFile

    // Upstream may drop a hook/component's `.d.ts` between versions while it's still listed by
    // the caller (e.g. a directory scan or a hardcoded name) — nothing to convert, so bail out
    // instead of writing a stub or crashing on the missing-file read below.
    if (!actualFile.exists()) {
        println("Skipping generation for ${definitionFile.path}: no declaration file found")
        return null
    }

    val componentName = outputName ?: when {
        actualFile.name == "shared.d.ts" -> "CalendarPickerView"
        actualFile.name == "index.d.ts" -> actualFile.parentFile.name
        else -> actualFile.name.removeSuffix(".d.ts")
    }
    val (convertedBody, extensionDeclarations) = convertDefinitions(
        actualFile,
        typesOnly = typesOnly,
        preprocess = preprocess,
        keepEmptyBodyParents = pkg == Package.baseUi,
        knownTypes = knownTypes ?: when (pkg) {
            Package.baseUi -> BASE_UI_KNOWN_TYPES
            Package.material -> MATERIAL_KNOWN_TYPES
            Package.treeView -> TREE_VIEW_KNOWN_TYPES
            else -> emptyMap()
        },
        collapseMemberValueObjects = pkg == Package.baseUi,
        nullableUndefined = pkg == Package.baseUi,
        // Annotate only closed families without `react.Props`, including every parent and child.
        jsPlainObject = jsPlainObject ?: when (pkg) {
            Package.material -> { name -> name == "MenuOwnerState" || name == "PopoverOwnerState" }
            // Both theme families and their marker hierarchies must include all their parents and children.
            Package.system -> { name -> name in setOf("Theme", "ThemeOptions", "Mixins", "Transitions", "ZIndex", "Shape", "Typography", "Palette", "PaletteOptions") }
            Package.materialStyles -> { name ->
                name in setOf(
                    "ThemeOptions",
                    "BaseTheme",
                    "Theme",
                    "FocusVisibleThemeMembers",
                    "ColorSystem",
                    "CssVarsTheme",
                    "Mixins",
                    "MixinsOptions",
                    "Transitions",
                    "TransitionsOptions",
                    "ZIndex",
                    "FontStyle",
                    "FontStyleOptions",
                    "TypographyUtils",
                    "TypographyVariants",
                    "TypographyVariantsOptions",
                    "ResponsiveFontSizesOptions",
                    "ResponsiveFontSizesTheme",
                    "Shape",
                    "ShapeOptions",
                    "ColorSystemOptions",
                    "Easing",
                    "Duration",
                    "Motion",
                    "MotionOptions",
                    "Palette",
                    "PaletteOptions",
                )
            }
            // `TreeViewSlots` → `SimpleTreeViewSlots` / `RichTreeViewSlots` / `TreeViewStyleContextSlots`,
            // `TreeItemIconSlots` → `TreeItemSlots`; plus standalone owner-state, status, return-value and model objects.
            // The `*SlotProps` interfaces extend `Props` and stay plain `unsafeJso` territory.
            Package.treeView -> { name ->
                name.endsWith("Slots") ||
                        name.endsWith("OwnerState") ||
                        name in setOf(
                    "TreeViewClasses",
                    "TreeViewSelectionPropagation",
                    "TreeViewStyleContextValue",
                    "UseTreeItemReturnValue",
                    "UseTreeItemStatus",
                )
            }
            else -> { _ -> false }
        },
    )
    val isSliderRoot = pkg == Package.baseUi && componentName == "SliderRoot"
    val body = if (isSliderRoot) adaptBaseUiSliderRootKotlin(convertedBody) else convertedBody
    val extensions = extensionDeclarations.joinToString("\n\n")

    val subpackage = when {
        pkg == Package.materialStyles
            -> null

        fullPath || componentName == "SwitchBase" || componentName == "useAutocomplete" || componentName == "useSwitch" || componentName.startsWith(
            "create"
        )
            -> definitionFile.parentFile.name

        else -> null
    }

    val annotations = mutableListOf<String>()
    if ("external val " in body || "external fun " in body)
        annotations += moduleDeclaration(pkg, subpackage, componentName)

    if (componentName == "TextField")
        annotations += "@file:Suppress(\n" +
                "\"VIRTUAL_MEMBER_HIDDEN\",\n" +
                "\"NON_EXTERNAL_DECLARATION_IN_INAPPROPRIATE_FILE\",\n" +
                ")"

    // Combine into a single @file:Suppress(...) — Kotlin disallows repeating @file:Suppress.
    run {
        val suppressKeys = mutableListOf<String>()
        // These Material props get property-level suppressions in Overrides.kt::overrideOwnSlots.
        // Other targets have same-named components and still use the existing file-level rules.
        val ownSlots = pkg == Package.material && componentName in OWN_SLOTS_AND_SLOT_PROPS_COMPONENTS
        if (componentName in OVERRIDE_FIX_REQUIRED && !ownSlots) suppressKeys += "VIRTUAL_MEMBER_HIDDEN"
        // Base UI parts routinely re-declare an inherited prop to give it a narrower type or their own
        // documentation (`MenuSubmenuRootProps` re-states `onOpenChange` and `closeParentOnEsc` from
        // `MenuRootProps`). Emitting a real `override` needs the parent's member types, which the
        // Override machinery usually only resolves for MUI shapes. Tooltip, Menu and Context Menu validate the
        // shared positioning members and emit checked overrides, so keep diagnostics enabled there.
        //
        // VAR_TYPE_MISMATCH_ON_OVERRIDE for the same reason plus one of Base UI's own: every DOM event
        // handler inherited through `BaseUIComponentProps` is re-typed by the `WithBaseUIEvent<T>` mapped
        // type, which adds `preventBaseUIHandler` to the event. A part that re-declares such a handler
        // (`MenuItemProps.onClick`) therefore legitimately widens the plain DOM signature.
        if (pkg == Package.baseUi && componentName !in CHECKED_BASE_UI_POSITIONERS && !isSliderRoot) {
            suppressKeys += "VIRTUAL_MEMBER_HIDDEN"
            suppressKeys += "VAR_TYPE_MISMATCH_ON_OVERRIDE"
        }
        if (componentName in VAR_TYPE_MISMATCH_ON_OVERRIDE_FIX_REQUIRED && !ownSlots)
            suppressKeys += "VAR_TYPE_MISMATCH_ON_OVERRIDE"
        if (suppressKeys.isNotEmpty() && componentName != "TextField") {
            // `distinct()`: the two MUI sets are keyed by bare component name, and Base UI part files
            // named `Input` / `RadioGroup` collide with entries there — without it the Base UI branch
            // above would emit a duplicate key, which `@Suppress` rejects.
            annotations += "@file:Suppress(\n" + suppressKeys.distinct().joinToString(",\n") { "\"$it\"" } + ",\n)"
        }
    }

    var emittedBody: String? = null
    if (componentName != "CalendarPickerView") {
        val finalBody = when {
            componentName == "createTransitions" -> body + "\n\n" + STYLE_TRANSITION_CREATE_OPTIONS
            else -> body
        }.demoteOrphanKdoc()

        // Source `.d.ts` may be missing (removed upstream) or parse to no declarations at all
        // (e.g. a generic signature the converter can't translate) — either way there's nothing
        // to emit, so skip writing a stub file that's just a `package` line.
        if (finalBody.isNotBlank()) {
            targetDir.resolve("$componentName.kt")
                .writeGenerated(fileContent(annotations.joinToString("\n\n"), finalBody, pkg), actualFile)
            emittedBody = finalBody
        }
    }

    // MUI v6 Tooltip uses `placement?: PopperProps['placement']` — no standalone enum to
    // emit. Provide a typealias to popper's Placement for ergonomic Kotlin usage.
    // Rating: typed accessor for `defaultValue` (widened to Any? to satisfy Kotlin diamond).
    val extensionsBody = when (componentName) {
        "Tooltip" -> sequenceOf(
            extensions.takeIf { it.isNotEmpty() },
            "typealias TooltipPlacement = popper.core.Placement",
        ).filterNotNull().joinToString("\n\n")

        "Rating" -> sequenceOf(
            extensions.takeIf { it.isNotEmpty() },
            """
                inline var RatingProps.defaultValueAsNumber: Number?
                    get() = unsafeCast(defaultValue)
                    set(value) { defaultValue = value }
            """.trimIndent(),
        ).filterNotNull().joinToString("\n\n")

        // StepIcon: SvgIconOwnProps stripped from extends (HTMLAttributes T-param diamond).
        // Provide typed accessor so consumers can opt in to SvgIcon API.
        "StepIcon" -> sequenceOf(
            extensions.takeIf { it.isNotEmpty() },
            """
                inline fun StepIconProps.asSvgIconOwnProps(): SvgIconOwnProps =
                    unsafeCast(this)
            """.trimIndent(),
        ).filterNotNull().joinToString("\n\n")

        else -> extensions
    }

    // Base UI parts get state-typed accessors for props whose type the shared per-tag parent cannot
    // express, plus a typed value-formatting callback for Slider/Meter/Progress Value.
    val allExtensions = if (pkg == Package.baseUi)
        sequenceOf(
            extensionsBody,
            baseUiStateHelpers(componentName, body),
            baseUiFormattingChildrenHelper(componentName),
            baseUiPopupChildrenHelper(componentName),
            baseUiComboboxChildrenHelper(componentName),
            baseUiAutocompleteChildrenHelper(componentName),
        )
            .filter { it.isNotEmpty() }
            .joinToString("\n\n")
    else
        extensionsBody

    if (allExtensions.isNotEmpty() && componentName != "Stepper") {
        val fileName = "$componentName.ext"

        // NB: v6 named this union `Variant` and renamed it here to `TypographyVariant`. v7 already
        // declares `export type TypographyVariant`, so no rename is needed (doing it would double the
        // prefix → `TypographyTypographyVariant`).
        targetDir.resolve("$fileName.kt")
            .writeGenerated(fileContent(body = allExtensions, pkg = pkg))
    }

    if (componentName == "RadioGroup")
        return emittedBody

    val classesFileName = "${componentName}Classes".replaceFirstChar(Char::lowercase)
    val classesFile = definitionFile.parentFile.resolve("$classesFileName.d.ts")

    if (emitClasses && classesFile.exists()) {
        val classes = convertClasses(classesFileName.replaceFirstChar(Char::uppercase), classesFile)
        val annotation = moduleDeclaration(pkg, subpackage, componentName)
            .takeIf { "external val" in classes }
            ?: ""

        targetDir.resolve("$componentName.classes.kt")
            .writeGenerated(fileContent(annotations = annotation, body = classes, pkg = pkg), classesFile)
    }

    return emittedBody
}

/**
 * Turns a KDoc block into a plain block comment when the declaration it documented was commented out by
 * an override (`Overrides.kt` does this for `SpeedDial.ariaLabel`, which the ARIA machinery supplies
 * instead).
 *
 * A KDoc attached to nothing reads as a mistake. Demoting rather than deleting keeps that documentation
 * next to the commented-out member, which is why it was left in place at all.
 *
 * (Under ktfmt, which formatted the tree before IntelliJ IDEA's formatter took over, demoting also kept
 * the upstream wording intact: ktfmt reflowed KDoc to a column limit but left plain block comments alone.
 * IDEA's formatter reflows neither, so that is no longer a reason for the demotion — only the first one
 * above is.)
 *
 * Matched by shape rather than by the documentation text so that rewording upstream cannot silently turn
 * the fix off.
 */
private fun String.demoteOrphanKdoc(): String =
    ORPHAN_KDOC.replace(this) { it.value.replaceFirst("/**", "/*") }

private val ORPHAN_KDOC = Regex("""/\*\*\n(?: \*.*\n)+ \*/\n(?=/\* (?:override )?var )""")

private fun fileContent(
    annotations: String = "",
    body: String,
    pkg: Package,
): String {
    val (resolvedBody, addedImports) = resolveImportedFqns(body, pkg)
    val defaultImports = DEFAULT_IMPORTS
        .filter { it.first in resolvedBody }
        .map { it.second }
        .plus(systemImports(resolvedBody, pkg))
        .plus(addedImports)
        .distinct()
        .let { retainReferencedImports(it, resolvedBody, pkg) }
        .let { collapseStarImports(it, threshold = 5) }
        .let(::inIdeaImportOrder)
        .map { "import $it" }
        .joinToString("\n")

    return sequenceOf(
        "// $GENERATOR_COMMENT",
        annotations,
        "package ${pkg.pkg}",
        defaultImports,
        resolvedBody,
    ).filter { it.isNotEmpty() }
        .joinToString("\n\n")
        .removeSuffix("\n") + "\n"
}

private fun collapseStarImports(imports: List<String>, threshold: Int): List<String> {
    val grouped = imports.groupBy { it.substringBeforeLast(".") }
    return grouped.flatMap { (pkg, fqns) ->
        if (fqns.size >= threshold) {
            listOf("$pkg.*")
        } else {
            fqns
        }
    }
}

/**
 * Orders imports the way IntelliJ IDEA's Optimize Imports does, because the formatter does not: `format`
 * lays out code and leaves the import list in whatever order it was emitted, so the order has to be right
 * when it is written.
 *
 * Plain lexicographic sort of the full path, uppercase before lowercase — `react.FC` sorts above
 * `react.dom.html.HTMLAttributes`, because `F` precedes `d` in ASCII. Read off the tree as it stood before
 * the formatter was automated, which had been through Optimize Imports by hand: of its files with more
 * than one import, 230 are in this order and only 118 in the case-insensitive one, and every one of those
 * 118 satisfies both.
 *
 * IDEA's default Kotlin layout also moves `java.**`, `javax.**` and `kotlin.**` into their own groups
 * after everything else, separated by a blank line, and alias imports after those. The generated tree
 * contains none of them, so that part of the layout is unimplemented and, more to the point, untested —
 * hence the check rather than a guess at where the blank lines go.
 */
private fun inIdeaImportOrder(imports: List<String>): List<String> {
    val trailing = imports.filter { fqn -> TRAILING_IMPORT_GROUPS.any(fqn::startsWith) }

    check(trailing.isEmpty()) {
        "IntelliJ IDEA sorts $trailing into trailing import groups of their own, which this does not " +
                "reproduce — it had no reason to until now. Implement the grouping in `inIdeaImportOrder`, " +
                "against what Optimize Imports actually emits for a file holding one."
    }

    return imports.sorted()
}

private val TRAILING_IMPORT_GROUPS = listOf("java.", "javax.", "kotlin.")

/**
 * Drops the imports the file has no use for: those naming its own package, and those whose short name is
 * referenced nowhere in it.
 *
 * Both mechanisms that add imports over-produce, in ways that are cheaper to subtract here than to make
 * precise at the source. [DEFAULT_IMPORTS] is keyed on a plain substring of the body, so `Element` fires
 * inside `HTMLDivElement` and `Event` inside `MouseEventHandler` — 201 and 62 stray imports respectively
 * before this ran. Its triggers are also blind to the package, so a `mui.system` file imported
 * `mui.system.BoxProps` from itself. [resolveImportedFqns] over-produces differently: it skips `import`
 * lines when looking for a real occurrence but not comments, so an FQN appearing only inside one of the
 * `/* … */` markers recording the original TypeScript left an import behind with nothing to name.
 *
 * Filtering here rather than tightening those triggers keeps the change subtractive: a trigger that no
 * longer fires would silently *lose* an import the file needs, whereas this can only remove one that
 * nothing refers to. Getting it wrong is caught immediately — `compileKotlinJs` runs on the result.
 *
 * References are counted in code only, with comments stripped, plus KDoc links (`[Foo]`), which resolve
 * through imports the same way code does. No import in the tree is currently reachable only from a KDoc
 * link; they are honoured so that the first one to appear is not quietly broken.
 *
 * Deliberately conservative in the other direction: a short name inside a string literal counts as a
 * reference, because telling one from code needs a lexer and the cost of keeping a stray import is a
 * cosmetic line, not a broken build.
 */
private fun retainReferencedImports(
    imports: List<String>,
    body: String,
    pkg: Package,
): List<String> {
    val referenced = referencedNames(body)

    return imports.filter { fqn ->
        fqn.substringBeforeLast(".") != pkg.pkg && fqn.substringAfterLast(".") in referenced
    }
}

/** Every identifier appearing in [body] outside a comment, plus the targets of its KDoc links. */
internal fun referencedNames(body: String): Set<String> {
    val comments = COMMENT.findAll(body).map { it.value }
    val code = COMMENT.replace(body, " ")

    return IDENTIFIER.findAll(code).mapTo(mutableSetOf()) { it.value }
        .apply { comments.flatMapTo(this) { KDOC_LINK.findAll(it).map { link -> link.groupValues[1] } } }
}

// Non-greedy, so `/* A */ x /* B */` is two comments rather than one swallowing `x`. Kotlin's block
// comments nest, which this does not model; the generator emits none that do.
private val COMMENT = Regex("""/\*.*?\*/|//[^\n]*""", RegexOption.DOT_MATCHES_ALL)
private val IDENTIFIER = Regex("""[A-Za-z_][A-Za-z0-9_]*""")
private val KDOC_LINK = Regex("""\[([A-Za-z_][A-Za-z0-9_]*)""")

// Cross-package types that should appear as short names in body and be imported at the top.
// FQN is replaced with the short name (last segment after `.`); if the FQN's package matches
// the file's package, the prefix is just stripped (no import). Otherwise an `import FQN` is added.
// Negative lookahead `(?![A-Za-z0-9_])` ensures `react.dom.events.MouseEvent` doesn't accidentally
// match inside `react.dom.events.MouseEventHandler`.
private val IMPORTED_FQNS = listOf(
    "js.errors.JsErrorLike",

    // mui.base
    "mui.base.BadgeOwnProps",
    "mui.base.ButtonOwnProps",
    "mui.base.ClickAwayListenerProps",
    "mui.base.Orientation",
    "mui.base.PopperOwnProps",
    "mui.base.PopperProps",
    "mui.base.UseAutocompleteProps",

    // mui.material.transitions
    "mui.material.transitions.TransitionProps",

    // muix.tree.view
    "muix.tree.view.TreeItemProps",

    // mui.types
    "mui.types.PropsWithComponent",

    // mui.system
    "mui.system.Breakpoint",
    "mui.system.Breakpoints",
    "mui.system.ContainerClasses",
    "mui.system.PropsWithSx",
    "mui.system.ResponsiveStyleValue",
    "mui.system.SlotComponentProps",
    "mui.system.StackClasses",
    "mui.system.StandardProps",
    "mui.system.Union",

    // popper.core
    "popper.core.Instance",
    "popper.core.Modifier",
    "popper.core.Options",
    "popper.core.Placement",

    // react (top-level)
    "react.CSSProperties",
    "react.ComponentType",
    "react.ElementType",
    "react.FC",
    "react.IntrinsicType",
    "react.Key",
    "react.Props",
    "react.PropsWithChildren",
    "react.PropsWithClassName",
    "react.PropsWithStyle",
    "react.ReactElement",
    "react.ReactNode",
    "react.Ref",
    "react.RefCallback",
    "react.RefObject",
    "react.StateSetter",

    // web.aria
    "web.aria.AriaChecked",
    "web.aria.AriaRole",

    // react.dom.events (order doesn't matter due to negative-lookahead in replace)
    "react.dom.events.ChangeEvent",
    "react.dom.events.ChangeEventHandler",
    "react.dom.events.EventHandler",
    "react.dom.events.FocusEventHandler",
    "react.dom.events.KeyboardEventHandler",
    "react.dom.events.MouseEvent",
    "react.dom.events.MouseEventHandler",
    "react.dom.events.NativeMouseEvent",
    "react.dom.events.ReactEventHandler",
    "react.dom.events.SyntheticEvent",

    // react.dom.html
    "react.dom.html.AnchorHTMLAttributes",
    "react.dom.html.ButtonHTMLAttributes",
    "react.dom.html.FieldsetHTMLAttributes",
    "react.dom.html.FormHTMLAttributes",
    "react.dom.html.HTMLAttributes",
    "react.dom.html.ImgHTMLAttributes",
    "react.dom.html.InputHTMLAttributes",
    "react.dom.html.LabelHTMLAttributes",
    "react.dom.html.LiHTMLAttributes",
    "react.dom.html.TableHTMLAttributes",
    "react.dom.html.TdAlign",
    "react.dom.html.TdHTMLAttributes",
    "react.dom.html.TextareaHTMLAttributes",

    // react.dom.svg
    "react.dom.svg.SVGAttributes",

    // js
    "js.array.ReadonlyArray",
    "js.array.Tuple",
    "js.objects.Object",
    "js.objects.Record",
    "js.objects.unsafeJso",

    // seskar
    "seskar.js.JsValue",

    // csstype
    "csstype.PropertiesBuilder",

    // web
    "web.cssom.BorderRadius",
    "web.cssom.ClassName",
    "web.cssom.Color",
    "web.cssom.CustomPropertyName",
    "web.cssom.FontFamily",
    "web.cssom.FontWeight",
    "web.cssom.Length",
    "web.cssom.MediaQueryList",
    "web.cssom.Transition",
    "web.dom.Element",
    "web.dom.ElementId",
    "web.dom.Node",
    "web.dom.TagName",
    "web.events.Event",
    "web.events.EventTarget",
    "web.html.ButtonType",
    "web.html.HTMLAnchorElement",
    "web.html.HTMLButtonElement",
    "web.html.HTMLDivElement",
    "web.html.HTMLElement",
    "web.html.HTMLFieldSetElement",
    "web.html.HTMLFormElement",
    "web.html.HTMLHRElement",
    "web.html.HTMLImageElement",
    "web.html.HTMLInputElement",
    "web.html.HTMLLIElement",
    "web.html.HTMLLabelElement",
    "web.html.HTMLParagraphElement",
    "web.html.HTMLSpanElement",
    "web.html.HTMLTableCellElement",
    "web.html.HTMLTableElement",
    "web.html.HTMLTableRowElement",
    "web.html.HTMLTableSectionElement",
    "web.html.HTMLTextAreaElement",
    "web.html.HTMLUListElement",
    "web.html.Hidden",
    "web.html.InputType",
    "web.svg.SVGElement",
    "web.svg.SVGSVGElement",
    "web.uievents.UIEvent",
    "web.window.Window",
)

private fun resolveImportedFqns(
    body: String,
    pkg: Package,
): Pair<String, List<String>> {
    var rewritten = body
    val imports = mutableListOf<String>()
    for (fqn in IMPORTED_FQNS) {
        val shortName = fqn.substringAfterLast(".")
        val fqnPkg = fqn.substringBeforeLast(".")
        val pattern = Regex(Regex.escape(fqn) + "(?![A-Za-z0-9_])")
        // Skip lines that are `import ...` statements — those are intentional inline imports in
        // hand-written stub templates (e.g. SYSTEM_PROPS_WITH_SX, SYSTEM_SX). Rewriting their
        // FQN would produce invalid `import ShortName` lines.
        val anyNonImportMatch = rewritten.lineSequence().any { line ->
            !line.trimStart().startsWith("import ") && pattern.containsMatchIn(line)
        }
        if (!anyNonImportMatch) continue
        // Skip when the file declares a local type with the same short name — replacement would
        // shadow the local declaration with the imported one (e.g. createPalette.kt declares
        // `external interface Color`, which intentionally hides `web.cssom.Color`).
        val localDeclRegex = Regex(
            """(?:(?:sealed )?external (?:interface|class)|typealias)\s+""" + Regex.escape(shortName) + """(?![A-Za-z0-9_])"""
        )
        if (localDeclRegex.containsMatchIn(rewritten)) continue
        rewritten = rewritten.lineSequence().joinToString("\n") { line ->
            if (line.trimStart().startsWith("import ")) line
            else pattern.replace(line, shortName)
        }
        if (fqnPkg != pkg.pkg) {
            imports.add(fqn)
        }
    }
    return rewritten to imports
}

private fun systemImports(
    body: String,
    pkg: Package,
): Sequence<String> = sequence {
    if ("SxProps<Theme>" in body && pkg != Package.system) {
        yield("mui.material.styles.Theme")
        yield("mui.system.SxProps")
    }
    // Material re-exports the System hook. Base UI defines its own options with this name.
    if ("UseMediaQueryOptions" in body && pkg == Package.material)
        yield("mui.system.UseMediaQueryOptions")
}
