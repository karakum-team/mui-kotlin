package karakum.mui

import java.io.File

internal fun validateBaseUiDialogPayload(root: File, trigger: File) {
    root.requireBaseUiDeclarations(
        "export declare const DialogRoot: <Payload>(props: DialogRoot.Props<Payload>) => React.JSX.Element;",
        "export interface DialogRootProps<Payload = unknown> {",
    )
    trigger.requireBaseUiDeclarations(
        "export declare const DialogTrigger: DialogTrigger;",
        "export interface DialogTrigger { <Payload>(componentProps: DialogTriggerProps<Payload> & React.RefAttributes<HTMLElement>): React.JSX.Element; }",
        "export interface DialogTriggerProps<Payload = unknown> extends NativeButtonProps, BaseUIComponentProps<'button', DialogTriggerState> {",
    )
}
