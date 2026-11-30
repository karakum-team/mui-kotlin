package karakum.mui

import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

class BaseUiScrollAreaTest {
    private val source = """
        declare const DEFAULT_POINT: {
          x: number;
          fractionalOffset: number;
        };
        declare const DEFAULT_SIZE: {
          width: number;
        };
        declare const DEFAULT_EDGES: {
          xEnd: boolean;
        };
        declare const DEFAULT_HIDDEN: {
          corner: boolean;
        };
        export type HiddenState = typeof DEFAULT_HIDDEN;
        export type OverflowEdges = typeof DEFAULT_EDGES;
        export type Size = typeof DEFAULT_SIZE;
        export type Coords = typeof DEFAULT_POINT;
        export interface ScrollAreaRootProps {
          overflowEdgeThreshold?: number | Partial<{
            xStart: number;
            anotherEdge: number;
          }> | undefined;
        }
    """.trimIndent()

    @Test
    fun derivesAliasAndPartialMembersFromTheLocalDeclarations() {
        val adapted = adaptScrollAreaRoot(source)
        assertContains(adapted, "export interface Coords {\n  x: number;\n  fractionalOffset: number;")
        assertContains(adapted, "export interface HiddenState {\n  corner: boolean;")
        assertContains(adapted, "export interface OverflowEdges {\n  xEnd: boolean;")
        assertContains(adapted, "export interface Size {\n  width: number;")
        assertContains(adapted, "anotherEdge?: number")
        assertContains(adapted, "overflowEdgeThreshold?: ScrollAreaOverflowEdgeThreshold | undefined;")
        assertFalse("typeof DEFAULT_" in adapted)
    }

    @Test
    fun rejectsAnUnresolvedAliasOrAnIncompatibleEdgeType() {
        assertFailsWith<IllegalArgumentException> {
            adaptScrollAreaRoot(source.replace("typeof DEFAULT_POINT", "typeof DEFAULT_MISSING"))
        }
        assertFailsWith<IllegalArgumentException> {
            adaptScrollAreaRoot(source.replace("anotherEdge: number", "anotherEdge: string"))
        }
    }
}
