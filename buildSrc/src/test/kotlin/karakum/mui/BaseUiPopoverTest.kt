package karakum.mui

import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class BaseUiPopoverTest {
    @Test
    fun keepsPopoverActionsRefTyped() {
        assertEquals(
            "react.RefObject<PopoverRootActions>",
            kotlinType("React.RefObject<PopoverRootActions | null>", knownTypes = BASE_UI_POPOVER_KNOWN_TYPES),
        )
    }

    @Test
    fun adaptsTriggerPropsIntersectionWithoutDroppingMembers() {
        val source = """
            export type PopoverTriggerProps<Payload = unknown> = NativeButtonProps & BaseUIComponentProps<'button', PopoverTriggerState> & {
              nativeButton?: boolean | undefined;
              handle?: PopoverHandle<Payload> | undefined;
              payload?: Payload | undefined;
              id?: string | undefined;
              openOnHover?: boolean | undefined;
              delay?: number | undefined;
              closeDelay?: number | undefined;
            };
        """.trimIndent()

        val adapted = adaptBaseUiPopoverTrigger(source)

        assertContains(adapted, "export interface PopoverTriggerProps<Payload = unknown> extends NativeButtonProps, BaseUIComponentProps<'button', PopoverTriggerState> {")
        assertContains(adapted, "handle?: PopoverHandle<Payload> | undefined;")
        assertContains(adapted, "payload?: Payload | undefined;")
        assertContains(adapted, "closeDelay?: number | undefined;")
        kotlin.test.assertFalse(adapted.contains("export type PopoverTriggerProps"))
    }

    @Test
    fun rejectsAnUnexpectedTriggerPropsShape() {
        assertFailsWith<IllegalArgumentException> {
            adaptBaseUiPopoverTrigger("export type PopoverTriggerProps = { openOnHover?: boolean; };")
        }
    }

    @Test
    fun resolvesPopoverEventReasonsAndUsesTheNarrowBase() {
        val reasons = """
            export declare const triggerHover: 'trigger-hover';
            export declare const triggerPress: 'trigger-press';
            export declare const escapeKey: 'escape-key';
            export declare const imperativeAction: 'imperative-action';
        """.trimIndent()
        val source = """
            export type PopoverRootChangeEventReason = typeof REASONS.triggerHover | typeof REASONS.triggerPress | typeof REASONS.escapeKey | typeof REASONS.imperativeAction;
        """.trimIndent()

        assertContains(
            resolveBaseUiPopoverReasons(source, reasons),
            "PopoverRootChangeEventReason = 'trigger-hover' | 'trigger-press' | 'escape-key' | 'imperative-action'",
        )
        assertContains(
            adaptBaseUiPopoverChangeEventDetails(
                "export interface PopoverRootChangeEventDetails extends BaseUIChangeEventDetails {",
            ),
            "extends PopoverRootChangeEventBase",
        )
    }
}
