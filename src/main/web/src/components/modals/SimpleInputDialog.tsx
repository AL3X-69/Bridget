import {FC, HTMLInputTypeAttribute, useState} from "react";
import {Button, Dialog, DialogActions, DialogContent, DialogContentText, DialogTitle, TextField} from "@mui/material";

interface SimpleInputDialogProps {
    query: string,
    open: boolean,
    processResult: (s: string) => void,
    handleClose: () => void,
    description?: string,
    required?: boolean,
    fieldText?: string,
    type?: HTMLInputTypeAttribute
}

const SimpleInputDialog: FC<SimpleInputDialogProps> = (props) => {
    const [value, setValue] = useState("");
    let working = false;

    return (
        <Dialog open={props.open} onClose={props.handleClose}>
            <DialogTitle>
                Select a subject
            </DialogTitle>
            <DialogContent>
                {props.description && <DialogContentText>{props.description}</DialogContentText>}
                <TextField
                    autoFocus
                    required={props.required}
                    margin="dense"
                    name="answer"
                    label={props.fieldText || props.query}
                    type={props.type}
                    fullWidth
                    onChange={e => setValue(e.currentTarget.value)}
                    variant="standard"
                />
            </DialogContent>
            <DialogActions>
                <Button onClick={props.handleClose} disabled={working}>Cancel</Button>
                <Button onClick={() => {
                    working = true;
                    props.processResult(value);
                }} disabled={working}>Create new</Button>
            </DialogActions>
        </Dialog>
    );
}

export default SimpleInputDialog;
