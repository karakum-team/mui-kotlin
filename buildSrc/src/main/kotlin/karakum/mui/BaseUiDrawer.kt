package karakum.mui

import java.io.File

internal fun validateBaseUiDrawerPayload(root: File, trigger: File) {
    root.requireBaseUiDeclarations(
        "export declare function DrawerRoot<Payload = unknown>(props: DrawerRoot.Props<Payload>): React.JSX.Element;",
    )
    trigger.requireBaseUiDeclarations(
        "export declare const DrawerTrigger: DrawerTrigger;",
        "export interface DrawerTrigger { <Payload>(componentProps: DrawerTriggerProps<Payload> & React.RefAttributes<HTMLElement>): React.JSX.Element; }",
        "export interface DrawerTriggerProps<Payload = unknown> extends NativeButtonProps, BaseUIComponentProps<'button', DrawerTriggerState> {",
    )
}
