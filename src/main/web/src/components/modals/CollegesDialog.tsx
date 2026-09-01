import {FC} from "react";
import {
    Avatar,
    Button,
    Dialog,
    DialogActions,
    DialogContent,
    DialogTitle,
    List,
    ListItem,
    ListItemAvatar, ListItemText,
    Skeleton
} from "@mui/material";
import {useQuery} from "@tanstack/react-query";
import {Icon} from "@iconify/react/dist/iconify.js";
import {fetchColleges} from "../../api/colleges.ts";
import {Item} from "../../api/items.ts";

interface CollegesDialogProps {
    open: boolean,
    handleClose: () => void,
    item: Item
}

const CollegesDialog: FC<CollegesDialogProps> = ({open, handleClose}) => {
    const query = useQuery({queryKey: ["colleges"], queryFn: fetchColleges});

    return (
        <Dialog open={open} onClose={handleClose}>
            <DialogTitle>Gérer les collèges</DialogTitle>
            <DialogContent>
                {
                    query.isLoading ? <Skeleton/> : query.isError ? <p>Impossible de charger les collèges</p> :
                        <List>
                            {query.data!.map(c => (
                                <ListItem>
                                    <ListItemAvatar>
                                        <Avatar sx={{bgcolor: c.color}}>
                                            <Icon icon={c.icon} />
                                        </Avatar>
                                    </ListItemAvatar>
                                    <ListItemText primary={c.name} secondary={c.keywords.join(", ")} />
                                </ListItem>
                            ))}
                        </List>
                }
            </DialogContent>
            <DialogActions>
                <Button variant={"contained"} color={"primary"}>Ajouter un collège</Button>
                <Button onClick={handleClose}>Fermer</Button>
            </DialogActions>
        </Dialog>
    );
};

export default CollegesDialog;