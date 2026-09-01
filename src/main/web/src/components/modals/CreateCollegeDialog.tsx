import {FC} from "react";
import {
    Button,
    Dialog,
    DialogActions,
    DialogContent,
    DialogTitle, TextField,
} from "@mui/material";

import {Item} from "../../api/items.ts";

interface CollegesDialogProps {
    open: boolean,
    handleClose: () => void,
    item: Item
}

const CreateCollegeDialog: FC<CollegesDialogProps> = ({open, handleClose}) => {
    return (
        <Dialog open={open} onClose={handleClose}>
            <DialogTitle>Création d'un collège</DialogTitle>
            <DialogContent>
                <form id={"college-creation"}>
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
                        label="Keywords (comma-separated)"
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
                </form>
            </DialogContent>
            <DialogActions>
                <Button onClick={handleClose}>Annuler</Button>
                <Button type="submit" form="college-creation">
                    Valider
                </Button>
            </DialogActions>
        </Dialog>
    );
};

export default CreateCollegeDialog;