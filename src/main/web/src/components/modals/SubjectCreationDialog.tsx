import {type FC, useState} from "react";
import {Button, Dialog, DialogActions, DialogContent, DialogTitle, TextField} from "@mui/material";
import type {Subject} from "../../types/data.ts";

interface SubjectModalProps {
    open: boolean,
    handleClose: () => void,
    handleSuccess: (subject: Subject) => void,
}

const SubjectCreationDialog: FC<SubjectModalProps> = ({open, handleClose, handleSuccess}) => {
    const [working, setWorking] = useState(false);

    return (
        <Dialog
            onSubmit={(e) => {
                e.preventDefault();
                setWorking(true);
                const target = e.currentTarget as unknown as HTMLFormElement;
                const o: Record<string, any> = {};
                const formData = new FormData(target);
                formData.forEach((value, key) => o[key] = value);
                fetch("/api/subjects", {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json",
                    },
                    body: JSON.stringify({
                        ...o,
                        keywords: (o["keywords"] as string)
                            .split(",")
                            .map(v => v.trim())
                            .filter(v => v !== ""),
                        emoji: ""
                    })
                }).then(value => {
                    if (value.ok) return value.json();
                    else throw Error("Failed to create subject");
                }).then(handleSuccess);
            }}
            component={"form"}
            open={open}
            onClose={handleClose}
        >
            <DialogTitle>
                Create a new subject
            </DialogTitle>
            <DialogContent>
                <TextField
                    autoFocus
                    required
                    margin="dense"
                    id="name"
                    name="name"
                    label="Name"
                    type="text"
                    fullWidth
                    variant="standard"
                />
                <TextField
                    autoFocus
                    required
                    margin="dense"
                    id="color"
                    name="color"
                    label="Color"
                    type="color"
                    fullWidth
                    variant="standard"
                />
                <TextField
                    autoFocus
                    required
                    margin="dense"
                    id="icon"
                    name="icon"
                    label="Icon"
                    type="text"
                    fullWidth
                    variant="standard"
                />
                <TextField
                    autoFocus
                    margin="dense"
                    id="keywords"
                    name="keywords"
                    label="Keywords (separated by commas)"
                    type="text"
                    fullWidth
                    variant="standard"
                />
                <TextField
                    autoFocus
                    required
                    margin="dense"
                    id="page"
                    name="page"
                    label="Page"
                    type="text"
                    fullWidth
                    variant="standard"
                />
            </DialogContent>
            <DialogActions>
                <Button onClick={handleClose} disabled={working}>Cancel</Button>
                <Button type="submit" disabled={working}>Create</Button>
            </DialogActions>
        </Dialog>
    );
};

export default SubjectCreationDialog;