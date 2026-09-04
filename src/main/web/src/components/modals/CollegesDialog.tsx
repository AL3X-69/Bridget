import {FC, useState} from "react";
import {
    Avatar,
    Button, Checkbox,
    Dialog,
    DialogActions,
    DialogContent,
    DialogTitle, List,
    ListItem,
    ListItemAvatar, ListItemText,
    Skeleton
} from "@mui/material";
import {useQuery} from "@tanstack/react-query";
import {Icon} from "@iconify/react/dist/iconify.js";
import {College, fetchColleges} from "../../api/colleges.ts";
import CreateCollegeDialog from "./CreateCollegeDialog.tsx";

interface CollegesDialogProps {
    open: boolean,
    handleClose: () => void,
    handleSubmit: (colleges: string[]) => void,
    allowCreation?: boolean,
    initialSelection?: string[]
}

const CollegesDialog: FC<CollegesDialogProps> = ({open, handleClose, allowCreation, handleSubmit, initialSelection}) => {
    const query = useQuery({queryKey: ["colleges"], queryFn: fetchColleges});
    const [cdOpen, setCdOpen] = useState(false);
    const [selectedColleges, setSelectedColleges] = useState<string[]>(initialSelection || []);
    const [working, setWorking] = useState(false);

    const toggleCollege = (c: College, add: boolean) => {
        if (c.id === undefined) return;
        if (add) setSelectedColleges([...selectedColleges, c.id]);
        else setSelectedColleges(selectedColleges.filter(id => c.id !== id));
    };

    return (
        <Dialog open={open} onClose={handleClose}>
            <DialogTitle>Séléction des collèges</DialogTitle>
            <DialogContent sx={{px: 0}}>
                {
                    query.isLoading ? <Skeleton/> : query.isError ? <p>Impossible de charger les collèges</p> :
                        <List>
                            {query.data!.map(c => (
                                <ListItem key={c.id} secondaryAction={
                                    <Checkbox checked={c.id !== undefined && selectedColleges.includes(c.id)}
                                              onChange={(_, checked) => toggleCollege(c, checked)}/>
                                }>
                                    <ListItemAvatar>
                                        <Avatar sx={{bgcolor: c.color}}>
                                            <Icon icon={c.icon}/>
                                        </Avatar>
                                    </ListItemAvatar>
                                    <ListItemText primary={c.name} secondary={c.keywords.join(", ")}/>
                                </ListItem>
                            ))}
                        </List>
                }
            </DialogContent>
            <DialogActions>
                {
                    allowCreation && <Button color={"primary"} onClick={() => setCdOpen(true)} disabled={working}
                                             loading={working}>
                        Ajouter un collège
                    </Button>
                }
                <Button variant={"contained"}
                        color={"success"}
                        onClick={() => {
                            setWorking(true);
                            handleSubmit(selectedColleges);
                        }}
                        disabled={working}
                        loading={working}>
                    Sauvegarder et fermer
                </Button>
            </DialogActions>
            <CreateCollegeDialog open={cdOpen} handleClose={() => setCdOpen(false)}/>
        </Dialog>
    );
};

export default CollegesDialog;