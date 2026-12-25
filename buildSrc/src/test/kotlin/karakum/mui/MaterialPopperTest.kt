package karakum.mui

import karakum.mui.adapters.MaterialPopper
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

class MaterialPopperTest {
    @Test
    fun usesTheLocalBaseWithThePublicOmissionAndDivAttributes() {
        val directory = createTempDirectory("material-popper-test-").toFile()
        try {
            val file = directory.resolve("Popper.d.ts").apply { writeText(PUBLIC_POPPER) }
            val result = convertDefinitions(file, preprocess = MaterialPopper(BASE_POPPER)::projectProps)
            val props = result.main

            assertContains(props, "react.dom.html.HTMLAttributes<web.html.HTMLDivElement>")
            assertContains(props, "mui.system.PropsWithSx")
            assertContains(props, "override var sx:")
            assertContains(props, "var component: react.ElementType<*>?")
            assertContains(props, "override var children: react.ReactNode?")
            assertContains(props, "var anchorEl: Any?")
            assertContains(props, "var container: Element?")
            assertContains(props, "var disablePortal: Boolean?")
            assertContains(props, "var keepMounted: Boolean?")
            assertContains(props, "var modifiers: ReadonlyArray<Modifier<*>>?")
            assertContains(props, "var open: Boolean\n")
            assertContains(props, "var placement: popper.core.Placement?")
            assertContains(props, "var popperOptions: popper.core.Options?")
            assertContains(props, "var popperRef: react.Ref<popper.core.Instance>?")
            assertContains(props, "var slots: PopperSlots?")
            assertContains(props, "var slotProps: PopperSlotProps?")
            assertContains(props, "var transition: Boolean?")
            assertContains(props, "var localOnly: Boolean?")
            assertFalse("direction" in props)
            assertFalse("mui.base" in props)
            assertEquals("Popper", runtimeDeclarations(props).single().name)
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun emitsPlainObjectsAndTypedSlotAndRenderCallbacks() {
        val declarations = MaterialPopper(BASE_POPPER).supportingDeclarations()
        assertContains(declarations, "typealias PopperPlacementType = popper.core.Placement")
        for (type in listOf("PopperChildrenProps", "PopperTransitionProps", "PopperSlots", "PopperSlotProps", "PopperOwnerState")) {
            assertContains(declarations, "@JsPlainObject\nexternal interface $type {")
        }
        assertContains(declarations, "val placement: popper.core.Placement")
        assertContains(declarations, "val TransitionProps: PopperTransitionProps?")
        assertContains(declarations, "val `in`: Boolean")
        assertContains(declarations, "val onEnter: ()->Unit")
        assertContains(declarations, "val onExited: ()->Unit")
        assertContains(declarations, "val root: react.ElementType<*>?")
        assertContains(
            declarations,
            "val root: mui.system.SlotComponentProps<react.dom.html.HTMLAttributes<web.html.HTMLDivElement>, PopperOwnerState>?",
        )
        val state = declarations.substringAfter("external interface PopperOwnerState {").substringBefore("\n}")
        assertContains(state, "val open: Boolean")
        assertContains(state, "val disablePortal: Boolean?")
        assertContains(state, "val placement: popper.core.Placement?")
        assertContains(state, "val direction: mui.system.Direction?")
        assertContains(state, "val anchorEl: JsAny?")
        assertContains(state, "val children: JsAny?")
        assertContains(state, "val popperOptions: PopperPartialOptions?")
        assertContains(state, "val TransitionProps: PopperTransitionProps?")
        assertFalse("val container:" in state)
        assertFalse("val keepMounted:" in state)
        assertFalse("val transition:" in state)
        assertContains(declarations, "@JsPlainObject\nexternal interface PopperPartialOptions")
        assertContains(declarations, "val strategy: popper.core.PositioningStrategy?")
        assertContains(declarations, "render: (props: PopperChildrenProps) -> react.ReactNode?")
        assertContains(declarations, "children = unsafeCast(render)")
    }

    @Test
    fun rejectsChangedPublicParentOrDefaultElement() {
        assertFailsWith<IllegalArgumentException> {
            MaterialPopper(BASE_POPPER).projectProps(PUBLIC_POPPER.replace("'direction'", "'children'"))
        }
        assertFailsWith<IllegalArgumentException> {
            MaterialPopper(BASE_POPPER.replace("= 'div'", "= 'span'")).projectProps(PUBLIC_POPPER)
        }
    }
}

private val PUBLIC_POPPER = """
    export interface PopperProps extends Omit<BasePopperProps, 'direction'> {
      component?: React.ElementType | undefined;
      sx?: SxProps<Theme> | undefined;
    }
    declare const Popper: React.ForwardRefExoticComponent<PopperProps & React.RefAttributes<HTMLDivElement>>;
    export default Popper;
""".trimIndent()

private val BASE_POPPER = """
    export interface PopperTransitionProps {
      in: boolean;
      onEnter: () => void;
      onExited: () => void;
    }
    export interface PopperChildrenProps {
      placement: PopperPlacementType;
      TransitionProps?: PopperTransitionProps | undefined;
    }
    export interface PopperOwnProps {
      anchorEl?: null | VirtualElement | HTMLElement | (() => HTMLElement) | (() => VirtualElement) | undefined;
      children?: React.ReactNode | ((props: PopperChildrenProps) => React.ReactNode);
      container?: PortalProps['container'] | undefined;
      direction?: 'ltr' | 'rtl' | undefined;
      disablePortal?: PortalProps['disablePortal'] | undefined;
      keepMounted?: boolean | undefined;
      modifiers?: Options['modifiers'] | undefined;
      open: boolean;
      placement?: PopperPlacementType | undefined;
      popperOptions?: Partial<OptionsGeneric<any>> | undefined;
      popperRef?: React.Ref<Instance> | undefined;
      slotProps?: {
        root?: SlotComponentProps<'div', PopperRootSlotPropsOverrides, PopperOwnerState> | undefined;
      } | undefined;
      slots?: PopperSlots | undefined;
      transition?: boolean | undefined;
      localOnly?: boolean | undefined;
    }
    export interface PopperSlots {
      root?: React.ElementType | undefined;
    }
    export type PopperOwnerState = PopperOwnProps;
    export interface PopperTypeMap<AdditionalProps = {}, RootComponentType extends React.ElementType = 'div'> {
      props: PopperOwnProps & AdditionalProps;
      defaultComponent: RootComponentType;
    }
    export type PopperTooltipOwnProps = Omit<PopperOwnProps, 'container' | 'keepMounted' | 'transition'> & {
      TransitionProps?: PopperTransitionProps | undefined;
    };
""".trimIndent()
