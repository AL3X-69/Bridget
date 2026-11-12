import {type FC, type HTMLInputTypeAttribute, useState} from "react";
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
    const [working, setWorking] = useState(false);

    return (
        <Dialog open={props.open} onClose={props.handleClose}>
            <DialogTitle>
                {props.query}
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
                    setWorking(true);
                    props.processResult(value);
                }} disabled={working}>Send</Button>
            </DialogActions>
        </Dialog>
    );
};

export default SimpleInputDialog;
