# Base UI (`@base-ui/react`) target — status and known gaps

Current status and handoff for the `@base-ui/react` generator target, the successor of the frozen
`@mui/base`. This is the canonical migration backlog. The original plan and review were removed in
`9577387c`; use the generator, emitted Kotlin, and pinned upstream `.d.ts` as implementation evidence.

## Resume here

**All 43 runtime modules** of `@base-ui/react` 1.9.0 have generated imports and
41 registered samples. Radio and Toggle each share a sample with their group.
[BUI-044](../history/base-ui.md#bui-044--mergeprops-2026-12-16) completes module
integration. Group 4 still has open type gaps, including utility types and
indexed access in component props.

1. **[ContextMenu.Positioner](#context-menu-positioner-api-study)** (Group 4, gaps 19 and 12)
   is ready for human review and commit. [BUI-073](../history/base-ui.md#bui-073--context-menu-positioner-api-2026-12-24)
   implements variant B on top of `4b9fa48b`.
2. **Next study — Base UI Slider** (gaps 4 and 14). Compare Kotlin API options
   for scalar and range values and both change callbacks against the pinned
   declarations and recent kotlin-wrappers practice. Follow the
   [agreed sequence](#agreed-sequence-for-the-remaining-work).
3. Keep `@mui/base` until the [Group 5 consumers](#group-5--final--retirement-remove-the-old-target-after-its-consumers-move)
   have migrated and passed verification.

Follow the [execution protocol](#approved-execution-protocol) and append results to the
[acceptance log](../history/base-ui.md).

### Committed milestones

- **Completed:** group 1 (Fieldset, Switch, Checkbox, diagnostics) is committed in `32dc8f4a`
  (2026-10-01). The human commit checkpoint has passed.
- **Completed prerequisite:** implemented **direct component exports (gap 21)** and integrated all
  five modules in the first direct-export batch (`separator`, `button`, `csp-provider`, `checkbox-group`, and `menubar`).
  Resolved **simple named aliases/unions (gap 5 follow-up and gap 8)**, completely eliminating `mui.system.Union`
  from `package baseui` and strongly typing per-part unions (`MenuRootOrientation`) and inline unions (`SliderRootThumbCollisionBehavior`, `MenuPopupInstant`, etc.).
  Resolved **concrete cross-module references (the bounded part of gap 6)** by mapping `$namespace.${part.alias}.$member`
  to part declaration targets across all parsed modules in `buildBaseUiAliases`.
- **Completed since the previous handoff:** typed formatting callbacks (gap 17), `meter`, and
  `progress` are integrated, compiled, browser-verified, and independently reviewed with zero
  findings.
- **Committed in `b87171e9`:** `scroll-area` exposes all six parts, the four `typeof DEFAULT_*` types, and both
  forms of `overflowEdgeThreshold`. See the [BUI-017 record](../history/base-ui.md#bui-017--scrollarea-2026-11-30).
- **Committed in `d3c0fd41`:** the `otp-field` module exposes `Root`, `Input`, and the shared `Separator`.
  See the [OTPField record](../history/base-ui.md#bui-018--otpfield-2026-11-30).
- **Committed in `5af320f2`:** `radio` exposes `Radio.Root` and `Radio.Indicator`, and `radio-group`
  exposes the direct `RadioGroup`. Both props keep their `Value` parameter through `value` and
  `onValueChange`. See the [Radio record](../history/base-ui.md#bui-019--radio-and-radiogroup-2026-11-30).
- **Committed in `621ec2e9`:** `toggle` and `toggle-group` export `Toggle` and `ToggleGroup` directly.
  Both props keep `Value`, unbounded in Kotlin. The upstream `string` bound is recorded in the components'
  KDoc, and the group's arrays are `ReadonlyArray<Value>`. See the [Toggle record](../history/base-ui.md#bui-020--toggle-and-togglegroup-2026-11-30).
- **Committed in `bf836285`:** simple function exports close gap 21. `direction-provider` and
  `unstable-use-media-query` bring the allow-list to **29 of 43 runtime modules** and complete the
  20 planned Group 2 module integrations. See the [acceptance record](../history/base-ui.md#bui-021--directionprovider-and-usemediaquery-2026-12-01).
- **Committed in `e7449aed`:** required Base UI properties with an explicit `T | undefined` union now expose
  nullable Kotlin values (gap 3). See the [acceptance record](../history/base-ui.md#bui-022--required-properties-with-undefined-2026-12-01).
- **Committed in `8f6b9ba4`:** Menu item click handlers and ARIA value text retain their types (gap 10).
  See the [acceptance record](../history/base-ui.md#bui-023--menu-click-events-and-aria-value-text-2026-12-01).
- **Committed in `cf2c584d`:** the two Slider thumb ARIA callbacks and the Menu filter each have one nullable function
  wrapper (gap 18). See the [acceptance record](../history/base-ui.md#bui-024--slider-thumb-callback-nullability-2026-12-01).
- **Committed in `ff66719e`:** BUI-025 completed Group 2. The 29 subpaths enabled at that point expose 103 Kotlin objects with 495 string
  constants for data attributes and CSS variables. See the [acceptance record](../history/base-ui.md#bui-025--data-attribute-and-css-variable-constants-2026-12-01).
- **Committed in `2bd44dfd`:** Group 3 started with `dialog` (BUI-026). All nine component parts
  and the root actions ref are available.
  [Dialog acceptance record](../history/base-ui.md#bui-026--dialog-2026-12-01).
- **Committed in `dbaca9f7`:** BUI-027 adds `alert-dialog`, the second Group 3 module.
  [AlertDialog acceptance record](../history/base-ui.md#bui-027--alertdialog-2026-12-01).
- **Committed in `d5eba036`:** BUI-028 adds `drawer` with all 15 public parts and a controlled,
  browser-verified sample; independent review is complete. Group 3 then had three of eight integrations complete.
  [Drawer acceptance record](../history/base-ui.md#bui-028--drawer-2026-12-12).
- **Committed in `e84f4708`:** BUI-029 adds `popover` with all 11 public parts, typed root actions and a
  controlled, browser-verified sample. Independent review is complete.
  [Popover acceptance record](../history/base-ui.md#bui-029--popover-2026-12-12).
- **Committed:** BUI-030 integrates the remaining four Group 3 modules in separate component commits.
  The work is compiled, clean-generated, browser-verified, and independently reviewed. See the
  [BUI-030 acceptance record](../history/base-ui.md#bui-030--tooltip-preview-card-context-menu-navigation-menu-2026-12-12).
- **Committed in `55d67e63`:** [BUI-034](../history/base-ui.md#bui-034--select-2026-12-16)
  integrates all 19 Select parts and both typed selection modes.
- **Committed in `c6cf4f8f`:** [BUI-036](../history/base-ui.md#bui-036--combobox-2026-12-16)
  integrates all 26 Combobox parts, two hooks and the projected collection factory.
- **Committed in `ad31e617`:** [BUI-038](../history/base-ui.md#bui-038--autocomplete-2026-12-16)
  integrates 21 Autocomplete components and two hooks with flat and grouped suggestions.
- **Committed in `9c9457d6`:** [BUI-040](../history/base-ui.md#bui-040--form-2026-12-16)
  integrates the named Form component, typed submission and validation shared with Field.
- **Committed in `7163a476`:** [BUI-042](../history/base-ui.md#bui-042--userender-2026-12-16)
  integrates useRender with typed state, refs and conditional rendering.
- **Committed in `764c9a07`:** [BUI-044](../history/base-ui.md#bui-044--mergeprops-2026-12-16)
  completes module integration with the four merge-props functions.
- **Committed in `64660dba`:** [Menu (BUI-046)](../history/base-ui.md#bui-046--menu-payload-api-2026-12-16)
  and [Tooltip (BUI-048)](../history/base-ui.md#bui-048--tooltip-payload-api-2026-12-22)
  expose distinct handles and share the payload callback types.
- **Committed in `8302745e`:** [Preview Card (BUI-051)](../history/base-ui.md#bui-051--preview-card-payload-api-2026-12-22)
  uses the same callback types and its own handle for detached links.
- **Committed in `d852c1c8`:** [Popover (BUI-053)](../history/base-ui.md#bui-053--popover-payload-api-2026-12-22)
  adds typed handles and payload children and stabilizes popup positioning in the playground.
- **Committed in `d12ce059`** — [Dialog](../history/base-ui.md#bui-055--dialog-payload-api-2026-12-22),
  [AlertDialog](../history/base-ui.md#bui-056--alertdialog-payload-api-2026-12-22) and
  [Drawer](../history/base-ui.md#bui-057--drawer-payload-api-2026-12-22)
  complete the seven `Handle` / `createHandle` pairs.
- **Committed in `7e28cb6b`** — [Menu filtering (BUI-059)](../history/base-ui.md#bui-059--menu-filter-api-2026-12-22)
  completes the 28 public Menu values and shares filter declarations with Autocomplete and Combobox.
- **Committed in `acfb7545`** — [Accordion (BUI-061)](../history/base-ui.md#bui-061--accordion-value-api-2026-12-22)
  preserves value arrays, corrects Item and Panel inheritance and types all five states.
- **Committed in `b1a26ef3`** — [Toast (BUI-063)](../history/base-ui.md#bui-063--toast-data-and-promise-api-2026-12-23)
  preserves custom data and promise results and projects the add, update and positioning options.
- **Committed in `b52450d5`** — [Field validity (BUI-065)](../history/base-ui.md#bui-065--field-validity-api-2026-12-23)
  separates the data and render state and types the validation flags in Field and Form.
- **Committed in `d97ab3dd`** — [Collapsible (BUI-067)](../history/base-ui.md#bui-067--collapsible-state-api-2026-12-23)
  projects the three read-only Root properties and preserves separate Trigger and Panel states.
- **Committed in `e5834fb4`** — [Tooltip.Positioner (BUI-069)](../history/base-ui.md#bui-069--tooltip-positioner-api-2026-12-23)
  preserves both parents and declares `override var side: Side?` without file-level override suppressions.
- **Committed in `4b9fa48b`** — [Menu.Positioner (BUI-071)](../history/base-ui.md#bui-071--menu-positioner-api-2026-12-23)
  overrides `side` and `align` and preserves the Context Menu declarations.

### Module coverage

**Target version:** `base-ui-react.version=1.9.0`. Updated from `1.8.0` on 2026-11-24, supporting Menu
filtering components (`FilterProvider`, `Input`, `List`, `Clear`, `Empty`) via `filter-dropdown` integration in `BASE_UI_EXTRA_FILES`,
with generator adaptations and browser verification recorded below. The version remains pinned because Base UI
has changed declaration shapes across 1.x.

**Where this stands:** all 43 runtime modules are in `BASE_UI_MODULES` in `Generator.kt`: `menu`, `slider`,
`field`, `fieldset`, `switch`, `checkbox`, `accordion`, `number-field`, `toast`, `separator`, `button`,
`csp-provider`, `checkbox-group`, `menubar`, `avatar`, `tabs`, `collapsible`, `input`, `toolbar`,
`meter`, `progress`, `scroll-area`, `otp-field`, `radio`, `radio-group`, `toggle`, `toggle-group`,
`direction-provider`, `unstable-use-media-query`, `dialog`, `alert-dialog`, `drawer`, `popover`, `tooltip`,
`preview-card`, `context-menu`, `navigation-menu`, `select`, `combobox`, `autocomplete`, `form`, `use-render`
and `merge-props`.
All have generated declarations, public runtime exports, and samples under
`playground/src/jsMain/kotlin/playground/samples/baseui/`, registered in
`playground/src/jsMain/kotlin/playground/shell/Registry.kt`. Inclusion does **not** mean full
API or type coverage. See the [open gaps](#open-gaps-in-the-generated-output).

**Execution order:** Groups 1–3 are complete. All six Group 4 modules are integrated.
See [the ordered backlog](#execution-order-by-predictability) for remaining work.

The pinned package has **43 public runtime modules**, plus the type-only `types` subpath. The earlier
"44 modules" count included `types`; it was not a count of 44 component/runtime modules. Shared
declarations pulled in through `BASE_UI_EXTRA_FILES` and `Menu.Separator` do not count as independently
enabled modules.

| Module                     | Generated runtime API                                                                      | Playground sample                                                                                                     | Route                         |
|----------------------------|--------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------------------------------------------|-------------------------------|
| `menu`                     | 25 components, `Handle`, `createHandle` and `useFilter`                                       | [MenuSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/MenuSample.kt)                           | `#/baseui/menu`               |
| `slider`                   | 7 components                                                                               | [SliderSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/SliderSample.kt)                       | `#/baseui/slider`             |
| `field`                    | 7 components                                                                               | [FieldSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/FieldSample.kt)                         | `#/baseui/field`              |
| `fieldset`                 | 2 components: Root / Legend                                                                | [FieldsetSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/FieldsetSample.kt)                   | `#/baseui/fieldset`           |
| `switch`                   | 2 components: Root / Thumb                                                                 | [SwitchSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/SwitchSample.kt)                       | `#/baseui/switch`             |
| `checkbox`                 | 2 components: Root / Indicator                                                             | [CheckboxSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/CheckboxSample.kt)                   | `#/baseui/checkbox`           |
| `accordion`                | 5 components                                                                               | [AccordionSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/AccordionSample.kt)                 | `#/baseui/accordion`          |
| `number-field`             | 7 components                                                                               | [NumberFieldSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/NumberFieldSample.kt)             | `#/baseui/number-field`       |
| `toast`                    | 11 components + `createToastManager` / `useToastManager`                                   | [ToastSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/ToastSample.kt)                         | `#/baseui/toast`              |
| `separator`                | Direct component `Separator`                                                               | [SeparatorSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/SeparatorSample.kt)                 | `#/baseui/separator`          |
| `button`                   | Direct component `Button`                                                                  | [ButtonSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/ButtonSample.kt)                       | `#/baseui/button`             |
| `csp-provider`             | Direct component `CSPProvider`                                                             | [CSPProviderSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/CSPProviderSample.kt)             | `#/baseui/csp-provider`       |
| `checkbox-group`           | Direct component `CheckboxGroup`                                                           | [CheckboxGroupSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/CheckboxGroupSample.kt)         | `#/baseui/checkbox-group`     |
| `menubar`                  | Direct component `Menubar`                                                                 | [MenubarSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/MenubarSample.kt)                     | `#/baseui/menubar`            |
| `avatar`                   | 3 components                                                                               | [AvatarSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/AvatarSample.kt)                       | `#/baseui/avatar`             |
| `tabs`                     | 5 components                                                                               | [TabsSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/TabsSample.kt)                           | `#/baseui/tabs`               |
| `collapsible`              | 3 components                                                                               | [CollapsibleSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/CollapsibleSample.kt)             | `#/baseui/collapsible`        |
| `input`                    | Direct component `Input`                                                                   | [InputSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/InputSample.kt)                         | `#/baseui/input`              |
| `toolbar`                  | 6 components                                                                               | [ToolbarSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/ToolbarSample.kt)                     | `#/baseui/toolbar`            |
| `meter`                    | 5 components                                                                               | [MeterSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/MeterSample.kt)                         | `#/baseui/meter`              |
| `progress`                 | 5 components                                                                               | [ProgressSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/ProgressSample.kt)                   | `#/baseui/progress`           |
| `scroll-area`              | 6 components                                                                               | [ScrollAreaSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/ScrollAreaSample.kt)               | `#/baseui/scroll-area`        |
| `otp-field`                | 3 components including shared `Separator`                                                  | [OTPFieldSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/OTPFieldSample.kt)                   | `#/baseui/otp-field`          |
| `radio`                    | 2 components: Root / Indicator                                                             | [RadioGroupSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/RadioGroupSample.kt)               | `#/baseui/radio-group`        |
| `radio-group`              | Direct component `RadioGroup`                                                              | [RadioGroupSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/RadioGroupSample.kt)               | `#/baseui/radio-group`        |
| `toggle`                   | Direct component `Toggle`                                                                  | [ToggleGroupSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/ToggleGroupSample.kt)             | `#/baseui/toggle-group`       |
| `toggle-group`             | Direct component `ToggleGroup`                                                             | [ToggleGroupSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/ToggleGroupSample.kt)             | `#/baseui/toggle-group`       |
| `direction-provider`       | Direct `DirectionProvider` and `useDirection()`                                            | [DirectionProviderSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/DirectionProviderSample.kt) | `#/baseui/direction-provider` |
| `unstable-use-media-query` | Direct `useMediaQuery(query, options)`                                                     | [UseMediaQuerySample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/UseMediaQuerySample.kt)         | `#/baseui/use-media-query`    |
| `dialog`                   | 9 components, typed actions, `Handle`, `createHandle` and payload children                 | [DialogSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/DialogSample.kt)                       | `#/baseui/dialog`             |
| `alert-dialog`             | Root, Trigger, 7 shared Dialog parts, `Handle`, `createHandle` and payload children        | [AlertDialogSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/AlertDialogSample.kt)             | `#/baseui/alert-dialog`       |
| `drawer`                   | 15 components, typed actions, swipe direction, `Handle`, `createHandle` and payload children | [DrawerSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/DrawerSample.kt)                       | `#/baseui/drawer`             |
| `popover`                  | 11 components, typed actions, `Handle`, `createHandle` and payload children                | [PopoverSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/PopoverSample.kt)                     | `#/baseui/popover`            |
| `tooltip`                  | 8 components, typed actions, `Handle`, `createHandle` and payload children                 | [TooltipSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/TooltipSample.kt)                     | `#/baseui/tooltip`            |
| `preview-card`             | 8 components, typed actions, `Handle`, `createHandle` and payload children                 | [PreviewCardSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/PreviewCardSample.kt)             | `#/baseui/preview-card`       |
| `context-menu`             | 19 components and typed change reason, with flattened Menu props                           | [ContextMenuSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/ContextMenuSample.kt)             | `#/baseui/context-menu`       |
| `navigation-menu`          | 13 components, generic root value and typed change reason                                  | [NavigationMenuSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/NavigationMenuSample.kt)       | `#/baseui/navigation-menu`    |
| `select`                   | 19 components, public root FC and typed single and multiple selection                      | [SelectSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/SelectSample.kt)                       | `#/baseui/select`             |
| `combobox`                 | 26 components, `createItems`, `useFilter`, `useFilteredItems`                              | [ComboboxSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/ComboboxSample.kt)                   | `#/baseui/combobox`           |
| `autocomplete`             | 21 components, `useFilter`, `useFilteredItems`                                             | [BaseAutocompleteSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/BaseAutocompleteSample.kt)   | `#/baseui/base-autocomplete`  |
| `form`                     | Direct `Form` with typed submission, validation, external errors and actions               | [FormSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/FormSample.kt)                           | `#/baseui/form`               |
| `use-render`               | `useRender` with typed state, refs, element and callback overrides, and conditional output | [UseRenderSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/UseRenderSample.kt)                 | `#/baseui/use-render`         |
| `merge-props`              | `mergeProps`, `mergePropsN`, `mergeClassNames` and `makeEventPreventable`                  | [MergePropsSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/MergePropsSample.kt)               | `#/baseui/merge-props`        |

Browser observations in "Done" are records from the implementation work. The 2026-10-01 toolchain
update also has a separate browser smoke-test record below, including NumberField and Toast.
Verify predictions against emitted Kotlin: `field` disproved earlier predictions, and `accordion`
fixed the multi-parent utility-type rejection before `toast` arrived.

**Build verification on 2026-10-01:**

- `./gradlew :mui-kotlin:compileKotlinJs :playground:compileKotlinJs` — successful, no compilation errors.
- `./gradlew :mui-kotlin:clean build` — successful, including the playground production bundle.
- `git diff --exit-code -- mui-kotlin/src/jsMain/kotlin` after the clean build — empty diff.
  The formatter used IntelliJ IDEA `IU-262.10968.63` for 740 generated Kotlin files.
- Gradle browser test tasks were skipped; interactive browser checks are recorded separately below.

**Browser verification on 2026-10-01 after the toolchain update:**

- Chrome DevTools against the rebuilt playground on Kotlin `2.4.20`, wrappers `2026.9.3`,
  KFC `19.16.0`, Seskar `4.66.0`, React/React DOM `19.3.0`, and Vite `8.3.1`.
- Menu: open, toggle Shuffle, close with Escape. Slider: keyboard change `40` → `45`, with change
  and commit reasons. Field: reject `demo@invalid.com`, accept `demo@example.com`, imperative validation.
- Accordion: switch to the second panel. NumberField: increment `5` → `6`. Toast: create and dismiss
  a visible notification while the rest of the page remains mounted.
- The Toast check exposed an existing sample error: `Toast.Positioner` was nested inside `Toast.Root`
  without its required `toast` prop, throwing on the first notification. The global stacked-toast
  sample now uses `Toast.Root > Toast.Content` directly; anchored positioners are not exercised here.
- Also checked MUI autocomplete selection, DatePicker date selection, and Tree View expansion.
- No JavaScript runtime exceptions after the Toast fix. Remaining diagnostics: duplicate Emotion
  instances, the documented Kotlin `render` callback-name warning, and a missing `favicon.ico` (404).

## Done

### Group 1 — predictable additions (2026-10-01)

- Added `fieldset`, `switch`, and `checkbox` through the existing allow-list/conversion path: 15 new
  generated files, with public namespace values, props/state, typed callbacks, and state helpers.
  All six parts are mounted in playground samples. No new converter exceptions or widening.
- Fieldset: automatic div-based Legend/ARIA linkage, nested disabled inheritance (even with the
  nested Root's own `disabled=false`), native controls, retained edits, Tab order, visible keyboard
  focus, and forwarded children/refs verified. Custom refs resolve to `FIELDSET` / `DIV`.
- Switch: controlled/uncontrolled state, native Field label clicks, Space, disabled/read-only,
  Field state/helper readback, `none` change reason, typed input ref, and both form value arms verified.
  A sample-local state/DSL prop name collision caused a render loop; renamed the state variables,
  rebuilt, and repeated the browser checks successfully.
- Checkbox: checked/unchecked/mixed state (`aria-checked="mixed"` and native `indeterminate`), label/
  description association, Space, Field disabled precedence, restored interaction, indicator
  rendering, and imperative focus ref verified. CheckboxGroup scenarios remain group 2 work.
- `unusedBaseUiStubs` now checks all hand-written stub declarations, excluding comments/literals and
  their own declaration names while retaining references from other stubs. Current unused stub:
  `FloatingPortalProps`, reported once. Supported Toast methods no longer log as omitted; real Menu
  `Handle` / `createHandle` omissions still do. Four focused tests cover these diagnostics.
- NumberField increment/decrement and Toast create/component-close flows rechecked on the same
  rebuilt page. Existing samples remain mounted. Screenshots inspected for all three new samples;
  their content also fits the actual narrow browser viewport (500 CSS pixels).

Verification: both Kotlin/JS modules compile with zero errors; `:buildSrc:test` passes all 15 tests;
all 21 runtime-export tests pass; clean `build` includes the production bundle. All **759** generated
filenames/content hashes reproduce exactly (SHA-256 aggregate
`a1509d3ad0368ff423566dc15113c9ed0564e6eec9fd31191969bd09e88e1e22`); all 744 pre-existing generated
files are unchanged. No runtime exceptions after the Switch sample fix; the known Kotlin render-name
warning and favicon 404 remain. Independent combined review: zero findings; coordinator acceptance
complete. The subsequent human commit `32dc8f4a` passed the checkpoint; details are recorded in the work log.

This closes **module integration**, not the shared `Omit`, reason-alias, polymorphic-ref/FC, and
element-prop union limitations. Switch/Checkbox change callbacks themselves are typed; the event
details still use the shared `reason: String` convention. Full type fidelity remains in the backlog.

### Base UI 1.6 → 1.8 update (2026-10-01)

- Updated all four npm workspaces and the root installation to `@base-ui/react@1.8.0`, with
  `@base-ui/utils@0.4.0`. Used `kotlinUpgradePackageLock --rerun-tasks` to avoid stale workspace
  package declarations. The checked-in Kotlin npm lock matches the installed lock byte-for-byte.
  MUI, Kotlin tooling, Emotion, and date-fns pins are unchanged; no modules were added to the allow-list.
- Switched the selected positioning dependency from `utils/useAnchorPositioning.d.ts` to
  `internals/useAnchorPositioning.d.ts`. `MenuPositionerProps` now redeclares `side`/`align` through
  indexed access; target-scoped mappings preserve `Side?`/`Align?` and all other inherited props.
- NumberField's `DirectionalChangeReason` is now a union of `typeof REASONS.*`. Resolve the constants
  from upstream `internals/reason-parts.d.ts`, only for this existing public alias. Its generated
  literal union is byte-identical to 1.6. Unknown constants fail explicitly rather than dropping an arm.
- Menu and Toast portals now inherit their element props directly. Toast gains generated state
  helpers and `children`/`container`; the sample no longer casts `Toast.Portal` to recover children.
  The legacy `FloatingPortalProps` stub remains for compatibility, but no enabled 1.8 module uses it;
  the existing unused-namespace-stub diagnostic is expected. It is not a complete binding of the
  current internal FloatingPortal API (which also has an ignored `portalOwnerRole`).
- `ToastManagerUpdate<Data>` is a targeted callable-interface adaptation for the object and updater
  callback forms of `update`, on both manager interfaces. It preserves manager `Data`, but not the
  additional per-call `T extends Data` parameter. `ToastManagerUpdateOptions` is still empty due to
  nested `Partial<Omit<...>>` (gap 19); the sample declares a local title/description extension.
- Collapsible's panel IDs retain `String?`, and its changed setter becomes `StateSetter<String?>`,
  supporting both value and updater forms. Its internal return-value binding is compile-checked;
  the internal hook itself is not exported or exercised directly by the playground.
- At this bump Field's wider validation return type used the callback fallback (resolved in BUI-040).
  Anchor positioning's new internal `shift` object stays `Any?` with its TS
  shape recorded. General `undefined` nullability (including `ThumbMetadata.inputId`), utility-type
  selection, generics, and non-component exports remain backlog items.

Verification:

- `:buildSrc:test` — three tests pass (constant resolution, legacy literals, unknown-constant failure).
- Both `compileKotlinJs` tasks and `jsDevelopmentExecutableCompileSync` pass with zero errors.
- `:mui-kotlin:clean build` passes, including the production Vite bundle. SHA-256 manifests of all
  **744** generated files match before/after clean regeneration. No generated MUI/MUI X/date-io changes.
- Chrome: Menu renders into `body`, reports `bottom/start`, toggles Shuffle, supports arrow-key
  navigation and Escape with focus returned to the trigger. Slider changes `40` → `45` by keyboard
  with change/commit reasons; Field rejects `demo@invalid.com`, then accepts `demo@example.com` and
  imperative validation. Accordion opens the second panel. NumberField increments/decrements and
  handles ArrowUp; the sample consumes the regenerated reason constants and names its input Quantity.
- Toast renders into the typed portal, creates and closes a notification; all four update combinations
  (external/hook manager × object/callback) work. Callback descriptions display the previous title.
- No new JS exceptions. Existing duplicate-Emotion and Kotlin callback-name warnings and favicon 404
  remain. Production `use client`/chunk-size and JDK/Gradle warnings remain non-fatal. Gradle browser
  tests have no sources; the browser checks above are interactive, not an automated accessibility audit.

The implementation history below describes the original integration unless it explicitly mentions 1.8.

- **P0** — dependency + generator plumbing. `generateKotlinDeclarations` takes the `node_modules` root
  instead of `build/js/node_modules/@mui`; `Package` carries a `scope` so `moduleDeclaration` no longer
  hardcodes `@mui`.
- **P1/P2** — `menu` module: 19 own parts + the shared `Separator`, plus the values to render them.
  (`index.parts.d.ts` lists 22 bindings: those 20 components plus the non-component `Handle` /
  `createHandle`.) `:mui-kotlin` and `:playground` both green.
- **Namespace object** — `baseui/Menu.kt`: `external object Menu` under
  `@file:JsModule("@base-ui/react/menu")`, one `val <Alias>: FC<<Part>Props>` per part, synthesized from
  `index.parts.d.ts`. The public module exposes these parts through its namespace at
  runtime. `Handle` / `createHandle` are not components and have no props type; they are logged and
  recorded in the object's KDoc rather than dropped silently. The namespace name is read from
  `export * as Menu` in `index.d.ts` rather than derived from the module id — `otp-field` exports
  `OTPField`, which kebab-to-Pascal would get wrong.
- **State-typed `.ext.kt` helpers** — `className` / `style` / `render` as callbacks over the part's own
  state type, for the 18 `menu` parts that render an element. See gap 11.
- **`Menu.Portal`'s lost parent** — `resolveNamespaceStubs` in `BaseUi.kt` rewrites `FloatingPortal.Props`
  (an `interface` declared inside a namespace, in the ungenerated `floating-ui-react/`) to the
  hand-written `FloatingPortalProps : BaseUiDivProps` stub, dropping the use-site type argument the way
  `EVENT_DETAILS_ALIAS` does. `MenuPortalProps` gets `children`, `container` and the div attributes back,
  and the canonical `Root > Trigger + Portal > Positioner > Popup` tree can finally be written. A rewrite that
  silently stops matching would put the parent straight back in the bin, so `unusedNamespaceStubs`
  reported unused namespace stubs; the broader `unusedBaseUiStubs` guard now covers all hand-written
  stubs (see group 1 above).
- **`slider` module** — 7 parts, no portal / positioner / backdrop, so none of `menu`'s machinery is
  re-used. What it cost, each item a generator fix rather than a slider-specific workaround:
  - **Cross-module declaration dependencies.** `SliderRootState extends FieldRootState`, declared in
    `field/`, which was not a module then. `BASE_UI_EXTRA_FILES` in `Generator.kt` names such a `.d.ts`
    and converts it exactly as a part (types and `.ext.kt`, no namespace object). Preferred to a
    hand-written stub because `distinctBy` on the absolute path deduplicates it the day the module joins
    the allow-list, instead of colliding — which is what happened, verified, when `field` did. 21
    declarations across 12 modules inherit `FieldRootState` (17 spell it `extends FieldRootState`, four
    go through `FieldRoot.State`).
  - **Function types that were not Kotlin.** `toFunctionType`'s replacement list is curated for MUI
    shapes and emitted whatever it did not recognize as if it were Kotlin — a TS conditional type, a
    union in return position and the `unknown` keyword all came out as text that ktfmt — the formatter
    at the time — refused to parse. It now checks its own output and widens to `Any?` with the TypeScript
    recorded, printing a line. See gap 14 for what that costs.
  - **A type parameter resolving to the other package's type.** Parameters are dropped from the emitted
    declaration (gap 4), which is harmless while the name stays unknown — `menu`'s `Payload` — but
    `Value` is `Autocomplete`'s parameter in `KNOWN_TYPES`, so `SliderRootProps<Value extends number |
    readonly number[]>` produced `var value: Value?` against a MUI type. `substituteTypeParameterBounds`
    replaces a member whose type *is* such a parameter with its bound, or its default where it declares
    none. `radio` and `radio-group` (`<Value = any>`) took a different route: their parameter is kept
    (BUI-019, gap 4).
  - **Empty-bodied declarations losing their parents.** `findAdditionalProps` drops the `extends` of any
    interface with an empty body, which is right for `@mui/*` and wrong here: 39 of the package's 67
    `<Part>State` declarations *are* nothing but an `extends`, so `SliderControlState` and its four
    siblings came out as bare markers and the state a `className { state -> … }` helper closes over had
    no members. Gated on the package. The same branch used to hardcode `BaseUIChangeEventDetails` as the
    parent of anything named `<X>EventDetails`, which cost three `menu` types their real parent and
    `preventUnmountOnClose` with it — reading the declared parent fixed both at once.
  - **Event-details aliases outside `Change` / `Highlight`.** `Commit`, `Submit`, `Invalid` and
    `Complete` were left as TS aliases, which emit nothing: `SliderRootCommitEventDetails` was named by
    `onValueCommitted` and existed nowhere, and the `BaseUIGenericEventDetails` stub written for it had
    no referrer at all. The base's second type argument, a bag of extra fields rather than a
    parameterization, now becomes a second parent — `SliderRootChangeEventDetails.activeThumbIndex`.
  - **`Slider.Value`'s `children` typed backwards.** The member converter treated any children type
    *mentioning* `ReactNode` as React children, but here the node is what the callback returns and the
    component reads nothing else. It allowed the plain node that is ignored at runtime and rejected the
    formatting callback the part exists for. The fallback now requires an arm that *is* a node type.
    `Meter.Value` and `Progress.Value` share the shape.
  - **The first member of every namespace block was missing from the alias map.** `NAMESPACE_ALIAS`
    anchored on a preceding newline, which `NAMESPACE_BLOCK`'s captured body does not have. `menu` has
    been generated with `MenuPopup.Props`, `MenuRoot.State` and 18 others unmapped all along; nothing
    referenced a first member until `SliderLabelProps`, declared against `SliderLabel.State`.
- **Playground sample** — `playground/src/jsMain/kotlin/playground/samples/baseui/MenuSample.kt`, registered in `Registry.kt` (`#/baseui/menu`). Mounts all
  20 members of the namespace object, uses both arms of every value-or-callback prop, and sets the
  anchor-positioning props on both `Menu.Positioner` sites (`side` / `align` as seskar unions, the two
  offsets and `collisionPadding` as the `Any?` members). Driven in a
  browser once: the portal lands in `<body>`, the popup's class flips `--closed` ↔ `--open` and its
  `min-width` 8rem ↔ 16rem while Base UI's own inline styles survive alongside, highlight follows the
  arrow keys, checkbox and radio round-trip, the submenu opens a second portal, the backdrop reports
  `close:outside-press`, console clean. CI runs `./gradlew build`, which compiles `:playground`, so the
  sample is an enforced guard from here on — see "What only the sample can catch" below.
- **Playground sample for `slider`** — `SliderSample.kt`, all 7 namespace members, a controlled
  horizontal slider and an uncontrolled vertical range. Driven in a browser: the `children` callback
  formats (`40 of 100 (raw 40)`, `20 – 70`), keyboard and pointer report `change=keyboard@0` /
  `change=drag@0` / `commit=drag` — the `@0` being `activeThumbIndex` through the second parent and
  `commit` a details type that did not exist before — `state.dragging` flips two class names and the
  `style` callback's opacity mid-drag, `state.orientation` reads as the bare string, and
  `render { props, _ -> div.create { +props } }` carries `className` / ref / `data-*` through. One
  expected warning, see gap 15.
- **Anchor positioning** (was gap 9) — `UseAnchorPositioningSharedParameters` was an empty stub, so
  every Positioner part accepted no `side` / `align` / `sideOffset` at all and every menu was stuck on
  `bottom` / `center` with zero offset. `utils/useAnchorPositioning.d.ts` now goes through
  `BASE_UI_EXTRA_FILES` and the 12 props are generated from upstream, KDoc included. Eight Positioner
  parts use that upstream parent; `menu` and `toast` are now in the allow-list. What it cost:
  - **`Side` and `Align` were hardcoded twice.** `BASE_UI_SIDE` / `BASE_UI_ALIGN` in `Generator.kt`
    spelled out unions that this very file declares, so generating it redeclared both. The hardcodes are
    gone and both now come from upstream (they land in `useAnchorPositioning.ext.kt`, so `Side.kt` and
    `Align.kt` no longer exist). A rename upstream is now a build failure rather than a silent
    divergence. `Orientation` and `TransitionStatus` are declared elsewhere and stay hardcoded.
  - **`Padding` resolved to nothing.** `collisionPadding: Padding` comes from `@floating-ui/utils`,
    which is not generated, and would ordinarily widen to `Any?` with a marker the way `Middleware` and
    `FloatingContext` do — except that `Padding` ends with one of `KNOWN_TYPE_SUFFIXES`, which is seeded
    with the capitalized `UNION_PROPERTIES` and `padding` is one of them. `kotlinType` therefore claimed
    to know the name and emitted it bare, against nothing. `inlineForeignAliases` (BaseUi.kt) substitutes
    the upstream definition, giving `Any? /* number | Partial<SideObject> */`. It is the same accident
    `substituteTypeParameterBounds` handles for type *parameters*; this is its counterpart for imported
    names, and `Padding` is the only one of this file's eight imports it catches.
  - **A dead union named after the file.** `findDefaultUnions` runs over the whole `.d.ts`, including
    the two non-exported `SideFlipMode` / `SideShiftMode` interfaces, and built a
    `useAnchorPositioningAlign` sealed type — lowercase, because unions are named for the component —
    whose only referrer was then dropped, since the converter does not emit a non-exported interface.
    `dropNonExportedInterfaces` removes them up front so the earlier passes agree with the later ones.
    Three such interfaces existed in the file set at the time of this fix, all internal helpers.
  - **`side` had to stop being `Any?`** or the flagship prop of the fix would have been untyped; see
    gap 5.

  Driven in a browser, measured against the DOM rather than eyeballed: the popup sits exactly `8` below
  the trigger (`sideOffset`, plain-number arm) with `data-align="start"` where the default is `center`;
  the submenu reports `data-side="inline-end"` and sits exactly `4` right of its trigger item, which is
  both the kebab `@JsValue("inline-end")` mapping and the *callback* arm of `sideOffset` returning from
  Kotlin; `collisionPadding = 12` pins the popup's left edge at exactly `12` although its trigger is at
  `8`. The state readback still works through the now-typed `Side`:
  `bui-positioner--bottom bui-positioner--start` on the parent, `--inline-end` on the submenu. Console
  carries only the two known warnings (emotion double-load, and gap 15's `render` name).

  The original edge placement masked `alignOffset`. The [BUI-032 comparison](../history/base-ui.md#bui-032--menu-alignoffset-2026-12-16)
  confirmed a 4 px shift away from the edge and reproduced the 12 px clamp at the edge.

- **`number-field` module** — 7 bindings, plus `utils/types.d.ts`. What it cost:
  - Custom event properties (`ChangeEventCustomProperties`) aren't declared in the same file; added `number-field/utils/types.d.ts` to `BASE_UI_EXTRA_FILES` to translate it and make it available.
  - Negative integers in string literal unions (like `Direction`'s `-1`) failed to compile as `val s-1`; updated the generator to output `val sMinus1`.
  - Added support for `Direction` and `DirectionalChangeReason` known types to correctly parse.
  - Added in `1dfec5cd` (2026-09-04). `NumberFieldSample.kt` mounts all seven parts, including the
    scrub area and cursor, with a controlled value, bounds, and typed change/commit callbacks.

- **`toast` module** — added in `f296d5bd` (2026-09-07):
  - Eleven component bindings, their props/state declarations, and element-state helpers where the
    generator recognizes the parent.
  - [BUI-063](#toast-data-and-promise-api-study) connects the two generic manager functions
    to the typed operations, data and result handlers. The manager and component positioners
    share the selected positioning props. Only the component accepts a toast.
  - `ToastSample.kt` connects an external manager to `Toast.Provider`, adds a toast, reads the list with
    the hook, and renders title, description, and a close button through a portal. The 1.8 update removed
    the Portal cast and added all four manager `update` combinations. BUI-031 added anchored
    positioning, `Arrow`, `Action` and manager `close(id)`. BUI-063 adds promise controls and `close()`.

- **`accordion` module** — 5 parts (`Root`, `Item`, `Header`, `Trigger`, `Panel`), picked as the fourth for its unique
  declaration shapes. What it cost, each item a generator fix rather than a workaround:
    - **`Pick<X>` and `Partial<X>` in multi-parent `extends` lists.** The multi-parent split path in
      `findParentType` used `isAcceptableParent` which categorically rejected `TS_UTILITY_PREFIXES` (like
      `Pick`, `Partial`, and `Omit`). Thus, `AccordionPanelProps` silently dropped `AccordionRootProps` and
      `AccordionItemProps` dropped `UseCollapsibleRootParameters`. The fix explicitly unwraps `Pick`,
      `Partial`, and `Omit` in the multi-parent split, allowing the interfaces to keep their intended parents.
      This does not implement the selected/omitted member lists or `Partial` optionality (see gap 19).
    - **The `BASE_UI_EXTRA_FILES` required for `UseCollapsibleRootParameters`.** Unwrapping `Pick` revealed that
      `UseCollapsibleRootParameters` wasn't generated at all. It was added to `BASE_UI_EXTRA_FILES`
      (along with `CollapsibleRoot.d.ts` for its `ChangeEventDetails`), providing a typed inheritance hierarchy instead
      of `Any`.
    - **Bound-less type parameter `<Value = any>`.** `substituteTypeParameterBounds` only substituted bounds declared
      with `extends`. The signature `<Value = any>` lost its substitution entirely. The fix checks the `=` clause and
      falls back to the default parameter, resulting in the correct generic substitution.
    - **Generic type wrappers inside property types.** The initial conversion folded
      `AccordionValue<...>` into an array during bound substitution. [BUI-061](#accordion-value-api-study)
      replaces this fallback and addresses the two member selections above.
- **Playground sample for `accordion`** — `AccordionSample.kt`, all 5 namespace members: an uncontrolled accordion with
  two items. Driven in a browser: the elements render correctly, the styles are correctly applied using `ClassName` on
  the `className` props, and clicking the triggers updates the values while firing `onValueChange` with the array of
  expanded items.

- **`field` module** — 7 parts (`Root`, `Item`, `Error`, `Label`, `Description`, `Control`, `Validity`),
  picked as the third for what it unblocks: 12 modules inherit `FieldRootState`. It cost far less than
  `slider` did, and most of what the "Next up" analysis predicted did not happen:
  - **Two predictions were wrong, both because the output was better than expected.**
    `FieldValidityProps.children` came out fully typed, `(state: FieldValidityState) -> ReactNode`, not
    a second occurrence of gap 17 — unlike `Slider.Value`'s, it is a single unadorned function type with
    no `null` arm to break `toFunctionType`, so gap 17's population is still one.
    `FieldControlProps.onValueChange` came out typed too, `((value: String, eventDetails:
    FieldControlChangeEventDetails) -> Unit)?`, so gap 14 does not bite here either — and
    `FieldControlChangeEventDetails` is the first Base UI event-details type reached from a *type
    position* rather than only from a marker. Its `reason` reads `none` at runtime, which is exactly
    what `FieldControlChangeEventReason = typeof REASONS.none` says upstream.
  - **`FieldValidityData.state` no longer widens to a markerless `Any`** (was the one widening in the
    tree that recorded nothing, and `Field.Validity` exists to read exactly it). The cause was not the
    `{`-branch in `KotlinType.kt`, which never saw the member: `dropMemberValueObjects`
    (`Adapter.kt`) replaced the whole balanced brace span with the literal token `any`, which resolves
    through `STANDARD_TYPE_MAP` carrying nothing. It now *collapses* the object onto one line instead
    and lets it through — what breaks member splitting is the inner `;\n` and comments, not the object
    — so `kotlinType` widens it to `Any? /* { badInput: boolean; … } */`. It stops being non-null in
    the process, which is the widened form's doing rather than a decision: upstream declares `state`
    required. Nothing reads it directly — `FieldValidity.State.validity` is an indexed access into the
    same shape, and that is what the sample reads — so the marker is the whole value of the change.

    Gated on the package, and the gate is the point. Unconditionally, three `@mui/*` declarations
    changed, and one of them regressed: `InputBase.renderSuffix` is `(state: { … }) => React.ReactNode`,
    where the same span is a function *parameter*, and replacing it with `any` is precisely what lets
    `toFunctionType` translate the callback. Keeping it costs the whole function type (gap 14). No Base
    UI function type has an inline object parameter today.
  - **The `BASE_UI_EXTRA_FILES` dedupe is no longer a claim.** `field/root/FieldRoot.d.ts` was there for
    `slider`, and its KDoc asserted that `distinctBy` on the absolute path would drop it once `field`
    joined the allow-list. Generated both ways, the tree is byte-identical, so the entry was redundant
    rather than merely harmless — and it is gone.
  - **Follow-ups.** [BUI-065](#field-validity-api-study) replaces the original inline-object
    fallback and projects the omitted member locally (gap 19). BUI-040 resolved
    `Form.ValidationMode` and `Form.Values` (gap 6).
    `FieldError.match` (`boolean | keyof ValidityState`) and `FieldControl.defaultValue`
    (`React.ComponentProps<'input'>['defaultValue']`) retain their original TypeScript markers.
    General type resolution remains in Group 4.
- **Playground sample for `field`** — `FieldSample.kt`, all 7 namespace members: a validating email
  field and a `Field.Item` group. Driven in a browser:
  - Validation actually fails. The Kotlin `validate` lambda's return renders as the error text; the
    `match = true` arm shows Base UI's own native message (`Please fill in this field.`) and the
    `match = "valueMissing"` arm shows ours, so both arms of that `Any?` are exercised.
  - [BUI-065](#field-validity-api-study) removes the validity casts in both Field and Form.
    The callbacks read the flags, messages and values directly.
  - The label/description wiring is generated by Base UI and comes out right: `<label for>` matches the
    control's `id`, and `aria-describedby` lists both the description and the error, which the
    accessibility tree reports as the control's description.
  - `render { props, _ -> p.create { +props } }` on `Field.Description` carries through the `id` that
    `aria-describedby` points at, plus all four `data-*` state attributes.
  - `FieldRootActions` works through `actionsRef` (typed in BUI-040). Clicking the button on a pristine,
    untouched field runs validation from scratch and both errors appear with nothing typed.
  - One upstream quirk, recorded rather than chased: the control inside `Field.Item` gets
    `aria-labelledby` from the item's own label but **no** `aria-describedby` from the item's own
    description, where the same three parts directly under `Field.Root` do get it. Nothing the generator
    controls; worth re-checking when `checkbox-group` / `radio-group` land, since that is the shape
    `Field.Item` exists for. Both have landed, but neither sample places a group inside `Field.Root`
    / `Field.Item`, so the check is still open.

## Upstream API facts

- **`MenuSeparator` does not exist.** `Menu.Separator` re-exports the shared standalone `Separator`
  from `../separator`. Part names are *not* universally module-prefixed.
- **Part values use namespaces.** The 1.9.0 export map has 80 keys and no wildcard.
  `@base-ui/react/menu/popup/MenuPopup` is unavailable. Import `Menu` from `@base-ui/react/menu`
  and use `Menu.Popup`. The same entry exports flat types and separate metadata objects.
  See rule 10 in [.agents/subagents/mui-code-review.md](../../.agents/subagents/mui-code-review.md).
- **44 public top-level subpaths** remain after excluding the package root, `package.json` and
  `internals/*`. There are 31 with `index.parts.d.ts`, 12 other runtime modules and the type-only
  `types` entry. `csp-provider` and `direction-provider` use part files for direct exports.
- The 31 part indexes declare **289 value bindings** across subpaths, including re-exports,
  hooks and factories. Combobox has 29, Menu 28 and Autocomplete 23. Four further bindings are
  type-only (`TextDirection`, `ValidityData`, `Status` and `Orientation`).
- Base UI declarations can end without a newline. Account for this in regexes anchored on `\n}\n`.

## Open gaps in the generated output

The numbers below are stable issue identifiers, not execution priorities. Scheduling is defined in
[the ordered backlog](#execution-order-by-predictability). Gaps 1, 2 and 9
are closed and their entries removed, so the list starts at 3 and skips 9. The entries for gaps 3, 5,
10 and 11 retain their resolutions. Gaps 14–17 came out of
`slider`, 19 out of `field`, and 20 records the remaining Toast surface after its initial integration.
Gap 21 records the direct-export prerequisite identified while ordering the remaining modules.

3. ~~**Required properties declared `T | undefined` come out non-null.**~~ Resolved for Base UI in
   [BUI-022](../history/base-ui.md#bui-022--required-properties-with-undefined-2026-12-01).
   A Kotlin caller can now handle the absent value in Menu and Toast state callbacks and in Slider
   thumb metadata. The Menu and Toast string-literal unions keep their named Kotlin types.
4. **Part props preserve generics only for selected components.**
   [Menu (BUI-046)](#menu-payload-api) preserves `Payload` through its root, trigger,
   handle and render callback. React context alone cannot check that an inline
   trigger and its parent share a type.
   A Toast provider and its hook also depend on the caller choosing the same data type.

   `slider` sharpened this. A dropped parameter is only *quietly* lossy while its name stays unknown to
   `KotlinType`; when the name is one of that table's own (`Value`, `T`, `TValue`, …) the member resolves
   to an unrelated MUI type and the tree stops compiling. `substituteTypeParameterBounds` (BaseUi.kt)
   handles that for a member whose whole type is the parameter, using its bound or default; anywhere
   else — `(value: Value extends number ? number : Value, …)` — the enclosing construct is widened whole
   and upstream's own text survives in the marker.

   **Bounded exception (BUI-019).** `RadioRootProps<Value>` and `RadioGroupProps<Value>` keep their
   single unconstrained parameter. `BASE_UI_VALUE_COMPONENTS` in `BaseUi.kt` normalizes it to
   `<Value = unknown>`, and the components are emitted as `FC<RadioRootProps<*>>` /
   `FC<RadioGroupProps<*>>`. Callers write `RadioGroup<RadioGroupProps<String>> { … }`, so
   `onValueChange` receives a `String`. The `className` / `style` / `render` helpers take the same
   parameter. Root and group parameters are independent, as upstream declares them, so nothing ties a
   `Radio.Root` value to its group's type.

   **Extended to Toggle (BUI-020).** `ToggleProps<Value extends string>` and `ToggleGroupProps` go
   through the same path. `BASE_UI_VALUE_PARAMETERS` lists the accepted parameter lists per component:
   Toggle accepts `Value extends string` (with or without `= string`) and emits it unbounded. A Kotlin
   `Value : String` bound would add nothing: `String` is final, and seskar string unions are not its
   subtypes, so `ToggleGroupProps<Orientation>` could not be written. The direct export's KDoc records
   the bound instead. `baseUiValueBound` reads it from the props header that conversion validates. A
   whole-member `readonly Value[]` becomes `ReadonlyArray<Value>`, and the group callback takes
   `ReadonlyArray<Value>`. Any other list fails generation: a bound on Radio, an unbounded or
   non-`string` parameter on Toggle. A bounded namespace part also fails, because a namespace member
   has no KDoc to record the bound. As for Radio, nothing ties a `Toggle` value to its group's type.

   **Extended in BUI-030.** Navigation Menu keeps `Value` on root props, callbacks and helpers.
   Tooltip and Preview Card keep `Payload` on root and trigger props, including the trigger's
   `payload`. [BUI-048](#tooltip-payload-api) and [BUI-051](#preview-card-payload-api)
   also type their handles and render-function children. [BUI-053](#popover-payload-api)
   extends the same contract to Popover. The [Dialog family](#dialog-family-api-study)
   shares the payload callback and supports opening without a trigger.
   [Accordion (BUI-061)](#accordion-value-api-study) preserves the element type through both
   root arrays, the change callback and root state. [Toast (BUI-063)](#toast-data-and-promise-api-study)
   preserves manager data separately from each promise result.

   **Select (BUI-034).** [Mode-specific builders](#select-root-api) preserve the item type,
   callback nullability and event details for the pinned Select conditional types. Gaps 4 and 14
   remain open for general conversion.

   **Combobox (BUI-036).** The [root overloads](#combobox-api) also preserve the source item,
   projected selection key and row type. Independent children retain upstream `any`.

   **Autocomplete (BUI-038).** The [root overloads](#autocomplete-api) preserve the leaf and
   group types. Input changes and the Value renderer receive strings. Independent List and
   Collection callbacks share the Combobox row types.

   **Form (BUI-040).** [Form props](#form-api) preserve the record bound through submission.
   A field validator uses the upstream default record independently of its parent.
5. ~~**`TransitionStatus` widens to `Any?`**~~ — done, and `baseui/TransitionStatus.kt` stopped being a
   dead declaration reachable only from inside a `/* … */` marker. `MenuRootOrientation` (the per-part
   alias of `Orientation`) was resolved in the Group 2 follow-up.

   The fix is `BASE_UI_KNOWN_TYPES` in `Generator.kt`, threaded to `kotlinType` as `knownTypes` the way
   `keepEmptyBodyParents` is threaded to `findAdditionalProps`. It could not be a `KNOWN_TYPES` entry:
   that table is global, `@mui/material/Collapse/Collapse.d.ts` declares `state: TransitionStatus`, and
   an entry there would resolve `mui/material/Collapse.kt` against the `baseui` type. `Side` has moved
   out of `KNOWN_TYPES` into the same map — it was safe there only because no MUI declaration happens to
   use the bare name, which was luck rather than design, and the generated tree is unchanged by the move.

   It is a `Map<String, String>` (name → emitted type), not a `Set`, and `TransitionStatus` maps to
   `TransitionStatus?`. Upstream folds `undefined` into the alias
   (`'starting' | 'ending' | 'idle' | undefined`) rather than marking the members optional, and all six
   members that use it are declared non-optional — so a set would have traded a widening for a lie. The
   browser confirmed a null status on Field. [Collapsible](#collapsible-state-api-study)
   also uses `idle` for a settled panel. Use `open` to tell whether it is expanded.

   Both uses were driven in a browser through `FieldSample`. Interpolating it still yields the bare
   JavaScript string, the way every seskar union does (`status=starting`, `status=ending`). *Comparing*
   it — `state.transitionStatus == TransitionStatus.ending`, which is what the gap actually cost — reads
   true exactly when the value is `ending`. The comparison has to live on a part that stays mounted:
   `Field.Error`'s own status becomes `ending` as it is removed, so nothing can observe it there.

   `Align` was deliberately left alone. It resolves already, but through `KNOWN_TYPE_SUFFIXES`
   (`KotlinType.kt`), which is seeded with the capitalized `UNION_PROPERTIES` — and `align` is one of
   them. Moving it into the map would not retire that accident; only dropping `align` from
   `UNION_PROPERTIES` would, and that would stop `findDefaultUnions` generating every MUI `<Name>Align`
   union. The same suffix table is what made `Padding` fail to compile (see Done), so it cuts both ways.
   `Orientation` stays in the global `KNOWN_TYPES`: `mui.base.Orientation` is in `IMPORTED_FQNS` and MUI
   files depend on the name resolving.

   `toFunctionType` gets the map as well, applied before its replacement chain. That chain is a curated
   list of MUI shapes and would otherwise let `TransitionStatus` through untouched in a parameter or
   return position — bare, and so without the `?` the map exists to carry, which would compile and
   silently lie. This was preventive when added for `menu`, `slider`, and `field`; `radio/` and
   `tooltip/` contain such callback shapes.

   **Follow-up completed in `f6958fa9`.** `harvestBaseUiExportedTypes` collects named aliases
   and literal unions before conversion. `MenuRootProps.orientation` is now `MenuRootOrientation?`.

6. **The alias map covers selected part and extra files.** BUI-040 resolves
   `Form.ValidationMode` and the validation callback using `Form.Values` in Field. BUI-036 resolves
   `AriaCombobox.Props`, actions and events for Combobox. BUI-038 applies Autocomplete's
   own exclusions and replacements. Toast, Tooltip and Preview Card portals already inherit
   `BaseUiDivProps` through the direct upstream `BaseUIComponentProps` parent.
   
   The two-level form `Menu.Root.Props` (`context-menu`) and `Field.Control.Props` (`input`) is now resolved:
   `buildBaseUiAliases` accepts `modules` and maps `$namespace.${part.alias}.$member` to target declarations
   from per-part namespace members (e.g. `Field.Control.Props` → `FieldControlProps`, `Field.Control.ChangeEventDetails` → `FieldControlChangeEventDetails`),
   enabling cross-module references while leaving bare identifiers untouched to preserve comments.

   Distinct from the alias-map bug `slider` closed (see Done): that one dropped the *first* member of
   every block it did read. This one is about which files get read at all.
7. **`flattenBaseUiNamespaces` deletes namespace members it could not parse.** It removes the whole
   block, and `NAMESPACE_ALIAS` only understands `type` members — so an `interface` declared inside a
   namespace is dropped silently rather than flattened. That is what cost `MenuPortal` its parent (now
   closed, see Done), and `resolveNamespaceStubs` works around it one entry at a time rather than fixing
   the flattening. Outside `internals/` and `floating-ui-react/` there is exactly one such namespace (`AriaCombobox`). BUI-036 handles its nested actions specifically. Still unlogged:
   `unusedBaseUiStubs` only notices
   when a *known* stub stops being referenced, not when a namespace member is dropped in the first place,
   which is the failure that has to be found by hand today.
8. ~~**`instant` is typed `mui.system.Union`**~~ — done. Added inline literal union properties
   (`instant`, `thumbAlignment`, `thumbCollisionBehavior`, `positionMethod`, `priority`, `swipeDirection`)
   to `UNION_PROPERTIES` and implemented `harvestBaseUiExportedTypes`, generating per-part sealed
   unions (`MenuPopupInstant`, `SliderRootThumbCollisionBehavior`, etc.) and completely eliminating
   `import mui.system.Union` from `package baseui`. The browser confirms all samples pass.
10. ~~**Concrete Menu and Slider indexed accesses widen to `Any?`.**~~ Resolved in
   [BUI-023](../history/base-ui.md#bui-023--menu-click-events-and-aria-value-text-2026-12-01).
   `Menu.Item`, `Menu.CheckboxItem`, `Menu.RadioItem` and `Menu.SubmenuTrigger` accept optional
   handlers for `BaseUIMouseEvent<HTMLDivElement>`, including Base UI's event prevention API.
   `Slider.Thumb`, `Meter.Root` and `Progress.Root` expose the shared React ARIA property
   `ariaValueText: String?`. In 1.9.0, Slider's `ThumbMetadata.inputId` is a direct
   `string | undefined` declaration, covered by gap 3.
11. ~~**`className` / `style` / `render` are `Any?`**~~ — done. The props stay `Any?` (each is a
    value-or-callback union over the part's own state type, which the shared per-tag parent
   cannot name), and the callback arm now has a typed spelling in `<Part>.ext.kt`:
    `className { state -> … }`, `style { state -> … }`, `render { props, state -> … }`. In Menu, 18 parts
    have Menu-specific helpers, `Separator` uses its own and `Input`, `Clear` and `Empty` inherit
    `FilterDropdown` helpers. `Root`, `SubmenuRoot` and `FilterProvider` render no element.
    The value arm needs no helper: `className = ClassName("popup")` already
    assigns to `Any?`. Most `render` helpers use `HTMLAttributes<HTMLElement>` for the upstream
    `HTMLProps = HTMLAttributes<any> & { ref }`. React's `DOMAttributes` already inherits
    `PropsWithRef`. [Form](#form-api) supplies the third argument of `BaseUIComponentProps`
    and its helper uses `FormHTMLAttributes<HTMLFormElement>`. The
    [Preview Card trigger](#preview-card-payload-api) still loses its anchor-specific
    render argument. Three limits worth knowing:
   - **The marker is looked for in the part's own `extends` list only**, against a hand-maintained
     pattern (`ELEMENT_PROPS_MARKER` matches `BaseUi\w+Props` or `FloatingPortalProps`). There is
     no transitive resolution, because `declarationParents` reads one file's body and that body does not
     contain its parents' declarations — so a stub outside that naming pattern has to be added
     explicitly, or its part silently loses the helpers. A part inheriting through another part's
     props can use that parent's Kotlin extensions. `AlertDialogTriggerProps` now has
     its own `className`, `style` and `render` helpers after applying the upstream `Omit`.
     The callbacks still receive `DialogTriggerState`. The AlertDialog sample exercises
     its `open` and `disabled` fields. Both Toast positioners use the helpers on
     `ToastPositionerSharedProps` with `ToastPositionerState`.
- **Generic helper receivers** use `BASE_UI_GENERIC_COMPONENTS`. Radio, RadioGroup, Toggle,
  ToggleGroup and Navigation Menu root helpers preserve `Value`. The trigger helpers for all
  seven components with handles preserve `Payload`.
   - **`render` does not merge.** `useRenderElement` calls `render(props, state)` and takes the result as
     it is (only the non-callback arm is merged), so a callback that ignores `props` silently drops
     `ref`, the event handlers and the `data-*` state attributes. Applying them is one character:
     `render { props, _ -> hr.create { +props } }` — `react.Props` declares
     `inline operator fun Props?.unaryPlus()` over `Object.assign`, and the repository already uses it
     (`playground/src/jsMain/kotlin/playground/samples/material/AutocompleteSample.kt:30`). Caveat, now in the generated KDoc: `+props`
     copies `children` too, so a builder that uses it must not add children of its own — the wrappers'
     `jsx` reports "Both `children` source options used" and keeps the builder's. The *element* arm
     (`render = span.create { … }`) is merged by Base UI itself; confirmed in the browser, where a
     `GroupLabel` rendered that way still came out with the `id` and `role` its group's
     `aria-labelledby` points at.
12. **Base UI still suppresses `VIRTUAL_MEMBER_HIDDEN` and
   `VAR_TYPE_MISMATCH_ON_OVERRIDE` by default.** Base UI redeclares inherited
   props and `WithBaseUIEvent<T>` changes the inherited DOM handler types.
    [Tooltip.Positioner](#tooltip-positioner-api-study),
    [Menu.Positioner](#menu-positioner-api-study) and
    [ContextMenu.Positioner](#context-menu-positioner-api-study) now compile
    without either suppression. Other declarations still need individual checks.
13. **Separator filename collision superseded in the pinned typings.** An earlier Combobox
    re-export via `../separator/index.js` could emit `separator.kt` alongside Menu's
    `Separator.kt`. In 1.9.0 the Combobox and Autocomplete part indexes re-export their own
    `ComboboxSeparator` and `AutocompleteSeparator` files. BUI-036 and BUI-038 verified both
    parts and their shared separator metadata.

14. **A function type is widened whole, not per parameter.** When `toFunctionType` cannot translate one
   parameter, the guard added for `slider` throws the entire callback away and emits `Any?` with the
   TypeScript in a marker. `SliderRootProps.onValueChange` and `.onValueCommitted` are the visible cost —
   a slider's two most important props, both untyped, so the sample has to spell out
   `{ next: Any?, details: SliderRootChangeEventDetails -> … }` and gets no arity check. The generated
   `SliderRootChangeEventDetails` / `SliderRootCommitEventDetails` are consequently referenced from
   markers only.

   Fixing it means giving `toFunctionType` a real parameter-list parser instead of its replacement chain,
   so each parameter and the return type can be widened independently
   (`(value: Any? /* … */, eventDetails: SliderRootChangeEventDetails) -> Unit`). That is a change with a
   wide MUI blast radius, hence deferred. At `e5834fb4` the generator reports six widened
   callbacks. Besides the two Slider callbacks, these are `onItemHighlighted` on Menu Root,
   Menu SubmenuRoot and Context Menu Root, and `handleTrigger` in `useCollapsibleRoot.kt`
   with its `React.MouseEvent | React.KeyboardEvent` parameter.
15. **Base UI warns about every `render` callback written in Kotlin.** It rejects a `render` function
   whose name starts with a capital, assuming a React component was passed by mistake. Kotlin/JS names a
   lambda after the declaration enclosing it, and a component `val` is `PascalCase` by convention, so the
   name is `SliderSample$lambda$lambda$…` and the heuristic fires. Harmless — the callback calls no
   hooks — and cheaper than an earlier revision of this entry said: Base UI warns **once per page**, not
   once per call site. `FieldSample` adds a second `render` call site and the console still carries
   exactly one such warning, naming whichever lambda got there first. The `.ext.kt` helper cannot rename
   the function it is handed. Worth a look if a cheap rename at the assignment turns out to exist.
16. ~~**`BASE_UI_STUBS` has no unused-stub guard.**~~ — closed in group 1. `unusedBaseUiStubs`
   inspects every hand-written declaration, strips comments/literals and self-declaration names, and
   counts actual code references including references from other stubs. It also covers namespace
   stub targets, so the existing unused `FloatingPortalProps` diagnostic is emitted only once.
17. **Typed formatting callbacks; module integrations complete for mapped signatures.** The optional nullable callback
    union widens the generated `children` property to `Any?`, so a per-part helper gives it a typed spelling.
    `Slider.Value` accepts `(formattedValues: ReadonlyArray<String>, values: ReadonlyArray<Double>) -> ReactNode`.
    The same helper map records the distinct upstream signatures for `Meter.Value` (string and number)
    and `Progress.Value` (nullable string and nullable number); both Meter and Progress helpers are
    emitted and used by their samples.
    `FieldValidityProps.children` takes a required callback returning `ReactNode?` (BUI-065).
    The Slider sample now calls `children { formatted, values -> ... }`, proving parameter inference at
    the Kotlin call site. Clean generation and compilation pass. Chrome verified `#/baseui/slider`:
    both formatted strings rendered, and keyboard input updated the formatted value and change/commit
    callback status. `#/all` mounted 46 samples at the time of the Slider integration with `185/185 PASS`.
    Meter and Progress integrations are recorded in Group 2 below. This closes the mapped helper
    coverage for those modules, while the general function-type parser remains group 4 work.
18. **Resolved in BUI-024.** Optional callbacks retain a single nullable function wrapper.
   `SliderThumbProps.getAriaLabel` and `getAriaValueText` both return `String`, and
   `MenuFilterProviderOptions.filter` returns `Boolean`. An optional callback returning a nullable
   value keeps both levels of nullability, e.g. `((a: X) -> Y?)?`.
   [Acceptance record](../history/base-ui.md#bui-024--slider-thumb-callback-nullability-2026-12-01).
19. **An `Omit<…>` parent gives back the members upstream removed.** `findParentType` unwraps
   `Omit<X, 'k'>` to `X` and drops the omit list. [Field validity](#field-validity-api-study)
   now projects `Omit<FieldValidityData, 'state'>` locally. Base UI 1.9.0 spreads the original
   `state` into the callback object. [BUI-064](../history/base-ui.md#bui-064--field-validity-api-study-2026-12-23)
   found both keys pointing to the same object in Chrome. Only `validity` is public on the callback state.

   The shared conversion still discards selections and optionality. Local projections cover
   [Accordion Item and Panel](#accordion-value-api-study) and
   [Toast add, update and positioning options](#toast-data-and-promise-api-study),
   including the nested `Partial<Omit<ToastObject<Data>, …>>` on update.
   [Collapsible](#collapsible-state-api-study) projects the three selected hook
   properties on Root. [Tooltip positioning](#tooltip-positioner-api-study)
   retains the shared `side` type and overrides its documentation.
   [Menu positioning](#menu-positioner-api-study) preserves the indexed types
   of `side` and `align` with Menu-specific documentation.

20. **Closed for Toast data, promise results and sample coverage.**
   [BUI-031](../history/base-ui.md#bui-031--anchored-toast-2026-12-16) covers the 11 parts,
   updates and anchored dismissal. [BUI-063](#toast-data-and-promise-api-study)
   preserves `Data` across both managers and `Value` across each promise, fixes the
   options and exercises successful and rejected operations through both entry points.

21. **Closed for direct components, simple named functions and the two local star exports.** Flat modules follow public named
    re-exports through `index.parts.d.ts` and discover function declarations in `index.d.ts`.
    `DirectionProvider` keeps its public name, and `useDirection` returns the upstream
    `TextDirection` union. `useMediaQuery` requires `UseMediaQueryOptions`. Its `ssrMatchMedia`
    callback returns a plain object with a required Boolean `matches` field.
    [BUI-021](../history/base-ui.md#bui-021--directionprovider-and-usemediaquery-2026-12-01) records verification.
    BUI-042 resolves the local star in `use-render` and checks the two type-only exports
    separately. BUI-044 shares local star discovery with `merge-props`, validates the four
    `mergeProps` signatures together and emits one runtime binding per JS function.
    Namespace methods still use the existing explicit mappings.

## Deliberately not generated

- Internal plumbing in `internals/`, `floating-ui-react/`, per-module `utils/`, and `*Context.d.ts`
  is not scanned wholesale. Selected dependencies are generated through `BASE_UI_EXTRA_FILES`,
  including `number-field/utils/types.d.ts`, `collapsible/root/useCollapsibleRoot.d.ts`, and
  the Menu filter-provider and filter-dropdown declarations. The public, type-only `types/` entry is not generated as
  a module either; shared event-details types currently come from stubs.
  `internals/useAnchorPositioning.d.ts` explicitly supplies the positioning declarations;
  `internals/reason-parts.d.ts` supplies constant values for the generated NumberField, OTPField,
  Popover, Tooltip, Preview Card, Context Menu, Navigation Menu, Select, Combobox, Autocomplete and Form reason unions.
  Toast no longer needs a `FloatingPortalLite.Props` parent in 1.8.
  The shared popup adapter validates `menu/store/MenuHandle.d.ts`,
  `tooltip/store/TooltipHandle.d.ts`, `preview-card/store/PreviewCardHandle.d.ts` and
  `popover/store/PopoverHandle.d.ts`. The Dialog family has a second contract in
  `dialog/store/DialogHandle.d.ts`, `alert-dialog/handle.d.ts` and `drawer/handle.d.ts`.
  It emits each class and factory through its public namespace.
- Callable interfaces (`export interface MenuTrigger { <Payload>(props): JSX.Element }`) are dropped:
  they type the component value, which the namespace object expresses as `FC<…Props>` instead.
- `internals/filter.d.ts` supplies the shared filter contract. The public
  [Menu filter API](#menu-filter-api-study) exposes `Menu.useFilter` through
  `@base-ui/react/menu`. The internal `getFilter` has no separate runtime import.

## Execution order by predictability

### Approved execution protocol

Groups 1–3 are complete. The approved Group 4 scope covers Select, Combobox, Autocomplete,
Form with the related Field properties, useRender, mergeProps and payload typing for Menu, Tooltip,
Preview Card, Popover, Dialog, AlertDialog and Drawer. It also covers `Menu.useFilter`,
the filter generator shared with Autocomplete and Combobox, the Accordion value API
with the Item and Panel projections, Toast variant B with the option projections,
Field validity variant B with the expanded Field and Form samples, Collapsible
variant B with the three read-only states and expanded sample, and Tooltip.Positioner
variant B with the `side` override and expanded positioning example.
Menu.Positioner variant B covers both overrides and the Menu and Menubar samples.
ContextMenu.Positioner variant B covers the seven overrides and the pointer and submenu sample.
Agree on the remaining API designs separately. Group 5 remains deferred.
Existing completed work in this backlog stays completed when the dependency version changes.

- One module or independently verifiable generator change per task. Independent component samples
  may be implemented in parallel by separate agents with disjoint file ownership; shared generator
  changes and generation/build processes are coordinated centrally.
- The coordinating agent owns the task brief and final acceptance. Implementation and independent
  read-only review are delegated to separate `gpt-6.1-sol` agents with `xhigh` reasoning. Questions
  from subagents go to the coordinator; unresolved scope/API/compatibility decisions go to the user.
- Review follows [.agents/subagents/mui-code-review.md](../../.agents/subagents/mui-code-review.md). Freeze the implementation
  while verifying/reviewing; fixes invalidate affected checks and require another review.
- Verify upstream types, library/playground compilation, clean regeneration, relevant browser
  scenarios, and existing-output regressions. Before a human commit, compare regenerated files and
  hashes against the prepared candidate, not HEAD, which legitimately lacks the new declarations.
- Track **integrated** and **API complete** separately. Previously listed shared limitations may
  remain open; new type losses or exceptions require explicit assessment and are not silently accepted.
- **Human checkpoints:** Group 1 was committed in `32dc8f4a` and Group 2 was completed in
  `ff66719e`. Staging and commits require human authorization.

Task briefs, acceptance evidence, review results, and handoffs live in
[Base UI acceptance log](../history/base-ui.md).

**Planning decision, 2026-10-01:** implement predictable work first and leave the most uncertain
design work until last. This supersedes the earlier recommendation to start with
`combobox` / `autocomplete` to discover generator defects.

Groups 2–4 were scoped to cover the **34 modules outside the allow-list at planning time**, plus
unfinished work in the nine then-enabled modules. All 20 Group 2, eight Group 3 and six
Group 4 modules are integrated. Counts measure module integration. The remaining Group 4
work concerns individual exports and type fidelity.

| Order | Mark                   | Predictability                                           | Module additions           | Entry condition                                                    |
|-------|------------------------|----------------------------------------------------------|----------------------------|--------------------------------------------------------------------|
| 1     | **DONE — COMMITTED**   | High; existing compound-component shapes                 | 3 integrated               | Human checkpoint passed in `32dc8f4a`                              |
| 2     | **DONE**               | Medium to high; known, bounded converter work            | 20 integrated; 0 remaining | The specific shared fix listed with each batch                     |
| 3     | **DONE**               | Medium; composition and substantial browser verification | 8 integrated; 0 remaining  | Toast and positioning verified in BUI-031 and BUI-032              |
| 4     | **LAST — DESIGN**      | Low; shared type and export gaps remain open             | 6 integrated, 0 remaining  | Review the accumulated examples before choosing a general solution |
| 5     | **FINAL — RETIREMENT** | Compatibility-dependent final step                       | No new modules             | Coverage, type fidelity, and consumer migration verified           |

### Group 1 — DONE: predictable additions

- [x] `fieldset` — two parts, ordinary element props, and a simple boolean state.
- [x] `switch` — two parts, existing `FieldRootState`, boolean change events, and familiar
  element/indicator inheritance.
- [x] `checkbox` — two parts with the same infrastructure; indeterminate
  state and the label/description wiring through `Field`.
- [x] Add the unused-stub diagnostic (gap 16) and correct Toast's misleading "not exposed" log
  (gap 20). These have a known expected result and do not require a new public API design.
- [x] Record browser results for the existing NumberField sample and the already-exposed Toast
  create/add/list/component-close flow — recorded above during the 1.8/toolchain update on
  2026-10-01. BUI-031 covers explicit manager `close` in Group 3.

The expected module workflow is allow-list entry, inspection of generated declarations, a sample,
and browser verification. Existing `Omit` limitations still apply to Switch/Checkbox (gap 19);
their inclusion must not be reported as closure of that shared type-fidelity issue.

### Group 2 — DONE: bounded fixes and repeatable batches

All 20 planned module integrations and the bounded generator changes are complete.

- [x] **Direct component exports** (gap 21 prerequisite implemented: direct value generation at module public subpaths, JSDoc extraction, outer export renames resolution, verified with unit tests and clean generation).
  - [x] `separator` — direct component export `external val Separator: FC<SeparatorProps>` with `@file:JsModule("@base-ui/react/separator")`, `SeparatorSample.kt` covering horizontal/vertical/dynamic orientations, className/style/render helpers, verified interactive and in `#/all` (149/149 checks pass).
  - [x] `button` — direct component export `external val Button: FC<ButtonProps>` with `@file:JsModule("@base-ui/react/button")`, `ButtonSample.kt` covering focusableWhenDisabled, nativeButton, className/style/render helpers, verified interactive and in `#/all` (152/152 checks pass).
  - [x] `csp-provider` — direct component export `external val CSPProvider: FC<CSPProviderProps>` with `@file:JsModule("@base-ui/react/csp-provider")`, `CSPProviderSample.kt` covering nonce rotation, disableStyleElements toggle, verified interactive and in `#/all` (155/155 checks pass).
  - [x] `checkbox-group` — direct component export `external val CheckboxGroup: FC<CheckboxGroupProps>` with `@file:JsModule("@base-ui/react/checkbox-group")`, `CheckboxGroupSample.kt` covering parent/child checkboxes, indeterminate state, group disabled, and change events, verified interactive and in `#/all` (158/158 checks pass).
  - [x] `menubar` — direct component export `external val Menubar: FC<MenubarProps>` with `@file:JsModule("@base-ui/react/menubar")`, `MenubarSample.kt` coordinating menus within menubar, verified interactive and in `#/all` (161/161 checks pass).
- [x] **Resolve simple named aliases/unions** (gap 5 follow-up and gap 8 implemented: `harvestBaseUiExportedTypes` for top-level `export type` aliases/unions, inline union properties added to `UNION_PROPERTIES`, `mui.system.Union` completely eliminated from `package baseui`).
  - [x] `avatar` — namespace `Avatar` (`Root`, `Image`, `Fallback`), `ImageLoadingStatus` (`idle`, `loading`, `loaded`, `error`) strongly typed, `AvatarSample.kt` covering dynamic loading status and fallback rendering, verified interactive and in `#/all` (166/166 checks pass).
  - [x] `tabs` — namespace `Tabs` (`Root`, `List`, `Tab`, `Panel`, `Indicator`), `TabsRootOrientation` resolving to `Orientation` and `TabsTabActivationDirection` (`left`, `right`, `up`, `down`, `none`) strongly typed, `TabsSample.kt` covering tab switching, moving indicator, horizontal/vertical orientation, and disabled tab, verified interactive and in `#/all` (172/172 checks pass).
  - [x] `collapsible` — namespace `Collapsible` (`Root`, `Trigger`, `Panel`), `CollapsibleSample.kt` covering interactive panel expansion/collapse and disabled state, verified interactive and in `#/all` (177/177 checks pass).
- [x] **Resolve concrete cross-module references** (the bounded part of gap 6 implemented: `buildBaseUiAliases` accepts `modules` and maps `$namespace.${part.alias}.$member` to target declarations, enabling two-level references like `Field.Control.Props`, `Field.Control.ChangeEventDetails`, `Field.Control.ChangeEventReason`, and `Menu.Root.Props`).
  - [x] `input` — direct component export `external val Input: FC<InputProps>` with `@file:JsModule("@base-ui/react/input")`, cross-module `Field.Control.*` references resolved, `InputSample.kt` covering standalone controlled input, Field.Root integration, disabled state, verified interactive and in `#/all` (179/179 checks pass).
  - [x] `toolbar` — namespace `Toolbar` (`Root`, `Button`, `Input`, `Link`, `Group`, `Separator`), `ToolbarSeparator` reusing `SeparatorProps` / `SeparatorState`, `ToolbarSample.kt` covering buttons, separator, input, link, orientation toggle, and disabled state, verified interactive and in `#/all` (185/185 checks pass).
- [x] **Typed formatting callbacks** (gap 17) — helper generation, Slider sample compilation, independent
  review, affected-route browser check, and `#/all` are complete. The per-part signatures are Slider
  arrays, Meter scalar values, and nullable Progress values. Replacing the general function-type parser
  belongs to group 4.
    - [x] `meter` — integrate all five namespace parts; preserve fractional values as `Double` in
      `MeterRootProps.value` and `getAriaValueText`; sample covers formatted values and accessible range.
      Independently reviewed with zero findings; browser verified `#/baseui/meter` (7/7) and
      `#/all` (47 samples, 192/192 checks).
    - [x] `progress` — integrate all five namespace parts; preserve nullable values as `Double?` in
      `ProgressRootProps.value` and `getAriaValueText`; sample covers the three statuses and fractional
      progress. Browser checks: `#/baseui/progress` (11/11) and `#/all` (48 samples, 203/203 checks).
      Independent review found zero findings.
- [x] `scroll-area` (BUI-017) — six parts, four exported `typeof DEFAULT_*` object shapes, and a typed
  `overflowEdgeThreshold` accepting fractional pixels or a partial per-edge object.
  [ScrollAreaSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/ScrollAreaSample.kt) exercises two-axis scrolling and threshold changes at `#/baseui/scroll-area`.
- [x] `otp-field` (BUI-018) — exposes Root, Input, and the shared Separator, with typed validation
  modes, keyboard hints and change/invalid/complete callbacks. The sample exercises per-slot
  state, typing, rejected characters and repeated paste. [Acceptance record](../history/base-ui.md#bui-018--otpfield-2026-11-30).
- [x] `radio` + `radio-group` (BUI-019) — `Radio.Root` / `Radio.Indicator` and the direct `RadioGroup`,
  with `Value` kept on both props, the group callback and the state helpers (gap 4 bounded exception).
  [RadioGroupSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/RadioGroupSample.kt)
  exercises label activation, all four arrow keys, disabled options and a disabled group at
  `#/baseui/radio-group`. [Acceptance record](../history/base-ui.md#bui-019--radio-and-radiogroup-2026-11-30).
- [x] `toggle` + `toggle-group` (BUI-020) — the direct `Toggle` and `ToggleGroup`. `Value extends string`
  stays a parameter that is unbounded in Kotlin, with the bound in KDoc. The group's `value`,
  `defaultValue` and callback use `ReadonlyArray<Value>` (gap 4 bounded exception). Full generic
  propagation between a toggle and its group remains group 4 work.
  [ToggleGroupSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/ToggleGroupSample.kt)
  exercises a standalone toggle, single-select and multiple groups, an `Orientation`-typed group, arrow
  keys on both axes, `loopFocus`, and disabled items and groups at `#/baseui/toggle-group`.
  [Acceptance record](../history/base-ui.md#bui-020--toggle-and-togglegroup-2026-11-30).
- [x] **Simple function exports and entry-point discovery** (BUI-021, gap 21). `direction-provider`
  and `unstable-use-media-query` expose both hooks at their public subpaths. The samples cover
  nested direction, keyboard navigation, live media queries, custom matching and server snapshots.
  [Acceptance record](../history/base-ui.md#bui-021--directionprovider-and-usemediaquery-2026-12-01).
- [x] **Required properties with `undefined`** (gap 3). See [BUI-022](../history/base-ui.md#bui-022--required-properties-with-undefined-2026-12-01).
- [x] **Menu click handlers and ARIA value text** (gap 10). See [BUI-023](../history/base-ui.md#bui-023--menu-click-events-and-aria-value-text-2026-12-01).
- [x] **Double nullability** (gap 18). See [BUI-024](../history/base-ui.md#bui-024--slider-thumb-callback-nullability-2026-12-01).
- [x] **Toast portal:** 1.8 exposes a direct element-props parent; `children` / `container` and state
  helpers are generated, the Portal cast is removed, and browser rendering is verified. Tooltip and
  Preview Card now use the same parent shape and were integrated in BUI-030.
- [x] Generate data-attribute and CSS-variable constants under their public names. In 1.9.0 each
  `*DataAttributes.d.ts` or `*CssVars.d.ts` declares individual string constants. Kotlin retains the
  upstream member names and literals, e.g. `TabsTabDataAttributes.active` and
  `TabsIndicatorCssVariables.activeTabWidth`. [BUI-025](../history/base-ui.md#bui-025--data-attribute-and-css-variable-constants-2026-12-01).

### Group 3 — Composition and interaction verification

These eight module integrations mostly reuse existing component shapes, but their parts, focus,
portals, and event flows have to work together. A successful compilation is only one check.

- [x] `dialog` exposes all nine component parts. The controlled sample exercises modal focus and dismissal.
  The mixed unions for `modal`, `initialFocus`, `finalFocus`, and the portal container retain their
  TypeScript in `Any?` comments. [BUI-026](../history/base-ui.md#bui-026--dialog-2026-12-01).
- [x] `alert-dialog` shares seven component exports with Dialog. The confirmation sample exercises
  inherited trigger state, Escape, backdrop presses and focus return.
  [BUI-027](../history/base-ui.md#bui-027--alertdialog-2026-12-01).
- [x] `drawer` exposes all 15 public parts and typed root actions. The sample verifies modal focus, dismissal and swipe gestures.
  [BUI-028](../history/base-ui.md#bui-028--drawer-2026-12-12).
- [x] `popover` exposes all 11 public parts, typed root actions and its public change-reason union. The sample
  verifies viewport collision flipping, focus/hover behavior, dismissal reasons and focus return.
  [BUI-053](#popover-payload-api) adds typed handles, trigger payloads and render-function children.
  The heading tag union maps to its first declaration marker (`h1`), while Base UI's
  runtime default is `h2`. [BUI-029](../history/base-ui.md#bui-029--popover-2026-12-12).
- [x] `tooltip` and `preview-card` — expose all eight parts each, root actions and exact change-reason unions.
  Samples verify hover, imperative close and viewport positioning. Preview Card also checks collision-driven
  flipping. Both preserve `Payload` on root and trigger props. BUI-048 and BUI-051 add handles and
  render-function children to both modules. [BUI-069](#tooltip-positioner-api-study)
  fixes Tooltip's positioning override.
  [BUI-030](../history/base-ui.md#bui-030--tooltip-preview-card-context-menu-navigation-menu-2026-12-12).
- [x] `context-menu` and `navigation-menu` — expose all 19 and 13 parts, respectively. ContextMenu's
  `Menu.Root.Props` cross-module alias resolves, upstream `Omit` exclusions are applied, the deprecated
  `closeParentOnEsc` prop is retained with its no-effect note, its shared Menu reason union stays typed,
  and its root actions ref is typed. NavigationMenu retains its `Value` parameter and typed change event,
  with sealed activation direction and a typed root actions ref. Samples check checkbox state, submenu
  nesting, Escape and open/close behavior. ContextMenu's inherited `onItemHighlighted` callback
  is widened under gap 14.
  [BUI-030](../history/base-ui.md#bui-030--tooltip-preview-card-context-menu-navigation-menu-2026-12-12).
- [x] **Toast sample (gap 20).** The anchored toast passes the same object to `Toast.Positioner`
  and `Toast.Root`. The sample exercises `Toast.Arrow`, `Toast.Action` and targeted manager
  `close(id)` alongside the stacked toast. [BUI-063](#toast-data-and-promise-api-study)
  completes the Group 4 data and promise work.
  [BUI-031](../history/base-ui.md#bui-031--anchored-toast-2026-12-16).
- [x] **Offset verification (gap 11).** On `#/baseui/menu`, toggle `#menu-align-offset` and reopen
  Song. Away from the edges, changing `0` to `-4` shifted the positioner left by 4 CSS pixels
  with bottom/start placement and an 8 px vertical gap. Verified collision padding separately,
  checked inherited positioning props and state helpers, and repeated the comparison on `#/all`.
  [BUI-032](../history/base-ui.md#bui-032--menu-alignoffset-2026-12-16).

### Agreed sequence for the remaining work

The order below was agreed on 2026-12-23. Use the [Group 4 checklist](#group-4--last--design-uncertain-work)
to track completion. For each API study, compare options with the pinned typings,
existing bindings and recent examples in `JetBrains/kotlin-wrappers`. Present a recommendation
before implementation. Follow the [execution protocol](#approved-execution-protocol)
and move [Resume here](#resume-here) forward after each accepted step.

1. **[Menu.Positioner](#menu-positioner-api-study)** (gaps 19 and 12).
   BUI-071 resolves both redeclarations and preserves the Context Menu output.
2. **[ContextMenu.Positioner](#context-menu-positioner-api-study)** (gaps 19 and 12).
   BUI-073 restores the three lost types and preserves the shared unions.
3. **Base UI Slider** (gaps 4 and 14). Preserve scalar and range values through
   the root props, `onValueChange` and `onValueCommitted`, including event details.
   The legacy Slider sample belongs to Group 5.
4. **Shared generator work.** Recount the remaining gaps after the component changes.
   Take independently verifiable changes in this order, moving a prerequisite
   forward when needed under the [scheduling rules](#scheduling-and-completion-rules).
    - Resolve remaining callback types, starting with Menu, Context Menu and
      Collapsible (gap 14).
    - Handle `Omit`, `Pick`, `Partial` and nested combinations (gap 19).
    - Resolve outstanding generics, namespace members, aliases and indexed
      accesses (gaps 4, 6 and 7).
    - Audit public exports, including generic hooks, factories and re-exports.
    - Replace unnecessary override suppressions (gap 12) and record a decision
      on the Kotlin callback-name warning (gap 15).
5. **[Group 5](#group-5--final--retirement-remove-the-old-target-after-its-consumers-move).**
   Migrate Material and playground consumers, retire `@mui/base` and verify
   the resulting build and browser behavior.

**Planning estimate after Menu.Positioner** (2026-12-23). Allow 8–12 iterations
for the remainder of Group 4 and 4–6 for Group 5, or 12–18 in total. An iteration
covers one component or independently verifiable change through verification.
Revisit the estimate when the impact of shared changes on other MUI output is known.

### Group 4 — LAST — DESIGN: uncertain work

The six module integrations are complete. The [open gaps](#open-gaps-in-the-generated-output)
below the module list still require design and verification.

- [x] `select` (BUI-034). All 19 parts and both [selection modes](#select-root-api) with typed
  event details. [Acceptance record](../history/base-ui.md#bui-034--select-2026-12-16).
- [x] `combobox` (BUI-036). [Root and collection API](#combobox-api) and all three functions.
  [Acceptance record](../history/base-ui.md#bui-036--combobox-2026-12-16).
- [x] `autocomplete` (BUI-038). [Typed flat and grouped suggestions](#autocomplete-api), 21 parts
  and both hooks. [Acceptance record](../history/base-ui.md#bui-038--autocomplete-2026-12-16).
- [x] `form` (BUI-040). [Variant B](#form-api) covers submission, validation, errors, actions
  and the related Field properties. [Acceptance record](../history/base-ui.md#bui-040--form-2026-12-16).
- [x] `use-render` (BUI-042). [Variant C](#userender-api) covers the star re-export, React props,
  state, refs and conditional return. [Acceptance record](../history/base-ui.md#bui-042--userender-2026-12-16).
- [x] `merge-props` (BUI-044). [Variant C](#mergeprops-api) covers the local star, four runtime
  functions, typed getters and React event prevention. [Acceptance record](../history/base-ui.md#bui-044--mergeprops-2026-12-16).

The following changes also affect integrated modules.
- [ ] **Preserve generics end to end** (gap 4), including parameters on props, state helpers,
  value-or-array callbacks and payloads.
  [Menu](#menu-payload-api) is implemented in [BUI-046](../history/base-ui.md#bui-046--menu-payload-api-2026-12-16).
  [Tooltip](#tooltip-payload-api) follows in [BUI-048](../history/base-ui.md#bui-048--tooltip-payload-api-2026-12-22).
  [Preview Card](#preview-card-payload-api) follows in [BUI-051](../history/base-ui.md#bui-051--preview-card-payload-api-2026-12-22).
  [Popover](#popover-payload-api) follows in [BUI-053](../history/base-ui.md#bui-053--popover-payload-api-2026-12-22).
  [Dialog, AlertDialog and Drawer](#dialog-family-api-study) follow in BUI-055 through BUI-057.
  [Accordion (BUI-061)](#accordion-value-api-study) covers the root value arrays and state.
- [ ] **Model utility types faithfully** (gap 19). Cover `Omit`, `Pick`, `Partial`, their nesting,
  and omitted or redeclared members. [BUI-061](#accordion-value-api-study) covers the two
  Accordion projections. [BUI-063](#toast-data-and-promise-api-study) covers Toast.
  [BUI-065](#field-validity-api-study) covers Field validity and
  [BUI-067](#collapsible-state-api-study) covers Collapsible state.
  [BUI-069](#tooltip-positioner-api-study) covers Tooltip positioning.
  [BUI-071](#menu-positioner-api-study) covers Menu positioning.
  [BUI-073](#context-menu-positioner-api-study) restores `side`, `align` and
  `arrowPadding` on Context Menu. The shared converter remains open. Assess
  `anchor`, `sideOffset` and `alignOffset` at the shared parent, where these
  unions still widen to `Any?`.
- [ ] **General namespace/type resolution** (gap 7 and the broad part of gap 6), and independent
  conversion of callback parameters/return types (gap 14). This includes indexed accesses whose
  parent member type also requires generic, union or utility-type resolution.
- [x] **[Menu filter API](#menu-filter-api-study).** BUI-059 adds the missing namespace
  function and two public type aliases alongside the existing filtering components.
- [x] **[Toast data and promise results](#toast-data-and-promise-api-study)** (gap 20).
  [BUI-063](../history/base-ui.md#bui-063--toast-data-and-promise-api-2026-12-23)
  covers the external manager and hook, immutable data and typed promise handlers.
- [ ] **Namespace functions and imperative exports.** Cover the remaining generic hooks and
  factories. Check for public re-exports
  skipped before diagnostics without exposing unrelated internal declarations.
- [ ] Replace blanket override suppressions with correct declarations (gap 12), and investigate
  the Kotlin callback-name warning (gap 15). The latter is low-impact polish, not a rendering
  blocker; record a decision if the upstream heuristic cannot be addressed cleanly.

#### Context Menu Positioner API study

[BUI-073](../history/base-ui.md#bui-073--context-menu-positioner-api-2026-12-24)
implements **variant B** from [BUI-072](../history/base-ui.md#bui-072--context-menu-positioner-api-study-2026-12-23).
The public FC, [Menu parent](#menu-positioner-api-study) and context-specific
documentation are preserved.

```kotlin
external interface ContextMenuPositionerProps : MenuPositionerProps {
    override var anchor: Any?
    /** Deprecated: This prop has no effect on Context Menu. */
    override var positionMethod: UseAnchorPositioningPositionMethod?
    override var side: Side?
    override var sideOffset: Any?
    override var align: Align?
    override var alignOffset: Any?
    override var arrowPadding: Number?
}

external interface ContextMenuPositionerState : MenuPositionerState
```

Use the existing DSL inside a Context Menu portal. On the root, omit placement
props to exercise pointer positioning. In a submenu, explicit placement can use

```kotlin
ContextMenu.Positioner {
    side = Side.inlineEnd
    align = Align.start
    sideOffset = 4
    arrowPadding = 4.5
    className { state -> ClassName("at-${state.side}-${state.align}") }
}
```

[BaseUiContextMenu.kt](../../buildSrc/src/main/kotlin/karakum/mui/BaseUiContextMenu.kt)
checks the exports, imports, `keyof` exclusion, seven indexed keys, optionality
and empty state extension alongside the Menu and shared positioning contracts.
[ContextMenuPositioner.kt](../../mui-kotlin/src/jsMain/kotlin/baseui/ContextMenuPositioner.kt)
compiles without the two file suppressions. The inherited callbacks still
receive `MenuPositionerState`. KDoc explains that `positionMethod` has no effect.

[ContextMenuSample](../../playground/src/jsMain/kotlin/playground/samples/baseui/ContextMenuSample.kt)
leaves the root placement and offsets unset. Open More actions to exercise
the explicit submenu placement, callback and numeric offsets and fractional
arrow padding. Check both menus near viewport edges.

#### Menu Positioner API study

[BUI-071](../history/base-ui.md#bui-071--menu-positioner-api-2026-12-23)
implements **variant B** from [BUI-070](../history/base-ui.md#bui-070--menu-positioner-api-study-2026-12-23)
following [Tooltip.Positioner](#tooltip-positioner-api-study). It keeps the
two parents, both local KDocs and the existing `Menu.Positioner` FC.

```kotlin
external interface MenuPositionerProps :
    UseAnchorPositioningSharedParameters,
    BaseUiDivProps {
    override var align: Align?
    override var side: Side?
}

private fun UseAnchorPositioningSharedParameters.spacing() {
    align = Align.center
    sideOffset = 8
}

val Example = FC<Props> {
    Menu.Positioner {
        spacing()
        side = Side.bottom
        align = Align.start
        className { state -> ClassName("at-${state.side}-${state.align}") }
    }
}
```

Leave both props unset for context-specific defaults. These are requested
placements before collision handling. Read the resolved values from state.

| Parent             | Side         | Align    |
|--------------------|--------------|----------|
| Ordinary root      | `bottom`     | `center` |
| Submenu            | `inline-end` | `start`  |
| Horizontal menubar | `bottom`     | `start`  |
| Vertical menubar   | `inline-end` | `start`  |
| Context Menu root  | `bottom`     | `start`  |

The generator checks both indexed declarations, the omitted keys and the
shared types. Only `MenuPositionerProps` gets the overrides. Both mutable
state members remain independent. The state hierarchy and helpers are unchanged.
[MenuPositioner.kt](../../mui-kotlin/src/jsMain/kotlin/baseui/MenuPositioner.kt)
compiles without the two file suppressions.

[MenuSample](../../playground/src/jsMain/kotlin/playground/samples/baseui/MenuSample.kt)
sets explicit props on Song for the offset comparison. Share and the detached
track menu use their defaults. [MenubarSample](../../playground/src/jsMain/kotlin/playground/samples/baseui/MenubarSample.kt)
switches between horizontal and vertical bars. Compare the state-derived
classes with `data-side` and `data-align` after collision handling.

#### Tooltip Positioner API study

[BUI-069](../history/base-ui.md#bui-069--tooltip-positioner-api-2026-12-23)
implements **variant B** from [BUI-068](../history/base-ui.md#bui-068--tooltip-positioner-api-study-2026-12-23).
Both parents and the local documentation for Tooltip's default are preserved.

```kotlin
external interface TooltipPositionerProps :
    BaseUiDivProps,
    UseAnchorPositioningSharedParameters {
    /** @default 'top' */
    override var side: Side?
}
```

The optional prop requests a placement. Leave it unset for the Tooltip
default. The shared hook defaults to `bottom`. Collision handling can change
the actual placement, which remains `val side: Side` on the existing
`@JsPlainObject TooltipPositionerState`. The six-value `Side` union,
`Tooltip.Positioner: FC<TooltipPositionerProps>` and all three state helpers
are unchanged.

```kotlin
private fun UseAnchorPositioningSharedParameters.spacing() {
    align = Align.center
    sideOffset = 8
    collisionPadding = 12
}

val Example = FC<Props> {
    Tooltip.Root {
        Tooltip.Trigger { +"Help" }
        Tooltip.Portal {
            Tooltip.Positioner {
                spacing()
                side = Side.bottom
                className { state -> ClassName("at-${state.side}") }
                Tooltip.Popup { +"Details" }
            }
        }
    }
}
```

The generator checks the pinned import, `Omit` key and both optional `Side`
properties. Only the mutable props member gets `override`.
[TooltipPositioner.kt](../../mui-kotlin/src/jsMain/kotlin/baseui/TooltipPositioner.kt)
compiles without the two default file suppressions. The shared parent
converter and the other generated positioners are unchanged.

[TooltipSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/TooltipSample.kt)
requests `Side.bottom` on the controlled tooltip and omits `side` for the
detached triggers. Compare the resolved state on Positioner with
`data-side`, `data-align` and the measured offset both with room and near
a viewport edge.

#### Collapsible state API study

[BUI-067](../history/base-ui.md#bui-067--collapsible-state-api-2026-12-23)
implements **variant B** from [BUI-066](../history/base-ui.md#bui-066--collapsible-state-api-study-2026-12-23).
The three parts retain their names and their `className`, `style` and `render`
signatures. Root exposes only the members selected by the upstream `Pick`.

```kotlin
@JsPlainObject
external interface CollapsibleRootState {
    val open: Boolean
    val disabled: Boolean
    val transitionStatus: TransitionStatus?
}

@JsPlainObject
external interface CollapsibleTriggerState : CollapsibleRootState

@JsPlainObject
external interface CollapsiblePanelState : CollapsibleRootState
```

Panel redeclares `transitionStatus` with the same type in 1.9.0. Kotlin
inherits it once. Read each part's own state because Panel can already
report `idle` while Root reports `starting`. A shared callback can accept
the parent type.

```kotlin
private fun stateClass(state: CollapsibleRootState): ClassName =
    ClassName(if (state.disabled) "disabled" else if (state.open) "open" else "closed")

val Sample = FC<Props> {
    Collapsible.Root {
        className(::stateClass)
        Collapsible.Trigger {
            className(::stateClass)
            +"Toggle"
        }
        Collapsible.Panel {
            keepMounted = true
            className { state ->
                if (state.transitionStatus == TransitionStatus.ending) ClassName("leaving")
                else stateClass(state)
            }
            +"Content"
        }
    }
}
```

The [adapter](../../buildSrc/src/main/kotlin/karakum/mui/BaseUiCollapsible.kt)
checks the three part exports, the `Pick` keys and their source types, the empty
Trigger extension and the exact Panel redeclaration before shared conversion.
It reuses the nullable Base UI status mapping and empty-interface conversion.
Accordion and the shared parent converter are unchanged.

**Migration.** The package does not export the hook. Its existing Kotlin
interfaces remain available, but part states no longer expose the hook's
IDs, mount flag, handler or setters. Control Root through `open` and
`onOpenChange`. Use the generated factories and `copy` for local state values.

[CollapsibleSample.kt](../../playground/src/jsMain/kotlin/playground/samples/baseui/CollapsibleSample.kt)
exercises the three factories, copies and all nine state helpers. It shows
controlled toggles, disabling, ARIA linkage, unmounting and `keepMounted`.
The panel uses a CSS opacity transition. A close without motion can skip `ending`.

#### Field validity API study

[BUI-065](../history/base-ui.md#bui-065--field-validity-api-2026-12-23)
implements **variant B** from [BUI-064](../history/base-ui.md#bui-064--field-validity-api-study-2026-12-23).
All seven Field exports remain, including `Field.Validity: FC<FieldValidityProps>`.
The required callback can render nothing with
`var children: (state: FieldValidityState) -> ReactNode?`.

```kotlin
Field.Validity {
    children = { state ->
        when {
            state.validity.valueMissing -> ReactNode("Required")
            state.validity.valid == false -> ReactNode(state.error.ifEmpty { "Invalid" })
            else -> null
        }
    }
}
```

The three independent `@JsPlainObject` interfaces have read-only properties.

- `FieldValidityFlags` contains ten required `Boolean` flags (`badInput`, `customError`,
  `patternMismatch`, `rangeOverflow`, `rangeUnderflow`, `stepMismatch`, `tooLong`,
  `tooShort`, `typeMismatch` and `valueMissing`) and `valid: Boolean?`. A null verdict
  can mean the field is pristine or validation is pending.
- `FieldValidityData` retains `state: FieldValidityFlags` for the type-only
  `Field.ValidityData` export. `FieldValidityState` has `validity: FieldValidityFlags`
  and `transitionStatus: TransitionStatus?`. Only `FieldValidityData` exposes `state`.
- Both snapshots get `error: String`, `errors: ReadonlyArray<String>`, `value: Any?` and
  `initialValue: Any?` from one member list. The two values are upstream
  `unknown`. External errors can make a field invalid with no local messages.

The [Field adapter](../../buildSrc/src/main/kotlin/karakum/mui/BaseUiFieldValidity.kt)
checks the type re-export, nested members, `Omit` key, indexed access and callback
before shared conversion. `FieldRootState` and its descendants and the
[Form validation API](#form-api) are unchanged. `Field.Error.match`,
`Field.Control.defaultValue` and general utility and callback conversion remain open.

Migrate callback reads from `state.state` to `state.validity`. Code writing these
snapshots or assuming a non-null value or callback result needs adjustment.
The
[Field](../../playground/src/jsMain/kotlin/playground/samples/baseui/FieldSample.kt)
and [Form](../../playground/src/jsMain/kotlin/playground/samples/baseui/FormSample.kt)
samples cover pristine, required, malformed, custom, valid and external states,
first and multiple messages, pending validation, value capture, transitions and
a null render result.

#### Toast data and promise API study

[BUI-063](../history/base-ui.md#bui-063--toast-data-and-promise-api-2026-12-23)
implements **variant B** from [BUI-062](../history/base-ui.md#bui-062--toast-data-and-promise-api-study-2026-12-23)
for Base UI 1.9.0.
Keep `Toast.createToastManager<Data>()` and `Toast.useToastManager<Data>()`.
Use the same `Data : Any` for the manager, hook, optional `data: Data?` and
the hook's `ReadonlyArray<ToastObject<Data>>`. Choose `Value` independently
on every call to `promise`. A single manager can track both `Promise<Receipt>`
and `Promise<Int?>`.

```kotlin
data class Job(val id: Int)
data class Receipt(val name: String)

fun save(manager: ToastManager<Job>, task: Promise<Receipt>): Promise<Receipt> =
    manager.promise(task, ToastManagerPromiseOptions(
        loading = ToastMessage(ToastManagerUpdateOptions(data = Job(7), description = ReactNode("Saving…"))),
        success = ToastPromiseHandler { receipt -> ToastMessage("Saved ${receipt.name}") },
        error = ToastPromiseHandler { reason -> ToastMessage(reason.toJsErrorOrNull()?.message ?: "Save failed") },
    ))
```

Use `js.promise.Promise` and `js.errors.toJsErrorOrNull`. Strings become
descriptions. The success handler receives the resolved value. The caller
still handles rejection of the returned promise. Without a subscribed
Provider, the external manager returns the input promise and skips the handlers.

Both entry points expose the same four `val` operations. `add` returns the
toast ID. `update` accepts a patch or an updater that reads `ToastObject<Data>` and returns
`ToastManagerUpdateOptions<Data>`. A string ID cannot prove a more specific
type for the previous object. `close(id)` targets one toast and `close()` dismisses all.

```kotlin
val manager = Toast.createToastManager<Job>()
val id = manager.add(ToastManagerAddOptions(data = Job(7)))
manager.update(id) { previous ->
    ToastManagerUpdateOptions(title = ReactNode("Job ${previous.data?.id}"))
}
```

```kotlin
sealed external interface ToastManagerPromise<Data : Any> {
    operator fun <Value> invoke(
        promise: Promise<Value>,
        options: ToastManagerPromiseOptions<Value, Data>,
    ): Promise<Value>
}

@JsPlainObject
external interface ToastManagerPromiseOptions<in Value, out Data : Any> {
    val loading: ToastMessage<Data>
    val success: ToastPromiseHandler<Value, Data>
    val error: ToastPromiseHandler<JsErrorLike?, Data>
}
```

`ToastMessage<out Data>` extends
`ToastPromiseHandler<Any?, Data>`, so a static message fits all three
required options. Its factories accept a string (returning `ToastMessage<Nothing>`)
or typed update options. The `ToastPromiseHandler<in Input, out Data>`
factory accepts a synchronous `(Input) -> ToastMessage<Data>`. Loading cannot be a callback.

The [Toast adapter](../../buildSrc/src/main/kotlin/karakum/mui/BaseUiToast.kt)
checks the pinned contracts before generic substitution. Managers, options,
toasts, events and all eleven part states use `@JsPlainObject` with `val`.
Construct options with named factory arguments. An omitted property stays
absent from the patch, preserving the stored value.

| Type | ID | Transition status | Ref, height, limited and update key |
|---|---|---|---|
| `ToastObject<Data>` | Required `String` | Optional | Optional |
| `ToastManagerAddOptions<Data>` | Optional `String` | Optional, set by the store | Excluded |
| `ToastManagerUpdateOptions<Data>` | Excluded | Excluded | Excluded |

Provider accepts `ToastManager<*>?`. Root and Positioner require a star-projected
toast. `ToastRootToastObject<Data>` aliases `ToastObject<Data>`. Positioner and
manager positioning props share `anchor: Element?`, `side: Side?`, DOM props and
state helpers. Only the component takes `toast`. Pass the same object to both
Root and Positioner as in the [sample](../../playground/src/jsMain/kotlin/playground/samples/baseui/ToastSample.kt).
Base UI 1.9.0 reads only positioning defaults from `toast.positionerProps`.
Apply `className`, `style`, `render` and other DOM props directly to
`Toast.Positioner` or spread them onto the component explicitly.

Kotlin's `Any` also admits primitives. Prefer object data and use the same
type at the provider and hook, since React context cannot check that choice.
`actionProps` uses `ButtonHTMLAttributes<HTMLButtonElement>?`, which still
exposes `ref` through its DOM parent despite upstream's `ComponentPropsWithoutRef`.
General utility conversion, unrelated positioning unions and the swipe direction
prop remain open.

#### Accordion value API study

[BUI-061](../history/base-ui.md#bui-061--accordion-value-api-2026-12-22) implements
**variant B** from [BUI-060](../history/base-ui.md#bui-060--accordion-value-api-study-2026-12-22).
All five namespace values remain available. Root uses the public array alias
with an unbounded element type in both modes.
With `multiple = false`, a toggle produces an empty array or a singleton.

```kotlin
// Relevant declarations only
external object Accordion {
    val Root: FC<AccordionRootProps<*>>
    val Item: FC<AccordionItemProps>
}

typealias AccordionValue<Value> = ReadonlyArray<Value>

external interface AccordionRootProps<Value> : BaseUiDivProps {
    var value: AccordionValue<Value>?
    var defaultValue: AccordionValue<Value>?
    var multiple: Boolean?
    var onValueChange: ((value: AccordionValue<Value>, eventDetails: AccordionRootChangeEventDetails) -> Unit)?
}

@JsPlainObject
external interface AccordionRootState<out Value> {
    val value: AccordionValue<Value>
    val disabled: Boolean
}
```

Use explicit props to write either array. The same type reaches the callback
and the root's `className`, `style` and `render` state.

```kotlin
var expanded by useState<AccordionValue<Int>>(arrayOf(2))

Accordion.Root<AccordionRootProps<Int>> {
    multiple = true
    value = expanded
    onValueChange = { next, _ -> expanded = next }
    for (id in 1..3) {
        Accordion.Item {
            key = Key(id)
            value = id
            Accordion.Header { Accordion.Trigger { +"Section $id" } }
            Accordion.Panel { +"Content $id" }
        }
    }
}
```

Omit `value` for uncontrolled use. To close all panels in controlled mode,
pass `emptyArray<Int>()`. Explicit `null` is unsafe for `value`. Keep
`Accordion.Item { value = id }` non-generic as in Base UI. Supply each item
with a unique value of the root's element type. An omitted or null item value
generates a string ID. Use stable references for object and array values.
React children cannot enforce the root's type.

All five states form a closed `@JsPlainObject` family with `val` properties.
`AccordionItemState : AccordionRootState<Any?>` inherits the whole selection.
Header, Trigger and Panel retain that item state. Item takes only `disabled: Boolean?`
from Collapsible alongside its own `value: Any?` and `onOpenChange`. Panel takes
only `hiddenUntilFound` and `keepMounted` from Root. Both retain DOM props and
refs. The shared DOM parent still exposes `defaultValue: Any?` (gap 12).

To migrate an existing call that sets `defaultValue`, specialize Root with the
element type and infer the callback arguments. The [sample](../../playground/src/jsMain/kotlin/playground/samples/baseui/AccordionSample.kt)
uses `Accordion.Root<AccordionRootProps<String>>` for uncontrolled single selection
and `Accordion.Root<AccordionRootProps<Int>>` for controlled multiple selection.

#### Menu payload API

[BUI-045](../history/base-ui.md#bui-045--menu-payload-api-study-2026-12-16)
led to **variant B** in [BUI-046](../history/base-ui.md#bui-046--menu-payload-api-2026-12-16).
Menu retains the public component values and the explicit props syntax used by Radio and Toggle.
The following excerpt shows the relevant namespace members and flat alias.

```kotlin
external object Menu {
    val Root: FC<MenuRootProps<*>>
    val Trigger: FC<MenuTriggerProps<*>>

    class Handle<Payload>() {
        fun open(triggerId: String)
        fun close()
        val isOpen: Boolean
    }

    fun <Payload> createHandle(): MenuHandle<Payload>
}

typealias MenuHandle<Payload> = Menu.Handle<Payload>
```

`Payload` is invariant and unbounded. Both props interfaces expose
`var handle: MenuHandle<Payload>?`. The trigger also exposes `var payload: Payload?`.
Both extend `PropsWithChildren`. Only the root gets the `baseui.children` overload
for the function arm, following [ComboboxValue](../../mui-kotlin/src/jsMain/kotlin/baseui/ComboboxValue.ext.kt).

```kotlin
@JsPlainObject
external interface PayloadChildRenderParams<Payload> {
    val payload: Payload?
}

typealias PayloadChildRenderFunction<P> = (arg: PayloadChildRenderParams<P>) -> ReactNode?

fun <P> MenuRootProps<P>.children(block: PayloadChildRenderFunction<P>) {
    children = unsafeCast(block)
}
```

The adapter stores the original function. Base UI calls it with an object even
when its `payload` is undefined. Choose one source of children per root. JSX
reports an error and keeps the builder children if both are supplied.

For a `data class Row(val title: String)`, keep one handle per mounted root.
Inside a function component with `baseui.children` and `react.create` in scope,
the detached trigger and menu can be siblings.

```kotlin
val (rowMenu) = useState { Menu.createHandle<Row>() }

Menu.Trigger<MenuTriggerProps<Row>> {
    id = ElementId("row-1")
    handle = rowMenu
    payload = Row("Ada")
    +"Actions"
}

Menu.Root<MenuRootProps<Row>> {
    handle = rowMenu
    children { args ->
        Menu.Portal.create {
            Menu.Positioner {
                Menu.Popup {
                    Menu.Item { +(args.payload?.title ?: "No selection") }
                }
            }
        }
    }
}
```

- `Menu.Root { Menu.Trigger { +"Open" } }` continues to work. Existing explicit
  props type references need a type argument. A star projection cannot accept a
  non-null handle or payload. Use the concrete props type with both the builder
  and `.create`. A shared typed handle constrains each assignment. Kotlin cannot
  infer an inline trigger's payload type from its surrounding React context.
- Omit `handle` on an inline trigger that relies on context. The nullable Kotlin
  property models an optional JS property. Base UI checks for `undefined` and
  tries to read `handle.store` if passed an explicit `null`.
- Call `rowMenu.open("row-1")` or `rowMenu.close()` from an event handler or effect.
  A mounted root needs a matching registered trigger ID. Without a mounted root
  the methods have no effect. `isOpen` is a snapshot. Use `onOpenChange` for updates.
  The existing `actionsRef` has separate lifecycle operations.

**Submenus and exports.** `MenuSubmenuRootProps` now includes only the inherited
properties allowed by upstream and its own overrides. It keeps ordinary node
children, its own change callback and a single `closeParentOnEsc`. It no longer
extends `MenuRootProps` or accepts `handle`, `triggerId`, `defaultTriggerId` or
`modal`. The namespace verifier checks 25 component values, the handle class,
the factory and [`useFilter`](#menu-filter-api-study) through `@base-ui/react/menu`.

Tooltip, Preview Card and Popover have the same imperative signatures. Dialog
takes a nullable trigger ID and adds `openWithPayload`. AlertDialog and Drawer
extend Dialog's handle with separate brands.

#### Menu filter API study

[BUI-059](../history/base-ui.md#bui-059--menu-filter-api-2026-12-22) implements
**variant B** from [BUI-058](../history/base-ui.md#bui-058--menu-filter-api-study-2026-12-22).

```kotlin
// In the existing @JsModule("@base-ui/react/menu") namespace
external object Menu {
    fun useFilter(options: MenuFilterOptions = definedExternally): MenuFilter
}

// Alongside MenuHandle in Menu.types.kt
typealias MenuFilter = BaseUiFilter
typealias MenuFilterOptions = BaseUiFilterOptions
```

Like `Autocomplete.useFilter`, the factory can be called without options.
Each of `contains`, `startsWith` and `endsWith` infers its own item type.
The existing provider accepts a two-string predicate. A bound reference
adapts the optional third argument to that signature.

```kotlin
// Inside a function component with js.intl.Sensitivity and js.intl.base imported
data class Song(val title: String)
val song = Song("Café")
val matcher = Menu.useFilter(MenuFilterOptions(locale = "en", sensitivity = Sensitivity.base))
val matches = matcher.contains(song, "afe") { it.title }

Menu.FilterProvider {
    filter = matcher::startsWith
    Menu.Root { /* trigger, popup, input and list */ }
}
```

Omit `filter` for the provider's locale-aware substring search. An explicit
`filter = null` leaves filtering to the caller. The provider trims the query
and uses each item's label or rendered text. Pass custom objects directly to
the matcher with an optional converter. Neither `Item` nor the options depend
on the root's `Payload`. The existing `locale: Any? /* Intl.LocalesArgument */`
limitation stays shared with Autocomplete and Combobox.

The options factory accepts the same arguments as `AutocompleteFilterOptions`.
A prebuilt `ComboboxFilterOptions` is also assignable through its shared
parent. Only `Combobox.useFilter` handles the selection fields `multiple`
and `value`. Use the shared options for configuration across components.

#### Tooltip payload API

[BUI-048](../history/base-ui.md#bui-048--tooltip-payload-api-2026-12-22) implements **variant B** from [BUI-047](../history/base-ui.md#bui-047--tooltip-payload-api-study-2026-12-22).
The [Menu API](#menu-payload-api) and Tooltip share callback types. The distinct
`Tooltip.Handle<Payload>` class has the flat alias `TooltipHandle<Payload>`.
The public `FC<TooltipRootProps<*>>` and `FC<TooltipTriggerProps<*>>` remain available.
Both props expose `var handle: TooltipHandle<Payload>?` with the same invariant,
unbounded parameter as the trigger's `payload: Payload?`.

For `data class Hint(val text: String)` inside a function component, use
`baseui.children` and `react.create` with a stable handle.

```kotlin
val (tip) = useState { Tooltip.createHandle<Hint>() }

Tooltip.Trigger<TooltipTriggerProps<Hint>> {
    id = ElementId("save")
    handle = tip
    payload = Hint("Ctrl+S")
    +"Save"
}

Tooltip.Root<TooltipRootProps<Hint>> {
    handle = tip
    children { args ->
        Tooltip.Portal.create {
            Tooltip.Positioner {
                Tooltip.Popup { +(args.payload?.text ?: "No shortcut") }
            }
        }
    }
}
```

- `Tooltip.createHandle<P>()` and `Tooltip.Handle<P>()` both create a new instance.
  Use `tip.open("save")` and `tip.close()` from handlers or effects. The ID must
  match a mounted trigger sharing that instance. `isOpen` is a read-only snapshot.
  Keep `actionsRef` for the existing `close()` and `unmount()` lifecycle API.
- Reuse `PayloadChildRenderParams<P>` and `PayloadChildRenderFunction<P>` in a
  root-only `TooltipRootProps<P>.children` overload. Keep ordinary node children
  and the trigger's existing button props. Use one source of children per root.
  The callback receives an object even when the payload is absent. Closing alone
  is not a reliable signal that the last payload has cleared.
- Existing inline calls stay valid. Omit `handle` for context lookup. Passing
  explicit `null` can fail in `usePopupHandleStore`. Concrete props type arguments
  are required to assign a non-null handle. React context cannot enforce that
  independent props use the same payload type or the same handle instance.

[BaseUiPopup.kt](../../buildSrc/src/main/kotlin/karakum/mui/BaseUiPopup.kt) emits
`PayloadChildRenderFunction.kt` once for any combination of Menu, Tooltip, Preview Card and Popover. Each module
validates its own root and trigger signatures. Only `Handle` and `createHandle`
join the eight component values on `@base-ui/react/tooltip`.
[TooltipSample](../../playground/src/jsMain/kotlin/playground/samples/baseui/TooltipSample.kt)
keeps the controlled Provider example and adds three detached triggers.
[BUI-069](#tooltip-positioner-api-study) covers positioning inheritance.

#### Preview Card payload API

[BUI-051](../history/base-ui.md#bui-051--preview-card-payload-api-2026-12-22)
implements **variant B** from [BUI-050](../history/base-ui.md#bui-050--preview-card-api-study-2026-12-22).
Like [Tooltip](#tooltip-payload-api), Preview Card retains the public
`FC<PreviewCardRootProps<*>>` and `FC<PreviewCardTriggerProps<*>>`.
Ordinary node children and inline links keep their existing syntax.

```kotlin
PreviewCard.Root {
    PreviewCard.Trigger {
        href = "/guide"
        +"Guide"
    }
    PreviewCard.Portal {
        PreviewCard.Positioner { PreviewCard.Popup { +"Documentation" } }
    }
}
```

Use the JS class `PreviewCard.Handle<P>()`, its Kotlin alias
`PreviewCardHandle<P>` and the upstream factory `PreviewCard.createHandle<P>()`.
Both props expose `var handle: PreviewCardHandle<P>?`. The type parameter is invariant and
unbounded. Use concrete props for a non-null handle or payload, including
with `.create<PreviewCardTriggerProps<Page>>`. For `data class Page(val title: String)`
inside a function component, import `baseui.children` and `react.create`.

```kotlin
val (card) = useState { PreviewCard.createHandle<Page>() }
val link = useRef<HTMLAnchorElement>()

PreviewCard.Trigger<PreviewCardTriggerProps<Page>> {
    id = ElementId("guide")
    href = "/guide"
    ref = link
    handle = card
    payload = Page("Guide")
    +"Guide"
}
PreviewCard.Trigger<PreviewCardTriggerProps<Page>> {
    id = ElementId("index")
    href = "/"
    handle = card
    +"Index"
}
PreviewCard.Root<PreviewCardRootProps<Page>> {
    handle = card
    children { args ->
        PreviewCard.Portal.create {
            PreviewCard.Positioner {
                PreviewCard.Popup { +(args.payload?.title ?: "No preview") }
            }
        }
    }
}
button {
    onClick = { card.open("guide") }
    +"Open"
}
button {
    onClick = { card.close() }
    +"Close"
}
```

- Keep one stable handle per mounted root and share it with each detached link.
  Omit the inline trigger's handle for context lookup. Explicit `null` can fail
  in `usePopupHandleStore`. Kotlin checks payload types on assignment. It cannot
  check handle identity, the type supplied through React context or ID registration.
- `open(triggerId: String)` and `close()` take effect only while attached.
  An unknown nonempty ID throws on an attached root. Read `val isOpen: Boolean`
  for a snapshot and use `onOpenChange` for updates. Keep `actionsRef` for
  `close()` and `unmount()`.
- Only the root has `PreviewCardRootProps<P>.children(block: PayloadChildRenderFunction<P>)`.
  Its argument object always exists. Its read-only `payload: P?` can be absent
  initially or when switching to Index. Closing need not clear the last value.
  Use one source of children per root.
- Keep `BaseUiAProps`, its anchor ref, link attributes, typed state helpers and
  integer millisecond delays. **Separate compatibility decision** for
  `PreviewCardTriggerProps<P>.render` (gap 11). Its current
  `HTMLAttributes<HTMLElement>` hides `href`. The upstream third type argument
  warrants `AnchorHTMLAttributes<HTMLAnchorElement>`, as in [Form](#form-api),
  but changing the helper breaks explicitly typed callbacks. Keep its current
  signature for gap 4.

[BaseUiPreviewCard.kt](../../buildSrc/src/main/kotlin/karakum/mui/BaseUiPreviewCard.kt)
validates the callable root and the three-argument anchor trigger declaration.
[PreviewCardSample](../../playground/src/jsMain/kotlin/playground/samples/baseui/PreviewCardSample.kt)
keeps the controlled card and adds three detached links. With `Viewport`, size the
positioner using `--positioner-width` and `--positioner-height` to preserve its
dimensions when the popup becomes absolutely positioned. When an Open button
takes focus from a trigger, the sample lets the deferred blur finish before
calling `open`. These behaviors are local to the sample.

#### Popover payload API

[BUI-053](../history/base-ui.md#bui-053--popover-payload-api-2026-12-22)
implements **variant B** from [BUI-052](../history/base-ui.md#bui-052--popover-api-study-2026-12-22).
The eleven components and root actions from [BUI-029](../history/base-ui.md#bui-029--popover-2026-12-12)
remain available.

Like [Tooltip](#tooltip-payload-api) and [Preview Card](#preview-card-payload-api),
Popover exposes `Popover.Handle<P>()`, `typealias PopoverHandle<P> = Popover.Handle<P>`
and `Popover.createHandle<P>()`. Both props have `var handle: PopoverHandle<P>?`.
The trigger has `var payload: P?`. Keep `P` invariant and unbounded.
Use `FC<PopoverRootProps<*>>` and `FC<PopoverTriggerProps<*>>` so ordinary
`Popover.Root { Popover.Trigger { +"Open" } }` and component references still work.

**Controlled example with detached buttons.** For
`data class Page(val title: String)` inside a function component, import
`baseui.children` and `react.create`. Omit `open`, `triggerId` and the state
handler for an uncontrolled root.

```kotlin
val (panel) = useState { Popover.createHandle<Page>() }
var shown by useState(false)
var active by useState<String?>(null)

Popover.Trigger<PopoverTriggerProps<Page>> {
    id = ElementId("profile")
    handle = panel
    payload = Page("Profile")
    +"Profile"
}
Popover.Trigger<PopoverTriggerProps<Page>> {
    id = ElementId("index")
    handle = panel
    +"Index"
}
Popover.Root<PopoverRootProps<Page>> {
    handle = panel
    open = shown
    triggerId = active
    onOpenChange = { next, details ->
        shown = next
        active = if (next) details.trigger?.id?.toString() else null
    }
    children { args ->
        Popover.Portal.create {
            Popover.Positioner {
                Popover.Popup {
                    Popover.Title { +(args.payload?.title ?: "No selection") }
                    Popover.Close { +"Close" }
                }
            }
        }
    }
}
button {
    onClick = { panel.open("profile") }
    +"Open profile"
}
```

- Use one stable handle per mounted root. Omit the inline trigger's handle for
  context lookup. Explicit `null` can fail in `usePopupHandleStore`. Kotlin checks
  assignments, while React context, instance identity and ID registration remain
  runtime concerns. Update the ID even when switching keeps `open` true.
- Call `open(triggerId: String)` and `close()` from handlers or effects. Both
  are inert while detached. An unknown nonempty ID throws while attached.
  `val isOpen: Boolean` is a snapshot. Keep `actionsRef` for `close()` and `unmount()`.
- Keep ordinary `ReactNode?` children. The root alone gets
  `PopoverRootProps<P>.children(block: PayloadChildRenderFunction<P>)`.
  Supply one source of children. The argument object exists even before
  selection. Its `val payload: P?` can be absent or survive closing.
- **Source migration.** Explicit `PopoverRootProps` and `PopoverTriggerProps`
  references need a type argument. Use `<*>` for reading or ordinary props
  and concrete props for non-null handle or payload writes, including
  `Popover.Trigger.create<PopoverTriggerProps<Page>> { … }`. Keep the button
  ref, `nativeButton`, `disabled`, `openOnHover`, integer delays and state helpers.

[BaseUiPopover.kt](../../buildSrc/src/main/kotlin/karakum/mui/BaseUiPopover.kt)
validates the generic root function, callable trigger and button intersection.
Payload mappings apply only to Root and Trigger. The [sample](../../playground/src/jsMain/kotlin/playground/samples/baseui/PopoverSample.kt)
uses `--positioner-width` and `--positioner-height` to preserve the measured
size when `Viewport` takes the popup out of flow. Project opens on press,
Team also opens on hover and Index clears the payload. The separate `modal`,
positioning union and heading-tag gaps remain open.

#### Dialog family API study

**Variant B** from [BUI-054](../history/base-ui.md#bui-054--dialog-family-api-study-2026-12-22)
is implemented for [Dialog](../history/base-ui.md#bui-055--dialog-payload-api-2026-12-22),
[AlertDialog](../history/base-ui.md#bui-056--alertdialog-payload-api-2026-12-22) and
[Drawer](../history/base-ui.md#bui-057--drawer-payload-api-2026-12-22).

The three modules follow the [Popover](#popover-payload-api) pattern for component
values, flat aliases, invariant unbounded `P` and the shared payload callback.
The following excerpt shows the JS constructors and their inheritance.

```kotlin
external object Dialog {
    val Root: FC<DialogRootProps<*>>
    val Trigger: FC<DialogTriggerProps<*>>
    open class Handle<P>() {
        fun open(triggerId: String?)
        fun openWithPayload(payload: P)
        fun close()
        val isOpen: Boolean
    }
    fun <P> createHandle(): DialogHandle<P>
}
external object AlertDialog {
    class Handle<P>() : Dialog.Handle<P>
    fun <P> createHandle(): AlertDialogHandle<P>
}
external object Drawer {
    class Handle<P>() : Dialog.Handle<P>
    fun <P> createHandle(): DrawerHandle<P>
}

typealias DialogHandle<P> = Dialog.Handle<P>
typealias AlertDialogHandle<P> = AlertDialog.Handle<P>
typealias DrawerHandle<P> = Drawer.Handle<P>
```

- Each namespace exposes its own projected Root and Trigger values. Both props
  take `var handle` of the corresponding nullable handle type. Each trigger
  also has `var payload: P?`, a button ref and state helpers. Dialog accepts
  either derived handle with the same `P`. AlertDialog and Drawer each require
  their own handle. Keep a single stable instance per mounted root.
- Keep `PropsWithChildren` and add `children(block: PayloadChildRenderFunction<P>)`
  only on the three root props. The shared `@JsPlainObject` argument has
  `val payload: P?`. Use one source of children. A callback can run while closed.
- Keep `open`'s argument mandatory. Use a registered ID to select a trigger,
  `open(null)` to open without one, or `openWithPayload(value)` to supply fresh
  data without a trigger. Only a nullable `P` permits `openWithPayload(null)`.
  A missing ID opens without a trigger and warns in development. Detached
  calls have no effect. Read `isOpen` as a snapshot. Keep `actionsRef` for
  `close()` and `unmount()` with `preventUnmountOnClose()`.

**Controlled example.** Inside a function component with `data class Page(val title: String)`,
import `baseui.children` and `react.create`. The same pattern works with each
namespace and its corresponding props.

```kotlin
val (panel) = useState { Dialog.createHandle<Page>() }
var shown by useState(false)
var active by useState<String?>(null)

Dialog.Trigger<DialogTriggerProps<Page>> {
    id = ElementId("profile")
    handle = panel
    payload = Page("Profile")
    +"Profile"
}
button {
    onClick = { panel.openWithPayload(Page("Settings")) }
    +"Settings"
}
Dialog.Root<DialogRootProps<Page>> {
    handle = panel
    open = shown
    triggerId = active
    onOpenChange = { next, details ->
        shown = next
        active = if (next) details.trigger?.id?.toString() else null
    }
    children { args ->
        Dialog.Portal.create {
            Dialog.Popup {
                Dialog.Title { +(args.payload?.title ?: "No selection") }
                Dialog.Close { +"Close" }
            }
        }
    }
}
```

Update the ID on every accepted request, including switches while open.
Clear it on close even if the event carries the previous trigger. For a
confirmation tied to an item, supply the current item each time and check
it before confirming. In 1.9.0, closing and `open(null)` can retain the last
payload. Even `details.cancel()` can leave a new payload from `openWithPayload`.

**Source migration.** Ordinary `Dialog.Root { Dialog.Trigger { +"Open" } }`
still works. Omit the inline trigger's handle for context lookup. Explicit
references to any of the six props need `<*>` for common operations or a
concrete payload for writes, e.g. `Drawer.Trigger.create<DrawerTriggerProps<Page>> { … }`.
`AlertDialogTriggerProps<P>` loses its current `DialogTriggerProps` parent.
Kotlin cannot safely narrow a writable `handle`. Use `BaseUiButtonProps` for
helpers using only common button members, or overload helpers that need payloads.

**Scope.** The [popup adapter](../../buildSrc/src/main/kotlin/karakum/mui/BaseUiPopup.kt)
keeps the four anchored contracts separate. AlertDialog retains its fixed
dismissal policy, seven shared parts and actions alias. Drawer retains its
swipe and snap point APIs. `SwipeArea` stays independent of the payload.
The existing modal, focus, snap point and change reason typing gaps remain open.

#### Select root API

[BUI-034](../history/base-ui.md#bui-034--select-2026-12-16) implements the
[BUI-033 design](../history/base-ui.md#public-selectroot-follow-up). The public
`val Root: FC<SelectRootProps<*>>` shares its JS component with two Kotlin builders. Import
`baseui.Root` and `baseui.MultipleRoot` alongside `baseui.Select`. Each builder sets `multiple`
after the caller's block, including any props spread. Neither block exposes a writable flag.

```kotlin
Select.Root<City> {
    value = selectedCity
    itemToStringLabel = { it.name }
    onValueChange = { city, details -> selectCity(city, details.reason) }
}
Select.MultipleRoot<City> {
    value = selectedCities
    itemToStringLabel = { it.name }
    onValueChange = { cities, details -> selectCities(cities, details.reason) }
}
```

| Builder receiver             | `value` and `defaultValue` | First argument of `onValueChange` |
|------------------------------|----------------------------|-----------------------------------|
| `SelectSingleRootProps<V>`   | `V?`                       | `V?`                              |
| `SelectMultipleRootProps<V>` | `ReadonlyArray<V>?`        | `ReadonlyArray<V>`                |

Both modes receive `SelectRootChangeEventDetails`. Only `onOpenChange` gets
`SelectRootOpenChangeEventDetails` with `preventUnmountOnClose()`. The label, serialization
and equality callbacks use the element type. As in Toggle Group, Kotlin exposes the callback's
TS `Value[]` through a read-only view.

`SelectRootProps<V>` is sealed and limited to common props. Only internal subtypes combine
the public builder receivers with `SelectRootProps<V>` and a writable flag. This prevents
`.create<SelectMultipleRootProps<City>>` from bypassing mode selection. The public component
reference, `.create()` and `.create<SelectRootProps<City>>` accept common props. For standalone
elements with a selection, import `baseui.createRoot` or `baseui.createMultipleRoot` and call
`Select.createRoot<City> { … }` or `Select.createMultipleRoot<City> { … }`.
Dynamic modes need two branches. Unrestricted props spreads can still inject inconsistent
values or callbacks, as with other React components.

**Remaining limits.** Upstream uses `any` for item values, trigger/value state values and
the formatter argument. They are independent of the root's type. The `items` union retains
its TypeScript shape in a comment on `Any?` with typed `items` and `groupedItems` setters.
The portal container and popup final-focus unions also retain their TypeScript shapes in
comments. Gap 19 still covers the inherited `id` on Label and Item, which upstream omits.

#### Combobox API

[BUI-036](../history/base-ui.md#bui-036--combobox-2026-12-16) implements the
[BUI-035 design](../history/base-ui.md#bui-035--combobox-api-study-2026-12-16) for all 26 parts,
the three namespace functions and 12 metadata objects. Import the builders and factories
from `baseui` alongside `Combobox`, as for Select.

`Combobox.Root: FC<ComboboxRootProps<*, *>>` retains sealed common-only FC props and the
[Select](#select-root-api) mode split. The [collection property study](../history/base-ui.md#combobox-collection-property)
supports three overloads each for `Root`, `MultipleRoot`, `createRoot` and `createMultipleRoot`.
All accept only a props block. Assign `items` and `filteredItems` inside it. The projected
overload takes type parameters `<Item, Value, Row>`. Use `_` for `Row` to infer it from the
collection, or give its exact type.

| Call                         | Row in the arrays | Item passed to the filter | Selection element |
|------------------------------|-------------------|---------------------------|-------------------|
| `Root<City>`                 | `City`            | `City`                    | `City`            |
| `Root<City, Region>`         | `Region`          | `City`                    | `City`            |
| `Root<City, String, City>`   | `City`            | `City`                    | `String`          |
| `Root<City, String, Region>` | `Region`          | `City`                    | `String`          |

```kotlin
Combobox.Root<City> {
    items = cities
    filteredItems = matchingCities
    itemToStringLabel = { it.name }
    onValueChange = { city, _ -> selectCity(city) } // City?
}

// Region implements ComboboxGroupData<City> and can add metadata such as a label.
Combobox.Root<City, Region> {
    items = regions
    filteredItems = matchingRegions
    onValueChange = { city, _ -> selectCity(city) } // City?
}

// Keep static collections at module scope. Memoize dynamic ones by their source data.
val regionsByCode = Combobox.createItems(
    regions,
    CreateComboboxItemsOptions<City, String>(getValue = { it.code }, getLabel = { it.name }),
)
Combobox.MultipleRoot<City, String, _> {
    items = regionsByCode
    filter = { city, query, _ -> city.name.contains(query, ignoreCase = true) }
    onItemHighlighted = { code, details -> highlight(code, details.index) } // String?
    onValueChange = { codes, _ -> selectCodes(codes) } // ReadonlyArray<String>
}
```

- `Item` and `Value` are non-null. Single inputs and changes use `Value?`. Multiple inputs
  accept `ReadonlyArray<Value>?` and changes deliver `ReadonlyArray<Value>`. Selection equality,
  serialization and fallback labels use `Value`. Input changes always receive `String`.
- Both mode receivers expose `var filteredItems: ReadonlyArray<Row>?`. The array overloads
  also expose `var items: ReadonlyArray<Row>?`. For grouped arrays require
  `Group : ComboboxGroupData<Item>`. The projected overload exposes a non-null
  `var items: ComboboxItemCollection<Item, Value, Row>`. An explicit assignment is required
  by convention. Kotlin cannot enforce it in every props block. A later props spread can
  replace `items`, so assign it after any spreads. The builder sets `multiple` last.
  Omit `filteredItems` to use internal filtering. Omitting `filter` enables the built-in
  matcher. Explicit `filter = null` disables it.
- `createItems` has overloads for flat and grouped data and keys of type `String`,
  `Int`, `Double`, `Boolean` or `js.numbers.BigInt`. The invariant, opaque
  `ComboboxItemCollection<Item, Value, Row>` preserves a concrete group subtype through
  projection. The key constraint applies at the factory call.
  When data is unavailable, use `createItems<City>(options = options)` or
  `createItems<City, Region>(options = options)` so JS receives `undefined` for the data.
  Use unique keys. An array-valued `items` field marks a group at runtime.
- `ComboboxFilter` aliases `BaseUiFilter`. Its generic `contains`, `startsWith` and `endsWith`
  methods and collator options are shared with Autocomplete and [Menu](#menu-filter-api-study).
  Combobox's `useFilter` adds `multiple` and
  upstream `value?: any`. `useFilteredItems<T>()` returns a read-only view of the current
  top-level rows. The caller chooses `T` (source item or group). List renderers receive
  source rows and `Combobox.Item.value` takes the derived key for projected collections.
  `List` and `Value` support node or callback children. `Collection` requires a callback.
- The root adapter validates the private `AriaCombobox` declarations, omissions and public
  replacements (gaps 6, 7, 14 and 19). Change details include optional `isItemPress` and cancellation. Only open
  details add `preventUnmountOnClose()`. Highlight details carry a reason, native event and
  `index: Int` (`-1` on clear), without cancellation. The root limit and item index use `Int`.

**Remaining limits.** Independent child renderers, item values and the hook's current
selection keep upstream `any`. React input value and default input value accept a string,
string array or number. Their Kotlin properties retain the union as a comment on `Any?`,
as do locale arguments, popup focus targets and the portal container. The input change
callback receives a string. Gap 19 covers the inherited `id` on Label and Item.

#### Autocomplete API

[BUI-038](../history/base-ui.md#bui-038--autocomplete-2026-12-16) implements
[variant C](../history/base-ui.md#bui-037--autocomplete-api-study-2026-12-16).
The public `Autocomplete.Root: FC<AutocompleteRootProps<*>>` uses the
[Combobox](#combobox-api) calling convention. The sealed common props expose text and
item callbacks. Two public subtypes add the arrays. Both are valid props for the FC,
including React's standard `.create<P>`. Base UI sets `selectionMode = 'none'` internally.
There is no selection flag to write after a props spread.

| Root or createRoot | Props                                        | items                   | filteredItems            |
|--------------------|----------------------------------------------|-------------------------|--------------------------|
| `<City>`           | `AutocompleteFlatRootProps<City>`            | `ReadonlyArray<City>?`  | `ReadonlyArray<City>?`   |
| `<City, Region>`   | `AutocompleteGroupedRootProps<City, Region>` | `ReadonlyArray<Region>` | `ReadonlyArray<Region>?` |

Import `baseui.Root` and `baseui.createRoot` for the short forms. Use explicit item and
group types to preserve custom group fields. An unparameterized `Root { }` supports common
props and children, including manually rendered items.

```kotlin
Autocomplete.Root<City> {
    items = cities
    value = query
    mode = AutocompleteRootMode.both
    autoHighlight = AutocompleteRootAutoHighlight.always
    itemToStringValue = { it.name }
    onValueChange = { text, _ -> setQuery(text) }
    onItemHighlighted = { city, details -> preview(city?.name, details.index) }
    Autocomplete.Input {}
}

// Region implements AutocompleteGroupData<City> and can carry a title.
Autocomplete.Root<City, Region> {
    items = regions
    filteredItems = matchingRegions
    itemToStringValue = { it.name }
    onItemHighlighted = { city, _ -> previewCity(city) }
}
```

- The bounds are `Item : Any` and `Group : AutocompleteGroupData<Item>`.
  `AutocompleteGroupData` aliases `ComboboxGroupData`. A group has an `items` array. The grouped overload
  requires `items` by convention. Kotlin cannot enforce assignment or exclude a leaf with
  the reserved array field. Keep array assignments after any props spreads.
- `onValueChange` and the callback form of `Value.children` receive `String`.
  `value` and `defaultValue` follow React input props (`Any?` with the string, number
  and string-array union recorded). Use strings in examples. This widening also accepts
  invalid objects. `filter` and `itemToStringValue` receive the leaf, and
  `onItemHighlighted` receives `Item?`. The limit and indices use `Int`.
- `mode` and `autoHighlight` are Seskar unions. Modes `list` (default) and `both` filter
  the source rows. Modes `inline` and `none` show static rows. Keyboard highlights preview
  the label in `both` and `inline`. The separate Boolean prop `inline` places the list in
  the page. Use the constants on `AutocompleteRootAutoHighlight` for the two JS booleans
  and the string `always`.
- The adapter checks the 34 public props against the private AriaCombobox contract and
  public overrides. Reasons and highlight details are shared with Combobox. Change details
  omit `isItemPress`. Only open details add `preventUnmountOnClose()`. Actions expose
  `close()` and `unmount()`.
- The 15 shared props/state pairs alias Combobox types and reuse their helpers.
  Independent item and row renderers retain upstream `any`. Item still inherits `id`
  (gap 19). The two hooks are `useFilter` (core matching with `BaseUiFilterOptions`)
  and `useFilteredItems<T>(): ReadonlyArray<T>`. Choose the source row type for `T`.

#### Form API

[BUI-039 study and alternatives](../history/base-ui.md#bui-039--form-api-study-2026-12-16).
Variant B uses the named export from `@base-ui/react/form` directly, like `RadioGroup`.
The declarations preserve the record bound and React's standard builders.

```kotlin
typealias FormValues = ReadonlyRecord<String, Any?>
typealias FormErrors = ReadonlyRecord<String, FormError>

external interface FormProps<Values : FormValues> : BaseUiFormProps {
    var validationMode: FormValidationMode?
    var errors: FormErrors?
    var onFormSubmit: ((values: Values, details: FormSubmitEventDetails) -> Unit)?
    var actionsRef: RefObject<FormActions>?
}

external val Form: FC<FormProps<*>>
```

Use an external interface for the submitted JS object. Keep possibly absent fields nullable.
The interface describes the expected names and values. Kotlin cannot verify them against
the mounted fields. The default receiver supports `values["email"]` as `Any?`.

```kotlin
external interface LoginValues : FormValues {
    val email: String
    val confirm: String
}

val Login = FC<Props> {
    val actions = useRef<FormActions>()
    Form<FormProps<LoginValues>> {
        actionsRef = actions
        validationMode = FormValidationMode.onBlur
        onFormSubmit = { values, _ -> println(values.email) }

        Field.Root {
            name = "email"
            Field.Control {}
        }
        Field.Root {
            name = "confirm"
            validate = { value, values ->
                if (value == values["email"]) null else FieldValidationResult("Emails differ")
            }
            Field.Control {}
            Field.Error {}
        }
    }
}
```

- `Form { onFormSubmit = { values, _ -> println(values["email"]) } }` needs no type argument.
  Use `Form.create<FormProps<LoginValues>> { ... }` for a standalone element. A local
  `typealias LoginFormProps = FormProps<LoginValues>` also permits `Form<LoginFormProps> { ... }`.
- Preserve the DOM ref, React `onSubmit` and the form-specific render argument
  `FormHTMLAttributes<HTMLFormElement>`. Use plain objects for the empty `FormState` and
  `FormSubmitEventDetails` with read-only `event: Event` and `reason: FormSubmitEventReason`
  (only `none`). The details have no cancellation methods.
- Share `FormValidationMode` (`onSubmit` by default, `onBlur`, `onChange`). A field override wins.
  Use `FormActions.validate(fieldName: String = definedExternally)` for all fields or one by name.
  Type `FieldRootProps.actionsRef` as `RefObject<FieldRootActions>?` with parameterless `validate()`.
- Model `FormError` as a sealed union with inline factories for `String` and `ReadonlyArray<String>`.
  For example, `errors = recordOf("email" to FormError("Taken"), "code" to FormError(arrayOf("Short", "Invalid")))`.
  Preserve the JS string or array for each key.
- Keep `Field.Root` independent. Type `validate` as
  `((value: Any?, formValues: FormValues) -> FieldValidationResult?)?`.
  Use `typealias FieldValidationResult = PromiseResult<FormError?>` with inline factories for
  single and multiple messages. Return `null` for success or a `js.promise.Promise<FormError?>`
  for asynchronous validation. A pending promise cannot block submission. Existing call sites
  should replace raw modes such as `"onChange"` with `FormValidationMode.onChange` and wrap
  error messages in `FieldValidationResult(...)`. Read validation results through the
  [Field validity API](#field-validity-api-study).

#### useRender API

[BUI-041 study and alternatives](../history/base-ui.md#bui-041--userender-api-study-2026-12-16).
Variant C keeps one internal JS import of `useRender` and an internal `@JsPlainObject`
`UseRenderParameters<S>` with seven read-only properties. The generator builds four public Kotlin
overloads from the same parameter list. Each calls the hook exactly once, even when disabled.

| State argument | `enabled` argument | Callback state   | Kotlin result      |
|----------------|--------------------|------------------|--------------------|
| omitted        | omitted            | `UseRenderState` | `ReactElement<*>`  |
| `state: S`     | omitted            | `S`              | `ReactElement<*>`  |
| omitted        | `enabled: Boolean` | `UseRenderState` | `ReactElement<*>?` |
| `state: S`     | `enabled: Boolean` | `S`              | `ReactElement<*>?` |

The typed overloads require `S : UseRenderState`. The empty base and consumer state
interfaces use `@JsPlainObject`. Keep omitted arguments undefined. An explicit `true`
still selects the nullable overload since Kotlin has no Boolean literal types. Omit
the flag for an unconditional element. Use the normal React `+` operator inside an FC.

```kotlin
@JsPlainObject
external interface BadgeState : UseRenderState {
    val active: Boolean
}

val Badge = FC<Props> {
    var visible by useState(true)
    val buttonRef = useRef<HTMLButtonElement>()
    val element: ReactElement<*> = useRender(
        defaultTagName = ReactHTML.button,
        ref = UseRenderRef(buttonRef),
        props = unsafeJso<ButtonHTMLAttributes<HTMLButtonElement>> {
            children = ReactNode("Toggle badge")
            onClick = { visible = !visible }
        },
    )
    +element

    +useRender(
        state = BadgeState(active = true),
        enabled = visible,
        props = UseRenderProps(recordOf("children" to "Status")),
        render = RenderProp { props, state ->
            ReactHTML.span.create {
                +props
                title = if (state.active) "Active" else "Idle"
            }
        },
    )
}
```

- `defaultTagName: IntrinsicType<*>?` accepts React HTML and SVG tags. The default is
  `div`. Keep `ref: UseRenderRef<*>?` with inline factories for `Ref<E>` and
  `ReadonlyArray<Ref<E>>`, where `E : Element`. Upstream allows `render` to change
  the final node. The caller must keep the actual element and ref compatible.
- Accept React `Props` directly. Provide `UseRenderProps(record)` and `UseRenderState(record)`
  for JS dictionaries. Use concrete React props interfaces for `UseRenderElementProps` at call sites.
  Compose the desired React props with a `UseRenderComponentProps<S, P>` mixin
  containing `var render: RenderProp<S, P>?`. Kotlin cannot derive an interface
  from `ComponentPropsWithRef<T>` or extend a type parameter.
- Preserve the two type-only exports as `HTMLProps<E>` (React `HTMLAttributes<E>`)
  and `ComponentRenderFn<P, S>` (`(P, S) -> ReactElement<*>`). The sealed union
  `RenderProp<S, P>` has inline factories for an element and a callback.
  `UseRenderRenderProp<S>` specializes it to `HTMLProps<HTMLElement>`. Base UI merges
  a fixed element's props. A callback forwards the supplied props itself, including
  ref and children. See [gap 11](#open-gaps-in-the-generated-output).
- With state, expose `stateAttributesMapping` as a read-only string-keyed record of
  `(Any?) -> ReadonlyRecord<String, String>?`. Each function receives one property
  value. Returning `null` suppresses that attribute. Kotlin cannot correlate a string
  key with `State[Property]` in this record. Misspelled keys still compile.

**Regression checks.** Resolve the local value star export separately from the
type-only re-export. Check the installed aliases, mapping and conditional return,
and verify exactly one runtime binding. On `#/baseui/use-render`, exercise
both render arms, prop precedence, state attributes, ref attachment and cleanup,
and enabled changes across renders. Repeat on `#/all`. Keep the existing
component helpers stable.

#### mergeProps API

[BUI-043 study and alternatives](../history/base-ui.md#bui-043--mergeprops-api-study-2026-12-16).
Variant C uses the concrete React props interface `P : Props` throughout, as in
[useRender](#userender-api). An intrinsic tag or FC cannot supply the TypeScript
`ComponentPropsWithRef<T>` lookup in Kotlin. Keep the tag on `useRender`.

```kotlin
typealias ButtonProps = ButtonHTMLAttributes<HTMLButtonElement>

val Action = FC<ButtonProps> { props ->
    val defaults = unsafeJso<ButtonProps> {
        className = ClassName("action")
        onClick = { /* internal action */ }
    }
    val merged = mergeProps(defaults, props)
    +useRender(defaultTagName = ReactHTML.button, props = merged)
}

val save = Action.create {
    onClick = { event -> makeEventPreventable(event).preventBaseUIHandler() }
    +"Save"
}
```

**Fixed inputs.** Accept two through five objects. The first two argument positions
are required. Use `P?` for optional values and `undefined` for missing inputs.
Generate a trailing getter overload for each arity with a non-null first `P`,
zero to three intermediate `P?` arguments and a final `(P) -> P`. All return `P`.
A getter receives the accumulated props and **replaces** them with its result.
Use `+previous` to retain fields. A getter that replaces an event handler owns its
chaining and prevention logic.

```kotlin
fun withTitle(defaults: ButtonProps, props: ButtonProps): ButtonProps =
    mergeProps(defaults, props) { previous ->
        unsafeJso<ButtonProps> {
            +previous
            title = previous.title ?: "Save"
        }
    }
```

**Mixed inputs and arrays.** Use an invariant sealed union `MergePropsInput<P>`
with inline factories for `P` and `(P) -> P`. They preserve the original JS values.
One public external `mergeProps` accepts two to five nullable union inputs, with
`definedExternally` defaults for the final three. Use this form for a first or middle
getter and multiple getters. Wrap every present input in that call.
`mergePropsN` accepts one `ReadonlyArray<MergePropsInput<P>?>` or, via a Kotlin
overload, one `ReadonlyArray<P?>`. Keep the upstream fixed and array calls distinct.

```kotlin
fun compose(a: ButtonProps, b: ButtonProps, c: ButtonProps): ButtonProps =
    mergeProps(
        MergePropsInput(a),
        MergePropsInput { previous -> withTitle(previous, b) },
        MergePropsInput(c),
    )

fun combine(items: ReadonlyArray<ButtonProps>): ButtonProps = mergePropsN(items)
```

- Pin `P` explicitly when different argument types could infer a common supertype.
  Use a typed absent value when all inputs are `undefined`, and
  `mergePropsN(emptyArray<ButtonProps>())` for an empty array. Empty input and the
  first getter can see an empty object. Use props with optional fields in these
  cases. Required custom fields need an actual source. Treat input and returned
  props as read-only. The empty result is shared and later merges can mutate a
  getter result, so return a fresh object when transforming props.
- `mergeClassNames(ourClassName: ClassName?, theirClassName: ClassName?): ClassName?`
  uses `web.cssom.ClassName` directly. Base UI concatenates classes and calls event
  handlers from right to left.
  Rightmost ordinary properties, refs and conflicting style fields win. Use
  `UseRenderRef` for attaching several refs.
- `makeEventPreventable<E : SyntheticEvent<*, *>>(event: E): BaseUIEvent<E>`
  augments the same JS object. The external view exposes `preventBaseUIHandler()`
  and `val baseUIHandlerPrevented: Boolean?`. An inline `asSyntheticEvent(): E`
  recovers the precise original event type. Keep the existing `BaseUIMouseEvent`
  API stable. Kotlin cannot remap every handler in `P` to an intersection.
  Avoid adding a prevention method to every React event. Prevention skips earlier
  merged handlers and leaves the browser default action alone.

**Regression checks.** Share local star discovery with BUI-042 and keep separate
entry contracts. Validate all four `mergeProps` signatures together before the
simple function path rejects overloads. Validate the other functions, the input
union and the underlying event types. Expect four named runtime bindings from
`@base-ui/react/merge-props`. Keep aliases and Kotlin helpers out of the runtime
report. Test inference and invalid calls from a separate consumer. On
`#/baseui/merge-props` and `#/all`, verify object and getter order, class/style
precedence, ref replacement, React event prevention versus `preventDefault()`,
non-event callbacks, arrays and composition with `useRender`. Recheck
`#/baseui/use-render` after changing star discovery.

### Group 5 — FINAL — RETIREMENT: remove the old target after its consumers move

This is last because of compatibility dependencies, separately from group 4's design uncertainty.

- [ ] Migrate the four generated Material references to `mui.base`: `Snackbar.kt`
  (`ClickAwayListenerProps`), `Autocomplete.kt` (`UseAutocompleteProps`), `Popper.kt` (`PopperProps`),
  and `Orientation.kt` (typealias). Their replacement must match Material's own typings;
  similarly named Base UI components are not automatically compatible parents.
- [ ] Migrate `playground/src/jsMain/kotlin/playground/samples/base/SliderStylingSample.kt` from the old Slider/sliderClasses.
- [ ] Resolve the legacy `RuntimeHooksSample.kt` coverage (14 named hooks and two transition
  components) together with its `TransitionFixture.kt` import from `@mui/base/useTransition`.
- [ ] Audit remaining generator mappings and downstream consumers, then remove the old generation
  target and npm dependency. Until then `@mui/base@5.0.0-beta.70` remains alongside Base UI.
- [ ] Run the complete build/reproducibility checks and browser verification of migrated consumers.

### Scheduling and completion rules

- Resume the first unfinished task whose prerequisites are satisfied. Within each group, satisfy prerequisites before taking
  their consumers. If a task requires group 4 design work, mark that feature blocked and continue
  with the next independent task; promote only the prerequisite needed to unblock it.
- Treat **module integrated** and **API complete** as separate milestones. An allow-list entry,
  `Any?` fallback, or sample cast does not close a type-fidelity issue. Do not add silent widening
  solely to keep a module in an earlier group.
- Reassess a module's group when its emitted output or browser behavior reveals a new dependency.
  Known incorrect declarations still need fixes or an explicit open issue; deferral changes the
  schedule, not the completion criteria.
- For every addition: change the generator, inspect both new and existing output, compile library
  and playground, verify clean regeneration, render the sample in a browser, review the final diff,
  and update this backlog. Preserve the stable gap numbers above when changing scheduling.

## What only the sample can catch

`:mui-kotlin:compileKotlinJs` type-checks the declarations against each other. The playground adds
call-site coverage, which CI checks by compiling it. The runtime observations below require browser
interaction; compiling the sample alone does not verify them:

- **Call-site resolution of the `.ext.kt` helpers.** `className { … }` has to resolve to the extension
  function and not to the inherited `className: Any?` property it shadows. Nothing in `mui-kotlin`
  exercises that, since the helpers are only usable from outside.
- **That the namespace object's keys exist at runtime.** `external object Menu { val Popup: … }` compiles
  whatever the module actually exports; only mounting a part proves the mapping. The Menu sample uses all
  25 components, so a key that stops existing takes the page down rather than failing at some user's call site.
- **That portal props work at runtime.** The Menu sample passes a container to `Menu.Portal`.
  Its props now come from the upstream element-props parent. The unused `FloatingPortalProps`
  stub has no runtime coverage.
- **That a member reaches the right declaration when two are in scope.** `SliderValueProps` redeclares
  `children` over the one it inherits from the per-tag parent, with a different type; only assigning a
  lambda and watching Base UI call it proves the redeclaration is what a call site binds to.

`slider` also showed the sample catching a plain rendering fault the DOM assertions did not: giving
`Slider.Track` a `render` callback without a `className` produced a zero-width, invisible track. Take a
screenshot, not only a `querySelector` dump.

**Check imperative actions at runtime.** BUI-040 types both `FieldRootProps.actionsRef`
and `FormProps.actionsRef`. The samples also exercise the handles populated by Base UI.
Check that `validate()` triggers validation and that `FormActions.validate(name)` limits it
to the named field.

Two caveats for whoever extends the sample. `Menu.Viewport` is not decoration — mounting it sets
`hasViewport`, which switches the positioner to its `adaptiveOrigin` middleware, and it is meant to wrap
the popup's content rather than sit beside it. And samples no longer need stacking-context workarounds
against each other: each one renders alone on its own route (`#/baseui/menu`), and in `#/all` every
sample body is a `position: relative` frame without a `z-index`. If a click still lands somewhere
unexpected, `document.elementFromPoint` over the target is how that gets diagnosed.

## Repository note: running the playground

`./gradlew :playground:jsViteDev` in the background, then `http://localhost:5173/` (vite's default port;
its root is the generated `kotlin` directory). Read the port out of the task's own output rather than
assuming it: vite takes the next free one if 5173 is occupied by an earlier run, and the stale server on
5173 will happily keep serving the previous bundle.

**`:playground:compileKotlinJs` alone does not update what the dev server serves.** The bundle vite reads
is produced by `:playground:jsDevelopmentExecutableCompileSync`, so a code change needs that task and
then a page reload — otherwise the browser keeps showing the previous build, which looks exactly like the
change not working.

Do not run `:mui-kotlin:generateDeclarations` on its own either: `formatDeclarations` hangs off the
`compileKotlinJs` chain, so a standalone run leaves the whole generated tree unformatted and `git status`
shows hundreds of files of pure formatting churn. Finish with `:mui-kotlin:compileKotlinJs`.

## Repository note: the generated tree is now reproducible

It previously was not. The generator emits Kotlin with no indentation and `X:` instead of `X :`, and
readable output depended on running an IDE reformat by hand — so the committed tree could not be
reproduced from the generator, and every regeneration showed ~520 files of pure formatting churn that
masked real changes.

The pipeline now formats `src/jsMain/kotlin` itself
(`generateDeclarations` → `formatDeclarations` → `compileKotlinJs`), so **a regeneration produces a
byte-identical tree** — verified by hashing it across two runs. A non-empty diff under
`mui-kotlin/src/jsMain/kotlin` now means something actually changed, and is worth reading.

The formatter is **IntelliJ IDEA's own**, run headless:

    format.sh -s gradle/idea-code-style.xml -charset UTF-8 -r -m '*.kt' <tree>

so a local IDEA is a build requirement. It is found automatically in the user's and system-wide
Applications directories on macOS; `idea.home` (in `~/.gradle/gradle.properties`, or `-Pidea.home=…`) or
`$IDEA_HOME` names a different one, and finding two installations is an error rather than a guess. `IDEA_PROPERTIES` points
the spawned IDE at `build/idea-format/`, which is not optional: without it the run collides with the
desktop IDE's locked configuration directory and dies with "Only one instance of IDEA can be run at a
time", so a build could not be started from the IDE that has the project open. The isolation also keeps
third-party plugins and personal settings out of the output.

CI builds with `-Pdeclarations.skip=true` and checks compilation of the committed declarations.
Verify regeneration locally with the IDEA formatter and compare the output with the committed tree:

    ./gradlew :mui-kotlin:compileKotlinJs && git diff --exit-code -- mui-kotlin/src/jsMain/kotlin

The build logs the formatter version so changes after an IDE upgrade can be traced. The
2026-11-30 status check reproduced all 875 committed files with `IU-263.7307.353`.

**The formatter cannot insert trailing commas.** It honours `ALLOW_TRAILING_COMMA` when deciding how to
wrap — which is why chopped lists are one element per line — but inserting the comma is a post-format
cleanup step that the command-line entry point does not run. `IdeaFormatTask` adds it afterwards, in the
24 files that hold such a list; without that, ⌥⌘L on those files would dirty a freshly built tree.

This replaced **ktfmt** (via Spotless), which had replaced a by-hand IDE reformat. ktfmt was chosen over
ktlint because ktlint enforces a style policy that generated code cannot satisfy at the source: it rejects
the inline `/* … */` markers recording the original TypeScript type (`var side: Any? /* Side */`) and the
lowercase `@JsValue` union members whose names must mirror the JavaScript API — 47 unfixable violations,
and suppressing those rules still left 3551 KDoc blocks with the opening `/**` at column 0. ktfmt had no
rules to satisfy. It was dropped because its layout is not the IDE's — switching changed 582 of the 653
files — so ⌥⌘L dirtied the tree and the committed tree could not survive one. Chaining the two cannot reconcile that
— IDEA's formatter re-indents and wraps overlong lines but never re-joins lines another tool has already
broken, so whichever runs last does not win.

One thing ktfmt did is consequently no longer done: KDoc is not reflowed to a column limit, nor are its
block tags reordered, so the committed tree preserves upstream's own wrapping and `@default`/`@param`
order.

Imports, which ktfmt also tidied, are handled by the generator instead. `inIdeaImportOrder` sorts them the
way Optimize Imports does — plain lexicographic on the full path, uppercase before lowercase, so `react.FC`
sorts above `react.dom.html.HTMLAttributes` — because `format` lays out code but leaves the import list
alone. IDEA's default layout additionally moves `java.**`, `javax.**` and `kotlin.**` into trailing groups
of their own; the tree contains none, so that part is unimplemented and fails loudly if one appears rather
than guessing. `retainReferencedImports` then drops an import naming the file's own package, or one whose
short name is referenced nowhere in the file. Both import mechanisms over-produce: `DEFAULT_IMPORTS` is keyed on a plain substring,
so `Element` fired inside `HTMLDivElement` (201 times) and `Event` inside `MouseEventHandler` (62), and
`resolveImportedFqns` skips `import` lines when looking for a real occurrence but not comments, so an FQN
appearing only inside a `/* … */` TypeScript marker left an import behind. Pruning after the fact rather
than tightening the triggers keeps the change subtractive: a trigger that stopped firing would silently
lose a needed import, whereas this can only drop one nothing refers to, and `compileKotlinJs` runs on the
result.

Only `mui-kotlin/src/jsMain/kotlin` is in scope — hand-written code (`buildSrc`, `playground`) is
deliberately left alone so that adding the formatter did not reformat anything a human wrote.
