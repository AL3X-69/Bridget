import {createContext, FC, ReactNode, useContext, useState} from "react";
import SimpleInputDialog from "../components/modals/SimpleInputDialog.tsx";

interface DialogContextValue {
    open: boolean,
    ask: (q: string) => Promise<[string, () => void]>
}

const DialogContext = createContext<DialogContextValue>({
    open: false,
    ask: Promise.reject
});

const DEFAULT = {
    open: false,
    q: null,
    f: null
};

const noop = () => {};

const DialogProvider: FC<{children: ReactNode}> = ({children}) => {
    const [ctx, setCtx] = useState<{
        open: boolean,
        q: string | null,
        f: ((r: string) => void) | null
    }>(DEFAULT);

    const handleClose = () => setCtx(DEFAULT);

    return (
        <DialogContext.Provider value={{
            open: ctx.open,
            ask: (q) => new Promise(resolve => {
                setCtx({
                    open: true,
                    q,
                    f: (r:string) => {
                        resolve([r, handleClose])
                    }
                })
            })
        }}>
            {children}
            <SimpleInputDialog
                query={ctx.q || ""}
                open={ctx.open}
                processResult={ctx.f || noop}
                handleClose={handleClose}/>
        </DialogContext.Provider>
    );
};

export default DialogProvider;

export const useDialog = () => useContext(DialogContext);
