# Base UI migration — execution and acceptance log

## Current handoff

All 43 runtime modules are integrated. See the [live plan](../plans/base-ui.md#resume-here)
for the latest acceptance checkpoint and remaining Group 4 type gaps.

## Group 1 acceptance record (2026-10-01)

Scope: groups 1 and 2 of [Base UI plan](../plans/base-ui.md#execution-order-by-predictability).
The user moved the first human review/commit checkpoint to the end of group 1 (Fieldset, Switch,
Checkbox, and the listed diagnostics). Component samples have separate implementation agents and
disjoint ownership; generation, compilation, and acceptance are coordinated centrally. Compilation
and independent review are restored. Stop before group 2.
Integration and full API completion are recorded separately; an unchecked acceptance item has not passed.

**Group 1 status (2026-10-01):** coordinator acceptance and independent review complete; ready for
human review and commit. No autonomous staging or commits; group 2 has not started.

## BUI-001 — Fieldset

- **Status:** integrated, verified, and accepted; awaiting human review and commit with group 1.
- **Baseline:** `a3919d02`, clean working tree at task start.
- **Upstream:** installed `@base-ui/react@1.8.0`; the earlier organizational plan was drafted before
  the separately committed dependency/toolchain updates. Use current installed typings and exports.
- **Implementation/review model:** separate `gpt-6.1-sol` agents, reasoning `xhigh`.
- **Goal:** expose `Fieldset.Root` and `Fieldset.Legend`, their props/state and state-typed helpers,
  and add a browser-verifiable playground sample.
- **Scope:** generator allow-list and any strictly necessary bounded conversion fix; generated
  Fieldset output; playground sample and App wiring; migration status and this acceptance record.
- **Not included:** Switch/Checkbox, dependency upgrades, unrelated generator fixes, or groups 3–5.
- **Expected contract:** Root renders a native fieldset; Legend defaults to a div whose generated id
  labels the fieldset through `aria-labelledby`. Both states expose `disabled: Boolean`.
- **Existing convention:** value-or-callback element props retain their established shared types
  with typed extension helpers. No Fieldset-specific type widening or new exceptions are planned.

### Acceptance checklist

- [x] Root/Legend runtime exports, props, state, inheritance, and helpers match upstream.
- [x] Both parts are mounted; helper calls compile against their own state types.
- [x] Browser verifies accessible group/label linkage, enabled → disabled → enabled behavior,
  native descendant control behavior, keyboard navigation, and render-prop forwarding.
- [x] Library and playground compile with zero errors.
- [x] Clean build succeeds; the candidate generated file list and hashes are reproduced exactly.
- [x] Existing generated declarations are unchanged; any deviation is separately explained.
- [x] Independent review has no unresolved blocker/major findings.
- [x] Coordinator acceptance complete; changes ready for human review and commit.

### Evidence and decisions

- Modern Web Guidance `forms` guide consulted before playground work: visible associated labels,
  accessible grouping, preserved focus behavior, and keyboard verification. Base UI's documented
  div-based Legend with automatic ARIA association remains the runtime contract being tested.
- Initial compile and clean build passed; all 749 generated filenames/content hashes were identical
  across clean regeneration (aggregate SHA-256
  `d454011554e7133d5761afaa15c6e27f3f64bd6a4425581675dc44f3c5fca670`). Existing generated files unchanged.
- Independent Fieldset review and final combined group 1 review: zero findings.
- Browser: edits/actions round-trip; all five native descendant controls disable and ignore activation;
  Tab skips from the outside toggle to the outside ref-check button. Enabling restores the full six-stop
  Tab sequence and visible focus outlines without losing values. Nested disabled state, both Legend
  links, render markers/children, and `FIELDSET` / `DIV` refs match upstream.
- Human commit: pending until the group 1 checkpoint. Switch/Checkbox implementation is included in
  the same batch; group 2 starts only after that checkpoint.

## BUI-002 — Switch

- **Status:** integrated, compiled, browser-verified, and independently reviewed; accepted for handoff.
- **Scope:** allow-list, Root/Thumb declarations and typed helpers, controlled/uncontrolled playground
  use, Field label/description, disabled/read-only state, hidden-input ref and form values.
- **Known limitation:** shared `Omit` member selection (gap 19) and the existing element-props/ref
  conventions remain open. Integration does not close full API fidelity.
- **Implementation:** separate `gpt-6.1-sol` agent, reasoning `xhigh`; coordinator owns shared wiring.
- **Browser:** click/Space and native-label activation round-trip; controlled/uncontrolled switches
  submit `enabled/disabled` and `on/off` respectively. `inputRef` reports the native checkbox and
  expected id/name/checked state. Disabled inputs/roots reject activation and are skipped by Tab;
  read-only roots retain their values and callback status. Root/Thumb state classes/styles/titles and
  automatic accessible names/descriptions are present.
- **Fixes during acceptance:** two ids changed to `ElementId`; local React state variables renamed
  to prevent DSL prop shadowing/render-time state updates. Clean build and browser checks repeated.

## BUI-003 — Checkbox

- **Status:** integrated, compiled, browser-verified, and independently reviewed; accepted for handoff.
- **Scope:** allow-list, Root/Indicator declarations and typed helpers, checked/unchecked/mixed state,
  Field label/description and disabled precedence, render forwarding, and focus ref.
- **Known limitation:** shared `Omit` member selection (gap 19) and the existing element-props/ref
  conventions remain open. CheckboxGroup and its parent/group scenarios belong to group 2.
- **Implementation:** separate `gpt-6.1-sol` agent, reasoning `xhigh`; coordinator owns shared wiring.
- **Browser:** click/Space, label activation, and three-state cycling work. Mixed state is reflected
  in `aria-checked="mixed"`, native input `indeterminate`, indicator mark, and typed-state markers.
  Field disabled state overrides the Root's explicit false, suppresses activation and Tab focus;
  enabling restores interaction. The ref-focus button targets the root; keyboard focus is visible.

## BUI-004 — Diagnostics

- **Status:** implemented, tested, and independently reviewed; accepted for handoff.
- **Scope:** unused hand-written `BASE_UI_STUBS` reporting (gap 16); remove misleading Toast factory/
  hook omission messages while retaining real omission diagnostics (gap 20).
- **Expected effect:** diagnostics only; existing generated public API remains byte-identical.
- **Validation:** all four new diagnostic tests pass. Generation emits one unused `FloatingPortalProps`
  warning, omits both false Toast warnings, and retains real Menu Handle/factory omissions. Existing
  generated declarations, including Toast's namespace, remain byte-identical.

## Group 1 — combined acceptance

- [x] All three modules and all six parts are generated and mounted; inherited state and callback
  types inspected against installed upstream 1.8.0.
- [x] `:mui-kotlin:compileKotlinJs` / `:playground:compileKotlinJs` — zero errors.
- [x] `:buildSrc:test` — 15 tests passed, including four new diagnostics tests.
- [x] `:mui-kotlin:testRuntimeExports` — all 21 tests passed; generation validates 11,171 bindings.
- [x] `:mui-kotlin:clean build` — successful, including the corrected production playground bundle.
- [x] The sorted filename/content-hash aggregate of all 759 generated files matches before/after
  clean regeneration: `a1509d3ad0368ff423566dc15113c9ed0564e6eec9fd31191969bd09e88e1e22`.
  There are 15 new files; all 744 pre-existing generated files are unchanged.
- [x] Fresh `:playground:jsDevelopmentExecutableCompileSync` / `:playground:jsViteDev` browser checks
  on the task's own port 5175. Screenshots inspected for all three samples, including content fitting
  the actual narrow viewport of 500 CSS pixels. NumberField increment/decrement and Toast create/
  component-close smoke checks pass with the new samples still mounted.
- [x] No JS runtime exceptions after the Switch sample correction. The existing render callback-name
  warning and favicon 404 remain. Gradle browser tests have no sources; checks above are interactive.
- [x] Independent combined review has no unresolved findings.
- [x] Coordinator acceptance complete; ready for human review and commit.

### Final independent review (2026-10-01)

Separate `gpt-6.1-sol` / `xhigh` read-only review following `.agents/subagents/mui-code-review.md`: **zero findings**
across all 27 changed paths (staged and unstaged). All new declarations and samples were checked
against installed upstream typings and JS semantics; diagnostics and test results were inspected.
The reviewer independently reproduced the current 759-file fingerprint above and confirmed that
all 744 pre-existing generated files are unchanged. Compilation, clean-regeneration, and browser
results are coordinator evidence, not additional executions by the reviewer. No new undocumented
type losses were found; the known shared limitations below remain open.

Modern Web Guidance influenced visible associated labels, non-color state indicators, preserved
render props/refs, and keyboard focus checks. Integration is complete for these modules; shared
utility-type selection, reason aliases, value-or-callback unions, and polymorphic ref/FC fidelity
remain explicit backlog items. No group 2 implementation has started.

## Documentation relocation and handoff refresh (2026-11-04)

- Moved the canonical plan to `docs/plans/base-ui.md` and this log to `docs/history/base-ui.md`;
  updated repository links, sample references, and the generated stub's documentation through its generator.
- Confirmed `32dc8f4a` is an ancestor of HEAD. Group 1's commit checkpoint is complete; direct exports
  (gap 21) remain the next prerequisite. No group 2 implementation was added in this task.
- `:mui-kotlin:build :playground:compileKotlinJs` and `:mui-kotlin:clean build` succeeded;
  all 21 runtime-export tests passed. All 777 generated filenames/content hashes match across clean
  regeneration. The only generated change from the starting revision is the plan path in `baseui/Stubs.kt`.
- Browser checks were not repeated: changes affect documentation paths and sample reference metadata,
  with no changes to types, components, inheritance, or sample interaction logic.

## Base UI 1.8.0 → 1.9.0 update (2026-11-24)

- Bumped `base-ui-react.version` to `1.9.0` in `gradle.properties`.
- Synchronized `.kotlin-locks/js/package-lock.json` via `kotlinUpgradePackageLock --rerun-tasks`.
- Integrated `filter-dropdown` internal types (`FilterDropdownInput`, `FilterDropdownClear`, `FilterDropdownEmpty`)
  and `menu/filter-provider/MenuFilterProviderOptions` in `BASE_UI_EXTRA_FILES` in `Generator.kt`.
- Added `BaseUIHighlightEventDetails` stub in `baseui/Stubs.kt`.
- Generated 5 new Menu filtering components on the `Menu` namespace object:
  `Menu.FilterProvider`, `Menu.Input`, `Menu.List`, `Menu.Clear`, `Menu.Empty` (25 parts total).
- Updated `MenuSample.kt` with `Menu.FilterProvider`, `Menu.Input`, `Menu.Clear`, `Menu.List`, and `Menu.Empty`,
  and updated covers to 25 parts.
- Verified in Chrome DevTools MCP: `#/baseui/menu` mounted and searchable without errors, and `#/all` smoke run
  (146/146 checks PASS, 0 failures).
- All 21 runtime export tests passed; `./gradlew :mui-kotlin:clean build` completed with 0 errors.

## Group 2 prerequisite: Direct component exports (gap 21) (2026-11-27)

- **Scope:** Generator prerequisite for Group 2 (gap 21). Implemented direct component value generation
  for Base UI modules without a namespace object (`module.namespace == null`).
- **Generator enhancements:**
  - Added `resolveOuterExportRenames`: parses outer re-exports from `index.d.ts` when a module exports
    directly from `./index.parts.js` (e.g. `direction-provider`, preserving `Provider as DirectionProvider`).
  - Added `extractComponentKDoc`: extracts official JSDoc documentation preceding `declare const` or
    `declare function` declarations from upstream definition files.
  - Added `baseUiDirectComponentDeclaration`: generates typed `external val ${part.alias}: react.FC<${part.declaredName}Props>`.
  - Added `baseUiDirectExports`: filters and exposes components whose props exist in `declaredTypes`, logging
    unexposed diagnostics for missing props interfaces.
  - Updated `Generator.kt`: records `bodiesByFile`, groups direct exports by file, attaches `@file:JsModule("@base-ui/react/<module.id>")`
    and `@file:Suppress(...)`, appends the component declarations, and registers them in `RuntimeBindings`.
- **Verification:**
  - Added unit test suite `BaseUiDirectExportsTest.kt` covering outer rename resolution, KDoc extraction,
    direct component declaration formatting, namespace object filtering, unexposed diagnostics, and installed package discovery.
    100% pass via `./gradlew :buildSrc:test`.
  - Re-generation check: with existing 9 modules in `BASE_UI_MODULES`, generated declarations under `mui-kotlin/src/jsMain/kotlin`
    remain byte-for-byte identical (clean working tree).
  - Test verification: tested enabling `separator`, successfully generated `Separator.kt` with `@file:JsModule("@base-ui/react/separator")`
    and `external val Separator: FC<SeparatorProps>`, verified 11182 runtime bindings with Babel parser in `runtime-exports.cjs`,
    and compiled library and playground with 0 errors. Reverted `separator` from allow-list to maintain bounded task scope.
  - Full build: `./gradlew build` completed with 0 errors, all 21 runtime-export tests PASS.

## Group 2 — BUI-005: Separator direct export (2026-11-27)

- **Status:** integrated, compiled, browser-verified, and accepted.
- **Baseline:** clean working tree with Group 2 direct component export prerequisite in place.
- **Scope:** add `"separator"` to `BASE_UI_MODULES` in `Generator.kt`; emit `@file:JsModule("@base-ui/react/separator")` and `external val Separator: FC<SeparatorProps>` with official JSDoc; verify runtime export bindings; create interactive playground sample `SeparatorSample.kt` with horizontal, vertical, and dynamic orientations, state-typed `className`/`style`/`render` helpers, and register route `#/baseui/separator` in `Registry.kt`.
- **Generated declarations:** `Separator.kt` gained `@file:JsModule("@base-ui/react/separator")` and `external val Separator: FC<SeparatorProps>`. Pre-existing `SeparatorProps`, `SeparatorState`, and `Separator.ext.kt` helpers remain intact. All other 758 generated files remain byte-for-byte identical.
- **Verification:**
  - `./gradlew :mui-kotlin:formatDeclarations`: 0 errors; verified 11,182 runtime bindings.
  - `./gradlew :mui-kotlin:clean build`: clean build passed, reproducing `mui-kotlin/src/jsMain/kotlin` byte-for-byte with zero uncommitted drift (`git diff --exit-code`).
  - `./gradlew :buildSrc:test`: all unit tests passed.
  - `./gradlew :mui-kotlin:compileKotlinJs :playground:compileKotlinJs`: 0 errors.
  - Browser verification (Chrome DevTools MCP) on `:playground:jsViteDev` (port 5173):
    - `#/baseui/separator`:
      - All 3/3 checks PASS (`Separator component is loaded`, `Orientation.horizontal is distinct from vertical`, `dynamicOrientation initialized`).
      - Horizontal separator renders `<div role="separator" data-orientation="horizontal" aria-orientation="horizontal" class="bui-separator bui-separator--horizontal">`.
      - Vertical separator renders `<div role="separator" data-orientation="vertical" aria-orientation="vertical" class="bui-separator bui-separator--vertical">`.
      - Interactive toggle button switches dynamic separator between horizontal and vertical, updating `data-orientation`, state-dependent classes and styles, and `StatusLine` (`orientation=vertical toggles=1`).
      - Custom element rendering verified: `render { props, _ -> hr.create { +props } }` renders `<hr role="separator" data-orientation="horizontal" aria-orientation="horizontal" class="bui-separator-hr">`, forwarding accessibility attributes.
    - `#/all`: all 37 samples mounted, settled summary `samples=37 checks=149/149` (all PASS, 0 failures).

## Group 2 — BUI-006: Button direct export (2026-11-27)

- **Status:** integrated, compiled, browser-verified, and accepted.
- **Baseline:** clean working tree with `separator` integrated.
- **Scope:** add `"button"` to `BASE_UI_MODULES` in `Generator.kt`; emit `@file:JsModule("@base-ui/react/button")` and `external val Button: FC<ButtonProps>` with official JSDoc; generate `ButtonProps` (inheriting `NativeButtonProps`, `BaseUiButtonProps`), `ButtonState` (`disabled`), and `Button.ext.kt` (`className`, `style`, `render` helpers); verify runtime export bindings; create interactive playground sample `ButtonSample.kt` with clicks counter, disabled toggle, `focusableWhenDisabled` accessible disabled button check, state-typed `className`/`style` helpers, and custom element rendering via `render` with `nativeButton = false`; register route `#/baseui/button` in `Registry.kt`.
- **Generated declarations:** `Button.kt` and `Button.ext.kt` added under `baseui/`. Pre-existing 759 generated files remain byte-for-byte identical.
- **Verification:**
  - `./gradlew :mui-kotlin:formatDeclarations`: 0 errors; verified 11,183 runtime bindings.
  - `./gradlew :mui-kotlin:clean build`: clean build passed, reproducing `mui-kotlin/src/jsMain/kotlin` byte-for-byte with zero uncommitted drift (`git diff --exit-code`).
  - `./gradlew :buildSrc:test`: all unit tests passed.
  - `./gradlew :mui-kotlin:compileKotlinJs :playground:compileKotlinJs`: 0 errors.
  - Browser verification (Chrome DevTools MCP) on `:playground:jsViteDev` (port 5173):
    - `#/baseui/button`:
      - All 3/3 checks PASS (`Button component is loaded`, `clicks state is non-negative`, `button disabled state is boolean`).
      - Click interaction: clicks increment on primary button.
      - Disabled interaction: primary button disables, sets `disabled` and `data-disabled` attributes, applies `.bui-btn--disabled` class via `state.disabled`.
      - `focusableWhenDisabled`: renders `<button aria-disabled="true" data-disabled="" tabindex="0">` without native `disabled` attribute, remaining keyboard focusable while communicating disabled state.
      - Custom element rendering: `render { props, state -> a.create { +props; href = "#custom-link" } }` with `nativeButton = false` renders `<a role="button" href="#custom-link" class="bui-btn bui-btn--link">` with 0 console warnings or errors.
      - `StatusLine` (`clicks=1 disabled=false focusable=true`) updates reactively.
    - `#/all`: all 38 samples mounted, settled summary `samples=38 checks=152/152` (all PASS, 0 failures).

## Group 2 — BUI-007: CSPProvider direct export (2026-11-27)

- **Status:** integrated, compiled, browser-verified, and accepted.
- **Baseline:** clean working tree with `separator` and `button` integrated.
- **Scope:** add `"csp-provider"` to `BASE_UI_MODULES` in `Generator.kt`; emit `@file:JsModule("@base-ui/react/csp-provider")` and `external val CSPProvider: FC<CSPProviderProps>` with official JSDoc; generate `CSPProviderProps` (`PropsWithChildren`, `nonce`, `disableStyleElements`); verify runtime export bindings; create interactive playground sample `CSPProviderSample.kt` with nonce rotation, disableStyleElements toggle, and child content verification; register route `#/baseui/csp-provider` in `Registry.kt`.
- **Generated declarations:** `CSPProvider.kt` added under `baseui/`. Pre-existing 761 generated files remain byte-for-byte identical.
- **Verification:**
  - `./gradlew :mui-kotlin:formatDeclarations`: 0 errors; verified 11,184 runtime bindings.
  - `./gradlew :mui-kotlin:clean build`: clean build passed, reproducing `mui-kotlin/src/jsMain/kotlin` byte-for-byte with zero uncommitted drift (`git diff --exit-code`).
  - `./gradlew :buildSrc:test`: all unit tests passed.
  - `./gradlew :mui-kotlin:compileKotlinJs :playground:compileKotlinJs`: 0 errors.
  - Browser verification (Chrome DevTools MCP) on `:playground:jsViteDev` (port 5173):
    - `#/baseui/csp-provider`:
      - All 3/3 checks PASS (`CSPProvider component is loaded`, `nonce state is non-empty`, `disableStyleElements is boolean`).
      - Nonce rotation interaction: clicking "Rotate nonce" updates active nonce in `StatusLine` (`nonce=csp-nonce-2`).
      - Disable style elements toggle: clicking button updates `disableStyleElements` in `StatusLine` (`disableStyleElements=true`).
      - Provider wraps child content seamlessly without errors.
    - `#/all`: all 39 samples mounted, settled summary `samples=39 checks=155/155` (all PASS, 0 failures).

## Group 2 — BUI-008: CheckboxGroup direct export (2026-11-27)

- **Status:** integrated, compiled, browser-verified, and accepted.
- **Baseline:** clean working tree with `separator`, `button`, and `csp-provider` integrated.
- **Scope:** add `"checkbox-group"` to `BASE_UI_MODULES` in `Generator.kt`; emit `@file:JsModule("@base-ui/react/checkbox-group")` and `external val CheckboxGroup: FC<CheckboxGroupProps>` with official JSDoc; generate `CheckboxGroupProps` (inheriting `BaseUiDivProps`, with `value`, `defaultValue`, `onValueChange`, `allValues`, `disabled`), `CheckboxGroupState` (`FieldRootState`, `disabled`), and `CheckboxGroup.ext.kt` (`className`, `style`, `render` helpers); verify runtime export bindings; create interactive playground sample `CheckboxGroupSample.kt` with parent/child checkboxes, automatic indeterminate state, group-level disabled state, and select/clear controls; register route `#/baseui/checkbox-group` in `Registry.kt`.
- **Generated declarations:** `CheckboxGroup.kt` and `CheckboxGroup.ext.kt` added under `baseui/`. Pre-existing 762 generated files remain byte-for-byte identical.
- **Verification:**
  - `./gradlew :mui-kotlin:formatDeclarations`: 0 errors; verified 11,185 runtime bindings.
  - `./gradlew :mui-kotlin:clean build`: clean build passed, reproducing `mui-kotlin/src/jsMain/kotlin` byte-for-byte with zero uncommitted drift (`git diff --exit-code`).
  - `./gradlew :buildSrc:test`: all unit tests passed.
  - `./gradlew :mui-kotlin:compileKotlinJs :playground:compileKotlinJs`: 0 errors.
  - Browser verification (Chrome DevTools MCP) on `:playground:jsViteDev` (port 5173):
    - `#/baseui/checkbox-group`:
      - All 3/3 checks PASS (`CheckboxGroup component is loaded`, `selected count is non-negative`, `group disabled is boolean`).
      - Initial state: 1 fruit selected (`apple`), parent checkbox displays minus indicator (`aria-checked="mixed"`).
      - "Select all" interaction: all 3 fruits selected, parent checkbox updates to checkmark (`aria-checked="true"`, `data-checked=""`), `StatusLine` shows `selected=apple,banana,orange count=3`.
      - "Clear all" interaction: all fruits deselected, parent checkbox displays unchecked (`aria-checked="false"`).
      - "Toggle group disabled" interaction: sets `data-disabled` on both `CheckboxGroup` and child checkboxes.
    - `#/all`: all 40 samples mounted, settled summary `samples=40 checks=158/158` (all PASS, 0 failures).

## Group 2 — BUI-009: Menubar direct export (2026-11-27)

- **Status:** integrated, compiled, browser-verified, and accepted.
- **Baseline:** clean working tree with `separator`, `button`, `csp-provider`, and `checkbox-group` integrated.
- **Scope:** add `"menubar"` to `BASE_UI_MODULES` in `Generator.kt`; emit `@file:JsModule("@base-ui/react/menubar")` and `external val Menubar: FC<MenubarProps>` with official JSDoc; generate `MenubarProps` (inheriting `BaseUiDivProps`, with `disabled`, `modal`, `loopFocus`, `orientation`), `MenubarState` (`orientation`, `modal`, `hasSubmenuOpen`), and `Menubar.ext.kt` (`className`, `style`, `render` helpers); verify runtime export bindings; create interactive playground sample `MenubarSample.kt` coordinating File and Edit dropdown menus, menu item actions, and menubar-level disabled state; register route `#/baseui/menubar` in `Registry.kt`.
- **Generated declarations:** `Menubar.kt` and `Menubar.ext.kt` added under `baseui/`. Pre-existing 764 generated files remain byte-for-byte identical.
- **Verification:**
  - `./gradlew :mui-kotlin:formatDeclarations`: 0 errors; verified 11,186 runtime bindings.
  - `./gradlew :mui-kotlin:clean build`: clean build passed, reproducing `mui-kotlin/src/jsMain/kotlin` byte-for-byte with zero uncommitted drift (`git diff --exit-code`).
  - `./gradlew :buildSrc:test`: all unit tests passed.
  - `./gradlew :mui-kotlin:compileKotlinJs :playground:compileKotlinJs`: 0 errors.
  - Browser verification (Chrome DevTools MCP) on `:playground:jsViteDev` (port 5173):
    - `#/baseui/menubar`:
      - All 3/3 checks PASS (`Menubar component is loaded`, `lastAction state is non-empty`, `menubar disabled is boolean`).
      - Menubar mounts with `role="menubar"`, `aria-orientation="horizontal"`.
      - File menu opens on trigger click, displaying "New File" and "Open File".
      - Clicking "New File" updates `StatusLine` (`lastAction=New File disabled=false`).
      - "Disable Menubar" sets `data-disabled` on triggers and disables menu interactions.
    - `#/all`: all 41 samples mounted, settled summary `samples=41 checks=161/161` (all PASS, 0 failures).

## Group 2 — Gap 5 follow-up & Gap 8: Simple named aliases & literal unions (2026-11-27)

- **Status:** implemented, compiled, browser-verified, and accepted.
- **Baseline:** clean working tree with all five direct component export modules (`separator`, `button`, `csp-provider`, `checkbox-group`, and `menubar`) integrated.
- **Scope:**
  - In `BaseUi.kt`, implement `harvestBaseUiExportedTypes` to scan all active `.d.ts` files for top-level `export type` definitions and string-literal unions (`MenuRootOrientation`, `InputMode`, etc.), seeding them into `baseUiKnownTypes` in `Generator.kt`.
  - In `UnionFinder.kt`, add Base UI literal union properties (`instant`, `thumbAlignment`, `thumbCollisionBehavior`, `positionMethod`, `priority`) to `UNION_PROPERTIES` and capitalize property prefixes for hook/utility containers.
  - In `adaptBaseUiContent`, introduce `ToastRootSwipeDirection` and map `useToastManager` `transitionStatus` to `TransitionStatus`.
  - Completely eliminate `import mui.system.Union` from `package baseui`.
  - Update `SliderSample.kt` in playground to use typed `SliderRootThumbCollisionBehavior.swap`.
- **Generated declarations:**
  - `MenuRoot.kt` & `Menubar.kt`: `orientation` typed as `MenuRootOrientation?` (and `MenubarState.orientation` as `MenuRootOrientation`).
  - `MenuPopup.kt` & `MenuViewport.kt`: `instant` typed as `MenuPopupInstant` / `MenuViewportInstant`.
  - `SliderRoot.kt`: `thumbAlignment` typed as `SliderRootThumbAlignment?` and `thumbCollisionBehavior` as `SliderRootThumbCollisionBehavior?`.
  - `useAnchorPositioning.kt`: `positionMethod` typed as `UseAnchorPositioningPositionMethod?`.
  - `useToastManager.kt`: `priority` typed as `UseToastManagerPriority?` and `transitionStatus` typed as `TransitionStatus?`.
  - `ToastRoot.kt`: `swipeDirection` typed as `ToastRootSwipeDirection` in state and `ToastRootSwipeDirection | ReadonlyArray<ToastRootSwipeDirection>` in props.
  - Zero imports of `mui.system.Union` remain in `package baseui`.
- **Verification:**
  - `./gradlew :mui-kotlin:formatDeclarations`: 0 errors; verified 11,186 runtime bindings.
  - `./gradlew :mui-kotlin:clean build`: clean build passed, reproducing `mui-kotlin/src/jsMain/kotlin` byte-for-byte with zero uncommitted drift (`git diff --exit-code`).
  - `./gradlew :buildSrc:test`: all unit tests passed.
  - `./gradlew :mui-kotlin:compileKotlinJs :playground:compileKotlinJs`: 0 errors.
  - `./gradlew build`: full build successful.
  - Browser verification (Chrome DevTools MCP) on `:playground:jsViteDev` (port 5173):
    - `#/baseui/slider`: interactive slider with `thumbCollisionBehavior = SliderRootThumbCollisionBehavior.swap` verified working.
    - `#/all`: all 41 samples mounted, settled summary `samples=41 checks=161/161` (all PASS, 0 failures).

## Group 2 — BUI-010: Avatar namespace & ImageLoadingStatus (2026-11-27)

- **Status:** integrated, compiled, browser-verified, and accepted.
- **Baseline:** clean working tree with Gap 5 follow-up and Gap 8 resolved.
- **Scope:** add `"avatar"` to `BASE_UI_MODULES` in `Generator.kt`; emit namespace `external object Avatar` (`Root`, `Image`, `Fallback`); verify `ImageLoadingStatus` (`idle`, `loading`, `loaded`, `error`) is strongly typed in `AvatarRootState` and `AvatarImageProps.onLoadingStatusChange`; create interactive playground sample `AvatarSample.kt` with dynamic image loading status, fallback rendering on error, and standalone fallback; register route `#/baseui/avatar` in `Registry.kt`.
- **Generated declarations:** `Avatar.kt`, `AvatarRoot.kt`, `AvatarImage.kt`, `AvatarFallback.kt`, and their `.ext.kt` files added under `baseui/`. Pre-existing 773 generated files remain byte-for-byte identical.
- **Verification:**
  - `./gradlew :mui-kotlin:formatDeclarations`: 0 errors; verified 11,187 runtime bindings.
  - `./gradlew :mui-kotlin:clean build`: clean build passed, reproducing `mui-kotlin/src/jsMain/kotlin` byte-for-byte with zero uncommitted drift (`git diff --exit-code`).
  - `./gradlew :buildSrc:test`: all unit tests passed.
  - `./gradlew :mui-kotlin:compileKotlinJs :playground:compileKotlinJs`: 0 errors.
  - Browser verification (Chrome DevTools MCP) on `:playground:jsViteDev` (port 5173):
    - `#/baseui/avatar`:
      - All 5/5 checks PASS (`Avatar namespace is loaded`, `Avatar.Root is loaded`, `Avatar.Image is loaded`, `Avatar.Fallback is loaded`, `ImageLoadingStatus values are distinct`).
      - Valid image loads synchronously: status updates to `loaded`, `Avatar.Image` renders, fallback is hidden.
      - Broken image simulation: clicking button switches to broken image, status transitions to `error`, `Avatar.Fallback` renders fallback initials ("JD").
      - Restore valid image: status returns to `loaded`, image displays again.
      - Standalone Fallback-only Avatar: renders initials ("AB") directly without Image component.
    - `#/all`: all 42 samples mounted, settled summary `samples=42 checks=166/166` (all PASS, 0 failures).

## Group 2 — BUI-011: Tabs namespace & ActivationDirection (2026-11-27)

- **Status:** integrated, compiled, browser-verified, and accepted.
- **Baseline:** clean working tree with `avatar` integrated.
- **Scope:** add `"tabs"` to `BASE_UI_MODULES` in `Generator.kt`; emit namespace `external object Tabs` (`Root`, `List`, `Tab`, `Panel`, `Indicator`); verify `TabsRootOrientation` resolves to `Orientation` in `TabsRootProps` / `TabsRootState` / `TabsTabState` and `TabsTabActivationDirection` (`left`, `right`, `up`, `down`, `none`) is strongly typed in `TabsRootState` and `TabsTabState`; create interactive playground sample `TabsSample.kt` with tab switching, moving indicator, horizontal and vertical orientation, and disabled tab handling; register route `#/baseui/tabs` in `Registry.kt`.
- **Generated declarations:** `Tabs.kt`, `TabsRoot.kt`, `TabsList.kt`, `TabsTab.kt`, `TabsPanel.kt`, `TabsIndicator.kt`, and their `.ext.kt` files added under `baseui/`. Pre-existing 780 generated files remain byte-for-byte identical.
- **Verification:**
  - `./gradlew :mui-kotlin:formatDeclarations`: 0 errors; verified 11,188 runtime bindings.
  - `./gradlew :mui-kotlin:clean build`: clean build passed, reproducing `mui-kotlin/src/jsMain/kotlin` byte-for-byte with zero uncommitted drift (`git diff --exit-code`).
  - `./gradlew :buildSrc:test`: all unit tests passed.
  - `./gradlew :mui-kotlin:compileKotlinJs :playground:compileKotlinJs`: 0 errors.
  - Browser verification (Chrome DevTools MCP) on `:playground:jsViteDev` (port 5173):
    - `#/baseui/tabs`:
      - All 6/6 checks PASS (`Tabs namespace is loaded`, `Tabs.Root is loaded`, `Tabs.List is loaded`, `Tabs.Tab is loaded`, `Tabs.Panel is loaded`, `TabsTabActivationDirection values distinct`).
      - Tab switching interaction: clicking "Details" tab selects it, updates `StatusLine` (`activeTab=details`), and displays "Details" panel.
      - Orientation toggle: clicking "Toggle orientation" switches layout to vertical, updating `Tabs.Root` and `Tabs.List` classes and `StatusLine` (`orientation=vertical`).
      - Disabled tab: "Disable Settings Tab" sets `data-disabled` and `aria-disabled="true"` on Settings tab, preventing interaction.
      - `Tabs.Indicator` renders and follows active tab.
    - `#/all`: all 43 samples mounted, settled summary `samples=43 checks=172/172` (all PASS, 0 failures).

## Group 2 — BUI-012: Collapsible namespace & Panel (2026-11-27)

- **Status:** integrated, compiled, browser-verified, and accepted.
- **Baseline:** clean working tree with `tabs` integrated.
- **Scope:** add `"collapsible"` to `BASE_UI_MODULES` in `Generator.kt`; emit namespace `external object Collapsible` (`Root`, `Trigger`, `Panel`); generate `CollapsibleTriggerProps`, `CollapsibleTriggerState`, `CollapsiblePanelProps`, `CollapsiblePanelState` (`transitionStatus`), and their `.ext.kt` helpers; remove redundant `CollapsibleRoot.d.ts` from `BASE_UI_EXTRA_FILES` (retaining `useCollapsibleRoot.d.ts`); create interactive playground sample `CollapsibleSample.kt` covering interactive panel expansion/collapse, animated transition state, and disabled state; register route `#/baseui/collapsible` in `Registry.kt`.
- **Generated declarations:** `Collapsible.kt`, `CollapsibleTrigger.kt`, `CollapsiblePanel.kt`, and their `.ext.kt` files added under `baseui/`. Pre-existing `CollapsibleRoot.kt` and 785 generated files remain byte-for-byte identical.
- **Verification:**
  - `./gradlew :mui-kotlin:formatDeclarations`: 0 errors; verified 11,189 runtime bindings.
  - `./gradlew :mui-kotlin:clean build`: clean build passed, reproducing `mui-kotlin/src/jsMain/kotlin` byte-for-byte with zero uncommitted drift (`git diff --exit-code`).
  - `./gradlew :buildSrc:test`: all unit tests passed.
  - `./gradlew :mui-kotlin:compileKotlinJs :playground:compileKotlinJs`: 0 errors.
  - Browser verification (Chrome DevTools MCP) on `:playground:jsViteDev` (port 5173):
    - `#/baseui/collapsible`:
      - All 5/5 checks PASS (`Collapsible namespace is loaded`, `Collapsible.Root is loaded`, `Collapsible.Trigger is loaded`, `Collapsible.Panel is loaded`, `open state is boolean`).
      - Panel expansion: clicking trigger button expands panel, updates trigger text to "Collapse content ▲", and renders content smoothly.
      - Disabled interaction: "Disable Collapsible" disables root and trigger (`data-disabled`, `aria-disabled="true"`).
    - `#/all`: all 44 samples mounted, settled summary `samples=44 checks=177/177` (all PASS, 0 failures).

## Group 2 — Gap 6 (bounded part): Cross-module two-level namespace references (2026-11-27)

- **Status:** implemented, tested, verified on clean build, and accepted.
- **Baseline:** clean working tree with `collapsible` (BUI-012) integrated.
- **Scope:** resolve two-level cross-module references such as `Field.Control.Props`, `Field.Control.ChangeEventDetails`, `Field.Control.ChangeEventReason`, and `Menu.Root.Props` in `buildBaseUiAliases` by accepting `modules: Iterable<BaseUiModule>` and deriving `$namespace.${part.alias}.$member` mappings from the per-part aliases collected from `export declare namespace ...`. Keep bare identifiers (e.g. `Field.Control`, `Accordion.Root`) un-aliased to prevent accidental replacement in JSDoc comments and code snippets.
- **Implementation:**
  - `buildSrc/src/main/kotlin/karakum/mui/BaseUi.kt`: added `modules: Iterable<BaseUiModule> = emptyList()` to `buildBaseUiAliases`; populated `$namespace.${part.alias}.$member` -> `target` for every member discovered on `${part.declaredName}.`.
  - `buildSrc/src/main/kotlin/karakum/mui/Generator.kt`: passed `modules` to `buildBaseUiAliases(files, modules)`.
  - `buildSrc/src/test/kotlin/karakum/mui/BaseUiAliasesTest.kt`: unit test verifying resolution of two-level cross-module namespace aliases (`Field.Control.Props`, `Field.Control.ChangeEventDetails`, etc.) while ensuring bare identifiers are untouched.
- **Verification:**
  - `./gradlew :buildSrc:test`: 100% tests passed.
  - `./gradlew :mui-kotlin:formatDeclarations`: 0 errors; verified 11,189 runtime bindings.
  - `./gradlew :mui-kotlin:clean build`: clean build passed, reproducing existing 785 generated files byte-for-byte with zero uncommitted drift (`git diff --exit-code`).
  - `./gradlew build`: full build successful.

## Group 2 — BUI-013: Input direct component export & Field.Control integration (2026-11-28)

- **Status:** integrated, compiled, browser-verified, and accepted.
- **Baseline:** clean working tree with Gap 6 bounded part implemented.
- **Scope:** add `"input"` to `BASE_UI_MODULES` in `Generator.kt`; emit direct component export `external val Input: FC<InputProps>` with `@file:JsModule("@base-ui/react/input")`; resolve cross-module references `Field.Control.Props['defaultValue']` and `Field.Control.ChangeEventDetails`; inherit `InputState : FieldControlState` and emit `InputChangeEventDetails : FieldControlChangeEventDetails`; create interactive playground sample `InputSample.kt` with standalone controlled input, Field.Root integration with Field.Label, and disabled toggle; register route `#/baseui/input` in `Registry.kt`.
- **Generated declarations:** `Input.kt` and `Input.ext.kt` added under `baseui/`. Pre-existing 785 generated files remain byte-for-byte identical.
- **Verification:**
  - `./gradlew :mui-kotlin:formatDeclarations`: 0 errors; verified 11,190 runtime bindings.
  - `./gradlew :mui-kotlin:clean build`: clean build passed, reproducing `mui-kotlin/src/jsMain/kotlin` byte-for-byte with zero uncommitted drift (`git diff --exit-code`).
  - `./gradlew :buildSrc:test`: all unit tests passed.
  - `./gradlew :mui-kotlin:compileKotlinJs :playground:compileKotlinJs`: 0 errors.
  - Browser verification (Chrome DevTools MCP) on `:playground:jsViteDev` (port 5173):
    - `#/baseui/input`:
      - All 2/2 checks PASS (`Input component is loaded`, `Input direct component export exists`).
      - Controlled input: typing "Hello Base UI Input" fires `onValueChange`, updates `StatusLine` (`value=Hello Base UI Input hasEventDetails=true`).
      - Integration with `Field.Root`: renders with `Field.Label` and `Field.Description` with pre-filled default value `defaultValue="alex"`.
      - Disabled interaction: "Disable Input" sets `data-disabled` and disables input element.
    - `#/all`: all 45 samples mounted, settled summary `samples=45 checks=179/179` (all PASS, 0 failures).

## Group 2 — BUI-014: Toolbar namespace & Separator reuse (2026-11-28)

- **Status:** integrated, compiled, browser-verified, and accepted.
- **Baseline:** clean working tree with `input` (BUI-013) integrated.
- **Scope:** add `"toolbar"` to `BASE_UI_MODULES` in `Generator.kt`; emit namespace `external object Toolbar` (`Root`, `Button`, `Input`, `Link`, `Group`, `Separator`); verify `ToolbarSeparatorProps` extends `SeparatorProps` and `ToolbarSeparatorState` extends `SeparatorState`; verify `ToolbarRootProps.orientation: Orientation?` and `ToolbarRootState.orientation: Orientation`; create interactive playground sample `ToolbarSample.kt` with buttons, input, link, separators, orientation toggle, and disabled state; register route `#/baseui/toolbar` in `Registry.kt`.
- **Generated declarations:** `Toolbar.kt`, `ToolbarRoot.kt`, `ToolbarButton.kt`, `ToolbarInput.kt`, `ToolbarLink.kt`, `ToolbarGroup.kt`, `ToolbarSeparator.kt`, and `.ext.kt` files added under `baseui/`. Pre-existing 787 generated files remain byte-for-byte identical.
- **Verification:**
  - `./gradlew :mui-kotlin:formatDeclarations`: 0 errors; verified 11,191 runtime bindings.
  - `./gradlew :mui-kotlin:clean build`: clean build passed, reproducing `mui-kotlin/src/jsMain/kotlin` byte-for-byte with zero uncommitted drift (`git diff --exit-code`).
  - `./gradlew :buildSrc:test`: all unit tests passed.
  - `./gradlew :mui-kotlin:compileKotlinJs :playground:compileKotlinJs`: 0 errors.
  - Browser verification (Chrome DevTools MCP) on `:playground:jsViteDev` (port 5173):
    - `#/baseui/toolbar`:
      - All 6/6 checks PASS (`Toolbar namespace is loaded`, `Toolbar.Root is loaded`, `Toolbar.Button is loaded`, `Toolbar.Input is loaded`, `Toolbar.Link is loaded`, `Toolbar.Separator is loaded`).
      - Button interaction: clicking "Bold" updates action state (`activeAction=bold`).
      - Orientation toggle: clicking "Toggle orientation" switches layout to vertical, updating `bui-toolbar-root--vertical` and `StatusLine` (`orientation=vertical`).
      - Disabled interaction: "Disable Toolbar" propagates disabled state across toolbar items (`data-disabled`, `aria-disabled="true"`).
      - Separators render properly in both horizontal and vertical modes.
    - `#/all`: all 46 samples mounted, settled summary `samples=46 checks=185/185` (all PASS, 0 failures).

## Group 2 — Gap 17: Typed formatting callbacks (2026-11-29)

- **Status:** implemented, compiled, independently reviewed with zero findings, and browser-verified.
- **Upstream:** installed `@base-ui/react@1.9.0`. `Slider.Value.children` receives readonly string and
  number arrays; `Meter.Value.children` receives a string and number; `Progress.Value.children` receives
  nullable string and number values. All three callback arms return `ReactNode` and are optional/nullable.
- **Implementation:** `baseUiFormattingChildrenHelper` emits per-part extension functions for
  `SliderValueProps.children`, `MeterValueProps.children`, and `ProgressValueProps.children`, with
  `ReadonlyArray<String>` / `ReadonlyArray<Double>`, scalar `String` / `Double`, and nullable scalar
  `String?` / `Double?` signatures. Generation is wired alongside the existing Base UI extension helpers.
  `SliderSample.kt` now calls both formatters as `children { formatted, values -> ... }`, proving the
  callback parameters infer at call sites. Its string results use the Kotlin React wrapper's
  `ReactNode(...)` constructor.
- **Verification:** `:buildSrc:test` passed; `:mui-kotlin:clean build :mui-kotlin:compileKotlinJs
  :playground:compileKotlinJs` passed with 11,191 runtime bindings. Two clean generations produced the
  same aggregate SHA-256 for the generated Kotlin tree (`0fdfd42e9f49f57188e7bc6ccd935f54c786b5a773c9dff2f8fa425cab8a4860`);
  only `SliderValue.ext.kt` changed in that tree. `:playground:jsDevelopmentExecutableCompileSync` passed.
- **Browser verification (Chrome, 2026-11-29):** `#/baseui/slider` rendered both formatted value
  strings (`40 of 100 (raw 40)` and `20 – 70`); pressing Right on the slider changed the value to 45,
  rendered `45 of 100 (raw 45)`, and updated the callback status to
  `volume=45 change=input-change@0 commit=input-change range=-`. On `#/all`, all 46 samples mounted
  and the settled summary reported `samples=46 checks=185/185` (all PASS).

## Group 2 — BUI-015: Meter namespace (2026-11-29)

- **Status:** integrated, compiled, browser-verified, independently reviewed with zero findings, and accepted.
- **Baseline:** clean working tree with Gap 17 typed formatting callback helpers integrated.
- **Scope:** add `"meter"` to `BASE_UI_MODULES`; generate the five-part `Meter` namespace and typed
  formatting helper; make `MeterRootProps.value` and the numeric argument of
  `getAriaValueText` fractional-safe (`Double`); add and register `MeterSample.kt`.
- **Generated declarations:** 11 generated files (`Meter.kt`, props/state declarations and helpers for
  Root, Track, Indicator, Value, and Label) under `baseui/`. New files come from the generator; they
  are not hand-edited.
- **Verification:**
    - `./gradlew :buildSrc:test` passed, including `BaseUiMeterRootNumericTypesTest`, which verifies
      Meter's numeric mapping while leaving unrelated `number` props as `Number`.
    - `./gradlew :mui-kotlin:clean build :mui-kotlin:compileKotlinJs :playground:compileKotlinJs` and
      `./gradlew :playground:jsDevelopmentExecutableCompileSync` passed; generation resolved 11,192
      runtime bindings and formatted 850 Kotlin declaration files.
    - A second `:mui-kotlin:generateDeclarations :mui-kotlin:formatDeclarations` passed. The aggregate
      SHA-256 of `mui-kotlin/src/jsMain/kotlin` was identical before and after regeneration:
      `75395c52d2263bc0de59a21604417a161d8affa461b934c00e2de1f23640d0bf`.
    - `git diff --check` passed.
- **Browser verification (Chrome, 2026-11-29):**
    - `#/baseui/meter`: all 7/7 checks PASS. The meter exposes the accessible name `Storage used`,
      numeric range 0–100, and `aria-valuetext` `42.5 of 100`; clicking Increase updates the value to
      52.5 and the accessible text to `52.5 of 100`.
    - `#/all`: all 47 samples mounted and the settled summary reported `samples=47 checks=192/192`
      (all PASS).
- **Independent review:** read-only review of the complete working-tree diff found zero findings.
  The reviewer confirmed the adapter matches upstream 1.9.0, leaves unrelated `number` mappings
  unchanged, and all 11 generated files have the required header and expected declarations.

## Group 2 — BUI-016: Progress namespace (2026-11-29)

- **Status:** integrated, compiled, browser-verified, and independently reviewed with zero findings.
- **Upstream:** installed `@base-ui/react@1.9.0` exports all five Progress parts and `ProgressStatus`.
  `ProgressRootProps.value` and the numeric argument to `getAriaValueText` are nullable upstream.
- **Scope:** add `progress` to `BASE_UI_MODULES`; map nullable Progress numeric values to `Double?`
  with a scoped adapter; emit the typed `Progress.Value.children` helper; add and register
  `ProgressSample.kt`.
- **Generated declarations:** 11 generated files (`Progress.kt`, props/state declarations and helpers
  for Root, Track, Indicator, Value, and Label). Generation owns these files; none were hand-edited.
- **Verification:**
    - `./gradlew :buildSrc:test` passed, including `BaseUiProgressRootNumericTypesTest`, which checks
      nullable `Double?` mapping, leaves unrelated `number` properties as `Number`, and fails if the
      expected upstream declaration shape changes.
    - `./gradlew :mui-kotlin:clean build :mui-kotlin:compileKotlinJs :playground:compileKotlinJs`
      and `./gradlew :playground:jsDevelopmentExecutableCompileSync` passed. Generation resolved
      11,193 runtime bindings and formatted 861 generated Kotlin files.
    - A second `:mui-kotlin:generateDeclarations :mui-kotlin:formatDeclarations` passed. The
      aggregate SHA-256 of `mui-kotlin/src/jsMain/kotlin` was unchanged before and after regeneration:
      `6dd3fbdc2bf0e7171937c535cbe8e2cfb34d6c8fb356f77c13326757ad5da154`.
    - `git diff --check` passed after updating the plan and acceptance log.
- **Browser verification (Chrome, 2026-11-29):**
    - `#/baseui/progress`: all 11/11 checks PASS. The sample verified indeterminate (`value=null`),
      fractional progress (`37.5`), and complete (`100`) states, accessible value text, and button-driven
      transitions between all three statuses.
    - `#/all`: all 48 samples mounted and the settled summary reported `samples=48 checks=203/203`
      (all PASS).
    - The browser console also showed an existing missing `favicon.ico` (404) and a Base UI render
      warning from `SliderSample`. A direct DOM expression was not evaluated because Chrome DevTools
      showed its self-XSS paste warning; it was not bypassed.
- **Independent review:** read-only review of the complete working-tree diff found zero findings.
  The reviewer confirmed that the adapter is scoped to the upstream `ProgressRootProps` shape, keeps
  nullable values as `Double?`, preserves unrelated numeric types, and emits all 11 generated files
  with the expected namespace, five parts, props/state, and typed nullable formatter helper.

## BUI-017 — ScrollArea (2026-11-30)

Based on `850cef30` with `@base-ui/react` 1.9.0. The `ScrollArea` namespace exposes
`Root`, `Viewport`, `Content`, `Scrollbar`, `Thumb`, and `Corner`.

- The public entry point re-exports four types from `root/ScrollAreaRoot.d.ts`. The generator reads
  the fields of each local `DEFAULT_*` declaration to emit `HiddenState`, `OverflowEdges`, `Size`,
  and `Coords` as plain objects. The constants and React context remain internal to the JS module.
- `ScrollAreaRootProps.overflowEdgeThreshold` accepts an optional typed union. Its factories preserve
  the JS number or partial per-edge object. Coordinates, dimensions and pixel thresholds use `Double`.
  The scroll-area mappings apply only to its part files. CSS-variable and data-attribute exports
  remain in the shared [Group 2 backlog](../plans/base-ui.md#group-2--done-bounded-fixes-and-repeatable-batches).
- All 26 generator tests passed, including fixtures for renamed or added fields, an unresolved
  constant and an incompatible edge type. A clean `:mui-kotlin:clean build` compiled the library
  and playground and passed runtime-export verification. All 875 generated files matched the
  pre-clean SHA-256 manifest. Of the 861 files at the baseline, 846 were identical and 15 changed
  only the shared namespace KDoc. The module adds 14 files.
- In Chrome, `#/baseui/scroll-area` mounted and passed 3/3 checks. A scalar threshold of 24 kept
  edge attributes off at 23 and 24 px and turned them on at 25 px, from both ends of each axis.
  Switching at (20, 20) to `xStart = 12`, `yStart = 40` turned on only the horizontal start edge.
  Omitted end thresholds cleared at the end of the scroll range. The typed callback and visible
  border colors matched the DOM attributes throughout. Arrow Down moved the focused viewport 40 px
  and advanced the vertical thumb.
- `#/all` mounted 49 samples. The settled console summary and DOM both reported 200/200 checks,
  with zero failing checks. Chrome also reported the playground's missing favicon (HTTP 404)
  and the existing Slider render-callback naming warning.
- Independent read-only review of the generator, emitted types, sample and verification record
  finished with zero findings. The next Group 2 module is `otp-field`.

### Recovery on `20c2c489` (2026-11-30)

Restored the generator, tests and sample from the pre-rebase shelf and registered the sample in
the current playground. All 14 regenerated ScrollArea files matched the SHA-256 manifest from
the original acceptance. The five files that differed from that manifest were the Meter and
Progress root types and the Slider, Meter and Progress value helpers. Each matched `20c2c489`
byte for byte.

The clean build compiled the library and playground. All 30 generator tests and 21 runtime-export
tests passed, and the two generations produced identical sets of 875 files. In Chrome, ScrollArea
passed 3/3 checks and reproduced all 16 threshold observations with both scroll axes. The settled
`#/all` summary and DOM reported 49 samples and 206/206 checks, including Meter (7/7) and Progress
(11/11). Independent review found no regressions from the rebase.

## Migration status check on `b87171e9` (2026-11-30)

- Compared the installed 1.9.0 package exports, `BASE_UI_MODULES`, generated `@file:JsModule`
  bindings and registered playground samples. All 22 enabled module subpaths have a binding
  and their own route. Of the 43 public runtime modules, 7 remain in Group 2, 8 in Group 3
  and 6 in Group 4. The public `types` subpath contains only types.
- Updated the module inventory, including all 25 Menu components. Confirmed the gap 5 alias
  follow-up and the component-export portion of gap 21 in generated Kotlin. Combobox and
  Autocomplete now declare distinct Separator parts, superseding the gap 13 prerequisite.
- Confirmed the next integration against the 1.9.0 OTPField part index, root props and local
  validation type. Recorded the legacy runtime-hook sample and transition fixture alongside
  the Slider sample and the four Material references in the retirement checklist.
- The initial local npm installation was 1.8.0. Gradle installed the locked 1.9.0 package during
  `:mui-kotlin:clean :mui-kotlin:compileKotlinJs :playground:compileKotlinJs`. Both modules compiled.
  Clean generation reproduced all 875 committed Kotlin files. Browser and test suites were not
  rerun for this documentation change. The latest interactive results are in the
  [ScrollArea recovery record](#recovery-on-20c2c489-2026-11-30).

## BUI-018 — OTPField (2026-11-30)

Based on `b87171e9` with `@base-ui/react` 1.9.0.

- The `@base-ui/react/otp-field` entry point exposes `OTPField.Root`, `OTPField.Input` and
  the shared `Separator`. The local `utils/otp.d.ts` supplies the four `OTPValidationType`
  values. Its validation configuration and helper functions stay internal.
- Root props and state expose `length: Int`. Each slot exposes its index and character.
  The indexed `inputMode` prop uses `web.html.InputMode`, and `normalizeValue` accepts a
  string-to-string function. All three callbacks take a string and their own detail type.
  Change details support cancellation. Invalid and complete details inherit the generic
  event contract.
- The three public reason aliases come from the upstream constants. The shared event-details
  interfaces still expose `reason: String`. OTP state inherits the existing `FieldRootState`
  hierarchy. The shared `Omit` limitation (gap 19) also applies to the root DOM `onChange` prop.
- The registered [OTPField sample](../../playground/src/jsMain/kotlin/playground/samples/baseui/OTPFieldSample.kt)
  renders a controlled six-digit field. It reports the values, reasons and native event types
  observed by each callback.
- Clean build compiled the library and playground and produced the production and development
  bundles. All 33 generator tests and 21 runtime-export tests passed. The two generations
  matched by filename and SHA-256 across 881 Kotlin files. All 875 baseline files matched
  `b87171e9`. The six additions contain the namespace, props, state, helpers and unions.
- Chrome DevTools MCP verified `#/baseui/otp-field` (7/7 checks). The first digit moved focus
  to slot two. Typing `x` there kept the value and focus and reported the attempted character.
  Completing `123456` fired six changes and one completion with reason `input-change`.
  Every slot had the explicit `tel` keyboard hint and the typed state matched its rendered digit.
- In Chrome, dispatching a `ClipboardEvent("paste")` with `text/plain` set to `98x 7654`
  reported the raw attempt to the invalid callback and produced `987654` for change and
  completion, both with reason `input-paste`. Pasting `987654` again fired only completion.
  The automation's keyboard shortcut did not deliver a native paste event, so system clipboard
  integration was not verified.
- On `#/all`, Chrome mounted 50 samples. The console and DOM agreed on 213/213 checks
  with zero failures. Typing, rejection and a paste of `314159` also worked on this route.
  The existing Slider render-callback naming warning appeared on the combined page.
- Independent read-only review of the generator, declarations, tests and sample returned zero findings.
  Next in Group 2 are `radio` and `radio-group`.

## BUI-019 — Radio and RadioGroup (2026-11-30)

Based on `d3c0fd41` with `@base-ui/react` 1.9.0. `@base-ui/react/radio` exposes the `Radio`
namespace with `Root` and `Indicator`. `@base-ui/react/radio-group` exports `RadioGroup` directly.

- `RadioRootProps<Value = any>` and `RadioGroupProps<Value = any>` keep their parameter instead of
  having it substituted (gap 4 bounded exception). `BASE_UI_VALUE_COMPONENTS` in `BaseUi.kt`
  normalizes the header to `<Value = unknown>`, emits the components as `FC<RadioRootProps<*>>` /
  `FC<RadioGroupProps<*>>`, and puts the `className` / `style` / `render` helpers on a generic
  receiver. Any other parameter list on those props, including a bound, fails generation.
- The group's `value` and `defaultValue` are `Value?`. `onValueChange` is
  `((value: Value, eventDetails: RadioGroupChangeEventDetails) -> Unit)?`. The root's required
  `value` is `Value`. Callers specialize the props with `RadioGroup<RadioGroupProps<String>> { … }`,
  so the callback infers `String`. Root and group parameters are independent, as upstream declares
  them. Both states inherit `FieldRootState`; `RadioRootState.valid` is `Boolean?` and
  `RadioIndicatorState.transitionStatus` is `TransitionStatus?`.
- Upstream's `Omit<…, 'value'>` parents resolve to `BaseUiSpanProps` / `BaseUiDivProps`, which have no
  `value` member to conflict with. `RadioGroupChangeEventReason` is the single `typeof REASONS.none`
  and emits no alias, as for Checkbox and Switch. The event details expose `reason: String`.
- The registered [RadioGroup sample](../../playground/src/jsMain/kotlin/playground/samples/baseui/RadioGroupSample.kt)
  renders a controlled four-option group with one disabled option and a group-disable toggle. Its
  seven checks read the committed DOM: roles and labelling, a single checked radio and native input,
  the disabled option, and state reaching the root, indicator and group helpers.
- All 36 generator tests passed, including three in `BaseUiRadioTest`. The clean
  `:mui-kotlin:clean build` compiled the library and playground and passed 21 runtime-export tests.
  The regenerated tree matched the candidate's SHA-256 manifest across 888 Kotlin files. All 881
  files at `d3c0fd41` were unchanged. The seven additions are the `Radio` namespace, three props/state
  files (`RadioGroup.kt` also holds the direct export) and their three helper files.
- Chrome DevTools MCP on `#/baseui/radio-group` (7/7 checks): a label click selected Express with
  reason `none`. Clicking the selected option or the disabled Pickup option left the callback
  count unchanged. From Express, Arrow Down skipped Pickup to Overnight and wrapped to Standard;
  Arrow Up, Left and Right moved and wrapped the same way, with focus following the selection.
  Disabling the group set the group, root and indicator state, applied the group `style`, and
  blocked both clicks and arrow keys. Re-enabling restored selection. Base UI selects by clicking
  the hidden input, so keyboard changes also report native event type `click`.
- `#/all` mounted 51 samples. The settled console line and `#all-summary` reported 220/220 checks
  with zero failures. Label selection and Arrow Down also worked on this route. Chrome reported the
  playground's missing favicon (HTTP 404) and the existing Slider render-callback naming warning.
- The first independent read-only review returned two nits. The `substituteTypeParameterBounds` KDoc
  still cited `RadioGroupProps` as a substitution example, and the sample did not call the generic
  `render` / group `style` helpers. Both were fixed and every check above was repeated. A second
  review of the delta returned one formatting nit in the sample notes, which was fixed. No findings
  remain.
- Not verified: the uncontrolled `defaultValue` path at runtime, a group inside `Field.Root` /
  `Field.Item` (the open `aria-describedby` question), form submission, and browsers other than Chrome.
  The next Group 2 modules are `toggle` and `toggle-group`.

## BUI-020 — Toggle and ToggleGroup (2026-11-30)

Based on `5af320f2` with `@base-ui/react` 1.9.0. `@base-ui/react/toggle` and `@base-ui/react/toggle-group`
export `Toggle` and `ToggleGroup` directly (`export { Toggle } from "./Toggle.js"`), so both are emitted
as direct exports in `Toggle.kt` / `ToggleGroup.kt`.

- **Decision (option A, chosen by the user):** keep the `Value` parameter instead of substituting `string`.
  Both props declare `Value extends string`, and the radio path rejected any bound. `BASE_UI_VALUE_PARAMETERS`
  in `BaseUi.kt` now lists accepted parameter lists per component. Toggle accepts `Value extends string`
  with or without `= string`, and Radio still accepts only an unconstrained parameter. The header is
  normalized to `<Value = unknown>` as for Radio, so the Kotlin parameter is unbounded. A
  `Value : String` bound would add nothing: `String` is final, and seskar string unions are not its
  subtypes, so it would forbid `ToggleGroupProps<Orientation>`.
- The bound is recorded in the direct export's KDoc: "Upstream bounds `Value` by `string`…", with the
  `Toggle<ToggleProps<String>> { … }` specialization. `baseUiValueBound` reads it from the props header
  that conversion validates, so the note cannot drift from the bound that was dropped. A bounded
  namespace part fails generation, since namespace members carry no KDoc.
- `ToggleGroupProps.value` / `defaultValue` (`readonly Value[]`) become `ReadonlyArray<Value>?` through a
  Base-UI-only rewrite of the whole-member type to `Value[]`. `onValueChange` is
  `((groupValue: ReadonlyArray<Value>, eventDetails: ToggleGroupChangeEventDetails) -> Unit)?`.
  `ToggleProps.value` is `Value?`. Parents are `NativeButtonProps, BaseUiButtonProps` and
  `BaseUiDivProps`. `orientation` reuses `Orientation`. Both reason aliases are the single
  `typeof REASONS.none`, so the event details expose `reason: String`, as for Radio. The
  `className` / `style` / `render` helpers use a generic receiver.
- Limitation kept explicit: a `Toggle`'s parameter is independent of its group's. Nothing ties
  `ToggleProps<String>` items to `ToggleGroupProps<String>`. Full generic propagation remains group 4
  work (gap 4).
- The registered [ToggleGroup sample](../../playground/src/jsMain/kotlin/playground/samples/baseui/ToggleGroupSample.kt)
  renders a controlled Mute toggle, an uncontrolled Mentions toggle (`defaultPressed`, `style`), a
  controlled single-select alignment group, an `Orientation`-typed group that drives the alignment
  group's orientation, and an uncontrolled multiple formatting group (`defaultValue`,
  `loopFocus = false`, a disabled Strike item, group `render`). Twelve checks read the committed DOM.
- `:buildSrc:test` passed all 41 tests, including five in `BaseUiToggleTest` and three in
  `BaseUiRadioTest`. `:mui-kotlin:clean build` regenerated, formatted and compiled the library and passed
  21 runtime-export tests, and `:playground:compileKotlinJs` compiled the sample. Two clean generations
  matched by SHA-256 across 892 Kotlin files. The four additions are `Toggle.kt`, `Toggle.ext.kt`,
  `ToggleGroup.kt` and `ToggleGroup.ext.kt`. No tracked generated file changed.
- Chrome DevTools MCP on `#/baseui/toggle-group` (12/12 checks) with real clicks and keys:
  - Mute round-trips `pressed` with reason `none` and event `click`. Releasing Mentions dims it through
    `style`.
  - In the alignment group, clicking the pressed item reports an empty array. Space and Enter press
    the focused item.
  - Horizontal: ArrowRight wraps from Right to Left, and ArrowDown does nothing. After switching the
    `Orientation` group to Vertical, ArrowDown moves, ArrowRight does nothing, and ArrowUp wraps from
    Left to Right. Clicking the pressed Vertical keeps it.
  - The formatting group keeps several values, ignores the disabled Strike item and stops focus at both
    ends.
  - Disabling the alignment group sets group and item `data-disabled`, applies the group `style` and
    blocks clicks.
- `#/all` mounted 52 samples. The settled console line and `#all-summary` reported 232/232 checks with
  zero failures. The console showed the existing Slider render-callback naming warning and, on first
  load, the playground's missing favicon (HTTP 404).
- The independent read-only review found no blocker or major issues. It returned two minor findings
  and three nits, and all five were fixed:
  - The KDoc bound was read from the call signature, independently of the validated header, and
    could disappear silently. It is now read from the header.
  - Radio silently accepted a `string` bound. The accepted lists are now per component, Radio fails
    on any bound again, and bounded namespace parts are rejected.
  - The specialization in the note was hardcoded.
  - The sample did not use `defaultPressed`, `ToggleProps.style` or `ToggleGroupProps.render`.
  - The tests lacked cases for the `= string` default, a reformatted signature and the real JSDoc
    shape.
  
  After the fixes, the tests, clean build, manifest comparison and both browser routes above were
  repeated. At the user's request, the fixes were not reviewed again.
- Not verified: Toggle inside `Toolbar` or `Field`, form behaviour, and browsers other than Chrome.
  Next in Group 2 are simple function exports (gap 21), `direction-provider` and
  `unstable-use-media-query`.

## BUI-021 — DirectionProvider and useMediaQuery (2026-12-01)

Based on `1c35f7e2` with `@base-ui/react` 1.9.0. The two final Group 2 module integrations
bring the allow-list to 29 of 43 public runtime modules.

- In `direction-provider`, the public entry point renames `Provider` back to `DirectionProvider`
  and forwards `useDirection` from the internal context file. Each value retains its own source
  for runtime export resolution. Only the public `TextDirection` union is converted from that
  context file. Its literals type both the optional provider prop and the hook's return.
- In `unstable-use-media-query`, the entry point itself declares the hook and option types.
  Its required `useMediaQuery.Options` parameter resolves to the Base UI `UseMediaQueryOptions`.
  `matchMedia` returns `MediaQueryList`. The inline result of `ssrMatchMedia` becomes
  `@JsPlainObject UseMediaQueryResult` with a required `matches: Boolean`. The generated hook
  documents the upstream API's unstable status.
- Flat function conversion accepts required parameters with simple named types. Unsupported
  signatures, including overloads, generics, rest parameters and unknown types, stop generation.
  Star re-exports, generic APIs and functions on namespace objects remain deferred.

Verification on the final candidate:

- `:buildSrc:test` passed all 45 tests. Fixtures cover public re-exports and their sources, entry
  points without a parts file, required options, KDoc and rejected signatures. The 21 Node export
  resolver tests passed. Runtime resolution verified 11,202 bindings, including all three new values.
- `:mui-kotlin:clean build`, both `compileKotlinJs` tasks and the playground development bundle
  succeeded. The installed IDEA formatter (`IU-263.7307.200`) first reproduced all 892 declarations
  from the unchanged baseline. The final clean generation matched the candidate's 896 paths and
  SHA-256 hashes. An isolated Git index containing that candidate also gave an empty generated-tree
  diff after the clean build. The previous 892 declarations still matched Git byte-for-byte.
- The [direction sample](../../playground/src/jsMain/kotlin/playground/samples/baseui/DirectionProviderSample.kt)
  passed 4/4 checks in Chrome. From Middle, ArrowRight focused Last in LTR and First in RTL.
  ArrowLeft returned focus to Middle. The selected tab stayed unchanged until Enter. The toggle
  swapped both contexts and preserved the two tab selections.
- The [media-query sample](../../playground/src/jsMain/kotlin/playground/samples/baseui/UseMediaQuerySample.kt)
  passed 13/13. At viewport widths of 960, 600, 900 and 650 px, both hook results matched native
  `matchMedia`; the change counter advanced on every crossing of 720 px. The custom matcher
  received the normalized query. React DOM's browser server renderer returned the requested false
  and true defaults, then the opposite values supplied by the SSR callbacks. With `noSsr=true`,
  the false custom client match took precedence over both true alternatives. This exercised server
  snapshots inside Chrome. Hydration and other browsers were outside this run.
- Both sample consoles were clear on the final run. At `#/all`, the settled console and DOM summary
  agreed on 54 samples and 249/249 checks. The existing Slider render-callback naming warning
  appeared once. There were zero console errors and zero failing DOM checks.
- Independent review identified two shared MUI mappings that could erase a foreign type to `Any`
  in a new Base UI function. The converter now checks the input against Base UI's known types and
  supported primitives before conversion, and rejects widened results. Both cases have regression
  fixtures. The repeat review reported zero findings; the clean build and browser checks above
  cover the corrected candidate.

## BUI-022 — Required properties with undefined (2026-12-01)

Based on `bf836285` with `@base-ui/react` 1.9.0. A required TypeScript property can hold
`undefined` even when its name has no `?`. Base UI member conversion now preserves that outer
union when choosing Kotlin nullability. Literal unions still resolve to their named Kotlin types.

- In Menu, `MenuViewportState.activationDirection` and `instant` became nullable,
  as did `instant` on `MenuPopupState` and `MenuPositionerState`.
- In Toast, the change covers `type` on Root, Action, Close, Description and Title
  and `ToastRootState.swipeDirection`. Slider's `ThumbMetadata.inputId` also became nullable.
  The two explicit unions on `TabsTabMetadata` already emitted nullable values.
- Five regression tests exercise parsed member declarations, named and literal unions, multiline
  types, and nullable callbacks with nullable results. They also verify the existing conversion of
  optional properties, nested unions, and declarations outside Base UI.

### Verification of BUI-022

- `:buildSrc:test` passed all 50 tests. Both Kotlin/JS compile tasks, the playground development
  bundle and `:mui-kotlin:clean build` succeeded. The clean build passed all 21 runtime-export
  tests and verified 11,202 bindings.
- The output differed from `bf836285` by exactly 11 added `?` markers across nine Base UI files.
  All 887 other files matched the commit byte-for-byte. After the clean build, all 896 paths and
  SHA-256 hashes matched the saved candidate. With that candidate in a temporary Git index,
  `git diff --exit-code -- mui-kotlin/src/jsMain/kotlin` was empty. IDEA build `IU-263.7307.200`
  formatted both runs.
- In the Menu sample, the Kotlin viewport render callback showed `direction=unset instant=unset` on mount. Enter on
  the focused trigger opened the menu and produced `instant=click`. Escape closed it and produced
  `instant=dismiss`. The DOM attributes on Viewport, Popup and Positioner agreed in all three states.
  [MenuSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/MenuSample.kt)
- At `#/baseui/toast`, adding and closing a toast took the count from 0 to 1 and back to 0.
  Root, Title, Description and Close exposed `data-type="success"`. The idle Root had no swipe
  direction. At `#/baseui/slider`, ArrowRight changed the thumb from 40 to 45 and the sample
  reported `change=keyboard@0 commit=keyboard`. The metadata type was checked against the installed
  declaration and in the generator tests.
- In Chrome, `#/all` mounted 54 samples. Both the settled console report and the DOM showed
  249/249 checks passing. All four routes had zero console errors. Slider and `#/all` showed the
  previously recorded Slider render-callback naming warning.
- Independent read-only review reported zero findings.

## BUI-023 — Menu click events and ARIA value text (2026-12-01)

Based on `e7449aed` with `@base-ui/react` 1.9.0. The Base UI type map resolves two indexed accesses.

- `Menu.Item`, `Menu.CheckboxItem`, `Menu.RadioItem` and `Menu.SubmenuTrigger` redeclare the div's
  `onClick`. Base UI augments the React mouse event before calling the consumer. The generated
  `EventHandler<BaseUIMouseEvent<HTMLDivElement>>?` preserves the div target and exposes
  `preventBaseUIHandler()` and the read-only flag `baseUIHandlerPrevented: Boolean?` on that event.
- `SliderThumbProps.ariaValueText`, `MeterRootProps.ariaValueText` and `ProgressRootProps.ariaValueText`
  all reference `React.AriaAttributes['aria-valuetext']`. They now expose `String?` and keep the
  JavaScript name `aria-valuetext`.
- Three generator tests exercise the four Menu props, the three ARIA props and the fallback for
  other indexed accesses. They also check that the shared MUI conversion keeps its existing types.

### Verification of BUI-023

- Both Kotlin/JS compile tasks and `:mui-kotlin:clean build` succeeded. All 53 generator tests
  and all 21 runtime-export tests passed. The generator verified 11,202 runtime bindings.
- The generated diff against `e7449aed` consists of seven property corrections and the new
  event interface. The other 889 files matched the commit byte-for-byte.
  The IDEA formatter (`IU-263.7307.200`) produced the same 897 paths and SHA-256 hashes in
  the clean build as in the saved candidate. With the candidate in a temporary Git index,
  `git diff --exit-code -- mui-kotlin/src/jsMain/kotlin` returned zero.
- In Chrome, clicks on a regular item, checkbox item, radio item and submenu trigger reached their
  Kotlin handlers with `currentTarget.tagName` equal to `DIV`. The custom-rendered item reported
  `SPAN`. Selecting Title updated the radio group, and Share opened the submenu so Copy link could
  run. A click dispatched with `shiftKey=true` on Shuffle set `baseUIHandlerPrevented` and kept the
  checkbox checked and the menu open. A normal click cleared the checkbox, and Enter checked it
  again. [MenuSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/MenuSample.kt)
- At `#/baseui/slider`, ArrowRight changed the volume input's `aria-valuetext` from `40 percent`
  to `45 percent`. The range thumb used its formatter to produce `From 20`.
  At `#/baseui/meter`, reaching 100 displayed `Storage full` and decreasing to 90 restored
  `90 of 100` (7/7 checks). At `#/baseui/progress`, completion displayed `Backup complete`,
  and switching back through indeterminate and 37.5 restored the respective formatter values
  (11/11 checks).
- The settled `#/all` DOM and console agreed on 54 mounted samples and 249/249 checks. All five
  routes had zero failing checks and no application errors. The first Menu load requested the
  playground's missing favicon (HTTP 404). The Menu console was clear on reload. Slider and `#/all`
  each showed the previously recorded Slider render-callback naming warning.
- Independent read-only review reported zero findings.

## BUI-024 — Slider thumb callback nullability (2026-12-01)

Based on `8f6b9ba4` with `@base-ui/react` 1.9.0. Each of the two optional callbacks in
`slider/thumb/SliderThumb.d.ts` can be `null` or `undefined`. A supplied callback returns a string.
The generated [SliderThumbProps](../../mui-kotlin/src/jsMain/kotlin/baseui/SliderThumb.kt) now declares

```kotlin
var getAriaLabel: ((index: Number) -> String)?
var getAriaValueText: ((formattedValue: String, value: Number, index: Number) -> String)?
```

`MemberConverter` checks whether the parentheses before a trailing `?` enclose the whole function.
This also handles optional callbacks with nullable returns, such as `((index: Number) -> String?)?`.
The same correction applies to the `filter` callback declared in `menu/filter-provider/MenuFilterProviderOptions.d.ts`.
Its generated type is `((text: String, query: String) -> Boolean)?`.
The [regression tests](../../buildSrc/src/test/kotlin/karakum/mui/BaseUiUndefinedPropertiesTest.kt)
cover all three upstream signatures, optional and required callbacks, and an alias for a callback
that returns a nullable function.

### Verification of BUI-024

- Both Kotlin/JS compile tasks, the playground development bundle and `:mui-kotlin:clean build`
  succeeded. All 55 generator tests and 21 runtime-export tests passed. The generator verified
  11,202 runtime bindings.
- Clean generation with IDEA `IU-263.7307.200` reproduced all 897 file paths and SHA-256 hashes.
  Comparing the clean tree with the candidate in a temporary Git index returned an empty diff.
  Against `8f6b9ba4`, only the three callback signatures above changed. The other 895 files
  matched byte-for-byte.
- In Chrome at `#/baseui/slider`, the range inputs had the labels `Range start (0)` and
  `Range end (1)`. ArrowUp on the first thumb changed its value from 20 to 21 and its
  `aria-valuetext` from `From 20` to `From 21`. The second thumb used the default `70 end range`.
- At `#/baseui/menu`, the existing sample exercised the default filter. Typing `Shuffle` left one
  item, an unmatched query displayed `No items found`, and the Clear button restored all nine items.
- On `#/all`, the console and `#all-summary` agreed on 54 mounted samples and 249/249 passing checks.
  All three routes had zero failing checks and no console errors. Slider and `#/all` each emitted the
  known render-callback naming warning (gap 15). Gradle skipped its browser test tasks.
- Independent read-only review reported zero findings.

## BUI-025 — Data attribute and CSS variable constants (2026-12-01)

Based on `cf2c584d` with `@base-ui/react` 1.9.0. The public module indexes re-export namespaces
from `*DataAttributes.d.ts` and `*CssVars.d.ts`. In this version the files contain individual
string literal declarations such as `export declare const active = "data-active";`.

Kotlin groups the names in ordinary objects in `baseui`. Every member is a `const val` whose string
can be used in an attribute selector or CSS custom property lookup. Object names follow the public
export, so the source file `TabsIndicatorCssVars.d.ts` produces `TabsIndicatorCssVariables`.
The separator's `data-orientation` is accessible as `SeparatorDataAttributes.orientation`,
`MenuSeparatorDataAttributes.orientation` and `OTPFieldSeparatorDataAttributes.orientation`.

Of the 29 enabled modules, 25 export this metadata. The 101 source files supply 92 public
data-attribute groups (457 constants) and 11 CSS-variable groups (38 constants), counting
the two separator aliases. This completes the Group 2 checklist. The next scope decision is
[Group 3](../plans/base-ui.md#group-3--composition-and-interaction-verification).

### Verification of BUI-025

- All 495 generated name/value pairs matched both the installed TypeScript declarations and the
  namespaces exported by the JS package. Seven new generator tests exercise string constants,
  string enums, documentation, shared sources and aliases, and invalid or conflicting declarations.
- The library and playground Kotlin/JS compiles, the development bundle and `:mui-kotlin:clean build`
  succeeded. All 62 generator tests and 21 runtime-export tests passed. The runtime checker verified
  11,202 bindings.
- Clean generation with IDEA `IU-263.7307.200` reproduced the paths and hashes of all 1,000 files.
  The candidate in a temporary Git index gave an empty generated diff after the clean build. All
  897 files from `cf2c584d` matched byte-for-byte.
- In Chrome at `#/baseui/tabs`, selecting Details moved the horizontal indicator to the active tab.
  The indicator followed the tab's left edge and width and was 2 px high. In vertical orientation
  it followed the tab's top edge and height and was 2 px wide. Disabling Settings applied the
  disabled selector and clicking it kept Details selected. The sample passed 6/6 checks.
  [TabsSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/TabsSample.kt)
- On `#/all`, the console and `#all-summary` agreed on 54 mounted samples and 249/249 passing checks.
  Neither route logged an application error. The aggregate route emitted the known Slider
  render-callback naming warning (gap 15). Gradle skipped its browser test tasks.
- Independent read-only review reported zero findings.

## BUI-026 — Dialog (2026-12-01)

Based on `38a671b8` with `@base-ui/react` 1.9.0. The public `@base-ui/react/dialog`
namespace supplies nine components. Each part's state is a read-only `@JsPlainObject`.
The eight element-rendering parts have typed state helpers.
Five data-attribute objects and `DialogPopupCssVariables` expose 20 string constants.
[Dialog.kt](../../mui-kotlin/src/jsMain/kotlin/baseui/Dialog.kt)

`DialogRootProps.actionsRef` accepts a `RefObject<DialogRootActions>`. Its nullable `current`
provides `close()` and `unmount()`. The controlled playground form uses `close()` on Save and
`Dialog.Close` on Cancel. Its status line reports the saved value, open state and close reason.
[DialogSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/DialogSample.kt)

Group 4 retains the generic `Handle` and `createHandle` exports, typed trigger payloads and
render-function children. The current root accepts ordinary React children. The `modal`,
popup `initialFocus` and `finalFocus`, and portal `container` unions keep their TypeScript
signatures as comments on `Any?`. The sample exercises upstream's default modal and focus
behavior. Change-event details expose `preventUnmountOnClose` and the shared string `reason`.

### Verification of BUI-026

- The nine component bindings and all 20 metadata name/value pairs matched the installed JavaScript
  exports. The generator verified 11,203 runtime bindings. All 63 generator tests and 21 runtime-export
  tests passed. The new regression test exercises parent diagnostics when a bodyless props interface
  precedes an annotated state. An unknown parent is still reported under its actual name.
- The library, playground and development bundle compiled, and `:mui-kotlin:clean build` passed.
  Gradle skipped its browser test tasks. Clean generation with IDEA
  `IU-263.7307.200` reproduced all 1,024 paths and SHA-256 hashes. A diff against the candidate
  in a temporary Git index was empty. All 1,000 files from `38a671b8` matched byte-for-byte. The
  24 additions belong to Dialog.
- In Chrome at `#/baseui/dialog`, Enter opened a portal with the accessible name “Edit display name”
  and the description supplied by `Dialog.Description`. Focus moved to the name field. Tab cycled
  through the field, Cancel and Save. Shift+Tab cycled in reverse. The background was hidden from
  the accessibility tree while the popup was open.
- Cancel (`close-press`), Escape (`escape-key`) and a pointer click on the backdrop (`outside-press`)
  discarded edits. Reopening the dialog showed the saved name each time. Save used the typed root
  action (`imperative-action`) and preserved the edit. All four paths unmounted the popup,
  restored background accessibility and returned focus to the trigger.
- The Dialog sample passed 1/1. On `#/all`, the DOM and settled console summary agreed on 56 mounted
  samples and 257/257 passing checks. Neither route logged an application error. The aggregate
  route emitted the known Slider render-callback warning (gap 15). A fresh browser profile requested
  the playground's missing favicon (HTTP 404). Vite reoptimized dependencies on its first load
  and the Dialog console was clear on reload.
- Independent review identified mutable state declarations. After regeneration the reviewer
  confirmed that all nine states use `@JsPlainObject` with read-only properties and reported
  zero outstanding findings.

## BUI-027 — AlertDialog (2026-12-01)

Based on `2bd44dfd` with `@base-ui/react` 1.9.0. The public namespace has its own Root and
Trigger declarations. Backdrop, Close, Description, Popup, Portal, Title and Viewport are
re-exports of Dialog components. Their 14 public props/state names are Kotlin type aliases to
the corresponding Dialog types. Five data-attribute objects and one CSS-variable object expose
20 constants under the AlertDialog names.
[AlertDialog.kt](../../mui-kotlin/src/jsMain/kotlin/baseui/AlertDialog.kt)
and [AlertDialog.types.kt](../../mui-kotlin/src/jsMain/kotlin/baseui/AlertDialog.types.kt).

The generator reads the retained members of `DialogRootProps` from its upstream declaration.
AlertDialog keeps controlled and default open state, children, trigger IDs and the completion
callback. Its root fixes modal behavior and outside-pointer dismissal internally, so the Kotlin
props omit both configuration fields. AlertDialog supplies its own change callback, actions ref
and handle declaration. `AlertDialogRootActions` aliases `DialogRootActions`.
[AlertDialogRoot.kt](../../mui-kotlin/src/jsMain/kotlin/baseui/AlertDialogRoot.kt)

`AlertDialogTriggerProps` inherits `DialogTriggerProps` and its state helpers.
`AlertDialogTriggerState` extends the read-only `DialogTriggerState`. A render-state callback on
the trigger receives the upstream parent state and can read `open` and `disabled`.
[AlertDialogTrigger.kt](../../mui-kotlin/src/jsMain/kotlin/baseui/AlertDialogTrigger.kt)

The Group 4 limits also apply here. The namespace omits `Handle` and `createHandle`, handle and
payload props use `Any?`, and children expose the ordinary React-node form. Change-event details
use the shared string `reason` and expose `preventUnmountOnClose`. The root adaptation covers
this module's `Omit` declaration. General utility-type support remains gap 19.

### Verification of BUI-027

- Compared the nine component bindings and all 20 metadata name/value pairs with the installed
  package. All seven shared components were identical to their Dialog counterparts in JavaScript.
  The runtime checker verified 11,204 bindings. All 68 generator tests and 21 runtime-export tests
  passed. Five new tests cover the retained root members, unsupported declarations, trigger
  inheritance and public aliases. [BaseUiAlertDialogTest.kt](../../buildSrc/src/test/kotlin/karakum/mui/BaseUiAlertDialogTest.kt)
- The library and playground compiled, the development bundle linked, and `:mui-kotlin:clean build`
  passed. Gradle skipped its browser test tasks. Clean generation with IDEA
  `IU-263.7307.200` reproduced the candidate's 1,034 paths and SHA-256
  hashes. The generated diff against a temporary candidate Git index was empty. All 1,024 files
  from `2bd44dfd` matched byte-for-byte. The ten additions belong to AlertDialog.
- In Chrome at `#/baseui/alert-dialog`, Enter opened the portal. The accessibility tree reported
  an `alertdialog` named “Reset saved layout?” with its description. Cancel received initial focus,
  and Tab and Shift+Tab cycled between Cancel and Reset layout. The inherited trigger state
  supplied `open` to the class-name callback, and the trigger acquired `data-popup-open`.
- A pointer click on the backdrop kept the alert open with its original open reason and zero
  confirmations. Escape closed it with `escape-key`, and Cancel closed it with `close-press`.
  Both kept the customized layout. Reset layout used the typed root action, closed with
  `imperative-action` and recorded exactly one reset. Each dismissal returned focus to the trigger.
  On `#/baseui/dialog`, a backdrop click still closed the ordinary dialog with `outside-press`.
  [AlertDialogSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/AlertDialogSample.kt)
- The individual samples passed 8/8 (AlertDialog) and 1/1 (Dialog). On `#/all`, the DOM and settled
  console summary agreed on 57 mounted samples and 265/265 checks. There were no application
  errors. A fresh profile requested the playground's missing favicon (HTTP 404). The aggregate route
  emitted the known Slider render-callback naming warning (gap 15).
- Independent read-only review confirmed the shared exports, metadata and inherited trigger
  helpers and reported zero findings.

## Migration status check on `e2a89ece` (2026-12-12)

- Confirmed `@base-ui/react` is pinned and installed at 1.9.0. Its public export map has 43 runtime
  modules plus the type-only `types` subpath.
- Confirmed `BASE_UI_MODULES` contains 31 modules, ending with `dialog` and `alert-dialog`. Git history
  contains BUI-027 (`dbaca9f7`) as the latest Base UI integration; no later Base UI integration is
  recorded through this audit revision.
- Confirmed the next unfinished module in the ordered plan is `drawer`. The remaining six Group 3
  modules are `drawer`, `popover`, `tooltip`, `preview-card`, `context-menu`, and `navigation-menu`;
  the six Group 4 modules are `select`, `combobox`, `autocomplete`, `form`, `use-render`, and
  `merge-props`.
- No build, clean-generation, browser, or independent-review checks were run for this documentation
  status refresh. The existing per-task acceptance evidence remains historical.

## BUI-028 — Drawer (2026-12-12)

- **Status:** committed by the user as `d5eba036` (`feat(base-ui): add Drawer declarations and playground sample`).
- **Baseline:** `e2a89ece`; latest accepted integration before this task was BUI-027 (`dbaca9f7`).
- **Upstream:** pinned and installed `@base-ui/react@1.9.0`.
- **Scope:** add Drawer to the generated module allow-list; expose all 15 runtime component parts, generated
  props/state helpers and part metadata; type root actions and the public swipe direction; register a
  playground sample covering controlled state, root actions, accessible content, and swipe dismissal.
- **Upstream comparison:** `index.parts.d.ts` exposes `Backdrop`, `Close`, `Content`, `Description`,
  `Indent`, `IndentBackground`, `Popup`, `Portal`, `Provider`, `Root`, `SwipeArea`, `Title`, `Trigger`,
  `Viewport`, and `VirtualKeyboardProvider`. The sample checks every component binding and all four
  direction constants. `DrawerSwipeDirection` aliases the internal `SwipeDirection`; its four literals
  are read from the pinned `utils/useSwipeDismiss.d.ts` and checked against the public alias during
  generation. `DrawerRootActions.close` is exposed through a typed actions ref.
- **Type limits:** upstream does export `Drawer.Handle` and `createHandle` from `index.parts.d.ts` and
  `handle.js`; these generic imperative APIs remain ungenerated as part of the shared Group 4 gap.
  Accordingly, `DrawerRootProps.handle` is currently `Any? /* DrawerHandle<Payload> */`. `DrawerSnapPoint`
  maps to `Any /* number | string */` because it accepts numeric and CSS-length arms. Generic payloads,
  render-function children, and the general polymorphic ref remain shared backlog items.
- **Generated output:** 38 new Kotlin files under `mui-kotlin/src/jsMain/kotlin/baseui/Drawer*.kt`.
  New generator handling is limited to extracting the public swipe-direction union, mapping Drawer root
  actions/ref and snap-point types, and including the module's plain part states in the read-only state
  family.
- **Build and generation:** `:buildSrc:test :mui-kotlin:clean build :mui-kotlin:compileKotlinJs :playground:compileKotlinJs`
  passed. The buildSrc suite passed 71/71 tests; runtime-export checks passed 21/21. Both Gradle
  browser-test tasks are skipped because they have no sources. The production Vite bundle completed
  with the existing large-chunk and upstream `use client` warnings. Clean generation preserved all
  1,074 generated file paths and contents; the path/content aggregate SHA-256 was
  `49981150b537896c681ce6ced90eed93fe76ddcdf82d08ec885bf6adae9d3b77` both before and after.
- **Playground:** `#/baseui/drawer` mounts every part; the two sample checks passed. Chrome verified
  opening from the trigger and upward drag from `SwipeArea`; modal focus starts inside the popup,
  Tab cycles through the field and both buttons, and Shift+Tab cycles in reverse. Escape (`escape-key`), Close (`close-press`), `DrawerRootActions.close` (`imperative-action`), backdrop
  click (`outside-press`), and downward drag from the handle (`swipe`) all closed the drawer and
  returned focus to the trigger. On `#/all`, 58 samples reported 275/275 passing checks. Browser
  console had no errors.
- **Independent review:** the first read-only review found two minor documentation inaccuracies (the omitted Handle API was described as absent upstream, and this section had temporary verification
  placeholders). Both were corrected; follow-up read-only review found zero remaining issues.

## BUI-029 — Popover (2026-12-12)

- **Status:** committed by the user as `e84f4708` (`feat(base-ui): add Popover declarations and playground sample`).
- **Baseline:** `d5eba036` (BUI-028, Drawer); pinned upstream `@base-ui/react@1.9.0`.
- **Scope:** add Popover to the generated module allow-list; expose all 11 public parts, part metadata,
  typed root actions and the exact `PopoverRootChangeEventReason` union; register a controlled sample.
- **Upstream comparison:** `index.parts.d.ts` exports `Root`, `Trigger`, `Portal`, `Positioner`, `Popup`,
  `Arrow`, `Backdrop`, `Title`, `Description`, `Close`, and `Viewport`, plus `Handle`/`createHandle`.
  The sample and checks exercise the 11 component exports, change reasons, root actions, viewport collision
  flipping, hover, close paths, and focus return.
- **Type limits:** the exported `PopoverHandle<Payload>` and `createHandle` are deferred with shared Group 4
  handle work. `PopoverRootProps.handle`, trigger `handle` and `payload`, and render-function children retain
  upstream type comments but are widened in Kotlin; end-to-end generic `Payload` support remains gap 4.
  `modal` retains its `boolean | 'trap-focus'` upstream shape in a comment. The shared positioning union
  `collisionAvoidance` remains widened. `Popover.Title` accepts heading tags `h1`–`h6`; the generator selects
  the first declaration marker, while Base UI's runtime default is `h2`.
- **Generated output:** 33 new Kotlin files under `mui-kotlin/src/jsMain/kotlin/baseui/Popover*.kt`.
  Generator changes are scoped to Popover's generic Trigger alias, its public reason union and typed change
  event details, root actions ref, and inclusion of its readonly part states.
- **Build and generation:** `./gradlew :buildSrc:test :mui-kotlin:clean build :mui-kotlin:compileKotlinJs
  :playground:compileKotlinJs` passed. The buildSrc suite has 75 tests with zero failures; runtime-export
  checks passed 21/21. Both Gradle browser-test tasks have no sources. The production Vite build completed
  with the existing large-chunk and upstream `use client` warnings. Clean generation preserved all 1,107
  generated Kotlin file paths and contents; the path/content aggregate SHA-256 was
  `71dfdb3622007d0d82d95d3424fda2dd90d0038098539986fa20e6cdcf5ddf60` both before and after.
- **Playground:** `#/baseui/popover` mounts all parts and passes six checks. Chrome confirmed the upper
  trigger stays on `bottom`, the lower trigger flips to `top` against the default viewport boundary, and
  hover opens the panel. Escape (`escape-key`), Close (`close-press`), root action (`imperative-action`),
  and backdrop press (`outside-press`) close it and return focus to the active trigger. `#/all` mounted
  59 samples with 281/281 passing checks; browser console had no errors.
- **Independent review:** the first read-only review found that the public reason union had widened to
  `String`, generic payload fidelity needed explicit deferral, and the plan/handoff were stale. The reason
  union and typed event details were fixed, known limits and current status are recorded above, and a
  read-only follow-up review found zero remaining issues.

## BUI-030 — Tooltip, Preview Card, Context Menu, Navigation Menu (2026-12-12)

- **Status:** committed in four component-specific commits. Final independent read-only review found zero remaining issues.
- **Baseline:** `e84f4708` (BUI-029, Popover); pinned upstream `@base-ui/react@1.9.0`.
- **Implementation:** four parallel `gpt-6-luna` / `xhigh` implementation agents, one per module; coordinator integrated shared generation and acceptance.
- **Scope:** add all four remaining Group 3 modules, generated declarations, typed helper adapters, and registered playground samples. Group 3 now has 8/8 module integrations; the allow-list covers 37/43 public runtime modules.
- **Upstream comparison:** Tooltip and Preview Card each expose all eight public component parts; Context Menu exposes 19 and Navigation Menu 13. Tooltip and Preview Card preserve `Payload` on their root/trigger props and type the trigger's `payload`; their root action refs are typed. Context Menu and Navigation Menu root action refs are also typed. Navigation Menu retains its `Value` parameter in props, callbacks and helpers, plus sealed unions for activation direction; Tooltip's cursor axis is also a sealed union. Context Menu's `Menu.Root.Props` alias and public `ContextMenuRootActions` alias resolve across modules, and its aliased Menu reason union resolves to the 13 upstream literals. Each module has a reason-specific change-event base instead of the shared `String` reason stub.
- **Known type limits:** Tooltip and Preview Card `Handle` values and render-function children still retain upstream shapes only in type comments or widen in Kotlin; end-to-end typed handle/render-child support remains gap 4. Context Menu applies its upstream `Omit<Menu.Root.Props, ...>` remainder locally: inherited `handle`, `triggerId`, `defaultTriggerId`, `modal`, `onOpenChange`, and `children` are removed, while `onOpenChange` and `children` are re-added with ContextMenu types. `closeParentOnEsc` is explicitly re-added as `Boolean?` with the upstream deprecated no-effect note. `openOnHover`, `delay`, and `closeDelay` appear in the upstream Omit list but are not members of `MenuRootProps`, so they are not generated. Context Menu's inherited `onItemHighlighted` callback remains widened to `Any?` under the shared callback-conversion gap 14. Navigation Menu's generic default is preserved as an unbounded Kotlin `Value`; the TypeScript default remains `any`.
- **Shared conversion:** added `delay` and `closeDelay` to the integer-millisecond property mappings. This also corrects the already-generated Base UI `AvatarFallback`, `MenuTrigger`, `MenuSubmenuTrigger`, `PopoverTrigger`, and MUI `SpeedDialAction` declarations; the SpeedDial delay is likewise documented in milliseconds.
- **Generated output:** 112 new Kotlin declaration files, including three support declarations for the two sealed unions and Context Menu action alias; 1,219 files total after generation. Five existing generated files change for the millisecond `delay`/`closeDelay` mapping described above. All generated files remain generator-owned.
- **Build and generation:** `:buildSrc:test` passed 93/93 tests. `:mui-kotlin:clean build` passed, compiling both `mui-kotlin` and Playground and completing the production Vite bundle. Runtime-export checks passed 21/21 and resolved 11,211 bindings. A second clean build also passed. The sorted path/content SHA-256 reproduced across clean generations: `5fa030b5870b9800a80a160e24316d9d7ce09c5f2811c648ac1a3825dbbe4692` for 1,219 Kotlin files. The production bundle reports the existing large-chunk and upstream `use client` warnings; the build succeeds.
- **Playground:** Chrome reports Tooltip 4/4, Preview Card 6/6, Context Menu 5/5, and Navigation Menu 7/7 checks passing. Tooltip hover opens with `trigger-hover` and its action ref closes with `imperative-action`; Preview Card hover opens and its action ref closes; Context Menu opens on right-click, toggles the checkbox item, opens a submenu, and Escape closes the submenu then the parent with `escape-key`; Navigation Menu opens Products with `trigger-press` and its action ref closes with `imperative-action`. Preview Card's viewport collision flip was also verified at a temporary 1280×500 viewport earlier in this task. `#/all` mounts **63 samples** and reports **303/303** checks. Browser console error list is empty.
- **Independent review:** the first read-only review found erased Tooltip/Preview Card `Payload`, widened string unions, a Context Menu `Omit` mismatch, and a missing actions alias; these were corrected. A follow-up found that Context Menu and Navigation Menu root `actionsRef` still widened to `Any?`; both mappings and focused tests are now in place, and the generated root declarations expose `RefObject<ContextMenuRootActions>` and `RefObject<NavigationMenuRootActions>`. The final review also verified the tests exercise the same file-scoped mapping helper used by generation. Independent read-only review found zero remaining issues.
- **Next small follow-ups:** extend Toast's sample with Action, Arrow, manager close, and anchored positioning (gap 20), then independently verify `alignOffset` versus collision shifting (gap 11); six Group 4 module integrations remain afterward.

## Base UI status check (2026-12-16)

- Reviewed `d9a7d65c` against the pinned and installed `@base-ui/react@1.9.0`. BUI-030 landed as
  Tooltip (`772d120d`), Preview Card (`ee7b5133`), Context Menu (`ddb97043`) and Navigation Menu (`d9a7d65c`). All eight Group 3 integrations are committed.
- Compared the package export map, `BASE_UI_MODULES`, generated `@file:JsModule` declarations,
  [module table](../plans/base-ui.md#module-coverage), sample IDs and `Registry.kt`. All 37 enabled
  runtime subpaths have declarations and a registered route. Radio and Toggle share routes with
  their respective groups, giving 35 distinct samples. The six remaining public runtime subpaths
  match Group 4. The `types` entry has no runtime values.
- Compared the 31 `index.parts.d.ts` files with their ESM counterparts. They agree on 289 value
  bindings. Among integrated component namespaces, 15 bindings are absent from generated Kotlin.
  Seven namespaces omit `Handle` and `createHandle`, and Menu also omits `useFilter`. The namespace parser
  filters its internal source path before reporting omissions. Recorded this in the
  [export backlog](../plans/base-ui.md#deliberately-not-generated).
- Confirmed that the Toast sample uses eight of eleven parts. The runtime reads
  `toast.positionerProps.anchor` in `ToastRoot` and requires `toast` in `ToastPositioner`.
  The Menu sample still combines `alignOffset = -4` with collision padding. Both checks remain open.
  The four Material references to `mui.base` and the legacy playground consumers in Group 5 remain.
- Ran `./gradlew :buildSrc:test :mui-kotlin:clean build :mui-kotlin:compileKotlinJs :playground:compileKotlinJs`.
  The build succeeded with zero compilation errors. Gradle reported `:buildSrc:test` up to date (93 tests, zero failures or errors). Runtime export verification resolved 11,211 bindings.
  Clean generation produced 1,219 Kotlin files, including 583 in `baseui`.
  `git diff --exit-code -- mui-kotlin/src/jsMain/kotlin` passed with no untracked generated files.
- Documentation only. Gradle skipped both browser test tasks. No interactive browser checks or
  independent code review were run for this status check.

## BUI-031 — Anchored Toast (2026-12-16)

- Based on `a1caa1dd` with `@base-ui/react@1.9.0`. Extended the registered
  [Toast sample](../../playground/src/jsMain/kotlin/playground/samples/baseui/ToastSample.kt)
  from eight to eleven parts. The generator, declarations and sample registry are unchanged.
- The anchored notification sets `positionerProps.anchor` to the trigger and passes the same
  toast to `Toast.Positioner` and `Toast.Root`. The positioner provides context for `Toast.Arrow`.
  A stable ID lets repeated calls to `add` update the same notification. The stack keeps its
  own layout. Gap 20 still tracks promise and custom data coverage and incomplete option types.
- Ran `./gradlew :buildSrc:test :mui-kotlin:clean build :mui-kotlin:compileKotlinJs :playground:compileKotlinJs :playground:jsDevelopmentExecutableCompileSync`.
  Both modules compiled successfully. Gradle reported `:buildSrc:test` up to date, the runtime
  export tests passed 21/21 and verification resolved 11,211 bindings. Both Gradle browser tasks
  were skipped. The production bundle completed with the existing large-chunk warning.
  All 1,219 generated Kotlin files had the same path and content hash before and after the clean
  build. `git diff --exit-code -- mui-kotlin/src/jsMain/kotlin` passed.
- Chrome DevTools CLI on `#/baseui/toast` reported one mount and 4/4 checks passing. At 1280×900
  the anchored toast opened below the trigger. At 1000×540 it flipped above. Screenshots and DOM
  measurements confirmed the arrow followed the side, stayed within 1 CSS pixel of the trigger
  center and left the controls accessible. The gap was within 0.5 CSS pixels of the requested 12.
- The count went from 0 to 1 to 2 and stayed at 2 after repeating the anchored trigger.
  The manager and hook each updated the stacked title by object and by callback. Both callbacks
  showed the previous title in the description. `Toast.Action` incremented the counter and recorded
  the anchored ID. External `close(id)` removed only the anchored toast, leaving the updated stack
  entry and count 1. `Toast.Close` returned the count to 0 and also dismissed a reopened anchored toast.
- Although the initial aggregate checks passed, actual clicks on `#/all` hit the inactive
  `#drawer-indent-background` above both Toast triggers. The decorative layer now ignores pointer
  events. A repeat run on `#/baseui/drawer` passed 2/2 checks. Opening moved focus into the popup,
  the backdrop still received pointer hits, and Escape returned focus to the trigger.
- On `#/all`, all 63 frames mounted once, the settled console and `#all-summary` agreed on 307/307
  checks, and no checks failed. Both Toast triggers, the action and targeted dismissal worked
  alongside Drawer. Repeated the Toast and aggregate scenarios in visible Chrome with
  `--headless=false`. No application errors occurred. The fresh profile requested the missing
  `favicon.ico` (HTTP 404) on first load. The known Slider `render` warning remains on `#/all` (gap 15).
- Independent read-only review of both samples and the updated plan and history found zero
  remaining issues after the Drawer fix and repeat verification. Ready for human review and commit.

## BUI-032 — Menu alignOffset (2026-12-16)

Based on `c547d0e6` with pinned and installed `@base-ui/react@1.9.0`. The registered
[Menu sample](../../playground/src/jsMain/kotlin/playground/samples/baseui/MenuSample.kt)
now toggles the numeric `alignOffset` between its previous value of `-4` and a baseline of `0`.
`#menu-status` reports the requested offset. The upstream type in
`internals/useAnchorPositioning.d.ts` accepts a number or an offset function. Kotlin still
exposes that union as `Any?`. No generator, declaration or registry changes were needed.

### Menu measurements

Chrome DevTools CLI ran with `--headless=false`. On `#/baseui/menu` at 1280×1080 in LTR,
closed the menu between settings, toggled `#menu-align-offset` and reopened Song. Measured
`.bui-trigger` and the root `.bui-positioner` with `getBoundingClientRect()` in CSS pixels.
Only the trigger was temporarily moved for the edge test. Reloading restored its original position.

| Placement          | Trigger left | Positioner left at 0 | Positioner left at −4 | Vertical gap |
|--------------------|-------------:|---------------------:|----------------------:|-------------:|
| Normal             |          334 |                  334 |                   330 |            8 |
| Near the left edge |            8 |                   12 |                    12 |            8 |

The positioner kept `data-side="bottom"`, `data-align="start"` and matching state-derived
classes throughout. At the edge, `collisionPadding = 12` masked both offsets. The Share submenu
opened on `inline-end` with the 4 px gap supplied by its `sideOffset` callback.

### Related routes and verification

- Popover (6/6) landed 12 px to the right of the trigger's left edge. Preview Card (6/6)
  and Navigation Menu (7/7) aligned with the start of their anchors. All three reported
  bottom/start in their positioning classes. Tooltip (4/4) centered its popup and reported
  the bottom side through its arrow helper. All four had an 8 px vertical gap.
- Context Menu (5/5) used the inherited Menu positioner helper and reported bottom/start.
  A dispatched `contextmenu` event at (403, 532) created a zero-width anchor. Floating UI
  aligned the arrow over the pointer. Temporarily changing the arrow's outer width from
  10 to 20 px moved the left edge from 398 to 393, then back to 398 on restore. The submenu
  opened 4 px beyond the trigger on `inline-end`.
- Anchored Toast (4/4) reported bottom/center. Alert Dialog (8/8) inherited the Dialog
  trigger helper and switched between enabled/open and enabled/closed on activation and Escape.
- On `#/all`, repeated the normal comparison in reverse order with the same horizontal results.
  All 63 samples mounted once. The settled console and `#all-summary` agreed on 307/307 checks
  with zero failures. The offset measurements are interactive checks outside that total.
  No application errors occurred. The initial Menu load reported the known `favicon.ico` 404,
  and `#/all` logged the known Slider render callback warning (gap 15).
- Ran `./gradlew :buildSrc:test :mui-kotlin:clean build :mui-kotlin:compileKotlinJs :playground:compileKotlinJs :playground:jsDevelopmentExecutableCompileSync`.
  Both modules compiled with zero errors. Runtime export tests passed 21/21 and verification
  resolved 11,211 bindings. The production build retained the large-chunk warning. All 1,219
  generated Kotlin files matched the pre-build path and content hash.
  `git diff --exit-code -- mui-kotlin/src/jsMain/kotlin` passed.
- Independent read-only review of the Menu sample, plan and history found no issues.
  Ready for human review and commit.

## BUI-033 — Select API study (2026-12-16)

Design study at `cbf440a0`. No module was enabled. The [root API](../plans/base-ui.md#select-root-api) was subsequently approved for BUI-034.

### Evidence from Kotlin wrappers

Checked JetBrains/kotlin-wrappers through [`d9e64ee289`](https://github.com/JetBrains/kotlin-wrappers/commit/d9e64ee289d0980dbd19727dc94d210d40e7ff11)
(2026-12-14) alongside the project's pinned wrappers `2026.11.4`.

- The closest recent decision was [Tree View #2927](https://github.com/JetBrains/kotlin-wrappers/pull/2927#discussion_r4485031537)
  and [#2930](https://github.com/JetBrains/kotlin-wrappers/pull/2930#pullrequestreview-5805286420)
  on 2026-11-06. Upstream retained
  a [marker union](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-muix-tree-view/src/jsMain/generated/muix/tree/view/TreeViewSelectionValue.kt)
  and declined local adapters and a MUI-specific generic value carrier.
  [Local resolution](mui-v9.md#pr-2930-resolution--marker-only-treeviewselectionvalue-2026-11-06).
  A marker alone leaves consumers responsible for narrowing the callback value.
- [React Select](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-react-select/src/jsMain/kotlin/react/select/Value.kt)
  uses `isMulti` and nullable `Value<Option>` with runtime checks. Its 2026 changes to
  [action metadata](https://github.com/JetBrains/kotlin-wrappers/pull/2876) and
  [CSS](https://github.com/JetBrains/kotlin-wrappers/commit/a6180beb580ab360419fe08940b8e44050b8a0b2) did not introduce that design.
  Detecting an array at runtime would also confuse a single array-valued option with multiple options.
- The November React changes to [`useOptimistic`](https://github.com/JetBrains/kotlin-wrappers/commit/56773185790c9314960e2bffc609cdc3c34fbf55)
  and [`+Props`](https://github.com/JetBrains/kotlin-wrappers/commit/6988ca941a3fd94b63a19993aea6bdae00a6ee5f)
  illustrate internal JS bindings behind typed Kotlin functions and a context parameter in the DSL.
  Using both techniques for Select is a proposal. The Tree View review did not address this design.

### Contract and alternatives

In `@base-ui/react@1.9.0`, `select/root/SelectRoot.d.ts` makes both inputs nullable in
both modes. Only the single callback can receive a null selection. In `SelectItem.js`,
removing the last selected item produces an empty array. `SelectRoot.js` passes the same
value to the callback and, unless canceled, to the state setter. Both `JsArray<V>` and
`ReadonlyArray<V>` compiled for the multi callback. The latter follows BUI-020 and avoids
exposing mutation of the pending state. A literal TS `Value[]` mapping would use `JsArray<V>`.

Kotlin's `Boolean` cannot select the callback type from an assigned value. Separate props
on the existing `FC<Props<*>>` pattern preserve types but cannot require an assignment
inside the React builder. A test accepted both an omitted flag and `multiple = false` with
an array callback. React received `undefined` and `false` respectively, both single mode.
Independent public type parameters for input and output also admit inconsistent combinations.

### Isolated checks

- Compiled a temporary binding and separate consumer with Kotlin/JS 2.4.21 and the pinned
  React wrappers. The binding used an internal `@JsName("Root")` member on `Select`,
  `context(builder: ChildrenBuilder)` extensions and internal props subtypes for writing the
  flag after the user block. Calls used the standard `ChildrenBuilder` invocation and no casts.
  Object values, nested triggers and typed event details compiled. Invalid scalar/array
  assignments, unchecked nullable access and direct mode assignments failed compilation.
- Node.js checked both elements against the installed `Select.Root` by identity, verified
  their flags, values and trigger children, and rendered both with `react-dom/server`.
  Spreading the opposite mode into each block still produced the intended flags.
- Ran `./gradlew :mui-kotlin:clean build :mui-kotlin:compileKotlinJs :playground:compileKotlinJs`.
  Both modules compiled, 11,211 runtime bindings resolved and
  `git diff --exit-code -- mui-kotlin/src/jsMain/kotlin` passed. No generator or playground
  changes. The temporary probe did not exercise browser interaction or the full 19-part module.

### Public Select.Root follow-up

2026-12-16, based on `5b75ac8a`. The initial prototype hid the JS binding to protect the mode
flag. A second experiment preserved the public `FC` by restricting its accepted props instead.

- [Material Select](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-mui-material/src/jsMain/generated/mui/material/Select.kt)
  exposes an `FC<SelectProps<*>>` with `multiple: Boolean?` and `value: Any?`.
  [React ChildrenBuilder](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-react/src/jsMain/kotlin/react/ChildrenBuilder.kt)
  keeps standard `ElementType<P>` invocation alongside a typed `Provider<T>` overload.
  [React create](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-react/src/jsMain/kotlin/react/create.kt)
  takes its own props block independently of those overloads. The Select split is a new proposal.
- A separate Kotlin/JS consumer compiled a reference to `Select.Root`, both standard `.create`
  forms, `Select.Root<SelectRootProps<String>>`, the `Select.Root<String>` extension and
  `Select.MultipleRoot<String>`. The public mode receivers were siblings of the sealed FC props
  type. Kotlin rejected external subtypes of the latter, direct flag writes, swapped input shapes
  and `.create<SelectMultipleRootProps<String>>` without a mode setter.
- Node.js verified JS identity for all forms, including the two standalone element factories.
  The DSL examples rendered through React DOM Server with the expected flags despite opposite
  flags in spread props. These checks used Kotlin/JS 2.4.21 and wrappers 2026.11.4 outside the
  project. The clean build and both Kotlin/JS compilation tasks passed again. No generated
  changes or browser checks in this design follow-up.

## BUI-034 — Select (2026-12-16)

Based on `d929ca3e`, with pinned and installed `@base-ui/react@1.9.0`. The user approved
the [public FC design](../plans/base-ui.md#select-root-api) including both standalone factories.
The allow-list now covers 38/43 public runtime modules in 36 registered Base UI samples.

- The generator checks Select's conditional aliases and mode-sensitive members before
  splitting them. It converts the common props with their element parameter intact. Both
  builders and both factories write the mode after the caller's block. The raw public FC
  accepts common props. Only internal types combine it with a writable mode and a selection.
- Value changes receive a typed reason and cancellation methods. Open changes additionally
  expose `preventUnmountOnClose()`. Actions expose `close()` and `unmount()`.
  The three floating state types preserve the extra `none` side. All 19 parts and 56 constants
  across 13 metadata objects matched the installed JS exports.
- `Select.Value.children` keeps its node property. The callback helper installs the function
  in the same JS property using a local cast. The [sample](../../playground/src/jsMain/kotlin/playground/samples/baseui/SelectSample.kt)
  narrows its upstream `any` argument only for the known string-array formatter. The root
  selection callbacks need no casts. The plan records the remaining union and inheritance limits.

**Verification.** The clean build, both Kotlin/JS compilation tasks and the playground
development bundle passed. All 99 generator tests (six new Select tests), 21 runtime
verifier tests and 11,212 runtime bindings passed. All 1,219 existing generated files
were unchanged. The 56 additions and all previous files matched the prepared candidate
byte for byte after clean generation. The sorted path-to-SHA-256 JSON manifest for
1,275 files had SHA-256 `0d7d8c1de85a9808a75a9ec2f251fc13f282a163c7805cc836959eace8a82b35`.

- A separate Kotlin/JS consumer verified the public FC, standard DSL and `.create`
  forms, both builders and both factories against the generated library. Node.js
  confirmed component identity, mode flags after conflicting spreads and server rendering
  with record, flat and grouped labels. Compilation rejected all 15 invalid usages.
- Chrome DevTools CLI with `--headless=false` verified `#/baseui/select` (9/9) and
  `#/all` (64 distinct mounts, 316/316 in the console and `#all-summary`, zero failures).
  Checked the open popup screenshot, mouse and keyboard selection, scrolling, focus
  return, disabled Sydney, cancellation and enabling Rome, clearing all four controls
  and form serialization. DOM checks wait a frame for the portal to render to avoid
  transient failures observed during development. The favicon returned 404 and the
  existing Slider render warning appeared on `#/all`. No Select diagnostics remained.
- Independent read-only review found no issues. The next step is to agree on the
  [Combobox scope](../plans/base-ui.md#group-4--last--design-uncertain-work).

## BUI-035 — Combobox API study (2026-12-16)

Design study at `55d67e63`. No Combobox code was added to the generator, library or
playground during the study. The user subsequently approved the
[collection property design](#combobox-collection-property) for BUI-036.

### Upstream and alternatives

The installed `@base-ui/react@1.9.0` namespace contains 26 components and three functions.
The module also exports 79 constants in 12 metadata objects. In `combobox/root`,
`ComboboxRoot.d.ts` omits 18 members from the 42 in the composed `AriaCombobox.Props`,
then adds 14. Of the omitted members, eight have no same-name public replacement,
including `selectionMode`, `selectedValue`, `keepHighlight` and `formAutoComplete`.
The public `autoHighlight` is boolean and `autoComplete` is a browser autofill string.
`ComboboxRoot.js` translates the public props to the internal selection API.

`AriaCombobox.js` filters source items and derives a separate flat array of selection
values for navigation. `useFilteredItems.js` and `ComboboxCollection.js` read the original
row structure. A single generic loses this distinction for projected keys. Two freely
chosen generics allow a projected root with no projection. Requiring the collection
argument for that overload keeps both types tied to the actual accessors. The
[Select study](#bui-033--select-api-study-2026-12-16) covers the separate problem of
correlating the mode flag with the callback.

Checked JetBrains/kotlin-wrappers through
[`d9e64ee289`](https://github.com/JetBrains/kotlin-wrappers/commit/d9e64ee289d0980dbd19727dc94d210d40e7ff11)
(2026-12-14). These are precedents for individual choices.

- [Material Autocomplete](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-mui-material/src/jsMain/generated/mui/material/Autocomplete.kt)
  exposes a public star-projected FC.
  Its [base props](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-mui-base/src/jsMain/generated/mui/base/useAutocomplete.kt)
  widen conditional selection to `Any?`. The [Tree View and React Select evidence](#evidence-from-kotlin-wrappers)
  also leaves narrowing to the caller.
- [React's November context extension](https://github.com/JetBrains/kotlin-wrappers/commit/6988ca941a3fd94b63a19993aea6bdae00a6ee5f)
  and [useOptimistic](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-react/src/jsMain/kotlin/react/useOptimistic.kt)
  support typed Kotlin entry points around JS bindings. The [November CSSOM change](https://github.com/JetBrains/kotlin-wrappers/commit/c9db31d7d34817c41f4de92f39a76ff96dddc918)
  ties a method's value type to a typed argument through overloads.
  [TanStack Table](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-tanstack-table-core/src/webMain/generated/tanstack/table/core/AccessorFnColumnDef.kt)
  carries source and projected types separately. The specific Combobox overloads are a local proposal.

### Isolated checks and limits

A temporary Kotlin/JS 2.4.21 binding and a separate consumer used wrappers `2026.11.4`
alongside the actual Select declarations. Node.js and React DOM Server verified the public
FC, single and multiple roots, both factories, final mode and collection after conflicting
spreads, omitted loading data, explicit null filtering and both hooks. Five renders read
source cities or groups, including collections keyed by strings. The compiler rejected 27
invalid usages, including wrong source and selection types, raw mode writes, bypassing the
mode via `.create`, object keys, nullable items and invalid event operations.

An unrestricted `Value : Any` accepted object keys. Ten external overloads (two data shapes
times five key types) compiled under the same JS name. Explicit options type arguments or
a typed accessor parameter were needed for nested inference. Kotlin still accepted a group
as a leaf with deliberately mismatched accessors, and grouped external filtering on a flat
collection. The [array property follow-up](#combobox-array-properties) addresses mismatched
filter results. Key uniqueness and the hook's type argument remain caller contracts.

Two clean builds and both Kotlin/JS compilation tasks passed. The 1,275-file manifests
matched each other and the BUI-034 candidate. Relative to `55d67e63`, both runs restored
only `import js.reflect.unsafeCast` in `baseui/SelectValue.ext.kt`. The generated diff against
HEAD therefore contains one line. No browser checks were run for this design study.

### Combobox array properties

The user questioned the four setter functions proposed in BUI-035. Rechecked the
[React Select props](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-react-select/src/jsMain/kotlin/react/select/SelectProps.kt)
and [OptionsOrGroups](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-react-select/src/jsMain/kotlin/react/select/OptionsOrGroups.kt).
The current API uses a property and overloaded factories for arrays of options or groups.
That pattern predates the November 2026 changes. An equivalent prototype preserved array
identity but allowed a flat source and grouped filter result to be assigned together.
Overloads taking either array as the same named root argument were ambiguous for groups.

The [revised proposal](../plans/base-ui.md#combobox-api) uses ordinary array
properties. One type argument selects flat data and a second bounded argument identifies
the group. Both properties use the same row type. A projected collection binds that type
at creation and supplies it to the root along with the item and key types. This extra
type parameter is specific to the Kotlin proposal. With no data argument, explicit type
arguments disambiguate flat and grouped loading.

On 2026-12-16 at `55d67e63`, the isolated binding and consumer compiled with the same
toolchain. React DOM Server rendered six cases. Checked JS identity, a custom group with
label metadata, projected keys, both loading forms, standard FC access and both factories.
All 21 invalid examples were rejected, including mixing plain rows and groups with and
without projection. The type system still cannot detect an arbitrary leaf with a reserved
`items` array. No production API changes or browser tests in this follow-up.

### Combobox collection property

The next BUI-035 prototype at `55d67e63` (2026-12-16) moved projected collections into
the same props block as arrays. The previous argument form guaranteed a collection and
inferred its types before the block. The [updated proposal](../plans/base-ui.md#combobox-api)
uses a non-null `items` property for projections. This follows the property convention for
[Autocomplete options](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-mui-base/src/jsMain/generated/mui/base/useAutocomplete.kt)
and [renderInput](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-mui-material/src/jsMain/generated/mui/material/Autocomplete.kt).
The specific three-parameter overload is local to this design.

Two overloads with `<Item, Group>` and `<Item, Value>` made `Root<City, Region>`
ambiguous. Using `<Item, Value, Row>` for all projections resolved the conflict.
`<City, String, _>` inferred the correct row from flat and grouped collections. Omitting
all type arguments was ambiguous for `MultipleRoot`. The compiler rejected null collection
assignments but accepted a missing assignment with an explicit row or a row inferred from
`filteredItems`. In those cases JS received `undefined`. Keep normal props spread order
for `items` and set the mode after the block.

The isolated Kotlin/JS consumer passed seven React DOM Server cases with explicit row
types and again with inferred rows. The compiler rejected 29 invalid examples including
the wrong key, mismatched rows, swapped modes and bypassing the mode via `.create`.
No generator or playground changes and no browser tests in this design follow-up.

## BUI-036 — Combobox (2026-12-16)

Based on `55d67e63` with the BUI-035 studies in the working tree. The approved
[Combobox API](../plans/base-ui.md#combobox-api) covers the public namespace of
`@base-ui/react/combobox` at 1.9.0. Menu and Autocomplete remain separate work.

- The root FC accepts common props. Each DSL builder and standalone factory supports
  flat arrays, groups and projected collections. All three forms take one props block.
  The collection carries its row type through to `filteredItems`. The mode is set last.
- The [playground sample](../../playground/src/jsMain/kotlin/playground/samples/baseui/ComboboxSample.kt)
  is registered at `#/baseui/combobox`.
- The root adapter checks the private `AriaCombobox` contract and the public replacements.
  All 38 composed props, 15 change reasons and three highlight reasons matched the installed
  declarations. The JS namespace and metadata checks covered 26 components, three functions
  and 79 constants across 12 objects. The allow-list now covers 39/43 public runtime modules
  in 37 Base UI samples.

**Verification.** The clean build, library and playground Kotlin/JS compilation and development
bundle passed. All 112 generator tests (13 new), 21 runtime verifier tests and 11,213 runtime
bindings passed. Clean regeneration added 65 files and preserved all 1,275 files from the
starting tree. All 1,340 files matched the prepared candidate byte for byte. The sorted
path-to-SHA-256 JSON manifest had SHA-256
`a4c6e562d48840abd158322d93c85eb6d01bb79c6c100c580a5bf6ff7dc28f1a`.
The tracked generated diff against HEAD still contains the pre-existing `js.reflect.unsafeCast`
import in `SelectValue.ext.kt`. Clean generation reproduced it.

- A separate Kotlin/JS consumer exercised the public FC, all 12 builder and factory overloads,
  the five primitive key types and loading without data. It checked conflicting mode spreads,
  component identity and seven server renders. Compilation rejected all 46 invalid examples.
- Chrome DevTools CLI with `--headless=false` verified `#/baseui/combobox` (4 API and 7 DOM
  checks) and `#/all` (65 distinct mounts, 327/327 in the console and `#all-summary`, zero
  failures). Both routes covered cancelling and accepting Rome, external filtering, removal
  by chip and Backspace, grouped and grid keyboard selection and repeated form values.
  The direct route also covered pointer highlighting and selection, disabled Sydney, empty
  results, Escape, held closure via `actions.close()`, explicit unmount and clearing all
  four controls. The favicon returned 404 on reload and the existing Slider warning appeared
  on `#/all`. No Combobox diagnostics remained.
- Independent read-only review reported zero findings. The coordinator completed the build
  and browser checks. Human verification and commit remain pending. The next design is
  [Autocomplete](../plans/base-ui.md#group-4--last--design-uncertain-work).

## BUI-037 — Autocomplete API study (2026-12-16)

Study at `c6cf4f8f` after the Combobox commit. The user subsequently approved
[variant C](../plans/base-ui.md#autocomplete-api) for BUI-038.

**Upstream.** In `@base-ui/react@1.9.0`, `autocomplete/root/AutocompleteRoot.d.ts` removes
24 of 42 private root members and declares 18 properties. Two replace inherited callbacks
or flags (`onItemHighlighted` and `submitOnItemClick`), leaving 34 distinct properties.
The JS root fixes selection to `'none'`, fills the input on item press and defaults to
`mode = 'list'` and `openOnInputClick = false`. In `both` the query survives the inline
preview. Pointer highlights skip preview. `inline` and `none` disable internal filtering.
External `filteredItems` takes precedence. The public change details use the base event
contract, while highlight details are shared with Combobox.

The installed namespace has 21 components, two functions and 74 constants across 11
metadata objects. Nineteen components share JS identity with Combobox. Only 15 pairs of
props and state are explicit re-exports. `Trigger` and `InputGroup` omit `placeholder`,
`Item` omits `selected` and `Separator` has a local declaration. `Value` calls its renderer
with a string. `useFilter` binds `useCoreFilter`, without the Combobox selection options.

**Alternatives and wrappers.** Checked JetBrains/kotlin-wrappers at
[`d9e64ee289`](https://github.com/JetBrains/kotlin-wrappers/commit/d9e64ee289d0980dbd19727dc94d210d40e7ff11)
(2026-12-14).

- [Material Autocomplete](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-mui-material/src/jsMain/generated/mui/material/Autocomplete.kt)
  exposes a star-projected FC. Using only React's generic props syntax works here but
  requires spelling the whole props type. The short overloads follow local BUI-036 practice.
  Both props subtypes can be public because the JS root owns the selection mode.
- [React Select's OptionsOrGroups](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-react-select/src/jsMain/kotlin/react/select/OptionsOrGroups.kt)
  wraps arrays. Using that union independently for two props allows incompatible shapes.
  The proposed receivers tie both arrays to the same row type with ordinary assignments.
- [React input value](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-react-dom/src/jsMain/generated/react/dom/html/InputHTMLAttributes.kt)
  and [defaultValue](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-react-dom/src/jsMain/generated/react/dom/html/HTMLAttributes.kt)
  use commented `Any?` unions. Restricting both to `String?` would drop numeric and string-array inputs.
  For `autoHighlight`, the [November boolean union change](https://github.com/JetBrains/kotlin-wrappers/commit/13d171b73a4e29ce7a37dd4e1a6ef41ff76efc72)
  and [BlurOnSelect](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-mui-base/src/jsMain/generated/mui/base/useAutocomplete.ext.kt)
  support a closed union with `@JsRawValue` booleans and `@JsValue` strings.

**Isolated prototype.** A Kotlin/JS 2.4.21 binding subset and a separate consumer exercised
the real JS module. Eight React DOM Server renders covered the FC, both DSL and factory
forms, standard React creation, text renderers and filtered source rows. Verified component
identity, the four mode literals, both JS booleans and `always`, and omitted versus null
filters. The compiler rejected 35 incompatible examples. Explicit `<City, Region>` preserved
metadata. With `<City, _>` the factory inferred `ComboboxGroupData<City>` and lost the title.
`Root { }` sees common props, and `createRoot { }` without type arguments was ambiguous.
The compiler accepted missing grouped items, a group passed as a flat leaf and an object
assigned to the widened input value. No browser test of the proposed API was performed.

**Baseline verification.** The first clean build of `c6cf4f8f` failed to resolve `Ref`
in `ComboboxSample.kt` with the two wildcard imports. Restoring the explicit
`playground.shell.Ref` import used during BUI-036 verification fixed compilation.
The clean build, both Kotlin/JS compilation tasks and the development bundle passed.
Both clean runs reproduced the BUI-036 manifest for all 1,340 files. The only generated
difference from the commit is the previously recorded `js.reflect.unsafeCast` import
in `SelectValue.ext.kt`. Chrome DevTools CLI with `--headless=false` verified the
Combobox documentation link, `#/baseui/combobox` (11/11) and `#/all` (65 distinct mounts,
327/327 in both console and DOM, zero failures). The existing Slider warning remained.

## BUI-038 — Autocomplete (2026-12-16)

Based on `c6cf4f8f` with the BUI-037 study, explicit Combobox sample import and generated
Select import already in the working tree. The [approved API](../plans/base-ui.md#autocomplete-api)
keeps the public FC and provides flat and grouped overloads for both `Root` and `createRoot`.
Arrays are assigned inside the props block. Both receivers work with React's standard
`.create<P>` because the JS root sets the selection mode.

- The generator checks the shared AriaCombobox contract and Autocomplete's own overloads,
  omissions and replacements. All 34 public properties matched the installed declarations
  at `@base-ui/react@1.9.0`. The four modes, string renderer, nullable highlights and
  core filter retain their own types. `autoHighlight` uses JS booleans and `always`.
- The namespace covers 21 components and both functions. Thirty public aliases reuse
  the shared Combobox props and state types. The six local part contracts include
  `AutocompleteSeparator`. All 74 constants across 11 metadata objects matched the JS
  exports. The metadata reader accepts a single relative re-export of the same kind
  for `AutocompleteClearDataAttributes`. It rejects mixed declarations and chains.
- [BaseAutocompleteSample](../../playground/src/jsMain/kotlin/playground/samples/baseui/BaseAutocompleteSample.kt)
  uses `#/baseui/base-autocomplete` to keep the existing Material sample ID unique.
  The allow-list now covers 40/43 runtime modules in 38 Base UI samples.

**Verification.** The clean build, library and playground Kotlin/JS compilation and
development bundle passed. All 124 generator tests (12 new), 21 runtime verifier tests
and 11,214 runtime bindings passed. Clean generation preserved the 1,340 starting files
and added 25 Autocomplete files. All 1,365 files matched the prepared candidate byte
for byte. The sorted path-to-SHA-256 JSON manifest had SHA-256
`a50ed89ff26e385e28c6bd7a6a4452ff46fec16423bea44378ca65c4425e9110`.
The only tracked generated difference from HEAD remains the Select import recorded in BUI-037.

- A separate Kotlin/JS consumer exercised the public FC, both short builders and both
  factories with exact return types, React creation with explicit props, shared aliases
  and rendering alongside Select and Combobox. Node.js checked component identity, mode
  and highlight literals, omitted versus null filters and eight server renders.
  Compilation rejected 49 invalid examples.
- Chrome DevTools CLI with `--headless=false` verified `#/baseui/base-autocomplete`
  (3 API and 9 DOM checks) and `#/all` (66 distinct mounts, 339/339 in the console and
  `#all-summary`, zero failures). Both routes covered cancellation, keyboard preview
  without changing the query, grouped external filtering with form submission, static
  grid navigation and in-page suggestions. The direct route also covered pointer
  highlights and clicks, empty results, disabled controls, Escape, clear, imperative
  close and deferred unmount. The final popup screenshot showed the focus outline and
  positioning arrow. The existing Slider warning appeared on `#/all` and the favicon
  returned 404 on reload. There were no Autocomplete diagnostics.
- Independent read-only review reported zero findings. The coordinator completed the
  build and browser checks. Human verification and commit remain pending. Next, agree
  on the [Form API](../plans/base-ui.md#group-4--last--design-uncertain-work).

## BUI-039 — Form API study (2026-12-16)

Study at `ad31e617`, the Autocomplete commit. The user subsequently approved
[variant B](../plans/base-ui.md#form-api) for BUI-040. Coverage at the time was
40 of 43 runtime modules and 38 Base UI samples.

**Upstream.** In `@base-ui/react@1.9.0`, `form/index.d.ts` exports the named component
and types. `Form.d.ts` bounds and defaults the submitted values to `Record<string, any>`.
`Form.Values<T>` is an identity alias. `field/root/FieldRoot.d.ts` uses its default.
`FormContext['errors']` accepts a string or string array independently for each name.
The render callback receives the native form props including its ref.

`Form.mjs` and `field/root/useFieldValidation.mjs` build plain objects from registered
fields with nonempty names and their current values. A later duplicate replaces an
earlier entry. An invalid field blocks submission and the form focuses the first
available invalid control in document order. After synchronous validation succeeds,
React's `onSubmit` runs first. When supplied, `onFormSubmit` receives values and generic
event details after Base UI prevents the default. The details carry the native event
and `none`. Pending asynchronous validation cannot hold up submission.

**Alternatives.** A fixed record (A) supports indexed access but loses the caller's
submission type. The recommended generic FC (B) retains it through standard React props
and `.create<P>`. Short `Form<LoginValues>` syntax (C) works with two local DSL overloads.
The generic overload alone intercepts `Form { ... }` and fails to infer the values type.
Adding the default overload recovers that call. Form has just one props contract.
B avoids duplicating React's builders.

**Wrappers evidence.** Checked JetBrains/kotlin-wrappers at
[`d9e64ee289`](https://github.com/JetBrains/kotlin-wrappers/commit/d9e64ee289d0980dbd19727dc94d210d40e7ff11)
(2026-12-14).

- [Material Autocomplete](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-mui-material/src/jsMain/generated/mui/material/Autocomplete.kt)
  uses a star-projected FC. React's [builder](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-react/src/jsMain/kotlin/react/ChildrenBuilder.kt)
  and [factory](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-react/src/jsMain/kotlin/react/create.kt)
  take a props type argument. The local direct-export precedent is `RadioGroup`.
- The [November MUI dictionary change](https://github.com/JetBrains/kotlin-wrappers/commit/6c8c593b915d22902284c1b79e4b0546bf861f30)
  and [QueryMeta](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-tanstack-query-core/src/jsMain/generated/tanstack/query/core/QueryMeta.kt)
  support [ReadonlyRecord](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-js/src/webMain/kotlin/js/objects/ReadonlyRecord.kt).
  A consumer's external view inheriting its index operator cannot also be a
  `@JsPlainObject`. The compiler enforces the closed hierarchy.
- [ReactNode](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-react/src/jsMain/kotlin/react/ReactNode.kt)
  illustrates overloaded inline
  conversions. [PromiseResult](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-js/src/webMain/kotlin/js/promise/PromiseResult.kt)
  represents an immediate value or thenable
  in [React actions](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-react/src/jsMain/kotlin/react/raw/useActionStateRaw.kt)
  and [router callbacks](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-tanstack-router-core/src/jsMain/kotlin/tanstack/router/core/UpdatableRouteOptions.kt).
  The two proposed validation factories shorten `PromiseResult(FormError(message))`.
  Kotlin uses explicit `null` for success. Raw strings and Kotlin `Unit` would require
  migration. Always returning a promise would change synchronous submission behavior.

**Prototype.** Separate temporary Kotlin/JS 2.4.21 bindings and consumers used wrappers
2026.11.4 and the installed JS modules. React DOM Server rendered B and C, including
the plan's two-field example for B. Checked FC identity, indexed and named access,
typed creation, native form rendering, mixed errors and synchronous and promised
validation results. Negative compilation covered a non-record type argument, mismatched
submission callbacks, unknown members, cancellation, invalid errors, modes, swapped
action refs and unsupported validator returns. The caller still owns field names and
value types. This study changed no generator, generated files or playground sources.
Browser interactions and independent implementation review remain for integration.

**Baseline.** A clean build of a temporary copy of tracked files reproduced the
`ComboboxSample.kt` failure at `Ref` from BUI-037. With an explicit `playground.shell.Ref`
import in that copy only, `:mui-kotlin:clean build :mui-kotlin:compileKotlinJs :playground:compileKotlinJs`
passed and 11,214 runtime bindings resolved. Both generations reproduced the BUI-038
manifest for 1,365 files. The sole generated difference from `ad31e617` was the
`js.reflect.unsafeCast` import in `SelectValue.ext.kt`. The checked-in baseline still
needs the sample ambiguity resolved and the generated import preserved.

## BUI-040 — Form (2026-12-16)

Based on `47e44947`. The [approved variant B](../plans/base-ui.md#form-api) exposes
`Form: FC<FormProps<*>>` from `@base-ui/react/form`. Standard React builders accept
the default record or a caller's `FormProps<Values>`. The native form ref and
`onSubmit` coexist with `onFormSubmit`, whose details carry the native event and
the sole reason `none`. The generator checks the record bound, props, aliases,
validation modes, actions and the indexed errors declaration against 1.9.0.

- `FormError` preserves strings and arrays. `FieldValidationResult` supports synchronous
  results and promises. The existing Field sample now uses the shared validation mode,
  typed validator and action ref. The validator receives the default values record
  because upstream declares it independently of the parent form.
- [FormSample](../../playground/src/jsMain/kotlin/playground/samples/baseui/FormSample.kt)
  brings coverage to 41 of 43 runtime modules in 39 Base UI samples.
- The Combobox sample imports the shell's `Ref` as `SampleRef` to avoid the wildcard
  conflict recorded in BUI-039. Regeneration also restored the previously recorded
  `js.reflect.unsafeCast` import in `SelectValue.ext.kt`.

**Verification.** The clean build, both Kotlin/JS compilation tasks and the playground
development bundle passed. All 130 generator tests (six new), 21 verifier tests and
11,215 runtime bindings passed. Against the clean BUI-038 baseline, generation changed
only `FieldRoot.kt` and added three Form files. All 1,368 files matched the prepared
candidate byte for byte. The sorted path-to-SHA-256 JSON manifest had SHA-256
`928fa33905deee20386a9d6da0680050917313f99b4756b6337743f0edbfbe20`.

- A separate Kotlin/JS consumer checked FC identity, both React builders, typed creation,
  indexed and named values, mixed errors, native rendering and immediate and promised
  validation. React DOM Server rendered five forms. The compiler rejected 23 invalid uses.
- Chrome DevTools CLI with `--headless=false` verified `#/baseui/form` (2 API and 6 DOM
  checks), `#/baseui/field` (imperative validation, invalid and valid input) and
  `#/baseui/combobox` (11/11 and the documentation link). Form and Field scenarios also
  passed on `#/all` with 67 distinct mounts and 347/347 checks in the console and DOM.
  The aggregate retained the Slider render warning and a DevTools issue about two
  controls without an ID or name. Neither direct Form nor Field showed these diagnostics.
- Form checks covered all three modes, a field override, validation of one or all fields,
  focus on the first invalid control, submit order, default prevention, clearing each
  external error independently and completion of pending validators after submission.
  Chrome normalized the original color assertion to RGB, so the sample checks the
  inline display property instead. The final pass verified autofill attributes and
  label associations after replacing an orphaned outer Field caption with a span.
- Independent read-only review and follow-up review found no issues. Human verification
  and commit remain pending. Next, agree on the [use-render API](../plans/base-ui.md#group-4--last--design-uncertain-work).

## BUI-041 — useRender API study (2026-12-16)

Study at `9c9457d6`, the Form commit. The [useRender proposal](../plans/base-ui.md#userender-api)
was approved for BUI-042. Coverage at the time was 41 of 43 runtime modules in 39 Base UI samples.

**Upstream.** In 1.9.0, `use-render/index.d.ts` re-exports `./useRender.js` via a star
and exports `HTMLProps` and `ComponentRenderFn` as types. The single JS export takes
one object. The function signature bounds state to a record and the ref target to
`Element`. The default tag is `div`. Only `enabled === false` returns null. The internal
hook still runs to preserve hook order. The callback receives the supplied state or
an empty object. A fixed element is cloned with merged props. A callback owns its result.
The internal mapping converts true to an empty attribute, other truthy values to strings,
and omits falsy values. A custom mapping replaces this behavior for its key.

**Alternatives.**

- A single public options object (A) follows the JS signature. A safe common result is
  nullable even for unconditional calls. With no state argument, Kotlin cannot infer
  the generic state from an empty factory call. With an explicitly specified state
  type and no state object, the callback can assume fields that are missing at runtime.
- Separate parameter objects (B) can encode the return types with sibling interfaces.
  This adds types and factories. Extending unconditional parameters with an `enabled`
  member is unsafe. An upcast hides `false` while retaining it in the JS object.
- Kotlin overloads over a single internal binding (C, recommended) keep the JS layout
  private. Requiring state in the two typed overloads enables inference and prevents
  the missing-state case. The two overloads accepting a Boolean return nullable elements,
  including for explicit `true`. Implement the conditional return in the signatures.
  Use the concrete React props type plus a render mixin for the upstream intersection.
  The marker `UseRenderState` permits a closed plain-object hierarchy. Arbitrary records
  can enter through a conversion, which does not infer named members.

**Wrappers evidence.** Checked [JetBrains/kotlin-wrappers at `d9e64ee289`](https://github.com/JetBrains/kotlin-wrappers/commit/d9e64ee289d0980dbd19727dc94d210d40e7ff11)
(2026-12-14). The proposed overload matrix is specific to Base UI.

- [September's useMatch change](https://github.com/JetBrains/kotlin-wrappers/commit/051eea44907d2ec14594d4d7931e8973d60c9daf),
  [its public overloads](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-tanstack-react-router/src/jsMain/kotlin/tanstack/react/router/useMatch.ext.kt)
  and [internal JSO options](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-tanstack-react-router/src/jsMain/kotlin/tanstack/react/router/UseMatchOptions.kt)
  separate the Kotlin call from the JS
  object. [useBlocker](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-tanstack-react-router/src/jsMain/kotlin/tanstack/react/router/useBlocker.ext.kt)
  and [useBlockerResolver](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-tanstack-react-router/src/jsMain/kotlin/tanstack/react/router/useBlockerResolver.kt)
  specialize flag-dependent behavior.
- [IntrinsicType](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-react/src/jsMain/kotlin/react/IntrinsicType.kt) covers
  [HTML](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-react-dom/src/jsMain/generated/react/dom/html/ReactHTML.kt)
  and [SVG](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-react-dom/src/jsMain/generated/react/dom/svg/ReactSVG.kt).
  [DOMAttributes](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-react-dom/src/jsMain/generated/react/dom/DOMAttributes.kt)
  includes refs. The [November React props change](https://github.com/JetBrains/kotlin-wrappers/commit/6988ca941a3fd94b63a19993aea6bdae00a6ee5f)
  preserves the `+props` call site. [ReactNode](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-react/src/jsMain/kotlin/react/ReactNode.kt)
  and [OptionsOrGroups](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-react-select/src/jsMain/kotlin/react/select/OptionsOrGroups.kt)
  illustrate overloaded conversions that preserve JS values.

**Prototype.** Separate temporary bindings and consumers used Kotlin/JS 2.4.21,
wrappers 2026.11.4 and the real JS hook. React DOM Server rendered the plan example,
default div, button, SVG, dynamic records, both render arms, class merging, default
attributes, custom mappings and suppression. Disabled calls returned null and skipped
the callback. Both ref shapes compiled. Negative compilation covered non-null result
assumptions, invalid tags and refs, mixed ref targets, mismatched state, invalid render
returns and non-string attribute values. Misspelled mapping keys and a div ref passed
alongside a button tag compiled. A separate options prototype confirmed the upcast
and missing-state issues. No DOM ref or browser lifecycle checks were performed.

**Baseline.** In an isolated copy of the tracked files the clean build and both
Kotlin/JS compilation tasks passed with 11,215 runtime bindings. All 1,368 regenerated
files matched the BUI-040 manifest. Relative to `9c9457d6`, clean generation again added
only the `js.reflect.unsafeCast` import in `SelectValue.ext.kt`. Preserve the generated
import when preparing the integration. This study changed documentation only.

## BUI-042 — useRender (2026-12-16)

Based on `9c9457d6` and the BUI-041 study. [Variant C](../plans/base-ui.md#userender-api)
adds four public Kotlin overloads over a single internal named import from
`@base-ui/react/use-render`. The generator resolves the local star separately from
the two type-only exports, checks the hook and its dependencies against 1.9.0,
and includes internal external declarations in runtime verification.

- Supplying state preserves the callback type. Supplying `enabled` makes the result
  nullable, even for explicit `true`. Each overload calls the hook once, including
  when disabled. The seven-property plain object stays internal.
- Use concrete React props with `UseRenderComponentProps` for component composition.
  The caller must check string mapping keys and the ref target when overriding
  the element. Mapping callbacks receive a single value as `Any?`.
- [UseRenderSample](../../playground/src/jsMain/kotlin/playground/samples/baseui/UseRenderSample.kt)
  brings coverage to 42 of 43 runtime modules in 40 Base UI samples.

**Consumer verification.** A separate Kotlin/JS consumer compiled the plan example,
typed component props, HTML and SVG tags, record conversions and both ref shapes.
React DOM Server exercised both render alternatives, class merging, default and
custom attributes, suppression and disabled callbacks. A trace of 13 calls to the
real hook matched the arguments of all 13 Kotlin calls, including omitted properties
and two disabled calls. Compilation rejected 16 invalid uses, including attempts to
construct the internal options. Misspelled mapping keys and mismatched tag/ref pairs
still compile as recorded in BUI-041.

**Build and generation.** The clean build, both Kotlin/JS compilation tasks and the
playground bundle passed. All 141 generator tests (11 new), 21 verifier tests and
11,216 runtime bindings passed. Both runtime reports contain exactly one entry for
the new module, `useRender`. Compared with the BUI-041 clean baseline, generation
added only `useRender.kt`, `UseRender.types.kt` and `UseRender.helpers.kt`. Relative
to HEAD, regeneration also restored the `js.reflect.unsafeCast` import in
`SelectValue.ext.kt`. All 1,371 files matched the prepared candidate byte for byte.
The sorted path-to-SHA-256 JSON manifest had SHA-256
`543fd3d6411b06580b0ae92271ff9564d87dd5c4b40c169a7898ba8604a6d36e`.

**Browser and review.** Chrome DevTools CLI with `--headless=false` verified
`#/baseui/use-render` (1 API and 11 DOM checks) and `#/all` (68 distinct mounts,
359/359 checks in the settled console and DOM). Both routes had zero failing checks.

- The fixed element won ordinary props, children and conflicting styles. Classes
  and click handlers followed element-first order. The callback forwarded props
  and both refs. Switching to inactive state omitted default false and zero
  attributes, retained the custom zero value and suppressed the tone attribute.
- Disabling removed both optional buttons and cleared all three refs. Re-enabling
  reattached them. Tested keyboard activation on the direct route and a state
  change while hidden followed by fresh clicks on the aggregate route.
- Chrome serialized green as RGB. The initial browser pass and independent review
  identified the same fragile assertion. The rebuilt sample compares padding
  precedence and separate border properties. Follow-up review found no issues.
  The aggregate retained the Slider render warning and DevTools' issue about two
  fields without an ID or name. The direct route had neither diagnostic.

Human verification and commit remain pending. Next, agree on the `merge-props` API.

## BUI-043 — mergeProps API study (2026-12-16)

Study at `7163a476`, the useRender commit. The [merge-props proposal](../plans/base-ui.md#mergeprops-api)
was approved for BUI-044. At the time, the allow-list covered 42 of 43 modules
in 40 Base UI samples.

**Upstream.** The 1.9.0 entry point re-exports `./mergeProps.js` via a local star.
The four arities of `mergeProps` share one JS function. The other exports are
`mergePropsN`, `makeEventPreventable` and `mergeClassNames`. The TS aliases
`PropsOf<T>` and `InputProps<T>` are local. Each argument may be props, a function
from props to props, or undefined. The array form also accepts zero or one input.

- Objects merge left to right, including shallow style merging. The rightmost ref
  replaces the previous one. Class names and event handlers are ordered right to left.
- A getter receives the accumulated props. Its return value replaces the accumulator.
  The first getter sees a shared empty object. Base UI copies the first getter's
  result and may mutate a later getter's result when merging subsequent objects.
  Getter-supplied handlers are responsible for their own chaining.
- The declaration of `makeEventPreventable` takes and returns `BaseUIEvent<T>`.
  Its JS body installs the method on the original event and returns that event.
  Accepting a plain `SyntheticEvent` in Kotlin is deliberate because React handlers
  on ordinary props see the original type. The method stops earlier merged handlers.
  Ordinary callback values still reach both handlers. The mapped TypeScript event
  intersection has no direct Kotlin equivalent.

**Options considered.**

- A. A single sealed input union expresses every combination. Even a pair of
  ordinary objects needs `mergeProps(MergePropsInput(a), MergePropsInput(b))`.
- B. Overload each position independently for objects and functions. Supporting
  every combination takes 60 signatures across arities two through five. A mixed
  array would still require an input union. A vararg alone loses the arity bounds
  and obscures the separate JS array call.
- C (recommended). Use one typed external binding per runtime function. Keep
  ordinary objects and a final getter convenient through Kotlin overloads. Use
  the sealed input union directly for arbitrary positions. Preserve the single
  array argument in both `mergePropsN` forms. A common `P : Props` flows through
  inputs, getter and result. Use a separate typed view of the same synthetic
  event for prevention. The existing mouse-specific API can stay unchanged.

**Wrappers evidence.** Checked [JetBrains/kotlin-wrappers at `d9e64ee289`](https://github.com/JetBrains/kotlin-wrappers/commit/d9e64ee289d0980dbd19727dc94d210d40e7ff11).
The particular combination in C is a proposal for this module.

- TanStack Table's [Updater](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-tanstack-table-core/src/webMain/generated/tanstack/table/core/Updater.kt)
  models exactly `T | ((T) -> T)` with two inline factories. React's
  [StateSetter](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-react/src/jsMain/kotlin/react/StateSetter.kt)
  accepts either form directly through overloads. These precedents are present
  in the current tree and predate this study.
- The [November 27 React change](https://github.com/JetBrains/kotlin-wrappers/commit/6988ca941a3fd94b63a19993aea6bdae00a6ee5f)
  keeps [`+props`](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-react/src/jsMain/kotlin/react/Props.kt)
  as a shallow copy. The [November 28 CSSOM change](https://github.com/JetBrains/kotlin-wrappers/commit/c9db31d7d34817c41f4de92f39a76ff96dddc918)
  adds typed overloads alongside general
  bindings. [PropsWithClassName](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-react/src/jsMain/kotlin/react/PropsWithClassName.kt)
  already uses [ClassName](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-cssom-core/src/webMain/kotlin/web/cssom/ClassName.kt).
  [SyntheticEvent](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-react-dom/src/jsMain/generated/react/dom/events/SyntheticEvent.kt)
  carries both element and native event
  types. [StringLike.asString](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-js/src/jsMain/kotlin/js/string/StringLike.ext.kt)
  illustrates an inline conversion preserving JS identity.

**Prototype.** Temporary bindings and a separate Kotlin/JS 2.4.21 consumer used
wrappers 2026.11.4, the installed JS module and BUI-042. React DOM Server rendered
the plan example. Checks passed for arities two through five, getters in different
positions, replacement and forwarding, undefined holes, empty, single and six-entry
arrays, class and style precedence, ref replacement and custom callbacks. Synthetic
event fixtures verified handler order, prevention and mouse/keyboard event identity.
No browser or real React event verification was performed in this study.

- Negative compilation caught invalid arities, non-props, incompatible explicit
  props types, getter arguments and returns, non-array inputs, raw strings for
  classes and native events. Unconstrained mixed props can infer a common base,
  including when factories are inferred together. Explicitly choosing the target
  props type rejects incompatible inputs.
- Two untyped `undefined` arguments are ambiguous between the object and union
  overloads. A typed absent value resolves the call. Put the type on `emptyArray`
  to select the appropriate array overload.

**Baseline.** In an isolated copy of `7163a476`, the clean build, both Kotlin/JS
compilations, 21 verifier tests and 11,216 runtime bindings passed. All 1,371 files
matched the BUI-042 clean manifest. Relative to the commit, regeneration again added
only `import js.reflect.unsafeCast` in `SelectValue.ext.kt`. Preserve the generated
import at integration. The study changed only the plan and this log.

## BUI-044 — mergeProps (2026-12-16)

Based on `7163a476` and the BUI-043 study. [Variant C](../plans/base-ui.md#mergeprops-api)
adds the four functions exported by `@base-ui/react/merge-props`. The generator
shares local star discovery with `use-render`, checks each entry point separately
and validates all four fixed signatures, the input union and the event dependencies
against 1.9.0. The runtime report contains one entry per JS function.

- Call `mergeProps` with ordinary props or a trailing getter. Use `MergePropsInput`
  for arbitrary getter positions. Both `mergePropsN` overloads pass a single array.
  `mergeClassNames` accepts and returns nullable `ClassName` values.
- `makeEventPreventable` exposes the Base UI method and flag on a typed view of
  the same React event. `asSyntheticEvent()` recovers its original subtype.
  The existing `BaseUIMouseEvent` and component handlers are unchanged.
- [MergePropsSample](../../playground/src/jsMain/kotlin/playground/samples/baseui/MergePropsSample.kt)
  brings coverage to 43 runtime modules in 41 Base UI samples. The public module
  list, generator allow-list, runtime reports and registered routes agree.
  Group 4 type and export gaps and the Group 5 consumer migration remain open.

**Consumer verification.** A separate Kotlin/JS consumer of the generated library
rendered two buttons with React DOM Server, including the plan example. Checks
covered arities two through five, object and mixed arrays, getters, missing values,
classes, styles, refs, custom callbacks and mouse and keyboard event identity.
Compilation rejected 20 invalid or ambiguous uses. Different props types can infer
a common parent unless the caller pins the type. All-undefined arguments need a
typed value and an empty array needs an element type.

**Build and regeneration.** The clean build, library and playground Kotlin/JS
compilation and development bundle passed. All 151 generator tests (10 new),
21 verifier tests and 11,220 runtime bindings passed. Both runtime reports
added exactly `mergeProps`, `mergePropsN`, `mergeClassNames` and `makeEventPreventable`.
The previous 11,216 records matched after excluding sequential IDs.

The clean output matched all 1,374 candidate files byte for byte. The sorted
path-to-SHA-256 JSON manifest had SHA-256
`5a34df516dd63ada0eb92e1c5cf9f096f25343c6de154bff684605c3a7595197`.
Only `mergeProps.kt`, `MergeProps.types.kt` and `MergeProps.helpers.kt` were new
relative to the clean BUI-043 baseline. Regeneration also restored the missing
`js.reflect.unsafeCast` import in `SelectValue.ext.kt` relative to `7163a476`.

**Browser and review.** Chrome DevTools CLI with `--headless=false` verified
`#/baseui/merge-props` (10 API and click checks, 3 DOM checks), `#/baseui/use-render`
(12/12) and `#/all` (69 distinct mounts, 372/372 in both the settled console and
DOM). All three routes had zero failing checks and no console errors.

- User handlers ran before internal handlers. Only `preventDefault()` cancelled
  dispatch. Only `preventBaseUIHandler()` skipped the internal handler. The React
  event retained its identity. A subsequent normal click ran both handlers.
- Both routes with the new sample verified the rightmost ref, class order,
  winning title and children, style conflicts and unique fields. The useRender
  regression check also covered state mapping, hiding and showing both optional
  buttons, ref cleanup and reattachment on its own route and on the aggregate.
- The aggregate retained the existing Slider callback warning and the DevTools
  issue about two fields without an ID or name. Neither standalone route showed
  those diagnostics. Independent read-only review found no issues.

Committed in `764c9a07`. The next Group 4 design is Menu payload typing (gap 4).

## BUI-045 — Menu payload API study (2026-12-16)

Study at `764c9a07`. [Variant B](../plans/base-ui.md#menu-payload-api) was approved
for BUI-046. Only the plan and log changed during the study. All seven handle
pairs were open across the 43 integrated modules at that point.

**Upstream.** In 1.9.0, `menu/index.parts.d.ts` exposes `MenuHandle` and
`createMenuHandle` as `Menu.Handle` and `Menu.createHandle`. The factory constructs
the same class. Its public API is `open(triggerId: string)`, `close()` and a
read-only `isOpen`. A detached trigger and its root need the same handle instance.
The payload is optional. `menu/root/MenuRoot.mjs` calls `children({ payload })`,
consistent with `PayloadChildRenderFunction` in `utils/popups/popupStoreUtils.d.ts`.
SubmenuRoot explicitly omits the handle, IDs and root children and redeclares
ordinary node children. Its current Kotlin parent would expose root-only props.

**Options considered**

- A. A sealed node-or-function union with two factories fits standalone values.
  It cannot override the mutable `PropsWithChildren.children: ReactNode?` with
  a different type. Replacing that parent also loses its standard child builder.
- B (recommended). Use public star-projected FCs, concrete generic props at the
  call site, a nested class with a flat type alias, a generic factory and the
  existing Base UI `children { args -> … }` convention. This also works with
  `.create<MenuRootProps<Row>>` and keeps ordinary nested menus unchanged.
- C. Add `Menu.Root<Row>` and `Menu.Trigger<Row>` extensions to B. Both worked
  alongside the explicit props calls. They save repetition at the cost of two
  imports and a second meaning for the type argument. Select and Combobox use
  such builders to choose a mode or shape. Menu has no such discriminator.

A second writable property `@JsName("children") var renderChildren` also worked
for assignment. Both properties read the same JS slot, so one getter can return
a node typed as a function. A function-only overload avoids that extra getter.
The inherited node property still must not be read as a node after setting a
callback. The adapter has one internal cast. A plain `fun Handle()` would call
the class without `new`. A constructor value with a fixed `MenuHandle<*>`
result would erase the payload.

**Wrappers evidence.** Checked [JetBrains/kotlin-wrappers at `d9e64ee289`](https://github.com/JetBrains/kotlin-wrappers/commit/d9e64ee289d0980dbd19727dc94d210d40e7ff11).
The combined Menu API is a local proposal.

- [RichTreeView](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-muix-tree-view/src/jsMain/generated/muix/tree/view/RichTreeView.kt)
  exposes
  `FC<RichTreeViewProps<*>>`. [ChildrenBuilder](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-react/src/jsMain/kotlin/react/ChildrenBuilder.kt)
  lets the caller specify the concrete props. [JsMap](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-js/src/webMain/kotlin/js/collections/JsMap.kt)
  models a generic JS class directly. The [June constructor adapter](https://github.com/JetBrains/kotlin-wrappers/commit/feda9cab25575786fc3a9a1808a4e1e58828ae67)
  uses [a constructor's declared result type](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-js/src/webMain/kotlin/js/function/ConstructorFunction.invoke.kt).
- [ConsumerProps](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-react/src/jsMain/kotlin/react/Consumer.kt) has callback-only children.
  [PropsWithChildren](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-react/src/jsMain/kotlin/react/PropsWithChildren.kt) provides ordinary nodes.
  [Updater](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-tanstack-table-core/src/webMain/generated/tanstack/table/core/Updater.kt)
  illustrates option A for a standalone union. The [November React change](https://github.com/JetBrains/kotlin-wrappers/commit/6988ca941a3fd94b63a19993aea6bdae00a6ee5f)
  keeps props spreading available. [JSX](https://github.com/JetBrains/kotlin-wrappers/blob/d9e64ee289d0980dbd19727dc94d210d40e7ff11/kotlin-react/src/jsMain/kotlin/react/jsx/runtime/jsx.kt) reports
  competing children sources and favors builder children.

**Prototype.** Temporary Kotlin/JS 2.4.21 bindings and a separate consumer used
wrappers 2026.11.4 and the installed npm package. CommonJS and ES module tests
verified the factory, both constructor spellings, FC identity, detached and
inline triggers, a missing initial payload and callback fixtures with a row and
with undefined. The ES module imported only `Menu` from the Menu entry point.
React DOM Server also rendered the plan example with its portal closed.

Compilation reported 12 errors covering incompatible handles and payloads,
star-projected writes, unchecked nullable access, invalid callback assignment
and return, missing or null IDs and mutation of `isOpen`. An inline trigger
with a different payload type and no shared handle compiled. React context
cannot enforce that relationship in Kotlin.

**Baseline.** The isolated clean build, both Kotlin/JS compilations, 21 verifier
tests and 11,220 runtime bindings passed. All 1,374 files matched the BUI-044
clean manifest. Compared with the commit, regeneration again added only
`import js.reflect.unsafeCast` in `SelectValue.ext.kt`. No generated files were
edited. Mounted interactions, browser verification and independent code review
remain for implementation.

## BUI-046 — Menu payload API (2026-12-16)

Implemented [variant B](../plans/base-ui.md#menu-payload-api) from BUI-045 on
`764c9a07` for Base UI 1.9.0. The 43 runtime modules and 41 Base UI samples
are unchanged in count. Menu exposes 27 of its 28 public values. `Menu.useFilter`
and the six other handle pairs remain in [Group 4](../plans/base-ui.md#group-4--last--design-uncertain-work).

- `Menu.Root` and `Menu.Trigger` stay public FCs. Their props and the trigger
  state helpers share the generator's payload parameter registry. The nested
  `Menu.Handle` class, flat `MenuHandle` alias and `Menu.createHandle` preserve
  the same invariant type. The root's `children` overload receives an object
  with a nullable payload. Ordinary nested menus keep the usual React builder.
- The adapter validates the exports, class, factory, props and callback.
  SubmenuRoot shares the MenuRoot member extraction with Context Menu and
  omits root-only controls. Its inherited `actionsRef` and `onItemHighlighted`
  retain their previous type limitations. Context Menu output is byte-identical.
  The runtime verifier now checks direct namespace members including classes.
- A standalone Kotlin/JS consumer verified FC identity, both constructor spellings,
  factory identity by class, the plan example, ordinary children, an absent
  payload and callback fixtures with a row and undefined. It compiled all three
  trigger helpers and the submenu callback. The negative fixture produced 23
  expected errors covering incompatible types, star projections, callback misuse,
  read-only properties, trigger IDs and excluded submenu props.

**Build and regeneration.** The clean build, both Kotlin/JS compilations and
development bundle passed. All 157 generator tests, 21 runtime verifier tests
and 11,220 bindings passed. Only the Menu request gained members, exactly
`Handle` and `createHandle`. The resolved bindings stayed identical. The
1,375 generated files matched the candidate byte for byte. The sorted
path-to-SHA-256 JSON manifest had SHA-256
`f562d1309f23154bf6c35fec0925a545c3ef86fef1ba6f428480a2433d282506`.
Relative to the BUI-045 clean baseline, six Menu files changed and
`Menu.types.kt` was added. Regeneration also restored the previously missing
`js.reflect.unsafeCast` import in `SelectValue.ext.kt` relative to the commit.

**Chrome DevTools CLI with `--headless=false`.** Verified the rebuilt playground.

- [MenuSample](../../playground/src/jsMain/kotlin/playground/samples/baseui/MenuSample.kt)
  passed 2/2 on `#/baseui/menu`. Both there and on `#/all`, the initial payload
  was absent. Switching Dawn → Dusk → Playlist changed the expanded trigger,
  menu text and payload, including clearing the previous value. Opening Dusk
  by ID and closing through the queue action reported `imperative-action` and
  updated `isOpen`. A screenshot and DOM measurements confirmed the relocated
  status line stayed clear of the popup.
- Escape closed the detached menu. Song measured −4 and 0 CSS pixels relative
  to its trigger. Share opened at `inline-end`, Copy link closed the tree,
  Shuffle toggled and Escape dismissed the menu.
- `#/baseui/context-menu` passed 5/5. A dispatched contextmenu event opened
  the card menu. Hovering More actions and clicking Archive closed it with
  `action=archive` and `reason=item-press`.
- `#/all` mounted 69 distinct samples. The settled console and DOM agreed on
  374/374 checks, including after interaction. All routes had zero failing
  checks and no application errors. Menu's cache-bypassing reload reported
  the known favicon 404. The aggregate retained the existing Slider callback
  warning and DevTools issue about two fields without an ID or name.

Independent read-only review of the final implementation found no issues.
The implementation landed with Tooltip in `64660dba` (see [BUI-049](#bui-049--preview-card-handoff-2026-12-22)).

## BUI-047 — Tooltip payload API study (2026-12-22)

Studied the [Tooltip API](../plans/base-ui.md#tooltip-payload-api)
against `764c9a07` plus the uncommitted BUI-046 Menu implementation. Variant B
was approved for BUI-048. Six handle pairs were open at the time of the study.

**Upstream 1.9.0.** The Tooltip part index exports the factory before the class.
Resolve aliases by name. `TooltipRoot` is a generic callable const, while
`MenuRoot` is a function declaration. The Tooltip trigger signature uses
`TooltipTrigger.Props<Payload>` and inherits button children. Menu declares
trigger children explicitly. Both roots use the same `PayloadChildRenderFunction`
and call it with `{ payload }`. The two JS constructors have distinct identities
and their stores are component-specific. The trigger reads its payload through
the shared popup registration mechanism. Tooltip can open on hover or focus.

**Options**

- A. A common `PopupHandle<P>` on both props allows cross-component assignments
  with matching payload types. Distinct aliases to that same type do not fix this.
- B (recommended). Keep the JS classes distinct, share the callback declaration
  and generate the matching Menu and Tooltip APIs from common templates. Preserve
  ordinary builders, explicit props specialization and `.create`.
- C. Add `Tooltip.Root<Hint>` and `Tooltip.Trigger<Hint>` builders over B.
  This shortens the call site but introduces another meaning for the type argument
  and extra imports without selecting a different props shape.

**Wrappers evidence.** Checked [JetBrains/kotlin-wrappers at `53239dbe06`](https://github.com/JetBrains/kotlin-wrappers/commit/53239dbe06af2017695f22b280fce0fc547f3666).
[RichTreeView](https://github.com/JetBrains/kotlin-wrappers/blob/53239dbe06af2017695f22b280fce0fc547f3666/kotlin-muix-tree-view/src/jsMain/generated/muix/tree/view/RichTreeView.kt)
and [ChildrenBuilder](https://github.com/JetBrains/kotlin-wrappers/blob/53239dbe06af2017695f22b280fce0fc547f3666/kotlin-react/src/jsMain/kotlin/react/ChildrenBuilder.kt) support the generic FC
approach.
[JsMap](https://github.com/JetBrains/kotlin-wrappers/blob/53239dbe06af2017695f22b280fce0fc547f3666/kotlin-js/src/webMain/kotlin/js/collections/JsMap.kt) models a generic class directly.
[ConsumerProps](https://github.com/JetBrains/kotlin-wrappers/blob/53239dbe06af2017695f22b280fce0fc547f3666/kotlin-react/src/jsMain/kotlin/react/Consumer.kt) accepts a callback only.
[PropsWithChildren](https://github.com/JetBrains/kotlin-wrappers/blob/53239dbe06af2017695f22b280fce0fc547f3666/kotlin-react/src/jsMain/kotlin/react/PropsWithChildren.kt) has a mutable node property
and
[JSX](https://github.com/JetBrains/kotlin-wrappers/blob/53239dbe06af2017695f22b280fce0fc547f3666/kotlin-react/src/jsMain/kotlin/react/jsx/runtime/jsx.kt) diagnoses competing children sources.
The [December 19 DOM union change](https://github.com/JetBrains/kotlin-wrappers/commit/226e3c786fd16ca0ff3e5836ffde43d4ccf7338e)
uses `@JsUnion` for values such as `Capture`. A standalone union cannot replace
the inherited mutable node property. The callback extension follows local Menu
practice. The project remains pinned to wrappers 2026.11.4.

**Verification.** A temporary Kotlin/JS 2.4.21 binding and separate consumer
used the generated Menu callback types and installed Tooltip module. React DOM
Server rendered the plan example with the portal closed, an inline trigger and
a callback with absent initial payload. Direct callback fixtures covered a hint
and undefined. FC identity, constructor and factory identity by class and
initial closed state passed. Compilation rejected 14 invalid uses including
cross-component assignments, mismatched payloads, star-projected writes, invalid
children, missing or null IDs and a write to `isOpen`.

An isolated clean build of the BUI-046 working tree passed both Kotlin/JS
compilations, 157 generator tests, 21 verifier tests and 11,220 runtime bindings.
All 1,375 files matched the BUI-046 manifest byte for byte. This study changed
only the plan and history. Mounted interactions and browser checks remain for
the implementation.

## BUI-048 — Tooltip payload API (2026-12-22)

Implemented [variant B](../plans/base-ui.md#tooltip-payload-api) from
[BUI-047](#bui-047--tooltip-payload-api-study-2026-12-22) on top of the
uncommitted [Menu implementation](#bui-046--menu-payload-api-2026-12-16)
at HEAD `764c9a07`. Both changes subsequently landed in `64660dba`
(see [BUI-049](#bui-049--preview-card-handoff-2026-12-22)).

**Generator.** Menu and Tooltip share the anchored handle template in
`BaseUiPopup.kt`. It matches exports by name because the two modules list
the class and factory in opposite orders. Each component retains its own
class and props checks. `Tooltip.Handle<Payload>`, its `TooltipHandle` alias
and `Tooltip.createHandle<Payload>()` expose `open(triggerId: String)`,
`close()` and read-only `isOpen`. Both public FCs retain their projections.
Explicit props tie the invariant handle to the trigger payload. The root
extension accepts a function with nullable payload alongside ordinary node
children. The shared callback types are emitted once for either or both
modules. Regression tests cover these combinations and declaration drift.

**Verification.** The clean build, library and playground Kotlin/JS compilations
and development executable sync passed with 160 generator tests, 21 verifier
tests and 11,220 runtime bindings. Only the Tooltip request changed relative
to BUI-046, adding `Handle` and `createHandle` to the eight parts. All 1,377
generated files matched the candidate byte for byte. The manifest SHA-256 was
`e266e57578481dd284c30240f121d540217e3d0fdaff7738d7a98baaef22cef1`.
Five Tooltip files changed or appeared. The other two files moved the callback
types from `Menu.types.kt` to `PayloadChildRenderFunction.kt`.

A temporary separate Kotlin/JS 2.4.21 consumer used the generated library,
wrappers 2026.11.4 and Base UI 1.9.0. Server rendering, callback fixtures
with present and absent payloads, FCs, constructor and factory identity,
state helpers and `actionsRef` passed. The compiler reported all 19 expected
errors including mixed Menu and Tooltip handles, incompatible payloads,
projected writes, invalid children, missing or null IDs and writes to
read-only properties. Independent code review found no issues.

**Visible Chrome.** Chrome DevTools CLI ran with `--headless=false`.

- `#/baseui/tooltip` passed 6/6 checks. Hover switched Save, Copy and Share
  between Ctrl+S, Ctrl+C and No shortcut. Share cleared the payload. Tab
  switched focus between Save and Copy. Escape dismissed the popup. Opening
  Save by ID and closing by keyboard through the handle reported
  `imperative-action`. Closing cleared the active trigger and retained the
  last payload. Disabling prevented hover on both examples. The original
  provider switched content and closed through `actionsRef`.
- `#/baseui/menu` passed 2/2 checks. Dawn, Dusk and Playlist switched or
  cleared the payload. Queue playlist, opening Dusk by ID, Queue Dusk and
  Escape worked.
- `#/all` mounted 69 distinct samples and passed 376/376 checks before and
  after repeating the detached Tooltip hover and handle interactions.
  Diagnostics were limited to a favicon 404 on the standalone route and
  the known Slider render warning and two field ID/name issues on the
  aggregate route.

Five handle pairs remain in gap 4. Preview Card is next. Gap 19 positioning
work remains separate.

## BUI-049 — Preview Card handoff (2026-12-22)

Verified `64660dba` on both `main` and `origin/main`. The commit includes
the [Menu study](#bui-045--menu-payload-api-study-2026-12-16),
[Menu implementation](#bui-046--menu-payload-api-2026-12-16),
[Tooltip study](#bui-047--tooltip-payload-api-study-2026-12-22) and
[Tooltip implementation](#bui-048--tooltip-payload-api-2026-12-22).
The studies explain why both designs kept public FCs and ordinary props,
used separate JS classes for type safety and shared the render callback.

**Next request.** Start with the [Preview Card API study](#bui-050--preview-card-api-study-2026-12-22).
No design has been selected for Preview Card. The next deliverable is a
comparison and recommendation. For later implementation checks, the requested
browser workflow is Chrome DevTools CLI with `--headless=false` on
`#/baseui/preview-card` and `#/all`.

**Generation baseline.** Clean generation in an isolated copy of `64660dba`
matched 1,376 of 1,377 checked-in files byte for byte. The sole difference
was the addition of `import js.reflect.unsafeCast` in `SelectValue.ext.kt`,
also observed in BUI-045. Account for this when comparing future generator
output. Keep the generated import and avoid manual edits to generated files.

**Fresh checkout.** Run `./gradlew kotlinNpmInstall` before tests that read
installed typings. In the isolated checkout, `:buildSrc:test` ran before
`:kotlinNpmInstall` on the first combined build and seven tests failed.
After installation the clean build passed, including both Kotlin/JS
compilations, 160 generator tests and 11,220 runtime bindings. The same
single import difference remained. This handoff changes documentation only.
Browser checks were last run for BUI-048.

## BUI-050 — Preview Card API study (2026-12-22)

Studied `84699630` against installed `@base-ui/react@1.9.0`.
[Variant B](../plans/base-ui.md#preview-card-payload-api) was approved for BUI-051.
Only the plan and history changed during the study. Five handle pairs were open.

**Upstream.** Like Tooltip, `preview-card/index.parts.d.ts` and its ESM counterpart
export eight components and list `createHandle` before `Handle`. Preview Card has
Backdrop where Tooltip has Provider. The factory constructs its own JS class.
Both handle declarations fit the existing anchored popup template, including
`open(triggerId: string)`, `close()` and the `isOpen` getter. Both generic roots
call function children with `{ payload }`. The trigger forwards the active payload
through `useTriggerDataForwarding`, including `undefined` for an empty link.

**Options**

- A. A common `PopupHandle<P>` (even behind separate aliases) accepts Tooltip
  and Menu handles with the same payload. Each runtime class has its own store.
- B (recommended). Generate a distinct `PreviewCard.Handle<P>` and its factory
  through `@base-ui/react/preview-card`. Reuse the FC builders and the shared
  `@JsPlainObject` params with `val payload: P?`. The root-only `children`
  extension stores the callback unchanged with one internal cast. It preserves
  node children without introducing a second getter for the same JS property.
- C. Additional `PreviewCard.Root<Page>` and `PreviewCard.Trigger<Page>` builders
  compiled alongside B. They shorten the calls but need extra imports and give
  the type argument two meanings. Preview Card has no mode to select.

**Wrappers.** Rechecked the [BUI-047 sources](#bui-047--tooltip-payload-api-study-2026-12-22)
at [JetBrains/kotlin-wrappers HEAD `53239dbe06`](https://github.com/JetBrains/kotlin-wrappers/commit/53239dbe06af2017695f22b280fce0fc547f3666)
(2026-12-21). [RichTreeView](https://github.com/JetBrains/kotlin-wrappers/blob/53239dbe06af2017695f22b280fce0fc547f3666/kotlin-muix-tree-view/src/jsMain/generated/muix/tree/view/RichTreeView.kt),
[ChildrenBuilder](https://github.com/JetBrains/kotlin-wrappers/blob/53239dbe06af2017695f22b280fce0fc547f3666/kotlin-react/src/jsMain/kotlin/react/ChildrenBuilder.kt) and
[`create`](https://github.com/JetBrains/kotlin-wrappers/blob/53239dbe06af2017695f22b280fce0fc547f3666/kotlin-react/src/jsMain/kotlin/react/create.kt) support explicit props on a projected FC.
[JsMap](https://github.com/JetBrains/kotlin-wrappers/blob/53239dbe06af2017695f22b280fce0fc547f3666/kotlin-js/src/webMain/kotlin/js/collections/JsMap.kt) models a generic JS class directly.
[ConsumerProps](https://github.com/JetBrains/kotlin-wrappers/blob/53239dbe06af2017695f22b280fce0fc547f3666/kotlin-react/src/jsMain/kotlin/react/Consumer.kt) has function-only children.
[PopperOwnProps](https://github.com/JetBrains/kotlin-wrappers/blob/53239dbe06af2017695f22b280fce0fc547f3666/kotlin-mui-base/src/jsMain/generated/mui/base/Popper.types.kt#L46)
keeps only the node branch. A standalone union like [Capture](https://github.com/JetBrains/kotlin-wrappers/blob/53239dbe06af2017695f22b280fce0fc547f3666/kotlin-react-dom/src/jsMain/generated/react/dom/html/Capture.kt)
cannot override the mutable `ReactNode?` in [PropsWithChildren](https://github.com/JetBrains/kotlin-wrappers/blob/53239dbe06af2017695f22b280fce0fc547f3666/kotlin-react/src/jsMain/kotlin/react/PropsWithChildren.kt).
[`PropsWithSx.sx`](https://github.com/JetBrains/kotlin-wrappers/blob/53239dbe06af2017695f22b280fce0fc547f3666/kotlin-mui-system/src/jsMain/generated/mui/system/sx.kt)
illustrates a same-name extension for setting a prop. The callback adapter follows
local Menu and Tooltip practice. [JSX](https://github.com/JetBrains/kotlin-wrappers/blob/53239dbe06af2017695f22b280fce0fc547f3666/kotlin-react/src/jsMain/kotlin/react/jsx/runtime/jsx.kt) reports competing
sources of children and keeps the builder nodes.

**Link contract.** Both callable trigger signatures include
`React.RefAttributes<HTMLElement>`. Preview Card additionally specifies
`BaseUIComponentProps<'a', PreviewCardTriggerState, React.ComponentPropsWithRef<'a'>>`.
[AnchorHTMLAttributes](https://github.com/JetBrains/kotlin-wrappers/blob/53239dbe06af2017695f22b280fce0fc547f3666/kotlin-react-dom/src/jsMain/generated/react/dom/html/AnchorHTMLAttributes.kt) inherits
[DOMAttributes](https://github.com/JetBrains/kotlin-wrappers/blob/53239dbe06af2017695f22b280fce0fc547f3666/kotlin-react-dom/src/jsMain/generated/react/dom/DOMAttributes.kt) and the [contravariant ref](https://github.com/JetBrains/kotlin-wrappers/blob/53239dbe06af2017695f22b280fce0fc547f3666/kotlin-react/src/jsMain/kotlin/react/Ref.kt).
Keep the existing `Ref<HTMLAnchorElement>?`. The runtime forwards the ref and
link props to an anchor. Its mouse hover and initial visible focus both use
`delay` (600 ms). Focus transfer between open triggers can be immediate.
Hover close defaults to 300 ms. Tooltip uses a button, provider delays and
undelayed focus. Its `disabled` and `closeOnClick` do not apply to Preview Card.

**Pinned consumer.** Temporary bindings and a separate Kotlin/JS 2.4.21 consumer
used wrappers 2026.11.4 and the generated shared callback types. React DOM Server
rendered the inline and detached examples, including `href`, `target`, `rel` and
the empty initial payload. Constructor, alias, factory, FC identity, callback
identity, present and absent payloads and detached no-op calls passed.
Both anchor and general HTMLElement refs compiled. The compiler rejected 20
invalid uses including mixed handles, mismatched payloads, projected writes,
button refs, invalid children, unsafe nullable access, missing or null IDs
and writes to read-only properties. A mismatched inline trigger without a
shared handle compiled. A separate union override failed as expected.

The existing `render` helper loses `props.href`. An anchor-specific prototype
restored it and rendered `a.create { +props }`. It rejected an existing callback
typed with `HTMLAttributes<HTMLElement>` because the element parameter is
invariant. Keep this source compatibility decision separate from gap 4.

**Baseline.** After `kotlinNpmInstall`, an isolated clean build passed both
Kotlin/JS compilations, 160 generator tests, 21 verifier tests and 11,220 runtime
bindings. 1,376 of 1,377 files matched byte for byte. Only the known
[`SelectValue.ext.kt` import](#bui-049--preview-card-handoff-2026-12-22) differed.

**Chrome DevTools MCP.** This is the requested browser workflow for Preview Card,
superseding the CLI instruction in BUI-049.

- The current `#/baseui/preview-card` mounted once and passed 6/6. Hover and Tab
  switched anchors, Escape dismissed and the upper link's card closed through
  `actionsRef`. At 1800×920 with a 225 px vertical scroll, the lower link's
  positioner alternated between top (zero height) and bottom (160 px) over
  40 frames, 20 each. The close button's center was outside the viewport on
  bottom frames and clicking it timed out. This predates the proposed binding.
- `#/all` mounted 69 distinct samples. The console and `#all-summary` agreed on
  376/376 with zero failures before and after hover and action close. Diagnostics
  were the standalone favicon 404, the known Slider warning and two form field
  ID/name issues on the aggregate route.
- A temporary mounted Kotlin/JS prototype showed the correct anchor ref, switched
  payloads on hover and Tab, and cleared the value on a link without a payload.
  Escape and imperative close retained the last payload. Opening by ID and closing
  from the buttons reported `imperative-action`. After Escape left a link focused,
  clicking Open immediately produced an imperative open followed by a
  `trigger-focus` close, consistent with the deferred blur handler in `useFocus`.
  Activating Open with focus already on the button worked. The console was empty.

See [BUI-051](#bui-051--preview-card-payload-api-2026-12-22) for the implementation.

## BUI-051 — Preview Card payload API (2026-12-22)

Implemented the [approved design](../plans/base-ui.md#preview-card-payload-api)
on `84699630` with `@base-ui/react@1.9.0`. The shared anchored popup template
emits a distinct `PreviewCard.Handle<Payload>`, the flat `PreviewCardHandle`
alias and `PreviewCard.createHandle<Payload>()`. Root and Trigger preserve the
same invariant type on handle assignments. The root accepts ordinary children
and a typed callback through the existing shared params. Preview Card validates
its own callable declarations, including the anchor-specific third type argument.
The existing `render` signature stays unchanged for compatibility (gap 11).

**Verification.** A clean build passed both Kotlin/JS compilations, 163 generator
tests, 21 verifier tests and 11,220 runtime bindings. The development bundle
sync passed. Only the Preview Card request changed, adding the class and factory
to the eight existing component values. Five generated Preview Card files differ
from a clean build of the baseline. The working tree also includes the known
[`SelectValue.ext.kt` import](#bui-049--preview-card-handoff-2026-12-22).
All 1,378 files matched the candidate byte for byte on clean regeneration.
The sorted path and content manifest SHA-256 was
`b6fc0a625e8d2e4357d4fcd8ca10eb37e973b7c3f8a18d8819de7568cb0ed07c`.

A separate Kotlin/JS 2.4.21 consumer used the generated library and wrappers
2026.11.4. React DOM Server rendered inline and detached links with refs,
link attributes, state helpers and the existing `render` callback. Checks covered
FC identity, constructor and factory identity, the class alias, detached no-op
calls, callback identity and present and missing payloads. Compilation rejected
all 22 invalid examples including cross-component handles in both directions,
incompatible payloads, projected writes, button refs and invalid callback results.

**Chrome DevTools MCP.** Verified the rebuilt playground against the two
[study observations](#bui-050--preview-card-api-study-2026-12-22).

- `#/baseui/preview-card` mounted once and passed 8/8 API checks and 1/1 DOM
  check. The detached trigger's anchor ref, `href`, `target` and `rel` matched.
  Hover switched between Design guide, API reference and Index. Index cleared
  the payload. Tab moved focus between the first two links. Escape dismissed
  the popup and retained the last payload.
- The sample queues `open` after the trigger's deferred blur. The first click
  after Escape opened Design guide by ID. Enter on the focused Open button
  also worked. Opening and closing through the handle reported
  `imperative-action`. Closing cleared the active trigger and retained the payload.
- The controlled example uses the upstream positioner size variables so that
  the popup can leave normal flow without collapsing its positioner. At
  1800×920 with the lower link near y=756, the upper card opened below its
  link and the lower card stayed above its link for 40/40 sampled frames on
  each route. The positioner stayed 160 px tall and the close button remained
  reachable. Clicking it closed the card through `actionsRef` on both routes.
- `#/all` mounted 69 distinct samples. The settled console summary and
  `#all-summary` matched at 379/379 with zero failures before and after the
  detached and controlled interactions. The standalone favicon 404, existing
  Slider warning and two form field ID/name issues were the only diagnostics.

Independent read-only review found no issues. Committed in `8302745e` on
`main` and `origin/main`. Four handle pairs remain in gap 4.

## BUI-052 — Popover API study (2026-12-22)

Studied `8302745e` with installed `@base-ui/react@1.9.0`.
[Variant B](../plans/base-ui.md#popover-payload-api) was approved for BUI-053.
Only the plan and history changed during the study. [BUI-029](#bui-029--popover-2026-12-12) already
covers eleven components, actions and change reasons.

**Options**

- A. Keep non-generic props and add typed helpers. Existing `Any?` setters
  would still accept a wrong payload or handle. Kotlin rejects narrowing
  a mutable property in a subtype. A common `PopupHandle<P>` would also
  allow exchanging distinct components' handles.
- B (recommended). Follow [Tooltip](#bui-048--tooltip-payload-api-2026-12-22)
  and [Preview Card](#bui-051--preview-card-payload-api-2026-12-22). Keep the
  component values, parameterize both props and expose the JS class through
  its namespace with a Kotlin alias. Reuse the shared params and the root-only
  `children` extension. One internal cast stores the callback unchanged.
  Explicit props types need `<*>` or a concrete type argument.
- C. Extra `Popover.Root<Page>` and `Popover.Trigger<Page>` builders compiled
  alongside B. They require extension imports and make a type argument stand
  for either payload or props. Popover has no selection mode for them to set.

**Upstream and generator.** `popover/index.parts.d.ts` and `index.parts.mjs`
export the eleven parts plus `createHandle` and `Handle` through
`@base-ui/react/popover`. The factory constructs a new `PopoverHandle`.
`store/PopoverHandle.d.ts` fits the [anchored handle contract](../../buildSrc/src/main/kotlin/karakum/mui/BaseUiPopup.kt)
with a required string ID, `close()` and the read-only `isOpen` getter.
Keep Dialog's nullable ID and `openWithPayload` separate.

- Validate the generic function `PopoverRoot<Payload = unknown>` taking
  `PopoverRoot.Props<Payload>`. Tooltip and Preview Card declare callable constants.
  The trigger's callable uses `PopoverTriggerProps<Payload> & React.RefAttributes<HTMLElement>`
  directly. [BaseUiPopover.kt](../../buildSrc/src/main/kotlin/karakum/mui/BaseUiPopover.kt)
  already checks the `NativeButtonProps & BaseUIComponentProps<'button', PopoverTriggerState>`
  intersection and seven members before conversion to an interface.
- Add Root and Trigger to the payload allow-list in
  [BaseUi.kt](../../buildSrc/src/main/kotlin/karakum/mui/BaseUi.kt) to retain
  `Payload` on both props and the trigger helper receivers. Apply
  `baseUiPopupKnownTypes("Popover")` only to the root and trigger declarations in
  [Generator.kt](../../buildSrc/src/main/kotlin/karakum/mui/Generator.kt).
  The existing Popover actions-ref mapping is global. Adding generic entries
  there would affect unrelated declarations. Preserve the nine reasons,
  `actionsRef`, button attributes and the `className`, `style` and `render` helpers.
- For implementation, check the 13 namespace values, signature drift, single
  callback emission alone and with the other three modules, and unchanged
  output elsewhere. Replace the negative cases that assume Popover lacks
  handle support in `BaseUiDiagnosticsTest`, `BaseUiMenuTest` and
  `BaseUiPreviewCardTest` with a namespace outside the anchored popup list.

**Wrappers.** Checked [JetBrains/kotlin-wrappers `21007fa3fc`](https://github.com/JetBrains/kotlin-wrappers/commit/21007fa3fc6f5d575047dc5f7cb3d902f20bc122)
on 2026-12-22. [RichTreeView](https://github.com/JetBrains/kotlin-wrappers/blob/21007fa3fc6f5d575047dc5f7cb3d902f20bc122/kotlin-muix-tree-view/src/jsMain/generated/muix/tree/view/RichTreeView.kt)
uses a projected [FC](https://github.com/JetBrains/kotlin-wrappers/blob/21007fa3fc6f5d575047dc5f7cb3d902f20bc122/kotlin-react/src/jsMain/kotlin/react/FC.kt).
[ChildrenBuilder](https://github.com/JetBrains/kotlin-wrappers/blob/21007fa3fc6f5d575047dc5f7cb3d902f20bc122/kotlin-react/src/jsMain/kotlin/react/ChildrenBuilder.kt)
and [create](https://github.com/JetBrains/kotlin-wrappers/blob/21007fa3fc6f5d575047dc5f7cb3d902f20bc122/kotlin-react/src/jsMain/kotlin/react/create.kt)
take the concrete props type. [PropsWithChildren](https://github.com/JetBrains/kotlin-wrappers/blob/21007fa3fc6f5d575047dc5f7cb3d902f20bc122/kotlin-react/src/jsMain/kotlin/react/PropsWithChildren.kt)
has mutable `ReactNode?` children. [ConsumerProps](https://github.com/JetBrains/kotlin-wrappers/blob/21007fa3fc6f5d575047dc5f7cb3d902f20bc122/kotlin-react/src/jsMain/kotlin/react/Consumer.kt)
supports a callback alone. [PropsWithSx.sx](https://github.com/JetBrains/kotlin-wrappers/blob/21007fa3fc6f5d575047dc5f7cb3d902f20bc122/kotlin-mui-system/src/jsMain/generated/mui/system/sx.kt)
illustrates a same-name extension. [JSX](https://github.com/JetBrains/kotlin-wrappers/blob/21007fa3fc6f5d575047dc5f7cb3d902f20bc122/kotlin-react/src/jsMain/kotlin/react/jsx/runtime/jsx.kt)
reports competing child sources and keeps the builder nodes.
[ButtonHTMLAttributes](https://github.com/JetBrains/kotlin-wrappers/blob/21007fa3fc6f5d575047dc5f7cb3d902f20bc122/kotlin-react-dom/src/jsMain/generated/react/dom/html/ButtonHTMLAttributes.kt)
inherits [DOMAttributes](https://github.com/JetBrains/kotlin-wrappers/blob/21007fa3fc6f5d575047dc5f7cb3d902f20bc122/kotlin-react-dom/src/jsMain/generated/react/dom/DOMAttributes.kt).
The [contravariant Ref](https://github.com/JetBrains/kotlin-wrappers/blob/21007fa3fc6f5d575047dc5f7cb3d902f20bc122/kotlin-react/src/jsMain/kotlin/react/Ref.kt)
lets the existing button receiver accept a general HTMLElement ref too.

**Pinned consumer.** Built temporary bindings and a separate Kotlin/JS 2.4.21
consumer with wrappers 2026.11.4 and the generated `PayloadChildRenderFunction`.
The plan example and the existing sample body compiled against the prototype.
Checked the constructor, alias, factory, component and callback identities,
detached no-op calls, both refs, `.create` and state helpers. Compilation
rejected 24 invalid uses including mixed handles in both directions, wrong
payloads, projected writes, anchor refs, invalid children, missing or null IDs
and writes to read-only properties. It also rejected both bare props types,
a union override of `children` and a narrowed writable `payload`. An inline
trigger with a different payload type and no handle compiled as expected.

**Chrome DevTools MCP.** Mounted the isolated Kotlin/JS prototype against the
real package and exercised the existing playground separately.

- Tab focused the detached button. Enter opened a dialog and focused Close.
  Escape returned focus and retained the payload. A default hover left it
  closed. The opt-in hover trigger opened with its payload and kept focus
  outside. Popover uses `useClick` and optional mouse hover (300/0 ms by
  default). Tooltip and Preview Card use `useFocus`. Opening by ID worked
  directly after Escape without Preview Card's deferred blur workaround.
- Switching to a button without a payload by press or `open("index")` produced
  another `true` change, updated `triggerId` and cleared the value. Handle
  close reported `imperative-action` and Close reported `close-press`.
  The mounted handle threw for an unregistered ID. Ordinary inline children
  opened and dismissed. The prototype console was empty.
- `#/baseui/popover` mounted once and passed 6/6. At 1800×920 with the lower
  trigger near y=762, both routes alternated between top (zero positioner
  height) and bottom (166 px) over 40 frames, 20 each. The Close center
  fell below the viewport on bottom frames. A temporary CSS rule using the
  two positioner size variables kept the lower popup above (166 px) and
  the upper one below (185 px) for 40/40 frames each on both routes.
  Root action and Close returned focus to the lower button. The CSS test
  changed only the browser pages.
- `#/all` mounted 69 distinct samples. The console and `#all-summary` agreed
  on 379/379 with zero failures before and after interactions. The only
  diagnostics were the known Slider warning and two form field ID/name issues.

**Baseline.** After `kotlinNpmInstall`, an isolated clean build passed both
Kotlin/JS compilations, development bundle sync, 163 generator tests, 21 verifier
tests and 11,220 runtime bindings. All 1,378 generated files matched the checkout
byte for byte, including `SelectValue.ext.kt`.

## BUI-053 — Popover payload API (2026-12-22)

Implemented the [approved design](../plans/base-ui.md#popover-payload-api)
on `8302745e` with `@base-ui/react@1.9.0`. The generator validates the generic
root function, the flat callable trigger and its native button intersection.
The shared popup adapter emits the distinct `Popover.Handle<Payload>` class,
`PopoverHandle` alias and `Popover.createHandle<Payload>()`. Only Root and
Trigger use the payload mappings. The trigger keeps its button props and
state helpers. The root keeps ordinary children and accepts the same render
callback as Menu, Tooltip and Preview Card.

**Playground.** The original controlled example uses both positioner size
variables to preserve the dimensions measured by `Viewport`. The second
controlled root shares a stable handle with Project, Team and Index.
It tracks the active ID on every open request, including switches while open.
It clears the controlled ID on close and displays the actual payload separately.

**Build and generation.** Both Kotlin/JS compilations, the production build and
development bundle sync passed. All 168 generator tests and 21 verifier tests
passed. Of 11,220 runtime binding requests, only `@base-ui/react/popover`
changed. It now checks the two handle exports alongside the eleven components.
Six generated files changed, all for Popover, including the new
`Popover.types.kt`. After a clean build all 1,379 paths and contents matched
the prepared candidate byte for byte. The SHA-256 of the sorted file manifest
was `2283640f574d9c92476710d4b8773a6eda820979a1c0c1bde161212583d26bab`.

**Consumer checks.** A separate Kotlin/JS 2.4.21 consumer with wrappers
2026.11.4 compiled the plan example against the generated library. React DOM
Server rendered the example, an inline trigger and a detached button with a
custom `render` callback. Checks covered constructor and factory identity,
the alias, detached no-op calls, FC and callback identity, both ref types,
state helpers and present and missing payloads. The compiler rejected all 31
invalid uses including cross-component handles in both directions, mismatched
payloads, projected writes, anchor refs, invalid children and read-only writes.

**Chrome DevTools MCP.** The two issues had separate causes.

- The [study](#bui-052--popover-api-study-2026-12-22) reproduced a zero-height
  positioner on alternating frames. Sizing it with the two Base UI variables
  kept the popup anchored and the Close button reachable.
- During implementation the detached status wrapped when Team opened on
  `#/all`. Its height changed from 22 to 45 px. The button moved away from
  the stationary pointer and repeatedly opened and closed. Both status lines
  now follow their own triggers. After rebuilding, at 1050×920 both status
  lines wrapped without moving Profile or Team. At 1800×920 the Team status
  also wrapped without moving its button. Each hover target stayed under
  the pointer with its popup open for 40/40 sampled frames.

**Final playground verification**

- `#/baseui/popover` mounted once and passed 8/8 API checks and 1/1 DOM
  check, including the detached button ref and type. At 1800×920 with
  Activity near y=762, both routes kept Activity above its button (166 px)
  and Profile below its button (185 px) for 40/40 frames per placement.
  The center of Close remained reachable on every frame. The root action
  on the standalone route and Close on the aggregate route both returned
  focus to Activity.
- Tab moved to Project without opening the panel. Enter opened it and
  focused Close. Pressing Index switched the payload to the empty state
  and Escape restored focus to Index. Hovering over Team opened the panel
  with its own payload. Escape dismissed it and retained that payload.
- On `#/all`, switching from Team to Project and then Index kept the panel
  open, changed the controlled ID twice and cleared Index's payload.
  Escape returned focus to Index. Opening Project by ID and closing through
  the handle reported `imperative-action`. Closing cleared the controlled ID,
  retained Project's payload and returned focus to the Open button.
  The `isOpen` snapshot agreed with the controlled state.
- All 69 distinct samples mounted. Console totals and `#all-summary` matched
  at 382/382 with zero failures before and after interaction. Reloading
  requested the missing favicon (404). The aggregate route also showed the
  existing Slider warning and two form field ID/name issues.

Independent read-only review found no issues, including on the follow-up
after the hover fix. Committed in `d852c1c8`. The three remaining handle
pairs belong to the [Dialog family](../plans/base-ui.md#dialog-family-api-study).

## BUI-054 — Dialog family API study (2026-12-22)

Studied `d852c1c8` with installed `@base-ui/react@1.9.0`. The original
[Dialog](#bui-026--dialog-2026-12-01), [AlertDialog](#bui-027--alertdialog-2026-12-01)
and [Drawer](#bui-028--drawer-2026-12-12) integrations remain in place.
Only the plan and history changed during the study. The user approved
[variant B](../plans/base-ui.md#dialog-family-api-study) for BUI-055 through BUI-057.
All prototypes ran outside the working tree.

**Options**

- A. Reuse one `DialogHandle<P>` type for all three. This loses the two private
  TypeScript brands and permits an ordinary Dialog handle on AlertDialog or
  Drawer. Three unrelated classes would also lose the valid upcast to Dialog.
- B (recommended). Keep the real nested classes and factories, type aliases
  and projected component values. Let both specialized handles extend
  `Dialog.Handle<P>`. Generate independent writable trigger props from the
  upstream declarations. For AlertDialog, select Dialog's button parents,
  `payload` and `id` and add AlertDialog's own `handle`. This implements
  `Omit<DialogTriggerProps<Payload>, 'handle'>` without allowing a write
  through a wider parent. Preserve `AlertDialogTriggerState : DialogTriggerState`
  and the inherited callback parameter type on the new helper receivers.
- C. Keep the same classes and introduce a shared generic button props
  interface without `handle` for Dialog and AlertDialog. The two concrete
  props declare their own handle. This compiles and supports common helpers
  that use `payload`. It adds a public type and special handling for the
  shared state helpers. The current samples need neither.

**Upstream.** In `dialog/store/DialogHandle.d.ts`, `open(string | null)` and
`openWithPayload(Payload)` each require one argument. The other public members
are `close()` and a getter for `isOpen`. Both `alert-dialog/handle.d.ts` and
`drawer/handle.d.ts` extend Dialog with distinct private brands. An ESM probe
counted 11 exports each for Dialog and AlertDialog and 17 for Drawer.
It verified that each factory returns an instance of its own constructor,
both subclasses extend Dialog's handle, all three triggers share one JS
value and handle calls before attachment have no effect.

- Dialog's root is a generic callable constant. AlertDialog and Drawer use
  generic functions, with a default `unknown` on Drawer. AlertDialog inherits
  payload children through the existing five-member root `Omit`. Its runtime
  forces modality and disables outside dismissal. Keep its own change details.
  Drawer passes its children through the common `useRenderDialogRoot` path.
- The Dialog and Drawer trigger call signatures add `React.RefAttributes<HTMLElement>`.
  AlertDialog's callable accepts its props directly. All three render the same
  button by default. An inline trigger uses context when `handle` is omitted.
  Explicit `null` can fail because `usePopupHandleStore` checks for `undefined`.
- In `utils/popups/popupHandle.mjs` the missing-trigger exception belongs to
  anchored popups. Dialog opens unassociated and issues a development warning.
  In `DialogHandle.mjs`, `openWithPayload` writes to the store before
  `DialogStore.setOpen` checks for cancellation. Closing can carry the old
  trigger in `eventDetails`. React context, handle identity and trigger
  registration still require runtime checks.

**Wrappers.** Checked [JetBrains/kotlin-wrappers `21007fa3fc`](https://github.com/JetBrains/kotlin-wrappers/commit/21007fa3fc6f5d575047dc5f7cb3d902f20bc122)
on 2026-12-22. [BaseRootRoute](https://github.com/JetBrains/kotlin-wrappers/blob/21007fa3fc6f5d575047dc5f7cb3d902f20bc122/kotlin-tanstack-router-core/src/jsMain/kotlin/tanstack/router/core/BaseRootRoute.kt)
shows generic external class inheritance. [RichTreeView](https://github.com/JetBrains/kotlin-wrappers/blob/21007fa3fc6f5d575047dc5f7cb3d902f20bc122/kotlin-muix-tree-view/src/jsMain/generated/muix/tree/view/RichTreeView.kt)
uses a projected FC. [InputBaseProps](https://github.com/JetBrains/kotlin-wrappers/blob/21007fa3fc6f5d575047dc5f7cb3d902f20bc122/kotlin-mui-base/src/jsMain/generated/mui/base/Input.types.kt)
illustrates the extra common interface in C. The [Popover study](#bui-052--popover-api-study-2026-12-22)
also applies to `ChildrenBuilder`, `create`, mutable `ReactNode?` children,
the same-name callback extension and button refs.

**Generator work for B**

- Share export dispatch, callback validation and a single payload argument
  and function type across all seven namespaces. Validate the two handle
  contracts separately in [BaseUiPopup.kt](../../buildSrc/src/main/kotlin/karakum/mui/BaseUiPopup.kt),
  including subclass sources, brands and re-exports. Exclude each validated
  handle source from ordinary part conversion. Restrict payload mappings and
  generic parameters to each Root and Trigger and retain generic helper receivers.
- Replace the trigger type argument erasure in
  [BaseUiAlertDialog.kt](../../buildSrc/src/main/kotlin/karakum/mui/BaseUiAlertDialog.kt)
  when introducing generic Dialog props. In [Generator.kt](../../buildSrc/src/main/kotlin/karakum/mui/Generator.kt)
  write `AlertDialog.types.kt` once with the new handle alias, all 14 shared
  part aliases and `AlertDialogRootActions = DialogRootActions`.
- [RuntimeBindings.kt](../../buildSrc/src/main/kotlin/karakum/mui/RuntimeBindings.kt)
  recognizes nested `class` but skips `open class`. Cover the latter and check
  the exact namespace members, excluding instance methods and getters. Move
  unsupported-export fixtures in `BaseUiDiagnosticsTest` and `BaseUiMenuTest`
  off Dialog. Replace the old `Any?` and parent expectations in `BaseUiAlertDialogTest`.

**Kotlin/JS probes.** With Kotlin 2.4.21 and wrappers 2026.11.4, a temporary
library and a separate consumer compiled B, the controlled plan example,
the existing three sample bodies with adjusted imports, and a common props
prototype for C. B compiled without the override suppressions. Valid uses
included both upcasts, concrete `.create` calls, state helpers, nullable
payloads and button and element refs. The compiler rejected all 44 invalid
uses, including narrowing a mutable `handle`, sibling and reverse assignments,
wrong payloads, projected writes, anchor refs, omitted arguments, invalid
children and writes to read-only values.

**Chrome DevTools MCP**

- The isolated Kotlin/JS consumer mounted all three controlled roots with
  detached buttons. Each switched from a trigger to an explicit payload
  and back by ID while open. The active ID, title, trigger state and
  `isOpen` agreed. The roles were `dialog`, `alertdialog` and `dialog`.
  Close, Escape, the handle and the root action restored focus in the
  exercised flows. The production prototype console was empty.
- On each root a trigger without payload cleared the old value. Cancelling
  `openWithPayload` kept the root closed, yet the callback received the
  cancelled value. A subsequent `open(null)` displayed it. A missing ID
  also opened without a trigger and retained the last payload.
- On the unchanged playground, `#/baseui/dialog` passed 1/1 and Escape
  returned focus from the input. `#/baseui/alert-dialog` passed 8/8,
  focused Cancel and confirmed once via the root action. `#/baseui/drawer`
  passed 2/2 and closed via its root action. On `#/all`, Escape returned
  focus to each trigger. Console totals and `#all-summary` agreed before
  and after interaction at 69 distinct samples and 382/382 checks. The
  known Slider warning and two form field ID/name issues remained.

**Baseline.** An isolated clean build passed library and playground
compilation, development bundle sync, 168 generator tests, 21 verifier tests
and 11,220 runtime binding checks. All 1,379 generated files matched the
checkout byte for byte. The following records cover implementation and verification.

## BUI-055 — Dialog payload API (2026-12-22)

Implemented [variant B](../plans/base-ui.md#dialog-family-api-study) on `d852c1c8`
with `@base-ui/react@1.9.0`. Dialog introduces the second handle contract in
the [popup adapter](../../buildSrc/src/main/kotlin/karakum/mui/BaseUiPopup.kt).
The four anchored components retain their required string ID. The nested
`Dialog.Handle<Payload>` is open for the two JS subclasses and exposes
`open(String?)`, `openWithPayload(Payload)`, `close()` and the read-only
`isOpen` getter. The namespace verifier counts the class and factory alongside
the nine components and excludes the instance members.

Root and Trigger retain the payload parameter through their handle properties,
the trigger's optional payload and its state helpers. All seven modules share
one payload argument and callback type. Only the roots add the callback form
of `children`. The existing actions refs keep their own close and unmount methods.

The [Dialog sample](../../playground/src/jsMain/kotlin/playground/samples/baseui/DialogSample.kt)
keeps the inline editor. The second controlled dialog uses detached record
buttons, on-demand data, ID switching and an explicit `open(null)` action.

## BUI-056 — AlertDialog payload API (2026-12-22)

[AlertDialog](../../buildSrc/src/main/kotlin/karakum/mui/BaseUiAlertDialog.kt)
selects the Dialog trigger's button parents, ID and payload from the upstream
`Omit` and adds its own writable `AlertDialogHandle<Payload>?` property.
This removes the unsafe parent assignment described in [BUI-054](#bui-054--dialog-family-api-study-2026-12-22).
The new trigger helpers keep `DialogTriggerState` as their callback parameter.
The root still omits `modal` and `disablePointerDismissal`. The new handle
alias shares a file with the existing 14 shared part aliases and root actions.

The [AlertDialog sample](../../playground/src/jsMain/kotlin/playground/samples/baseui/AlertDialogSample.kt)
tracks the selected layout independently of Base UI's retained payload.
Only the current selection can enable confirmation and determine which layout
is reset. Closing clears the selection.

## BUI-057 — Drawer payload API (2026-12-22)

Drawer exposes its own `Dialog.Handle<Payload>` subclass and factory alongside
15 component exports. Its generic root retains its own action, swipe direction
and snap point properties. `SwipeArea` remains independent of the payload.
The [Drawer sample](../../playground/src/jsMain/kotlin/playground/samples/baseui/DrawerSample.kt)
keeps the original swipe area and editor and adds a separate controlled drawer
with typed Inbox and Activity buttons.

### Verification for BUI-055 through BUI-057

**Build and output.** Both Kotlin/JS compilations, development executable
sync and the clean production build passed. All 172 generator tests and 21
runtime verifier tests passed. Of 11,220 binding requests, only the three
namespace member lists changed. Each gained `Handle` and `createHandle`,
bringing the counts to 11, 11 and 17. All resolved modules and names matched
the original report. The 18 changed generated files comprise six per component.
The remaining output, including all four anchored components, stayed unchanged.
All 1,385 generated paths and contents matched the prepared candidate after
clean generation. The sorted JSON manifest of relative paths and file hashes
had SHA-256 `7238726dde004e094c98890bd5f1e9fd985efa6fde2f4c5546e9255a48ad0f98`.

**Consumer.** A separate Kotlin/JS 2.4.21 consumer with wrappers 2026.11.4
compiled the plan example and concrete `.create` calls, button and element refs,
state helpers, both upcasts and nullable payloads against the generated library.
The linked JS verified all three constructors and factories, class identities
and inert calls without a mounted root. The compiler rejected all 64 invalid
uses. These covered reverse and sibling handle assignments, mismatched payloads,
projected writes, omitted type and method arguments, wrong refs, read-only
writes, AlertDialog dismissal options and passing a payload to `SwipeArea`.

**Chrome DevTools MCP.** Each standalone route mounted once and passed its
API and button-ref checks. The three popup screenshots showed readable content
and visible controls. Hit tests reached the enabled buttons.

- `#/baseui/dialog` passed 4/4. Saving an edited name through the root action
  returned focus to the original trigger. Switching from Ada to Lin by ID
  kept the dialog open. `open(null)` cleared the association and retained Lin.
  Closing through the handle returned focus to Lin. A trigger with no record
  cleared the payload. The explicit payload opened with no trigger.
- `#/baseui/alert-dialog` passed 11/11. Tab moved from Cancel to the original
  confirmation button, which reset the saved layout once. Switching from
  Overview to Analysis and confirming reset Analysis once. Reopening without a
  selection retained Analysis in the status, displayed “Select a layout” and
  disabled confirmation. A simulated backdrop press left the alert open.
  Escape returned focus to the opener. A fresh explicit Overview selection
  allowed a second reset. An empty trigger disabled confirmation again.
- `#/baseui/drawer` passed 5/5. Switching Inbox to Activity and detaching
  retained Activity. Closing through the handle restored focus. Pointer events
  dispatched through DevTools opened the inline drawer from the swipe area
  and dismissed it from the grip. A downward swipe also closed the second
  drawer with `reason=swipe` and retained its explicit payload.
- `#/all` mounted all 69 distinct samples. The settled console and
  `#all-summary` agreed at 391/391 before and after interactions. The three
  imperative openers restored focus after Escape. Tab and Enter opened the
  explicit Drawer payload. The inline drawer closed via its root action.
  The existing Slider warning and two form field ID/name issues remained.

**Browser diagnostic.** Calling DOM `focus()` and `click()` together in a
DevTools evaluation produced a Chrome warning on each standalone route about
applying `aria-hidden` while the opener still held focus. Focus then moved
into the popup. After reload, DevTools `click` on each same opener and
`press_key` for Escape reproduced the expected focus transitions without
the warning. The aggregate run with DevTools clicks and keyboard input also
had no such warning. No browser errors occurred.

Independent read-only review found no issues. BUI-055 through BUI-057 were
committed together in `d12ce059`.

## BUI-058 — Menu filter API study (2026-12-22)

Studied `d12ce059` with installed `@base-ui/react@1.9.0`. The user approved
[variant B](../plans/base-ui.md#menu-filter-api-study) with a shared generator
for [BUI-059](#bui-059--menu-filter-api-2026-12-22). Only the plan and history
changed during the study. All prototypes ran outside the working tree.

**Upstream and existing API.** `menu/index.parts.d.ts` exports
`getFilter as useFilter` from `../internals/filter.js`. In `menu/index.d.ts`,
`Filter` and `GetFilterParameters` have public type aliases `MenuFilter` and
`MenuFilterOptions`. An ESM check found 28 Menu members and confirmed that
`Menu.useFilter === Autocomplete.useFilter`. Both resolve to the same cached
factory. Combobox wraps it with selection logic for `contains`, using
`multiple` and `value`. Menu has no `useFilteredItems` export.

The factory defaults to search usage, base sensitivity and ignored punctuation.
The three methods compare fixed-length slices with `Intl.Collator`. They
accept an empty query and leave whitespace intact. The provider trims the query
and skips matching for an empty query. Its existing
[`filter` property](../../mui-kotlin/src/jsMain/kotlin/baseui/MenuFilterProviderOptions.kt)
receives the item's label or rendered text and the query. Its `locale`
configures the default matcher. Supply a custom matcher's locale at creation.

**Options**

- A. Expose `Menu.useFilter` directly with `BaseUiFilterOptions` and
  `BaseUiFilter`. This works but omits both upstream Menu type names.
- B (recommended). Follow [Autocomplete](../../mui-kotlin/src/jsMain/kotlin/baseui/AutocompleteRoot.kt)
  with two aliases and one method on the existing [Menu](../../mui-kotlin/src/jsMain/kotlin/baseui/Menu.kt)
  object. Each method on [BaseUiFilter](../../mui-kotlin/src/jsMain/kotlin/baseui/ComboboxRoot.kt)
  takes an independent, unbounded `Item`, a `String` query and an optional
  `(Item) -> String` converter. Keep the existing provider and payload types.
  The options factory excludes `value` and `multiple`. A prebuilt
  `ComboboxFilterOptions` is a valid subtype, although Menu applies no selection
  logic. Prefer the shared options when using the same configuration across menus.
- C. Derive distinct Menu interfaces from the shared contracts. A derived
  `@JsPlainObject` options interface supports named arguments. It rejects
  prebuilt Combobox options and also rejects the identical shared and
  Autocomplete options. Upstream has no distinct Menu brand to preserve.

**Wrappers.** Checked [JetBrains/kotlin-wrappers at `21007fa3fc`](https://github.com/JetBrains/kotlin-wrappers/commit/21007fa3fc6f5d575047dc5f7cb3d902f20bc122).
[ScrollToIndexOptions](https://github.com/JetBrains/kotlin-wrappers/blob/21007fa3fc6f5d575047dc5f7cb3d902f20bc122/kotlin-tanstack-virtual-core/src/webMain/generated/tanstack/virtual/core/ScrollToIndexOptions.kt)
and [ScrollToOffsetOptions](https://github.com/JetBrains/kotlin-wrappers/blob/21007fa3fc6f5d575047dc5f7cb3d902f20bc122/kotlin-tanstack-virtual-core/src/webMain/generated/tanstack/virtual/core/ScrollToOffsetOptions.kt)
alias one plain options interface. [Summary.write](https://github.com/JetBrains/kotlin-wrappers/blob/21007fa3fc6f5d575047dc5f7cb3d902f20bc122/kotlin-actions-core/src/webMain/generated/actions/core/Summary.kt)
uses a non-null options parameter with `definedExternally`.
[CollatorOptions](https://github.com/JetBrains/kotlin-wrappers/blob/21007fa3fc6f5d575047dc5f7cb3d902f20bc122/kotlin-js/src/webMain/generated/js/intl/CollatorOptions.kt)
already types sensitivity and punctuation.
[Collator](https://github.com/JetBrains/kotlin-wrappers/blob/21007fa3fc6f5d575047dc5f7cb3d902f20bc122/kotlin-js/src/webMain/generated/js/intl/Collator.kt)
overloads its locale argument for strings and read-only arrays. There is no
equivalent shared `Intl.LocalesArgument` property type. Retain the existing
`val locale: Any?` limitation on `BaseUiFilterOptions` for this change.

**Generator boundary.** [BaseUi.kt](../../buildSrc/src/main/kotlin/karakum/mui/BaseUi.kt)
filters internal paths before namespace diagnostics. Validate the Menu binding
by source, declared name and alias on the original exports. Only the public
namespace is imported at runtime. Compose the method with the popup members
and append the aliases to the existing `Menu.types` output. In
[Generator.kt](../../buildSrc/src/main/kotlin/karakum/mui/Generator.kt),
exclude the internal contract from ordinary part conversion. Extract the
shared declarations from the Combobox root template and consolidate the two
existing validators so Menu can use them independently. Keep the shared options
as a plain object and the method-bearing result as an external interface.

**Prototype verification.** A separate Kotlin/JS 2.4.21 consumer with
wrappers 2026.11.4 compiled the proposed namespace and the plan example across
a KLIB boundary. It accepted omitted options, named options, shared aliases,
mixed item types, lambdas, property references and bound two-argument predicates.
All 24 invalid uses failed compilation, including null options, generic factory
calls, invalid option names, converters, queries and provider assignments.
The derived options experiment rejected all three prebuilt alternatives.

**Chrome DevTools MCP.** The linked prototype passed 9/9 checks including
English and Swedish matching of `Åland`, accent sensitivity, typed object
conversion, empty queries and whitespace. A padded `cafe` matched only `Café`
with `filter = matcher::startsWith` and also `Morning Café` with `filter`
omitted. A label matched independently of the visible text. An unmatched
query showed the empty state, Clear restored all items and Escape returned
focus. Explicit `filter = null` kept all three items for the unmatched query.

**Unchanged baseline.** After npm installation, 172 generator tests, 21
verifier tests, both Kotlin/JS compilations, clean build, development sync
and 11,220 runtime bindings passed. All 1,385 generated files matched the
working tree byte-for-byte. Through Chrome DevTools MCP, `#/baseui/menu`
mounted once and passed 2/2. On both routes a padded `LIBRARY` found Add to
Library. An unmatched query showed the empty state. Clear was invoked via
its DOM button because it is hidden from the accessibility tree. Escape
restored focus. At `#/all` the Dusk opener also worked. All 69 distinct
samples mounted and the console and summary agreed at 391/391 before and
after interaction. The existing Slider warning and two form field issues
remained. No browser errors occurred. Implementation checks follow in BUI-059.

## BUI-059 — Menu filter API (2026-12-22)

Implemented [variant B](../plans/base-ui.md#menu-filter-api-study) on
`d12ce059` with `@base-ui/react@1.9.0`. The public
[Menu](../../mui-kotlin/src/jsMain/kotlin/baseui/Menu.kt) namespace retains
its 25 components, `Handle` and `createHandle`. It gains `useFilter` with
optional, non-null options. The [type aliases](../../mui-kotlin/src/jsMain/kotlin/baseui/Menu.types.kt)
keep the two upstream filter names alongside `MenuHandle`.

[BaseUiMenu.kt](../../buildSrc/src/main/kotlin/karakum/mui/BaseUiMenu.kt)
checks the value and type re-exports before the generator discards missing
files or deduplicates members. The [shared generator](../../buildSrc/src/main/kotlin/karakum/mui/BaseUiFilter.kt)
validates the internal contract and emits
[BaseUiFilter and BaseUiFilterOptions](../../mui-kotlin/src/jsMain/kotlin/baseui/BaseUiFilter.kt)
once when any of Menu, Autocomplete or Combobox is enabled. Combobox retains
its selection options. The shared declarations moved out of its root file
without changing their Kotlin package or signatures.

The [Menu sample](../../playground/src/jsMain/kotlin/playground/samples/baseui/MenuSample.kt)
keeps the provider's default substring search and offers prefix matching
through `matcher::startsWith`. Both modes use English collation. The sample
shows the controlled query and exercises all three methods with strings,
numbers and typed songs. The first browser run showed two stray separators
below the matches. Both separators now render only while the query is blank.

**Build and output.** The library and playground compiled, development sync
and the clean production build passed, and all 182 generator tests and 21
runtime verifier tests passed. Regression tests cover all seven non-empty
combinations of filter consumers, changes to the factory, options and matcher
signatures, and missing, redirected, renamed or duplicate Menu re-exports.
The runtime check matched all 28 public Menu keys. Across 11,220 bindings,
only the requested Menu member list changed. All resolved imports stayed
identical. Four generated files changed, including the new shared file.
The 1,386-file clean output matched the candidate byte-for-byte. The sorted
JSON manifest of relative paths and SHA-256 hashes had SHA-256
`20b67813fb81af6e1f7cbaa9cde6bfa7506a0a11c6d35b513ef8397883faa69f`.

**Consumer.** A separate Kotlin/JS 2.4.21 consumer with wrappers 2026.11.4
compiled the plan example against the generated library. It linked and ran
all three method references as two-argument predicates, typed converters,
locale and accent checks, and shared options and result aliases. The compiler
rejected all 28 invalid examples, including mismatched callbacks, Combobox
selection arguments on the Menu options factory and a payload handle passed
as filter options.

**Chrome DevTools MCP.** Each standalone route mounted once.

- `#/baseui/menu` passed 9/9 filter and 2/2 handle checks. A padded `cafe`
  matched Café and Morning Café. A missing term showed the empty state.
  Neither result included stray separators. Clear passed a hit test and
  was activated through its DOM button because Base UI sets `aria-hidden`.
  It restored all 11 items, both separators and input focus. Escape focused
  Song. With prefix matching, a padded `CAFE` matched only Café. ArrowDown
  highlighted it and Enter selected it, cleared the query and focused Song.
  The popup's left offset measured −4 px and 0 px with the shift enabled
  and disabled. Opening Dusk by ID and queuing it closed the menu through
  the handle and restored focus to the opener.
- `#/baseui/base-autocomplete` passed 12/12 and `#/baseui/combobox` passed
  11/11, including their existing object matching checks.
- `#/all` mounted 69 distinct samples. The settled console and `#all-summary`
  agreed at 400/400 before and after testing both filter modes, empty results,
  Clear and Escape. Dawn opened with the correct payload and regained focus
  on Escape.

One reload with caching disabled reported a 404 for `/favicon.ico`, confirmed
in the network log. Normal Menu reload and aggregate verification recorded
no browser errors. The existing Slider warning and two form field issues
remained on the aggregate route.

Independent read-only review found no issues, including a second review
after the separator fix. Committed in `7e28cb6b`.

## BUI-060 — Accordion value API study (2026-12-22)

Studied `7e28cb6b` with `@base-ui/react@1.9.0`. The [proposal and example](../plans/base-ui.md#accordion-value-api-study)
were tested in an isolated prototype. The user approved variant B, including
the Item and Panel projections, all five states and the expanded sample.
See [BUI-061](#bui-061--accordion-value-api-2026-12-22) for implementation and verification.

**Upstream.** The accordion entry point re-exports `AccordionValue<Value = any> = Value[]`.
Root uses it for both optional inputs, the required first callback argument
and the required state value, regardless of `multiple`. The initial empty
array can be frozen. Item declares `value?: any` and extends the default
root state through its own state. Its state value contains the selections
of the entire group. A missing or null item value falls back to a string ID.
Object and array values are compared by reference.

**Existing output.** [BaseUi.kt](../../buildSrc/src/main/kotlin/karakum/mui/BaseUi.kt)
substitutes the default element type and folds the alias. The
[root declarations](../../mui-kotlin/src/jsMain/kotlin/baseui/AccordionRoot.kt)
retain `ReadonlyArray<Any>` in the callback but widen both inputs and state
to `Any?`. A consumer compiled scalar inputs, `Item.open`, `Item.defaultOpen`
and root selection properties on Panel. Item and Panel inherit entire
parents after the generator discards the selections in `Partial<Pick<…>>`
and `Pick<…>`. Item also inherits a required `disabled`.

**Alternatives.**

- A. Use `ReadonlyArray<Any?>` throughout. This checks array shape but loses
  the element type between input, callback and state.
- B (recommended). Keep the alias and generic root props, use covariant
  read-only root state and retain non-generic children. Locally project
  the selected fields on Item and Panel. The five runtime exports stay intact.
- C. Give Item its own parameter. The compiler still accepted a string Item
  under an integer Root. It rejected `Item { value = "a" }` without explicit
  item props. The extra parameter adds a migration cost without checking
  the relationship across React children.

**kotlin-wrappers.** At upstream revision `21007fa3`,
[Options](https://github.com/JetBrains/kotlin-wrappers/blob/21007fa3fc6f5d575047dc5f7cb3d902f20bc122/kotlin-react-select/src/jsMain/kotlin/react/select/Options.kt)
aliases [ReadonlyArray](https://github.com/JetBrains/kotlin-wrappers/blob/21007fa3fc6f5d575047dc5f7cb3d902f20bc122/kotlin-js/src/webMain/kotlin/js/array/ReadonlyArray.kt),
which projects `JsArray<out T>`. [Select](https://github.com/JetBrains/kotlin-wrappers/blob/21007fa3fc6f5d575047dc5f7cb3d902f20bc122/kotlin-mui-material/src/jsMain/generated/mui/material/Select.kt)
uses star-projected props on [FC](https://github.com/JetBrains/kotlin-wrappers/blob/21007fa3fc6f5d575047dc5f7cb3d902f20bc122/kotlin-react/src/jsMain/kotlin/react/FC.kt).
The contravariant props parameter also permits a local
`val TypedRoot: FC<AccordionRootProps<Int>> = Accordion.Root`.
[HTMLAttributes](https://github.com/JetBrains/kotlin-wrappers/blob/21007fa3fc6f5d575047dc5f7cb3d902f20bc122/kotlin-react-dom/src/jsMain/generated/react/dom/html/HTMLAttributes.kt)
still exposes `defaultValue: Any?` through a DOM upcast and on Panel.
The prototype retained the existing override suppressions. Removing them or
adding `override` alone failed compilation. The compiler warns that suppressed
errors have unspecified behavior (gap 12).

**Prototype consumer.** Kotlin/JS 2.4.21 with wrappers 2026.11.4 compiled the
plan example across a KLIB boundary, plus `create`, DOM refs, all three root
state helpers, plain-object factories and copy, nullable elements and nested
arrays. All 31 invalid cases failed, including mismatched arrays and callbacks,
state mutation and leaked parent props. Five further cases failed on a
star-projected Root. Existing `Accordion.Root { … }` calls can omit type
arguments when no array is assigned and callbacks accept unknown elements.
The old sample failed at both the array assignment and its explicit
`ReadonlyArray<Any>` callback on a star-projected Root. Specializing the
props and inferring the callback parameters preserves the string element type.

**Chrome DevTools MCP, linked prototype.** Single selection changed from
`["a"]` to `["b"]`. Calling `details.cancel()` on the next request kept
`["b"]` open. Toggling it closed produced `[]`. Controlled multiple selection
followed `[2] → [2, 1] → [1] → [1, 2]` with clicks and Enter. The typed sum,
item state and mounted panel state tracked the selection. Distinct objects
with equal data selected independently. An array-valued item remained one
element with its original reference. Both an omitted item value and an
explicit string reached an integer root callback as strings, observed through
a widened read. No browser errors occurred.

**Unchanged baseline.** A clean build, library and playground compilation,
development sync, 182 generator tests, 21 verifier tests and 11,220 runtime
bindings passed. All 1,386 generated files matched byte-for-byte. Through
Chrome DevTools MCP, `#/baseui/accordion` mounted once with no checklist.
Clicks and Enter switched from the first panel to the second, closed both
and reopened the first. ARIA state, panel content and `trigger-press` agreed.
The same interaction passed with Space on `#/all`. All 69 samples mounted
and the console and summary agreed at 400/400 before and after interaction.
The existing Slider warning and two form issues remained, with no browser errors.

## BUI-061 — Accordion value API (2026-12-22)

Implemented [variant B](../plans/base-ui.md#accordion-value-api-study) on
`7e28cb6b` with `@base-ui/react@1.9.0`. The
[Accordion adapter](../../buildSrc/src/main/kotlin/karakum/mui/BaseUiAccordion.kt)
checks the public exports, array alias, generic root contracts, state
hierarchy and the selected parent members. The type-only
[AccordionValue](../../mui-kotlin/src/jsMain/kotlin/baseui/AccordionValue.kt)
aliases `ReadonlyArray<Value>`. [Root](../../mui-kotlin/src/jsMain/kotlin/baseui/AccordionRoot.kt)
preserves the unbounded element type on both inputs, the change callback and
the read-only root state. All three [state helpers](../../mui-kotlin/src/jsMain/kotlin/baseui/AccordionRoot.ext.kt)
pass that parameter through.

All five states use `@JsPlainObject` with `val` members.
[Item](../../mui-kotlin/src/jsMain/kotlin/baseui/AccordionItem.kt) inherits
the root selection at the default element type `Any?` through its state.
Its props keep the optional item value and change callback and pick only
optional `disabled` from Collapsible. [Panel](../../mui-kotlin/src/jsMain/kotlin/baseui/AccordionPanel.kt)
picks only `hiddenUntilFound` and `keepMounted` from Root. Both keep div
attributes and refs. React children still cannot enforce matching item values.
DOM `defaultValue` and general utility conversion remain in gaps 12 and 19.

**Consumer.** The previous library accepted scalar root inputs, Item open
props and root selection props on Panel. A separate Kotlin/JS 2.4.21 consumer
with wrappers 2026.11.4 compiled the plan example against the new library,
plus a locally specialized `FC`, `create`, DOM refs, state helpers, plain-object
factories and copy, nullable elements and nested arrays. The compiler rejected
all 42 invalid uses, including mistyped array elements, incompatible callbacks,
mutation of state or array elements, writes through star-projected props and
the former parent properties.

**Chrome DevTools MCP, linked consumer.** All five state factories and root
copy passed. Two objects with equal data selected independently. Calling
`details.cancel()` on a third item left the second open. Selecting and removing
array-valued items preserved their identities and order, including re-adding
the first item with Enter. The console contained no errors.

**Build and output.** The library and playground compiled, development
sync and a clean production build passed. All 192 generator tests and 21
runtime export tests passed. The [ten Accordion tests](../../buildSrc/src/test/kotlin/karakum/mui/BaseUiAccordionTest.kt)
cover the five parts, helpers, immutable state, selected members, re-exports
and changes to the pinned declarations. The first run counted KDoc examples
as callback signatures. The tests now match the declarations directly.
The Gradle browser test tasks had no test sources. Browser verification used
Chrome DevTools MCP.

Only eight generated files changed, all for Accordion. The 11,220 requested
bindings and their resolutions matched the baseline, including all five
Accordion members. All 1,387 files matched the candidate byte-for-byte
after clean regeneration. The compact sorted JSON map of relative paths to
SHA-256 hashes had SHA-256
`196414a313172589e5621d6e15e7b58428a669f013218ca07e517571cee0cff2`.

**Playground.** The [registered sample](../../playground/src/jsMain/kotlin/playground/samples/baseui/AccordionSample.kt)
retains the uncontrolled string example and adds controlled integer multiple
selection. A screenshot and DOM measurements revealed 24 px of padding on a
closed `hidden="until-found"` panel. Moving the padding to its contents
reduced the closed height to zero. The instructions now describe Tab,
Enter and Space. Arrow keys did not move focus with Base UI 1.9.0.

On `#/baseui/accordion`, one mount passed 6/6 checks. Clicks and Space
switched the single selection, closed both panels and reopened the first.
The numeric sequence was `[2] → [2, 1] → [1] → [] → [2]`. The callback
values, sums, rendered panels and ARIA links agreed. Tab skipped disabled
Section 3. Disabling and enabling the group preserved the selection and
callback counts. A synthetic `beforematch` event opened Section 1 with
reason `none` and retained Section 2. The native Find dialog was not tested.

On `#/all`, all 69 distinct samples mounted once. The console and
`#all-summary` agreed at 406/406 before and after switching, closing and
reopening both accordions and toggling the disabled group. Both routes had
zero failed checks and no console errors. The aggregate route retained the
existing Slider warning and two form field issues.

Independent read-only review found no issues. Accepted in `acfb7545`.

## BUI-062 — Toast data and promise API study (2026-12-23)

Studied `acfb7545` with `@base-ui/react@1.9.0` using separate Kotlin/JS
declarations and consumers. The user approved [variant B](../plans/base-ui.md#toast-data-and-promise-api-study)
including option projections and the expanded playground. See
[BUI-063](#bui-063--toast-data-and-promise-api-2026-12-23) for implementation and verification.

**Before implementation.** The [namespace](../../buildSrc/src/main/kotlin/karakum/mui/BaseUi.kt)
already exposed both generic functions. The
[manager](../../mui-kotlin/src/jsMain/kotlin/baseui/createToastManager.kt) and
[hook](../../mui-kotlin/src/jsMain/kotlin/baseui/useToastManager.kt) used
`Props` for add options and `Promise<Props>` for the input, with a
`Promise<*>` return. A baseline consumer compiled unrelated data, add options
with bookkeeping fields, a string for the manager positioner's toast, and
promise options with a numeric loading value, a Boolean success value and
no error handler. The [sample](../../playground/src/jsMain/kotlin/playground/samples/baseui/ToastSample.kt)
worked around the empty update options with its own mutable interface.

**Pinned contracts.** The Toast entry point re-exports the manager and hook
types and the root toast alias. In `toast/useToastManager.d.ts` and
`toast/createToastManager.d.ts`, `T extends Data = Data` applies per operation.
Only `promise` adds an independent `Value`. Both the input and output are
`Promise<Value>`. Loading accepts a string or update object. Success and
error also accept functions returning either form. Error takes `any`.
Add omits `animation`, absent on the object, and retains `transitionStatus`.
Update explicitly omits the status. Each projection has a different ID contract.

In `toast/store.mjs`, updates merge own properties and increment `updateKey`.
The store ignores updates to missing or closing toasts. Promise settlement
updates the loading ID, overrides the type and resets an omitted final
timeout to the Provider default. `toast/utils/resolvePromiseOptions.mjs`
converts strings to descriptions, including strings returned by callbacks.
The error branch rejects again. `toast/createToastManager.mjs` returns the
original promise unless a subscribed Provider supplies the handled chain.

**Alternatives**

- A. Thread `Data` and `Value` through the existing signatures while leaving
  the message fields widened. Callers retain the result type, but the compiler
  cannot check the handlers, their return values or the loading restriction.
- B (recommended). Bind reads to the manager's `Data`. Covariant immutable
  options accept subtype data. Use a callable generic `promise` and two
  unions with factories. This keeps both static and computed messages and
  requires no casts in the consumer.
- C. Mirror the per-call `<T : Data>` on add, update and promise. Ordinary
  Kotlin calls compiled, including updates without data. The compiler also
  accepted `update<Sub>(id)` after adding a base instance and allowed access
  to a subclass-only property. Variant B rejected the narrower updater.

**kotlin-wrappers.** At upstream revision `0e6b6010`,
[Promise](https://github.com/JetBrains/kotlin-wrappers/blob/0e6b6010cfe5f0913804c1f58cc794621fca4616/kotlin-js/src/webMain/kotlin/js/promise/Promise.kt)
supports nullable results and uses
[JsErrorLike](https://github.com/JetBrains/kotlin-wrappers/blob/0e6b6010cfe5f0913804c1f58cc794621fca4616/kotlin-js/src/webMain/kotlin/js/errors/JsErrorLike.kt)
with a nullable rejection parameter. This handles arbitrary reasons without
assuming a Kotlin exception or JavaScript Error.
[PromiseResult](https://github.com/JetBrains/kotlin-wrappers/blob/0e6b6010cfe5f0913804c1f58cc794621fca4616/kotlin-js/src/webMain/kotlin/js/promise/PromiseResult.kt)
also accepts a synchronous value and would widen the input.
[PromiseWithResolvers](https://github.com/JetBrains/kotlin-wrappers/blob/0e6b6010cfe5f0913804c1f58cc794621fca4616/kotlin-js/src/webMain/kotlin/js/promise/PromiseWithResolvers.kt)
and [StateSetter](https://github.com/JetBrains/kotlin-wrappers/blob/0e6b6010cfe5f0913804c1f58cc794621fca4616/kotlin-react/src/jsMain/kotlin/react/StateSetter.kt)
illustrate callable properties and overloads.
[Action](https://github.com/JetBrains/kotlin-wrappers/blob/0e6b6010cfe5f0913804c1f58cc794621fca4616/kotlin-react/src/jsMain/kotlin/react/Action.kt)
and the local [Form adapter](../../buildSrc/src/main/kotlin/karakum/mui/BaseUiForm.kt)
provide precedents for factories that preserve the underlying JS representation.

**Prototype consumer.** Kotlin/JS 2.4.21 and wrappers 2026.11.4 compiled the
plan example across a KLIB boundary. The compiler inferred the success
parameter and return type, accepted Kotlin classes and plain JS objects,
subtype writes, nullable results and reusable static messages. It rejected
all 37 invalid cases, including wrong data, mismatched or asynchronous
callbacks, `PromiseLike`, missing required options, writes to immutable
properties and leaked fields. React still accepted mismatched manager and
hook types in separate components. The plain-object factory emitted the
exact `" subscribe"` key and a title-only patch contained just `title`.

**Chrome DevTools MCP, linked prototype.** The initial standalone compile
omitted Seskar and emitted calls to a nonexistent `.invoke` method. Compiling
the declarations with the library's Seskar 4.66.0 plugin produced direct JS
calls. The repeated run had no console errors. An object update and a
callback preserved the same data object and zero timeout through two updates.
The manager showed loading then success or error under the same ID. The
callback and caller received the same result object or rejection reason.
The hook handled a null result and a rejection without a reason. Closing
one or all worked. A late resolution returned the result without reopening
a dismissed toast. A detached manager returned the original promise and
skipped the callback.

**Unchanged baseline.** The isolated clean build, library and playground
compilation, development sync, 192 generator tests, 21 verifier tests and
11,220 runtime bindings passed. All 1,387 generated files matched byte for
byte. Through Chrome DevTools MCP, `#/baseui/toast` mounted once with 4/4
checks. All four update paths, anchored upsert, action, targeted manager
close and component close worked. The initial 404 was for the favicon.
The repeat run had no console errors. On `#/all`, all 69 samples mounted
once. The summary and console agreed at 406/406 before and after interaction,
with the existing Slider warning and two form field issues. No implementation
review or verification of regenerated Toast changes was performed.

## BUI-063 — Toast data and promise API (2026-12-23)

Implemented [variant B](../plans/base-ui.md#toast-data-and-promise-api-study)
on `acfb7545` with `@base-ui/react@1.9.0`. The
[Toast adapter](../../buildSrc/src/main/kotlin/karakum/mui/BaseUiToast.kt)
checks the namespace, re-exports, operation signatures and the projected
member sets. It replaces the special cases for Toast generics, arrays
and the update stub. All 13 runtime members remain on `Toast`.

**API.** The [external manager](../../mui-kotlin/src/jsMain/kotlin/baseui/createToastManager.kt)
and [hook](../../mui-kotlin/src/jsMain/kotlin/baseui/useToastManager.kt)
share four operations. Object and callback updates use the manager's
`Data`. The [callable promise and message factories](../../mui-kotlin/src/jsMain/kotlin/baseui/ToastManager.types.kt)
preserve a separate `Value` per call. `JsErrorLike?` permits arbitrary
rejection reasons. The event's heterogeneous `options` remain `Any`.
All eleven part states and the method-free manager, event, toast and options
interfaces are immutable plain JS objects.

Stored toasts, add options and patches have separate factories. Only the
stored object requires a string ID. A patch can change the optional data
without writing internal fields. The two positioning interfaces share the
DOM props, selected positioning fields and state helpers, with `toast`
required only on the component. The root alias is public. The button
attributes still expose the inherited DOM ref. The Kotlin object bound,
React context and remaining union limitations are recorded in the plan.

**Consumer verification.** A separate Kotlin/JS 2.4.21 consumer using
wrappers 2026.11.4 compiled both plan examples against the built KLIB,
plus subtype data, plain JS data, nullable results, reused static messages,
all three positioning helpers on both receivers and plain-object copies.
All 68 invalid examples failed, including incompatible payloads and results,
invalid message handlers, leaking omitted fields, narrower updater input,
nullable IDs on close and writes to immutable properties.

Through Chrome DevTools MCP, all eleven state factories and root copy worked.
A manager constructed from the original functions subscribed through the
exact `" subscribe"` key. Upsert and two updates preserved the same data
reference and zero timeout. Explicit null cleared the data. Closing ran
both lifecycle callbacks once and skipped the late updater. Promise
handlers and the caller saw the same result or rejection object. A null
result, rejection without a reason and a manager without a Provider all
worked. The console contained no errors.

**Playground.** The [registered sample](../../playground/src/jsMain/kotlin/playground/samples/baseui/ToastSample.kt)
uses typed data, factory arguments and string keys. The manual controls
settle promises from the external manager and hook. The portal renders in
the sample so the stack stays clear of other examples. Automatic dismissal
is disabled to keep the results visible. At 390 px the fixed-width sidebar
left a 37 px frame. A [shell breakpoint](../../playground/src/jsMain/kotlin/playground/shell/Styles.kt)
moves navigation above the sample at widths up to 700 px and wraps metadata.
Near the bottom edge the toast initially flipped above its trigger and
covered the other controls. The sample now scrolls just enough to reveal
the reserved space when the anchor opens or changes. At 390 px, a repeat
screenshot and DOM measurements showed a 12 px gap below the trigger,
no covered controls and no horizontal page overflow.

**Chrome DevTools MCP.** On `#/baseui/toast` one mount passed 6/6 checks.
On `#/all` all 69 distinct samples mounted once. The console and
`#all-summary` agreed at 408/408 before and after interaction. On both
routes, the four update paths preserved the source, incremented the update
key from 0 to 4 and counted two callbacks. Repeated anchored add, action,
targeted manager close, component close and close-all worked. Each manager
completed both promise branches under the original toast ID. Closing a
pending toast still delivered the result or rejection without reopening it.
The first development load requested a missing favicon. A development
reload during regeneration also lost the page temporarily. Fresh runs of
both routes had no failed checks or console errors. The existing Slider
warning and two form field issues remained on the aggregate route.

**Build and review.** Library and playground compilation, development sync
and the clean production build passed. All 201 generator tests, including
[nine Toast tests](../../buildSrc/src/test/kotlin/karakum/mui/BaseUiToastTest.kt),
and 21 export verifier tests passed. The Gradle browser test tasks had no
test sources. The 11,220 runtime requests and resolutions matched the
baseline. Only 17 generated files changed, all for Toast. All 1,389 files
matched the candidate byte for byte after clean generation. The compact
sorted JSON map of relative paths to SHA-256 hashes had SHA-256
`585f9e39c7e2ecf99e9db8a748c56ecb9d75f05dd44543684d9bfea74a039c6e`.

Independent read-only review reported no findings. The plan records that
Base UI reads only positioning defaults from the manager's positioner props.
Committed in `b1a26ef3`.

## BUI-064 — Field validity API study (2026-12-23)

Studied `b1a26ef3` and `@base-ui/react@1.9.0`. The user approved
[variant B](../plans/base-ui.md#field-validity-api-study), including the inheritance
correction and both playground samples. The experiments ran outside the repository.
See [BUI-065](#bui-065--field-validity-api-2026-12-23) for the implementation.

**Contract.** The Field entry point exports `FieldValidityData` by type
and the namespace re-exports it as `ValidityData`. In `field/root/FieldRoot.d.ts`
its required `state` contains ten Boolean constraints and a nullable verdict.
In `field/validity/FieldValidity.d.ts` the callback state omits `state` and
adds `validity: FieldValidityData['state']` and `transitionStatus`.
[ParentType.kt](../../buildSrc/src/main/kotlin/karakum/mui/ParentType.kt)
drops that exclusion. The [generated data](../../mui-kotlin/src/jsMain/kotlin/baseui/FieldRoot.kt)
widens the inline object to `Any?`. The
[callback state](../../mui-kotlin/src/jsMain/kotlin/baseui/FieldValidity.kt)
widens the indexed access to `Any`. A consumer compiled writes of a string to
`data.state` and a Boolean to `state.validity`, an upcast from the callback
state to the data interface and a non-null `Any` read of `value`.

**Alternatives**

- A. Type the flags but retain inheritance. This preserves the upcast and
  makes the omitted key part of the Kotlin contract.
- B (recommended). Use one `FieldValidityFlags` type and two independent
  snapshots. Share the four common properties in the generator. This follows
  the local projections for Accordion and Toast and keeps the public API small.
- C. Expose an additional `@JsPlainObject FieldValidityFields` parent. Both
  child factories and copies compiled. The parent also gets a public factory
  with neither flags property. No current Field entry point consumes this type.

**kotlin-wrappers.** At revision `0e6b6010`, the browser
[ValidityState](https://github.com/JetBrains/kotlin-wrappers/blob/0e6b6010cfe5f0913804c1f58cc794621fca4616/kotlin-browser/src/webMain/generated/web/validation/ValidityState.kt)
is a DOM class with `valid: Boolean`.
[ValidityStateFlags](https://github.com/JetBrains/kotlin-wrappers/blob/0e6b6010cfe5f0913804c1f58cc794621fca4616/kotlin-browser/src/webMain/generated/web/validation/ValidityStateFlags.kt)
has optional inputs and omits the verdict.
[ColumnFilter](https://github.com/JetBrains/kotlin-wrappers/blob/0e6b6010cfe5f0913804c1f58cc794621fca4616/kotlin-tanstack-table-core/src/webMain/generated/tanstack/table/core/ColumnFilter.kt)
uses a read-only `value: Any?` for an unknown value.
[ReadonlyArray](https://github.com/JetBrains/kotlin-wrappers/blob/0e6b6010cfe5f0913804c1f58cc794621fca4616/kotlin-js/src/webMain/kotlin/js/array/ReadonlyArray.kt)
keeps the original JS array. The required callback in
[ConsumerProps](https://github.com/JetBrains/kotlin-wrappers/blob/0e6b6010cfe5f0913804c1f58cc794621fca4616/kotlin-react/src/jsMain/kotlin/react/Consumer.kt)
returns `ReactNode?`, as does the local
[Combobox collection](../../mui-kotlin/src/jsMain/kotlin/baseui/ComboboxCollection.kt).
This permits a valid or pristine field to render nothing.

**Kotlin/JS prototype.** Kotlin 2.4.21 and wrappers 2026.11.4 compiled the
example across a KLIB boundary, including a null result, named factories,
copy and reads of all flags. All 23 negative cases failed, including the
omitted key, mismatched types, writes, missing required flags and a nullable
callback assignment. The plain-object factories allow nullable parameters
to be omitted. Explicit null preserved the key. The TypeScript contract still
requires `valid`, `value` and `initialValue` on the corresponding snapshots.

**Chrome DevTools MCP, linked prototype.** In all 70 observed calls the flag
object had a plain JS prototype, ten Boolean constraints and a separate verdict.
The 1.9.0 implementation spreads the original data into the render argument.
The extra own property `state` pointed to the same object as `validity`.
This corrects the previous assumption in gap 19. Both `value` and `initialValue`
started at null.
Registration captured the initial empty string and validation published
the current value. The required, malformed and two-message custom failures
set `valueMissing`, `typeMismatch` and `customError` respectively. The first
message matched `error`. A valid address cleared both messages. A subsequent
pending promise set `valid` to null before resolving to a custom error.
External `invalid` alone produced false with all constraints false and no
messages. Both transition directions and a null render result worked.
Chrome reported a missing autocomplete attribute on the probe and no console errors.

**Unchanged baseline.** The isolated clean build, library and playground
compilation, development sync, 201 generator tests, 21 verifier tests and
11,220 runtime bindings passed. All 1,389 generated files matched byte for byte.
Through Chrome DevTools MCP, `#/baseui/field` mounted once with no checklist.
Imperative validation, the error descriptions, a combined native and custom
failure, a valid address and `TransitionStatus.ending` worked. Clearing with
an empty MCP fill left React's value stale. Backspace after typing updated
the value and showed both required messages. On `#/baseui/form` one mount
passed 8/8 checks. Cross-field messages, server errors and delayed validation
worked. On `#/all` all 69 samples mounted once. The settled summary and console
agreed at 408/408 before and after Field and Form interactions. The existing
Slider warning and two form field issues remained. There were no console errors.
No generator or playground implementation, implementation review or verification
of regenerated Field changes was performed.

## BUI-065 — Field validity API (2026-12-23)

Implemented [variant B](../plans/base-ui.md#field-validity-api-study) on
`b1a26ef3` with `@base-ui/react@1.9.0`.
The [Field adapter](../../buildSrc/src/main/kotlin/karakum/mui/BaseUiFieldValidity.kt)
checks the public exports and the nested object, omission, indexed access and
render callback before shared conversion. Only the Root and Validity files
receive the local mappings. All seven Field runtime exports remain unchanged.

The [flags and data](../../mui-kotlin/src/jsMain/kotlin/baseui/FieldRoot.kt)
and [render state](../../mui-kotlin/src/jsMain/kotlin/baseui/FieldValidity.kt)
are independent read-only plain objects. Only the data interface exposes
`state`. The callback reads the same flags through `validity` and can return
null. Both snapshots expose the first local message, the ordered message array
and the two nullable values. The broader `FieldRootState` hierarchy, validation
function, `Field.Error.match` and `Field.Control.defaultValue` are unchanged.

The [Field sample](../../playground/src/jsMain/kotlin/playground/samples/baseui/FieldSample.kt)
checks factory keys and copy behavior separately from the live callback.
It renders a status line with the flags and a second callback returns null
until the address is accepted. The
[Form sample](../../playground/src/jsMain/kotlin/playground/samples/baseui/FormSample.kt)
compares all three rendered verdicts with the control attributes and displays
initial and validated values alongside local messages. Both samples removed
their private validity interfaces and casts.

**Build and consumer verification.** The library, playground, development
bundle and clean production build passed. All 208 generator tests passed,
including [seven Field validity tests](../../buildSrc/src/test/kotlin/karakum/mui/BaseUiFieldValidityTest.kt)
with 27 upstream contract changes and a nested-brace formatting case.
All 21 export verifier tests passed. Gradle browser test tasks had no sources.
The requests and resolutions for all 11,220 runtime bindings matched the
baseline byte for byte. Only `FieldRoot.kt` and `FieldValidity.kt` changed in
the generated tree. Clean generation reproduced all 1,389 candidate files
byte for byte. The compact sorted JSON map of relative paths to SHA-256
hashes had SHA-256 `8144378dcbe4925f6777e5942d94aa7560f3ea26e7c0b91f77032680e513db33`.

A separate Kotlin/JS 2.4.21 consumer using wrappers 2026.11.4 compiled the
plan example, the three factories and copies, all flag reads and a Form
validator against the clean KLIB. All 33 invalid cases failed, including
access to the omitted key, writes, incompatible callbacks, cross-assignments
and non-null reads of nullable properties and the callback result.

**Chrome DevTools MCP.** On `#/baseui/field` one mount passed 2/2 checks.
The pristine verdict was null. Imperative validation and clearing with
Backspace each showed the required flag and both associated descriptions
alongside the help text. Malformed input raised both native and custom
flags. A well-formed address on a different domain raised only the custom
flag. A valid address cleared the messages, produced `TransitionStatus.ending`
and displayed the conditional success text. The label targeted the control.

On `#/baseui/form` one mount passed 9/9 checks. External errors made the
fields invalid with empty local messages. Mismatched addresses published
two local messages with the first in `error`. The initial MCP fill appended
to the existing confirmation. Selecting and clearing it with Backspace
before retyping produced matching values and successful submission in
`react>typed` order. All three imperative actions worked. Pending availability
showed a null verdict. Finishing the response for the original name produced
a custom error. Finishing the next request for a changed name produced true
and preserved the original `initialValue`. At 390 px screenshots and DOM
measurements showed no horizontal overflow on either sample route.

On `#/all` 69 distinct samples mounted once. Field validation, external
errors, multiple local messages and pending and failed availability checks
worked. Both the settled console and `#all-summary` reported 411/411 before
and after interaction. There were no console errors. The existing Slider
warning and two form field issues remained on the aggregate route.

Independent read-only review reported no findings. Committed in `b52450d5`.

## BUI-066 — Collapsible state API study (2026-12-23)

Studied `b52450d5` with `@base-ui/react@1.9.0`. The
[proposal and example](../plans/base-ui.md#collapsible-state-api-study)
led to approval of variant B in [BUI-067](#bui-067--collapsible-state-api-2026-12-23).
The prototype ran separately from the repository.

**Contract.** `collapsible/root/CollapsibleRoot.d.ts` selects `open`,
`disabled` and `transitionStatus` from the internal hook result. The first
two are required Booleans. The status alias includes `undefined`. Trigger
extends Root unchanged. Panel extends Root and repeats the identical status
type. The entry point exports three components and their types. The hook
itself has no public value export.

[ParentType.kt](../../buildSrc/src/main/kotlin/karakum/mui/ParentType.kt)
unwraps `Pick` and loses the selection. At the baseline,
[Root](../../mui-kotlin/src/jsMain/kotlin/baseui/CollapsibleRoot.kt)
therefore inherited all ten [hook result properties](../../mui-kotlin/src/jsMain/kotlin/baseui/useCollapsibleRoot.kt).
A baseline consumer compiled access to `defaultPanelId`, `panelId`, `mounted`,
`handleTrigger`, `setMounted`, `setOpen` and `setPanelIdState` through the part
states. It also compiled writes to the public fields. The generated Panel
repeated the mutable status under the file's member-hiding suppression.

**Alternatives.** All three project the three Root properties.

- A. Repeat `override val transitionStatus: TransitionStatus?` on Panel.
  This compiled, including factory and copy calls. It requires special
  override handling for a member whose Kotlin type is unchanged. Repeating
  the property without `override` failed without the suppression.
- B (recommended). Declare three read-only `@JsPlainObject` interfaces and
  inherit the status once. Empty Trigger and Panel subtypes keep their
  names, helper signatures and factories. Verify the redeclaration still
  has the same type before dropping it. The existing
  [empty-parent path](../../buildSrc/src/main/kotlin/karakum/mui/Converter.kt)
  already preserves Base UI parents.
- C. Alias both child types to Root. The aliases compiled, but the compiler
  also accepted a Trigger state as the return value of a Panel state function.

**kotlin-wrappers.** At revision `0e6b6010` the annotated
[ErrorInfo](https://github.com/JetBrains/kotlin-wrappers/blob/0e6b6010cfe5f0913804c1f58cc794621fca4616/kotlin-react-dom/src/jsMain/kotlin/react/dom/client/ErrorInfo.kt)
has two empty annotated subtypes,
[RecoverableErrorInfo](https://github.com/JetBrains/kotlin-wrappers/blob/0e6b6010cfe5f0913804c1f58cc794621fca4616/kotlin-react-dom/src/jsMain/kotlin/react/dom/client/RecoverableErrorInfo.kt)
and [UncaughtErrorInfo](https://github.com/JetBrains/kotlin-wrappers/blob/0e6b6010cfe5f0913804c1f58cc794621fca4616/kotlin-react-dom/src/jsMain/kotlin/react/dom/client/UncaughtErrorInfo.kt).
[QueryObserverSuccessResult](https://github.com/JetBrains/kotlin-wrappers/blob/0e6b6010cfe5f0913804c1f58cc794621fca4616/kotlin-tanstack-query-core/src/jsMain/generated/tanstack/query/core/QueryObserverSuccessResult.kt)
uses explicit overrides for narrowed properties. Here the two status
declarations are identical. Locally, [Accordion](../../buildSrc/src/main/kotlin/karakum/mui/BaseUiAccordion.kt)
reads `UseCollapsibleRootParameters.disabled` for Item props. Accordion
has its own state hierarchy and its Panel adds a new status property.

**Prototype.** Kotlin/JS 2.4.21 and wrappers 2026.11.4 compiled the example
across a KLIB boundary. The test used the existing component imports and
props with the proposed states and the nine helper signatures in a separate
package. All 44 negative cases failed, including leaked hook members on
each part, writes, wrong status types, missing Booleans and sibling
assignments.

**Chrome DevTools MCP.** Factory and copy calls worked for all three states.
All 171 calls to `className`, `style` and `render` across the three components
received plain objects with exactly the three selected keys. Trigger shared
the Root object. Panel received a separate object. On opening without CSS
motion, Panel reached `idle` while Root still reported `starting`. Closing
without motion hid the retained panel while the phase was still `idle`.
With a CSS transition, Enter closed the panel through `ending` and the
status then became undefined. Turning off `keepMounted` removed the hidden
panel. A disabled click produced no change. The four accepted toggles all
reported `trigger-press`. The prototype console was clean.

**Unchanged baseline.** An isolated clean build, library and playground
compilation, development sync, 208 generator tests, 21 verifier tests and
11,220 runtime bindings passed. All 1,389 generated files matched byte for
byte. Chrome DevTools MCP confirmed a single mount with 5/5 checks on
`#/baseui/collapsible`. On `#/all` all 69 samples mounted once and the
console and summary agreed at 411/411 before and after interaction. Both
routes opened the linked panel, blocked a disabled click and unmounted
the panel on close. The aggregate kept the existing Slider warning and
two form field issues. No console errors occurred.

The baseline [sample](../../playground/src/jsMain/kotlin/playground/samples/baseui/CollapsibleSample.kt)
listed `keepMounted`, `style` and `render` in its coverage, but only Root's
`className` read state. The Boolean check read local React state. The study
left the generator and sample unchanged.

## BUI-067 — Collapsible state API (2026-12-23)

Implemented [variant B](../plans/base-ui.md#collapsible-state-api-study)
on `b52450d5` with `@base-ui/react@1.9.0`. The
[Collapsible adapter](../../buildSrc/src/main/kotlin/karakum/mui/BaseUiCollapsible.kt)
checks both entry points, the imports, the Root `Pick` and the three selected
members of `UseCollapsibleRootReturnValue`. It checks the empty Trigger
extension and the identical Panel redeclaration before removing the duplicate.
The existing Base UI conversion preserves empty subtypes and maps the status
alias to `TransitionStatus?`.

All three states are `@JsPlainObject` interfaces. Only Root declares `open`,
`disabled` and `transitionStatus`. The properties are read-only. Code accessing
`defaultPanelId`, `panelId`, `mounted`, `handleTrigger`, `setMounted`, `setOpen`
or `setPanelIdState` on a part state must migrate. Use the controlled Root
props for changes. The internal hook types, Accordion, part props, helper
signatures and shared parent conversion remain unchanged.

The [sample](../../playground/src/jsMain/kotlin/playground/samples/baseui/CollapsibleSample.kt)
checks all three state factories and copies. Each part uses `className`,
`style` and `render` and reports its own status through its title. The
sample checks these effects against committed DOM attributes, records
change reasons and provides a `keepMounted` toggle and a 220 ms opacity
transition.

**Build and consumer verification.** Both Kotlin/JS compilations, development
sync and the clean production build passed. All 215 generator tests passed,
including [seven Collapsible tests](../../buildSrc/src/test/kotlin/karakum/mui/BaseUiCollapsibleTest.kt).
All 21 export verifier tests passed. Both Gradle browser test tasks had no
test sources. The requests and resolutions for 11,220 runtime bindings
matched the baseline byte for byte. Only `CollapsibleRoot.kt`,
`CollapsibleTrigger.kt` and `CollapsiblePanel.kt` changed in the generated
tree. Clean generation reproduced all 1,389 candidate files byte for byte.
The compact sorted JSON map of relative paths to SHA-256 hashes had SHA-256
`9cca6aca8a555f37503cc62cd97aae83b6c905da90cbb1944311158300033ea3`.

A separate Kotlin/JS 2.4.21 consumer using wrappers 2026.11.4 compiled the
plan example, all three factories and copies, upcasts, all nine helper
calls and the retained hook interfaces against the clean KLIB. All 47
invalid cases failed on the expected lines. They covered access to internal
members, assignments to read-only properties, unsafe status reads, invalid
factory and copy calls, incompatible state types and mismatched callbacks.

**Chrome DevTools MCP.** On `#/baseui/collapsible` one sample mounted and
passed 8/8 state and export checks plus 3/3 DOM checks. Click, Enter and
Space toggled the panel. All five accepted changes reported `trigger-press`.
A disabled click left the open panel and change counter intact. The trigger's
`aria-expanded` matched `open` and `aria-controls` referenced the panel
only while open. Closing normally removed the panel. With `keepMounted`,
it stayed hidden until retention was switched off. At 390 px the screenshot
and DOM measurements showed the open panel and controls without horizontal
overflow.

On `#/all` all 69 distinct samples mounted once. The console and
`#all-summary` agreed at 417/417 before and after interaction. Click and
Enter exercised the default mount cycle. A disabled click left the closed
panel unchanged. Enabling retention while closed mounted a hidden panel.
The same DOM node survived opening and closing until retention was disabled.
On both routes a mutation observer saw `starting`, `idle`, `ending` and
the absent status. Classes, inline opacity and titles agreed with the
transition attributes for each rendered part. Both routes had zero failing
checks and zero console errors. The aggregate retained the existing Slider
warning and two form field issues.

Independent read-only review reported no findings. Committed in `d97ab3dd`.

## BUI-068 — Tooltip Positioner API study (2026-12-23)

Studied `d97ab3dd` with `@base-ui/react@1.9.0`. The
[proposal and example](../plans/base-ui.md#tooltip-positioner-api-study)
led to approval of variant B in [BUI-069](#bui-069--tooltip-positioner-api-2026-12-23).
All prototypes were separate from the working tree.

**Contract.** `tooltip/positioner/TooltipPositioner.d.ts` combines
`BaseUIComponentProps<'div', TooltipPositionerState>` with
`Omit<UseAnchorPositioningSharedParameters, 'side'>` and adds
`side?: Side | undefined`. The [shared property](../../mui-kotlin/src/jsMain/kotlin/baseui/useAnchorPositioning.kt)
has exactly the same type and optionality. Both refer to the same six-value
[Side union](../../mui-kotlin/src/jsMain/kotlin/baseui/useAnchorPositioning.ext.kt).
The shared hook defaults to `bottom`. Tooltip's own documentation and
`TooltipPositioner.js` specify `top`. Omit the prop to use that default.
JavaScript destructuring applies it to an absent or undefined value.
The component reads the resolved side from the positioning result.

[ParentType.kt](../../buildSrc/src/main/kotlin/karakum/mui/ParentType.kt)
unwraps the second parent. The baseline
[props](../../mui-kotlin/src/jsMain/kotlin/baseui/TooltipPositioner.kt)
hid the shared mutable member under the Base UI file suppressions.
The runtime object still has a single `side` key.

**Alternatives.**

- A. Inherit the property as-is. Shared helpers work, but the inherited
  KDoc advertises `bottom` on Tooltip. A note on the interface would not
  fix the property's completion text.
- B (recommended). Keep the Tooltip KDoc and add `override var side: Side?`.
  Both parents, all 12 positioning properties and the existing DSL remain
  available. Identical mutable property types make the substitution safe.
  The five read-only state properties remain independent, including
  `val side: Side`.
- C. Project the other 11 shared properties alongside Tooltip's own
  `side`. This preserves the keys and documentation but loses Kotlin
  assignability to the shared interface. A new base without `side` would
  have the same compatibility cost. [Toast](../../buildSrc/src/main/kotlin/karakum/mui/BaseUiToast.kt)
  needs a projection because it changes the writable `anchor` type.

**kotlin-wrappers.** At revision `0e6b6010`,
[VideoHTMLAttributes](https://github.com/JetBrains/kotlin-wrappers/blob/0e6b6010cfe5f0913804c1f58cc794621fca4616/kotlin-react-dom/src/jsMain/generated/react/dom/html/VideoHTMLAttributes.kt#L8-L10)
overrides [MediaHTMLAttributes.playsInline](https://github.com/JetBrains/kotlin-wrappers/blob/0e6b6010cfe5f0913804c1f58cc794621fca4616/kotlin-react-dom/src/jsMain/generated/react/dom/html/MediaHTMLAttributes.kt)
with the same nullable Boolean type. The hand-written
[SelectProps](https://github.com/JetBrains/kotlin-wrappers/blob/0e6b6010cfe5f0913804c1f58cc794621fca4616/kotlin-react-select/src/jsMain/kotlin/react/select/SelectProps.kt#L17-L34)
retains its own documentation on an override of
[PropsWithClassName.className](https://github.com/JetBrains/kotlin-wrappers/blob/0e6b6010cfe5f0913804c1f58cc794621fca4616/kotlin-react/src/jsMain/kotlin/react/PropsWithClassName.kt).

**Generator scope.** Check the Tooltip export, import, parent selection
and reintroduced member against the shared declaration. Limit the override
to the props member. The convenience function in
[Overrides.kt](../../buildSrc/src/main/kotlin/karakum/mui/Overrides.kt)
searches for both `var` and `val`. Applying it to the whole file would
give the standalone state an invalid override. Omit the two file-level
suppressions for this file and test that the other positioners and
[state helpers](../../mui-kotlin/src/jsMain/kotlin/baseui/TooltipPositioner.ext.kt)
are unchanged. Menu has its own two indexed redeclarations. The broader
conversion and suppression work remains in gaps 19 and 12.

**Prototype.** Kotlin/JS 2.4.21 with wrappers 2026.11.4 compiled all three
shapes without suppressions. A separate consumer compiled the plan example,
the shared positioning helper, the three state callbacks and state factory
and copy across a KLIB boundary. All 12 negative cases failed as expected,
including the current hidden member, a non-null mutable override, a state
override with no parent, incompatible sides, state mutation, an incompatible
callback and the projection's loss of assignability.

**Chrome DevTools MCP prototype.** With room, the omitted side placed the
tooltip above its trigger. `Side.bottom` placed it below. Moving the
trigger to 18 px from the corresponding edge and reopening by keyboard
flipped each placement. `Side.inlineEnd` reported `inline-end` on the
right in LTR. Writing `Side.right` through the shared parent reported
`right`. In all six cases the gap was 8 px, the alignment was centered
and the state-derived class and title matched the DOM placement.

**Unchanged baseline.** In an isolated checkout the first parallel run
started 12 installed-package tests before npm declarations were available.
After installation, a sequential clean build passed both compilations,
the production build, development sync, 215 generator tests, 21 verifier
tests and 11,220 runtime bindings. The Gradle browser tasks had no test
sources. All 1,389 generated files matched the working tree byte for byte.
The binding requests matched after normalizing the checkout root and
the resolutions matched byte for byte.

Chrome DevTools MCP confirmed a single mount and 6/6 checks on
`#/baseui/tooltip`. On `#/all` all 69 samples mounted once and both the
console and `#all-summary` reported 417/417 before and after interaction.
On both routes Help and Save opened below their triggers on hover with
an offset within 0.2 px of 8 px. Escape closed each tooltip. No console
errors occurred. The aggregate retained the Slider warning and two form
field issues.

Both baseline examples set `Side.bottom`. The
[sample](../../playground/src/jsMain/kotlin/playground/samples/baseui/TooltipSample.kt)
listed Positioner state coverage but read `side` on Arrow. The study
left the generator and sample unchanged.

## BUI-069 — Tooltip Positioner API (2026-12-23)

Implemented [variant B](../plans/base-ui.md#tooltip-positioner-api-study)
on `d97ab3dd` with `@base-ui/react@1.9.0`.
[BaseUiTooltip.kt](../../buildSrc/src/main/kotlin/karakum/mui/BaseUiTooltip.kt)
checks both entry points, imports, the component, the `Omit` parent, the
reintroduced property, the state shape and the six `Side` values. Tooltip
and Toast now share the [positioning contract](../../buildSrc/src/main/kotlin/karakum/mui/BaseUiPositioner.kt)
for the import, optional `side` and all 12 shared properties.

[Overrides.kt](../../buildSrc/src/main/kotlin/karakum/mui/Overrides.kt)
targets only the mutable member. [Generator.kt](../../buildSrc/src/main/kotlin/karakum/mui/Generator.kt)
skips `VIRTUAL_MEMBER_HIDDEN` and `VAR_TYPE_MISMATCH_ON_OVERRIDE` for
the Base UI Tooltip positioner. The generated props keep both parents,
the `top` default in KDoc and `override var side: Side?`. The resolved
`val side: Side` on the plain state and the helper signatures are unchanged.

The [sample](../../playground/src/jsMain/kotlin/playground/samples/baseui/TooltipSample.kt)
uses a shared receiver for alignment, offset and collision padding. Two
checks exercise omission and writes through both interface types. Help
requests `bottom`. The detached triggers leave the prop unset. Both
positioners read the resolved state through `className`, `style` and `render`.

**Build and consumer verification.** Two initial test failures counted
state names in KDoc as callback declarations. The corrected checks match
the three signatures individually. All 219 generator tests passed,
including [four Tooltip positioner tests](../../buildSrc/src/test/kotlin/karakum/mui/BaseUiTooltipPositionerTest.kt)
covering 13 upstream contract changes. Both Kotlin/JS compilations,
development sync, a clean production build and all 21 verifier tests
passed. The two Gradle browser tasks had no test sources. Requests and
resolutions for all 11,220 runtime bindings matched the baseline byte for
byte. Only `TooltipPositioner.kt` changed in the generated tree. A byte
comparison confirmed exactly the new modifier and removal of the file
annotation. Clean generation reproduced all 1,389 candidate files. The
compact sorted JSON map of relative paths to SHA-256 hashes had SHA-256
`a74b440c6c22a24075e23af1f389a77966e240f369af398a75c71b5d8cc81d19`.

A separate Kotlin/JS 2.4.21 consumer with wrappers 2026.11.4 compiled
the plan example, both parent assignments, all 12 positioning properties,
all six sides, state factory and copy, and the three helpers against
both the baseline and clean KLIB. The compiler rejected the same 16
invalid examples on both builds, including writes to the state, unsafe
nullable reads, wrong side values and mismatched callback types.

**Playground layout.** Chrome DevTools MCP found two problems during
verification. With Help open, hit testing at the center of Save reached
the first popup. Near the bottom edge, the controlled tooltip flipped
above its trigger but the viewport took the popup out of flow. The
positioner measured 0 × 0 and the popup narrowed to about 101 px.
The sample now separates the trigger rows and puts the actions and
status lines below them. As in the Popover sample, the controlled
positioner uses the measured width and height from Base UI. Its popup
is 300 px wide, capped by the available width.

**Chrome DevTools MCP, final build.** On `#/all` at 1800 × 920, focus
opened Help below and Save above their triggers with room. Moving the
triggers within 20 px of the bottom and top edges respectively reversed
both placements. In all four cases the class and title agreed with
`data-side` and `data-align`, opacity was 1 and `anchorHidden` was false.
Both popups were centered, inside the viewport and clear of the controls
and status lines. The gaps were within 0.3 px of 8 px. The positioner
and popup rectangles matched, including the 300 × 101 px Help popup
after the flip (rounded).

Opening Save by ID and closing through the handle reported
`imperative-action`. Disabling blocked the open button. Copy showed
`Ctrl+C`, Share cleared the payload and Keyboard shortcut closed through
`actionsRef`. All 69 samples mounted once. The console and `#all-summary`
agreed on 419/419 before and after these interactions. The existing
Slider warning and two form field issues remained on the aggregate route.

**Commit and handoff (2026-12-23).** Confirmed `e5834fb4` on both `main` and
`origin/main`. The [live plan](../plans/base-ui.md#resume-here) now starts
with the Menu positioning study. The backlog distinguishes the Context Menu
indexed properties from unions already widened on the shared parent and
records the six callback diagnostics observed at this revision.

An isolated clean build reproduced all 1,389 generated files byte for byte.
Both Kotlin/JS compilations, 219 generator tests, 21 verifier tests and
11,220 runtime bindings passed. This status update changed documentation
only. Browser checks were not repeated.

## Remaining work sequence (2026-12-23)

At `5328c7f5` the user agreed to the [remaining work sequence](../plans/base-ui.md#agreed-sequence-for-the-remaining-work)
and its provisional estimate after Menu positioning. The next deliverable is
the `Menu.Positioner` API comparison. Individual API designs remain open.

Only documentation changed. The isolated build and both Kotlin/JS compilations
passed using the same sources as `e5834fb4`. All 1,389 generated files matched
the working tree byte for byte. Checked the new links and whitespace.
Browser checks were not repeated.

## BUI-070 — Menu Positioner API study (2026-12-23)

Studied `da5e2682` with Base UI 1.9.0. The [proposal](../plans/base-ui.md#menu-positioner-api-study)
led to approval of variant B for [BUI-071](#bui-071--menu-positioner-api-2026-12-23).
The study changed only documentation in the working tree.

**Contract.** `menu/positioner/MenuPositioner.d.ts` omits `side` and `align`
from `UseAnchorPositioningSharedParameters` and reintroduces both through
indexed access to the original properties. Types and optionality match.
`MenuPositioner.mjs` selects defaults by parent before calling the shared
hook, which defaults to bottom and center. The state reads the resolved
placement. The Menu import lists Align before Side, reversing the order
in the [Tooltip import](../../buildSrc/src/main/kotlin/karakum/mui/BaseUiPositioner.kt).
Validate the imported names and source when reusing the shared checks.

**Options.** A inherits both properties directly and loses the property
documentation for submenus and menubars. B keeps both local declarations
as overrides and preserves shared positioning helpers. C projects the
remaining ten properties alongside the two local ones and loses assignability
to the shared interface. B fits the identical writable types. Unlike Toast's
anchor, neither property needs a narrower type.

**Wrappers evidence.** Rechecked JetBrains/kotlin-wrappers HEAD at
[`0e6b6010`](https://github.com/JetBrains/kotlin-wrappers/commit/0e6b6010cfe5f0913804c1f58cc794621fca4616).
[VideoHTMLAttributes](https://github.com/JetBrains/kotlin-wrappers/blob/0e6b6010cfe5f0913804c1f58cc794621fca4616/kotlin-react-dom/src/jsMain/generated/react/dom/html/VideoHTMLAttributes.kt#L8-L10)
overrides the nullable Boolean inherited from
[MediaHTMLAttributes](https://github.com/JetBrains/kotlin-wrappers/blob/0e6b6010cfe5f0913804c1f58cc794621fca4616/kotlin-react-dom/src/jsMain/generated/react/dom/html/MediaHTMLAttributes.kt).
The handwritten [SelectProps](https://github.com/JetBrains/kotlin-wrappers/blob/0e6b6010cfe5f0913804c1f58cc794621fca4616/kotlin-react-select/src/jsMain/kotlin/react/select/SelectProps.kt#L17-L34)
retains property documentation on its override of
[PropsWithClassName.className](https://github.com/JetBrains/kotlin-wrappers/blob/0e6b6010cfe5f0913804c1f58cc794621fca4616/kotlin-react/src/jsMain/kotlin/react/PropsWithClassName.kt).
These are precedents for the Kotlin declaration shape. Base UI supplies the defaults.

**State and Context Menu.** [MenuPositionerState](../../mui-kotlin/src/jsMain/kotlin/baseui/MenuPositioner.kt)
has two non-null mutable placement fields. Matching the first `var` in the file
would rely on declaration order. Scope both overrides to the props interface.
`ContextMenuPositionerState` extends this state. Any conversion to a read-only
plain object must consider both together. At runtime Context Menu re-exports
the Menu function. Root context menus use start alignment, a pointer anchor
by default and fixed positioning. With no side and non-center alignment the
offsets default to -5 on the side axis and 2 on the alignment axis.

**Verification.** An isolated clean build passed both Kotlin/JS compilations,
219 generator tests, 21 verifier tests and 11,220 runtime bindings. All 1,389
generated files matched the working tree byte for byte. Separate temporary
Kotlin/JS 2.4.21 fixtures with wrappers 2026.11.4 compiled A, B and C and a
consumer across a KLIB boundary. B supported both parents, FC usage, shared
spacing, all three state helpers and the existing Context Menu child shape.
The negative fixture produced 19 expected diagnostics, including hidden
members, incompatible mutable overrides, state overrides without a parent,
invalid writes and the projection's lost parent. The existing child still
accepts invalid writes through its own `Any?` properties. The same writes
through a Menu reference failed. Browser checks followed in BUI-071.

## BUI-071 — Menu Positioner API (2026-12-23)

Implemented [variant B](../plans/base-ui.md#menu-positioner-api-study) on
`da5e2682` with the BUI-070 study in the working tree.
[BaseUiMenu.kt](../../buildSrc/src/main/kotlin/karakum/mui/BaseUiMenu.kt)
checks the two exports, imports, component, omitted keys, indexed declarations,
state and shared types in Base UI 1.9.0. [Overrides.kt](../../buildSrc/src/main/kotlin/karakum/mui/Overrides.kt)
limits both overrides to the props interface, independent of state declaration
order. [MenuPositioner.kt](../../mui-kotlin/src/jsMain/kotlin/baseui/MenuPositioner.kt)
was the only changed generated file. It adds `override` to `align` and `side`
and removes both file suppressions. The public FC, helpers, state and Context
Menu declarations are unchanged. Context Menu's widened properties remain open.

**Verification.** The candidate and clean builds passed both compilations,
development sync, 223 generator tests, 21 verifier tests and 11,220 runtime
bindings. Four [Menu positioner tests](../../buildSrc/src/test/kotlin/karakum/mui/BaseUiMenuPositionerTest.kt)
cover conversion, reversed declaration order and 15 upstream mutations.
Runtime requests matched the BUI-070 baseline after normalizing checkout
paths. Resolutions matched byte for byte. All 1,389 generated files matched
the formatted candidate. The compact sorted JSON map of relative paths
to SHA-256 hashes had SHA-256
`960c54db8d61c8bb3882a9363c38d936e94b22205a2e4cd0e0a8dcc211f7fed7`.

Temporary Kotlin/JS 2.4.21 consumer fixtures with wrappers 2026.11.4 compiled
against the generated library. They covered the FC, both parents, Context
Menu assignability, all 12 positioning props, six sides, three alignments
and the state helpers. The negative fixture produced all 12 expected errors,
including invalid writes, unsafe reads and widened mutable overrides.

**Visible Chrome.** Chrome DevTools CLI ran with `--headless=false`.
With the viewport mounted, a flip above Song took the popup out of flow
and left a zero-sized positioner. Using the measured CSS variables alone
retained a stale height after filtering. A scoped relative-position rule
keeps the immediate Song popup in flow. The playground build, development
sync, affected browser checks and independent review were repeated after
the adjustment. The final review reported no findings.

- `#/baseui/menu` passed 11/11 checks. The positioner and popup both measured
  266 × 509.5 px, shrank to 150 px tall for `cafe` and returned to 509.5 px
  after clearing. Song kept an 8 px gap. Share opened at inline-end/start
  with a 4 px gap. Dawn opened at bottom/center with room.
- `#/baseui/menubar` passed 3/3. File opened at bottom/start horizontally and
  inline-end/start vertically. The resolved classes matched the DOM attributes.
- `#/baseui/context-menu` passed 5/5. A dispatched `contextmenu` event
  opened a fixed bottom/start popup. Hover opened More actions at
  inline-end/start. Escape dismissed the menus.
- `#/all` mounted 69 distinct samples. The console and `#all-summary` agreed
  on 419/419 before and after interactions. Song opened below with room
  and above near the lower edge. Changing `alignOffset` from -4 to 0 moved
  its left edge from 330 to 334 px in both placements across the two routes.
  The aggregate retained the Slider warning and two form field issues.
  The initial standalone load also requested a missing favicon.

Committed in `4b9fa48b`. The next study is Context Menu positioning.

## BUI-072 — Context Menu Positioner API study (2026-12-23)

Studied `4b9fa48b` with Base UI 1.9.0. The [proposal](../plans/base-ui.md#context-menu-positioner-api-study)
led to approval of variant B for [BUI-073](#bui-073--context-menu-positioner-api-2026-12-24).
The study changed only documentation.

**Contract.** `context-menu/positioner/ContextMenuPositioner.d.ts` omits
the DOM component keys and seven named Menu props. It restores the DOM
props with an empty subtype of Menu's state and reintroduces all seven
positioning props by indexing the same Menu members. Node confirmed that
both ESM and CommonJS export the same Positioner value for Menu and Context
Menu. The Kotlin namespaces retain distinct FC types.

`MenuPositioner.mjs` uses the pointer by default and forces fixed positioning
inside Context Menu. Root alignment defaults to start. With side omitted
and alignment other than center, the default side and alignment offsets
are -5 and 2. Setting side explicitly to bottom disables that offset branch.
The root forces arrow padding to zero. Submenus default to inline-end/start
and padding 5. The current sample explicitly supplies the root placement
and offsets, so it cannot verify the conditional defaults.

**Alternatives.** A inherits all members directly, recovering the types but
losing the Context Menu defaults and no-effect notice. B keeps seven local
overrides with the exact mutable parent types. C projects the twelve
positioning properties onto `BaseUiDivProps`, allowing a local `Double?`
for padding at the cost of both parent assignments and shared helpers.
Prefer B. `Number?` accepts both integer and fractional pixels and matches
the invariant parent property. The independent Toast projection can use
`Double?`. The remaining `Any?` types for anchor and both offsets come
from the shared parent. A local override cannot narrow them.

**Deprecation and state.** [MemberConverter.kt](../../buildSrc/src/main/kotlin/karakum/mui/MemberConverter.kt)
skips deprecated members. This leaves `positionMethod` inherited without
its warning. The [Context Menu root adapter](../../buildSrc/src/main/kotlin/karakum/mui/BaseUiContextMenu.kt)
already preserves an equivalent upstream note as KDoc. The Kotlin warning
annotation failed a consumer build under `-Werror`. Hiding the override
prevented direct use while a Menu reference still exposed the member.
The proposed KDoc preserves existing typed access. The inherited state
helpers accept `MenuPositionerState`. A narrower explicitly typed callback
requires a separate helper. Both state interfaces would need coordinated
changes for a read-only plain-object hierarchy.

**Wrappers evidence.** Checked JetBrains/kotlin-wrappers HEAD at
[`e9b5c802`](https://github.com/JetBrains/kotlin-wrappers/commit/e9b5c802c98f89c9159041f800eef122790f877b).
[VideoHTMLAttributes](https://github.com/JetBrains/kotlin-wrappers/blob/e9b5c802c98f89c9159041f800eef122790f877b/kotlin-react-dom/src/jsMain/generated/react/dom/html/VideoHTMLAttributes.kt#L8-L10)
keeps the nullable Boolean on an override. Handwritten
[SelectProps](https://github.com/JetBrains/kotlin-wrappers/blob/e9b5c802c98f89c9159041f800eef122790f877b/kotlin-react-select/src/jsMain/kotlin/react/select/SelectProps.kt#L17-L34)
adds local KDoc to the inherited class name. In
[MouseInputEvent](https://github.com/JetBrains/kotlin-wrappers/blob/e9b5c802c98f89c9159041f800eef122790f877b/kotlin-electron/src/webMain/generated/electron/core/MouseInputEvent.kt#L22-L26)
a hidden override has a typed replacement for the same JS key. Context
Menu has no replacement for its ineffective positioning method.

**Verification.** An isolated clean build passed both compilations, 223
generator tests, 21 verifier tests and 11,220 runtime bindings. All 1,389
generated files matched the checkout byte for byte. Temporary Kotlin/JS
2.4.21 fixtures with wrappers 2026.11.4 compiled all three alternatives
and a separate consumer across a KLIB boundary. B retained FC usage, both
positioning parents, DOM props, numeric and callback offsets, integer and
fractional padding and all three Menu state helpers. An invalid string
offset still compiled. The negative fixture produced 17 expected diagnostics.
A separate extension experiment accepted explicit child and parent state
callbacks. No browser checks were run for this study.

## BUI-073 — Context Menu Positioner API (2026-12-24)

Implemented [variant B](../plans/base-ui.md#context-menu-positioner-api-study)
from BUI-072 against `4b9fa48b` and Base UI 1.9.0.
[BaseUiContextMenu.kt](../../buildSrc/src/main/kotlin/karakum/mui/BaseUiContextMenu.kt)
validates the exports, the Menu and shared positioning contracts, all seven
indexed properties and the empty state extension. The generator retains the
no-effect notice for `positionMethod` in KDoc, as for `closeParentOnEsc`.
Only `ContextMenuPositioner.kt` changed in the generated tree. All seven
properties override Menu, including `side: Side?`, `align: Align?` and
`arrowPadding: Number?`. Both file suppressions are gone. The FC, state
hierarchy and Menu helpers are unchanged. The anchor and two offset unions
remain widened in the shared parent.

**Verification.** Both Kotlin/JS compilations, development sync, the clean
production build, 227 generator tests and 21 verifier tests passed.
[Four new tests](../../buildSrc/src/test/kotlin/karakum/mui/BaseUiContextMenuPositionerTest.kt)
include 24 upstream contract mutations. All 11,220 runtime binding requests
matched the BUI-072 baseline after checkout path normalization. Resolutions
matched byte for byte. Clean generation reproduced all 1,389 candidate files.
The compact sorted JSON map of relative paths to SHA-256 hashes had SHA-256
`6ab5e05d4f7ea7879516fd9b3122cc4c146cc35771052f00dcc0e42af98147ee`.

A separate temporary Kotlin/JS consumer compiled FC and parent assignments,
all three state helpers, both offset forms, integer and fractional padding
and access to `positionMethod` under warnings-as-errors. Ten expected
diagnostics covered invalid writes, unsafe nullable reads and a callback
requiring a narrower state than the inherited Menu helper supplies.

**Chrome DevTools CLI** ran with `--headless=false`. Review flagged a possible
overlap of the submenu arrow with Archive. Hit testing confirmed the arrow
intercepted the left edge. The sample now positions the arrow at the resolved
edge and disables pointer events on it. The playground build, development
sync and browser checks passed after the fix. Final review found no issues.

- `#/baseui/context-menu` passed 5/5. A dispatched `contextmenu` event at (420, 461) opened a fixed bottom/start menu at (417, 456) with default
  placement and offsets. Hovering More actions opened the submenu 4 px
  beyond its trigger. Near the right edge the root aligned to end and the
  submenu switched from inline-end to inline-start. Hit testing reached
  Archive in both directions. Clicking Archive recorded the action and
  closed the menu. Escape also dismissed the menus.
- `#/baseui/menu` passed 11/11. Song flipped to top/start and Dawn opened
  at bottom/center.
- `#/all` mounted 69 distinct samples and passed 419/419 before and after
  repeating the placement checks. The lower-right case kept both menus
  inside the viewport. State-derived classes agreed with DOM attributes.
  The existing Slider warning and two form field issues remained.

Human review and commit remain pending. The next study covers Base UI Slider.

## BUI-074 — Slider value modes (2026-12-24)

Base revision `6cb3a28e` completed BUI-073. The maintainer authorized autonomous
Group 4 choices and local commits. Group 5 stays separate.

**Decision.** An unconstrained generic would accept non-numeric values. A public
FC with two directly accessible props specializations initially compiled but
review found that a missing range default would supply a number to an array
callback. Base UI 1.9.0 uses the controlled value when defined and otherwise
the initial default or scalar minimum. Explicit null masks the default.
Keep `Slider.Root: FC<SliderRootProps>` and the React DSL specialization
`Slider.Root<SliderSingleRootProps>` for a scalar. Use `Slider.RangeRoot` and
`Slider.createRangeRoot` for arrays, following the Select bridge. Validate the
effective array after the builder runs. A private bridge keeps the unchecked
range specialization out of public FC calls. Set a new React key if switching
modes, since an uncontrolled default is only read on mount. KDoc on both
helpers records that precondition.

The two change callbacks infer `Double` or `ReadonlyArray<Double>`; only
change details have an active index and cancellation. Both reason unions
come from the pinned constants. Raw state, large steps, thumb indexes and
ARIA callback parameters follow the same numeric policy. The common DOM
default is unavailable until a mode is chosen. The property-level exceptions
cover Kotlin's invariant mutable override and the checked replacement of
the deprecated common default. The React wrapper's HTML default is `Any?`
in [JetBrains/kotlin-wrappers](https://github.com/JetBrains/kotlin-wrappers/blob/aa1460401a303bbefee773be754d75c83c32abdc/kotlin-react-dom/src/jsMain/generated/react/dom/html/HTMLAttributes.kt).

**Verification.** The library and playground compiled. An independent consumer
compiled the FC, standalone scalar and range forms. Eight negative diagnostics
covered wrong values and defaults, a wrong callback, cancellation on commit,
the untyped DOM default and bypassing the range helper. Review confirmed the
initialization fix. The named lower-case track renderer avoids Base UI's
component-name heuristic on the individual route without wrapping user
callbacks or changing their identities.

The clean build matched all 1,390 files byte-for-byte (manifest SHA-256
`b6e039afe070ca08cd55bc069e95ccee84b093e76c61f72d455a91ec373a489e`).
All 230 generator and 21 verifier tests passed. The 11,220 runtime requests
and resolutions were unchanged after path normalization. In visible Chrome
via Chrome DevTools CLI, `#/baseui/slider` passed 3/3. Arrow keys moved the
scalar from 40 to 45 and the range from 20–70 to 20.5–69.5. A pointer
sequence on the track reported 80 with `track-press` on change and commit.
The keyboard test repeated on `#/all` with 69 distinct frames, 422/422 checks,
no callback-name warning and two existing form field issues.

## BUI-075 — Callback conversion (2026-12-25)

On `1de45854`, four callbacks still widened as a whole. A Base UI parser
now resolves individual parameter types and the return independently,
including nested callbacks, optional parameters and nullable return types.
Unsupported components of a signature retain their own source marker.
The MUI path stays separate. Mouse and keyboard events share the React
wrapper's `UIEvent<*, *>` parent. The internal Collapsible hook has no npm
runtime export, so the public Trigger supplies the browser check.
Inline event properties now preserve Menu's nullable highlight label and
Tabs' activation direction. Review prompted a separate one-line fixture.
Drawer's nullable snap point retains its number-or-string union marker.

Chrome DevTools CLI with `--headless=false` verified Menu 11/11, Context
Menu 5/5, Collapsible 11/11, Tabs 6/6 and Drawer 5/5. Keyboard navigation
reported DIV/Café, DIV/Email in the submenu and DIV/Open in Context Menu.
Enter opened Collapsible with a click and selecting Details reported right.
These interactions also passed on `#/all` with 69 distinct frames, 422/422
checks and no failed checks or new console errors.

The final clean build compiled both targets and reproduced all 1,390 files
(SHA-256 `7ba7d9d98fa6e1b54dacd08632e1007562a02f6e4929e4aa718e79977b26a40c`).
All 235 generator tests and 21 verifier tests passed. The 11,220 runtime
bindings were unchanged. The one-line multi-field regression passed review.
The final route run reproduced the same counts.

## BUI-076 — Utility projections (2026-12-25)

On `8a2020f2` the shared parent converter still restored omitted members.
A Base UI projection now resolves literal-key Omit and Pick, Partial,
nested applications, named source types and explicit replacements before
shared conversion. Existing validated projections take precedence. The
resolver needs a known object shape and unambiguous member types. It does
not try to enumerate the React DOM interface or TypeScript mapped keys.

The six public div parts that omit id use a DOM subtype with an error-level
override. Kotlin DOMAttributes already leaves onChange off div and span.
Props that replace children, input handlers or value keep the component
declarations. The new OTPFieldInputState is a read-only plain snapshot
with 12 fields. The input's character and filled flag describe a single
slot. Code passing that snapshot as OTPFieldRootState must now select the
correct state type. This breaks nominal Kotlin subtyping while preserving
the root's other properties, including integral length.

**Checks.** Six negative consumer diagnostics covered id assignments, a
root onChange assignment and mutation of the slot value and filled flag.
The clean build compiled both targets, matched 1,391 files (manifest SHA-256
`5c98c72bf2537e0842e3ebd731bf2fa6cb1c3b21a6677d6baf27419b7919887f`),
passed 243 generator and 21 verifier tests and retained 11,220 bindings.
Chrome DevTools CLI with `--headless=false` verified Slider 3/3, Autocomplete
12/12, Combobox 11/11, Select 9/9 and OTP Field 7/7.
Typing 12 filled two distinct slots with length six. Completing the code
set complete on all six. The two-slot test repeated on `#/all` with
69 distinct frames and 422/422 passes. Review also caught a generic name
colliding with a qualified member. The final tests preserve the member,
specialize ordinary array callbacks and defer nested generic binders.

## BUI-077 — Namespace and indexed references (2026-12-25)

Base revision `5a89b52d`. For type discovery,
the generator follows the public type re-exports and the existing explicit
dependencies. It reads balanced namespace members, flattens interfaces,
resolves forwarding chains, substitutes arguments and defaults, and diagnoses
collisions, cycles and unsupported signatures. NavigationMenuRoot.Value
expands to the argument or null. The dedicated AriaCombobox and Form
contracts remain in place. The inventory across 43 modules found 233
type namespace re-exports, all already present among selected files.
Independent review found a missing alias default and a namespace-local
default case. Both now have regression coverage.

The installed Menu and Submenu action refs use `RefObject<MenuRootActions>`.
Context Menu keeps its named alias. NumberField's role description is a
String. The Input, Toolbar and Field defaults and Input value resolve to
the same string, number or read-only string array as the indexed React
types. Both HTMLAttributes and InputHTMLAttributes in kotlin-wrappers
`aa1460401a` represent these unions as `Any?` with the alternatives documented.
The declarations now record those types directly.

Numeric offsets remain assignable, including existing integer literals.
The named callback arm `OffsetFunction` accepts immutable placement data and
returns fractional pixels. The raw offset properties still accept an
arbitrary value because Kotlin lacks a native union of a number and a
function. Narrowing anchor to Element would reject the public virtual
element, ref and supplier forms. Retain all arms at the shared parent,
including the inherited Context Menu properties. A cast or a family of
custom setters would move the trade-off to every call site.

**Verification.** Clean library and playground build, 253 generator tests,
21 verifier tests, 11,220 unchanged bindings. All 1,392 files matched
(SHA-256 `74a35c2ed3f0b5e621957cd3643982afe2fe4906509bb63f1aed226365b53888`).
In visible Chrome via Chrome DevTools CLI both action refs were populated.
Menu passed 11/11 and Context Menu 5/5. Submenu gaps measured 4 px with
256 and 220 px triggers. Toolbar passed 6/6, Field and Input 2/2 each.
Number Field mounted with `aria-roledescription="Quantity control"`.
The same geometry and actions passed on `#/all` with 69 frames and 422/422 checks.

## BUI-078 — Public export and reason inventory (2026-12-25)

Base revision `74c6cc8e`. An independent inventory compares the package map
and public entry points with discovery before generation. It follows both
index layers, including named internal sources that have a public value
export. The validated local stars retain their own checks. Missing targets,
unrecognized export forms, duplicate bindings and public parts with no
generated props now fail instead of silently disappearing. No internal
component, store or hook was added to the runtime surface.

An independent Node comparison against the installed runtime verified 43
public module subpaths, 47 imported values, 286 distinct namespace members
and 985 constants in 208 metadata objects. The ten Kotlin overloads of
Combobox.createItems share one JavaScript member. Public factories and
generic hooks were already bound. A separate pass over the public type
stars added or corrected 24 reason declarations, including six forwarding
type aliases. Shared event stubs still provide String reasons for compatibility.
Use the generated constants for comparison. Menu filter reasons now use
the hyphenated wire values from the internal reason table.

Chrome DevTools CLI with `--headless=false` verified Menu 12/12 and `#/all`
with 69 distinct frames and 423/423 checks. Typing c in Song reported
`input-change` and clearing it reported `clear-press` on both routes.

**Verification.** Independent review passed after covering nested public paths
and sharing tokenized re-export parsing with metadata discovery. Clean build,
library and playground compilation, 264 generator tests, 21 verifier tests and
11,220 runtime bindings passed. All 1,392 generated files matched byte-for-byte
(SHA-256 `3b59f3b0df57722b3658c16239cb1083820c5d36f10d5ead7341c5537edf989c`).

## BUI-079 — Checked overrides and Group 4 completion (2026-12-25)

Base revision `65615478`. File-wide suppressions hid missing overrides in
both direct exports and namespace parts. The generator now checks the
declared parents when marking overrides, including state interfaces in the
same file as props. ARIA overrides inherit the wrapper's JavaScript names.
Of 238 changed generated files, 183 only lose the file annotation and
55 also change declarations. No Base UI file suppresses
`VIRTUAL_MEMBER_HIDDEN` or applies an override suppression file-wide.

Each of the 20 intrinsic tag interfaces has one React DOM parent. A trial
shared parent created two inheritance paths for specialized tags. Even after
a full non-incremental rebuild, Chrome failed on Accordion. The linked code
contained 55 broken className writes across 27 receivers. Direct declarations
on the tag interfaces fixed this. A regression test covers the Button parent
and setters. Independent re-review found no remaining issue and confirmed
the direct assignments in the compiled JavaScript.

BaseUIComponentProps omits the React defaults. Access to inherited
`defaultValue` and `defaultChecked` is now a compile error unless the part
declares a replacement. The specialized Slider props still provide typed
defaults. Local exceptions on the replacement properties cover the inherited
deprecation and Kotlin mutable property invariance. An isolated compiler
probe without the suppressions reproduced exactly the 63 type mismatches
(40 for className and style, 23 for component and positioning properties).
An external consumer compiled both Slider modes. Nine invalid assignments
failed as expected, including both Button defaults and an unspecialized
Slider default.

**Verification.** A clean library and playground build matched the normal
generation for all 1,392 files (manifest SHA-256
`907b0dc9cee339bf82d81e935c9d2b56ce1c7b0e851b7f824e5dbf0495c96061`).
All 268 generator tests and 21 verifier tests passed. The 11,220 runtime
bindings were unchanged. The installed package comparison again covered
43 module paths, 47 imports, 286 namespace members and 985 constants.

Chrome DevTools CLI with `--headless=false` mounted all 41 Base UI samples
individually and then 69 distinct frames on `#/all`. The settled DOM and
console agreed on 423/423 passing checks. On both individual and combined
routes Checkbox and Switch toggled, Fieldset disabled its group, Number Field
incremented from 5 to 6 and Accordion collapsed its first item. The combined
route also verified Slider keyboard and pointer updates, OTP slot values,
the two 4 px submenu gaps, Menu filter reasons, ARIA value text on Slider,
Meter and Progress and the Quantity control role description on Number Field.

No JavaScript error or render callback warning appeared on the final run.
Chrome still reported existing form fields without an id or name. The
upstream heuristic inspects the JavaScript function name. Keep the named
lower-case Slider renderer from BUI-074 and preserve user callback identity.
The Gradle browser tasks were skipped. Browser evidence comes from Chrome.

This completes the [Group 4 checklist](../plans/base-ui.md#group-4--last--design-uncertain-work)
for 1.9.0. Mixed unions and independent React children retain the limits
documented in the plan. The legacy dependency and its consumers remain
unchanged pending [Group 5](../plans/base-ui.md#group-5--final--retirement-remove-the-old-target-after-its-consumers-move).

## BUI-080 — Group 5 scope (2026-12-25)

Starting at `bfaf2ddd`, the maintainer approved local integration of consumer
changes only. The [Group 5 plan](../plans/base-ui.md#group-5a--decouple-material-and-migrate-playground-consumers)
separates decoupling, upstream adoption and retirement. No changes to the
kotlin-wrappers checkout are included. In the fresh integration tree 13 tests
initially ran against an incomplete npm installation. Rerunning after
`kotlinNpmInstall` completed passed all 268 tests. No source change was needed.

## BUI-081 — Material Snackbar (2026-12-25)

At `cd527e6a` a global type mapping imported the legacy ClickAwayListenerProps
in Material Snackbar. Material 9.6.0 imports its own listener. Removing the
global override lets the existing Props rule resolve the local type in both
packages. The generated diff removes only the incorrect Material import.
Pass `mui.material.ClickAwayListenerProps` when constructing the slot explicitly.

Independent review found no issues. Both builds passed, including 269 generator
and 21 verifier tests. All 11,220 bindings were unchanged. The clean build
matched 1,392 files (SHA-256
`c0b0f71cd71afe447ce39a758eee3eb99534861d4ccf50f004bb6702ffa6bec4`).
In visible Chrome via Chrome DevTools CLI the message stayed open on inside
click. An outside click called the slot once and closed with `clickaway`.
Escape closed with `escapeKeyDown` without another slot call. The standalone
listener counted outside clicks only. Snackbar passed 2/2, runtime imports 3/3
and the repeated interactions on `#/all` passed with 70 frames and 425/425 checks.

## BUI-082 — Material Orientation (2026-12-25)

Based on `d0537f84`. Generate the union declared by Material Stepper instead of
aliasing the frozen Base type. Material callers keep `mui.material.Orientation`
and both literal names. Callers explicitly passing the old Base type must use
the Material type. Independent review prompted a regression test against the
actual generated files, then confirmed the fix.

Both modules compiled, 270 generator tests passed, runtime bindings were unchanged
and a clean build reproduced all 1,392 files. Visible Chrome verified both
Collapse orientation classes, enter and exit on `#/material/transition-props`
(7/7) and `#/all` (70 samples, 425/425).

## BUI-083 — Material Popper (2026-12-25)

Based on `59883a23`. Project the default div props from Material's
`BasePopper.types.d.ts` with the public `direction` omission. Retain the FC,
node children and direct anchor and container assignments. Use Material's
slot factories and a typed render callback. The read-only slot state follows
the inner PopperTooltip at runtime, including direction and transition props.
Independent review confirmed two retained limits for compatibility. Public
`container` accepts a DOM element only and `popperOptions` takes full Options.
The slot state can receive partial options. The anchor union remains broad.

The isolated compiler rejected public direction, string placement, incompatible
refs and render arguments, and writes to slot state. Both modules compiled,
273 generator tests passed and clean generation reproduced 1,393 files.
Chrome caught a shadowed CheckList assignment and a check against an unpopulated
Popper.js field. After the fixes and review, visible Chrome showed the custom
root below its anchor. Closing, reopening and changing portal mode verified
refs, `state.options.strategy`, slot titles, parent and actual placement on
`#/material/popper` (6/6) and `#/all` (71 samples, 431/431).

## BUI-084 — Material Autocomplete (2026-12-25)

Based on `f50fcab1`. Keep the public FC and `AutocompleteProps<Value>` receiver.
Use Material's installed hook interfaces and reason unions instead of inheriting
the legacy hook or exporting another runtime hook. Import the Material reason,
blur, filter and change types in explicitly typed code. The multiple flag is
Boolean, the extra tag count is Int and render item props are callable.
The mapper uses primitive factories. In free-solo mode callers must reserve
strings for user input. Option callbacks still assume original options, so
use string-compatible labels and keys when accepting free text.

A single receiver cannot infer conditional selection shapes. Value, defaultValue
and change payloads remain broad, as does the render selection. Independent
review caught a comparator that assumed the selected value was an option.
It now accepts `Any?`, including mapped IDs and free text. Existing custom
comparators accessing option members must narrow this argument. Review
confirmed the fix. A sample state update on highlight cleared keyboard focus
before Enter and was removed.

Both modules compiled. All 274 generator tests passed and clean generation
matched 1,394 files. A separate negative consumer produced the expected
diagnostics for ten invalid assignments across all four Material changes.
In visible Chrome on `#/material/autocomplete` and `#/all`, typing ba showed
bar and baz. ArrowDown and Enter selected bar. Filtering cities by R showed
only Riga. The custom comparator and render callback kept Oslo (101), added
Riga (202) and removed its chip. Change details reported Riga for both
selectOption and removeOption. The aggregate stayed at 71 samples, 431/431.

## BUI-085 — Slider styling (2026-12-25)

Based on `bde46a5f`. Move the example from `#/base/slider-styling` to
`#/baseui/slider-styling`. Use the single-value root and the public Slider parts
and dragging attribute. Restore keyboard controls and show the latest change
and commit reasons. Independent review corrected the category to Showcase.
The runtime hooks and their fixture stay in the legacy group.

Playground compilation and bundle sync passed. Visible Chrome screenshots and
DOM checks on the new route and `#/all` confirmed a 36 px control, 4 px rail,
hidden indicator and centered thumb. The thumb changed from 36 to 24 px on
hover, stayed at 24 px during a drag outside the control and returned to 36 px
on release. ArrowRight committed 51, dragging committed 0 and End and Home
committed 100 and 0 with both edges inside the root. The accessible name
was Styled slider. All 71 samples mounted with 431/431 checks.

## BUI-086 — Group 5A acceptance (2026-12-25)

Starting at `bfaf2ddd`, the coordinator integrated Snackbar (`d0537f84`),
Orientation (`59883a23`), Popper (`f50fcab1`), Autocomplete (`bde46a5f`) and
Slider styling (`7be06bf3`). Separate worktrees supplied the Popper,
Autocomplete and playground drafts. Each change received independent review.
The new regression test runs the actual generator against installed Material
typings when available and checks the emitted package for legacy references.

### Consumer audit

- All four cross-package Material references are gone. Across the generated
  tree only `mui/base` references `mui.base` or `@mui/base`. The 116 frozen
  Base files, 756 Base UI files, dependency versions and lockfiles are unchanged.
- Preserve `Package.base`, its npm dependency, legacy import handling and
  runtime checks. The generator retains historical TypeMap, Modal, Button,
  Badge, Slider and Popper fallbacks, plus the MenuContextType comment.
  None creates a nonlegacy dependency with the pinned typings. Revisit these
  mappings in 5C. The playground keeps legacy metadata in the registry.
- The inspected kotlin-wrappers checkout still has the four old Material
  references and an explicit Material module dependency on `kotlin-mui-base`.
  Its handwritten Material sources had no legacy imports. No declarations
  were transferred. Module mapping and downstream compatibility belong to 5B.

### Legacy runtime coverage

The following 12 hooks have related behavior in existing Base UI samples.
Those samples cannot verify the legacy named exports.

| Legacy hooks | Base UI playground route |
| --- | --- |
| `useButton`, `useInput` | `#/baseui/button`, `#/baseui/input` |
| `useMenu`, `useMenuButton`, `useMenuItem` | `#/baseui/menu` |
| `useOption`, `useSelect` | `#/baseui/select` |
| `useSlider` | `#/baseui/slider`, `#/baseui/slider-styling` |
| `useSwitch` | `#/baseui/switch` |
| `useTab`, `useTabPanel`, `useTabsList` | `#/baseui/tabs` |

`useBadge` has no equivalent display-value check. For `useSnackbar`, Toast
covers notifications and manual dismissal with its timer disabled. Material
Snackbar covers Escape and click-away. Neither demonstrates the legacy
timer and pause behavior. Collapsible covers starting and ending styles
related to `CssTransition`. There is no equivalent keyframe check for
`CssAnimation`. Keep `RuntimeHooksSample` and `TransitionFixture` until an
explicit decision on those checks in 5C.

### Final checks

The last review expanded the regression test to include styles and transitions
(`d87c147f`).
It also identified an exit-animation race in the Snackbar example. Chrome
reproduced an immediate second dismissal after reopening within 30 ms.
The corrected example (`d21f8e00`) stops the opening click from reaching the previous
listener and ignores exit clicks. The same timing now keeps the new message
open and preserves the Escape reason during exit. Both fixes passed re-review.

The formatted and clean builds compiled the library and playground and
reproduced 1,394 files (SHA-256
`628acfeb948439a90331fa9f87e85f7ea3faf54b1b27d8598dcf9f90816e90dd`).
All 275 generator and 21 verifier tests passed. All 11,220 runtime bindings
matched the baseline after accounting for checkout paths. The linked
playground contained no `throwIrLinkageError` calls. The existing Gradle
deprecation and Vite directive and chunk-size warnings remain.

Gradle skipped browser tasks. Chrome DevTools CLI with `--headless=false`
verified the routes above and their interactions in the aggregate. The legacy
route and `#/all` both loaded all 14 hooks, displayed badge value 7 and
mounted both transitions. The registry and DOM agreed on 71 distinct samples,
including 42 Base UI samples. The console and summary agreed on 431/431
checks with zero failures. Chrome still reported the existing form-field
ID or name issue. No JavaScript exception appeared in the accepted runs.

[Group 5B](../plans/base-ui.md#group-5b--upstream-adoption) starts with a
proposal for upstream review. Group 5A grants no authority to transfer,
publish or retire either target.
