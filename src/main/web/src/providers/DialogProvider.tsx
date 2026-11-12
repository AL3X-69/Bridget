import {createContext, type FC, type HTMLInputTypeAttribute, type ReactNode, useContext, useState} from "react";
import SimpleInputDialog from "../components/modals/SimpleInputDialog.tsx";

type DialogResponse<T> = Promise<[T, () => void]>;
type FullDialogResponseHandler<T> = (q: string, type?: HTMLInputTypeAttribute) => DialogResponse<T>;
type DialogResponseHandler<T> = (q: string) => DialogResponse<T>;

interface DialogContextValue {
    open: boolean,
    ask: FullDialogResponseHandler<string>,
    askNumber: DialogResponseHandler<number>
}

const DialogContext = createContext<DialogContextValue>({
    open: false,
    ask: Promise.reject,
    askNumber: Promise.reject
});

const DEFAULT = {
    open: false,
    q: null,
    f: null,
    type: "text"
};

const noop = () => {};

const DialogProvider: FC<{children: ReactNode}> = ({children}) => {
    const [ctx, setCtx] = useState<{
        open: boolean,
        q: string | null,
        f: ((r: string) => void) | null,
        type: HTMLInputTypeAttribute
    }>(DEFAULT);

    const handleClose = () => setCtx(DEFAULT);
    const ask: FullDialogResponseHandler<string> = (q, type) => new Promise(resolve => {
        setCtx({
            open: true,
            q,
            f: (r:string) => resolve([r, handleClose]),
            type: type || "text",
        });
    });

    return (
        <DialogContext.Provider value={{
            open: ctx.open,
            ask,
            askNumber: (q) => ask(q).then(r => [parseInt(r[0]), r[1]]),
        }}>
            {children}
            <SimpleInputDialog
                query={ctx.q || ""}
                open={ctx.open}
                processResult={ctx.f || noop}
                type={ctx.type}
                handleClose={handleClose}/>
        </DialogContext.Provider>
    );
};

export default DialogProvider;

export const useDialog = () => useContext(DialogContext);
