import {type FC, type SubmitEventHandler, useState} from "react";
import {
    Button,
    Dialog,
    DialogActions,
    DialogContent,
    DialogTitle, TextField,
} from "@mui/material";

import {useMutation, useQueryClient} from "@tanstack/react-query";
import {addCollege, type College} from "../../api/colleges.ts";

interface CreateCollegeDialogProps {
    open: boolean,
    handleClose: () => void,
}

const CreateCollegeDialog: FC<CreateCollegeDialogProps> = ({open, handleClose}) => {
    const client = useQueryClient();
    const [college, setCollege] = useState<College>({
        color: "",
        keywords: [],
        name: "",
        icon: "",
        emoji: "",
        current: false
    });
    const mutation = useMutation({
        mutationFn: addCollege,
        onSuccess: () => client.invalidateQueries({queryKey: ["colleges"]}).then(() => handleClose())
    });


    const handleSubmit: SubmitEventHandler<HTMLFormElement> = e => {
        e.preventDefault();
        mutation.mutate(college);
    };

    return (
        <Dialog open={open} onClose={handleClose}>
            <DialogTitle>Création d'un collège</DialogTitle>
            <DialogContent>
                <form id={"college-creation"} onSubmit={handleSubmit}>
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
                        value={college.name}
                        onChange={e => setCollege({...college, name: e.target.value})}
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
                        value={college.color}
                        onChange={e => setCollege({...college, color: e.target.value})}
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
                        value={college.icon}
                        onChange={e => setCollege({...college, icon: e.target.value})}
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
                        onChange={e => setCollege({...college, keywords: e.target.value.split(",").map(s => s.trim())})}
                    />
                </form>
            </DialogContent>
            <DialogActions>
                <Button onClick={handleClose} loading={mutation.isPending} disabled={mutation.isPending}>Annuler</Button>
                <Button type="submit" form="college-creation" loading={mutation.isPending} disabled={mutation.isPending}>
                    Valider
                </Button>
            </DialogActions>
        </Dialog>
    );
};

export default CreateCollegeDialog;