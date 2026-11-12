import {type FC, useState} from "react";
import {
    Button,
    Checkbox,
    Dialog,
    DialogActions,
    DialogContent,
    DialogContentText,
    DialogTitle, FormControlLabel,
    Stack
} from "@mui/material";
import {DatePicker} from "@mui/x-date-pickers";

interface DateDialogProps {
    query: string,
    open: boolean,
    processResult: (d: Date) => void,
    handleClose: () => void,
    description?: string,
}
const DateDialog: FC<DateDialogProps> = (props) => {
    const [working, setWorking] = useState(false);
    const [value, setValue] = useState<Date>(() => new Date());
    const [today, setToday] = useState(true);

    return (
        <Dialog open={props.open} onClose={props.handleClose}>
            <DialogTitle>
                {props.query}
            </DialogTitle>
            <DialogContent>
                {props.description && <DialogContentText sx={{mb: 2}}>{props.description}</DialogContentText>}
                <Stack direction={"column"} spacing={2}>
                    <FormControlLabel control={<Checkbox checked={today} onChange={e => setToday(e.target.checked)}/>} label="Aujourd'hui"/>
                    <DatePicker label={props.query}
                                disabled={today}
                                onChange={v => setValue(v || new Date())}
                                value={value}/>
                </Stack>
            </DialogContent>
            <DialogActions>
                <Button onClick={props.handleClose} disabled={working}>Cancel</Button>
                <Button onClick={() => {
                    setWorking(true);
                    props.processResult(today ? new Date() : value);
                }} disabled={working}>Send</Button>
            </DialogActions>
        </Dialog>
    );
};

export default DateDialog;