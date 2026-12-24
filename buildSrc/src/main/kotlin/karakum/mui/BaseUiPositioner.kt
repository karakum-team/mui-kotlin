package karakum.mui

internal val CHECKED_BASE_UI_POSITIONERS = setOf("TooltipPositioner", "MenuPositioner", "ContextMenuPositioner")

// Tooltip re-declares side with its own default. Toast also replaces anchor with a narrower type.
internal const val BASE_UI_POSITIONER_IMPORT =
    """import type { Side, Align, UseAnchorPositioningSharedParameters } from "../../internals/useAnchorPositioning.js";"""
internal const val BASE_UI_POSITIONER_SIDE = "side?: Side | undefined;"
internal const val BASE_UI_POSITIONER_SIDE_UNION =
    "export type Side = 'top' | 'bottom' | 'left' | 'right' | 'inline-end' | 'inline-start';"

internal val BASE_UI_POSITIONER_INDEXED_TYPES = mapOf(
    "UseAnchorPositioningSharedParameters['side']" to "Side",
    "UseAnchorPositioningSharedParameters['align']" to "Align",
)

internal const val BASE_UI_SHARED_POSITIONING_PARAMETERS = """
    export interface UseAnchorPositioningSharedParameters {
      anchor?: Element | null | VirtualElement | React.RefObject<Element | null> | (() => Element | VirtualElement | null) | undefined;
      positionMethod?: 'absolute' | 'fixed' | undefined;
      $BASE_UI_POSITIONER_SIDE
      sideOffset?: number | OffsetFunction | undefined;
      align?: Align | undefined;
      alignOffset?: number | OffsetFunction | undefined;
      collisionBoundary?: Boundary | undefined;
      collisionPadding?: Padding | undefined;
      sticky?: boolean | undefined;
      arrowPadding?: number | undefined;
      disableAnchorTracking?: boolean | undefined;
      collisionAvoidance?: CollisionAvoidance | undefined;
    }
"""
