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
import {useMutation, useQuery, useQueryClient} from "@tanstack/react-query";
import {Icon} from "@iconify/react/dist/iconify.js";
import {College, fetchColleges} from "../../api/colleges.ts";
import {Item, updateItemColleges} from "../../api/items.ts";
import CreateCollegeDialog from "./CreateCollegeDialog.tsx";

interface CollegesDialogProps {
    open: boolean,
    handleClose: () => void,
    item: Item,
}

const CollegesDialog: FC<CollegesDialogProps> = ({open, handleClose, item}) => {
    const client = useQueryClient();
    const query = useQuery({queryKey: ["colleges"], queryFn: fetchColleges, staleTime: 60000});
    const mutation = useMutation({
        mutationFn: (colleges: string[]) => updateItemColleges(colleges, item!.number),
        onSuccess: item => {
            client.setQueryData(["items", item.number], item);
            client.invalidateQueries({queryKey: ["items"]}).then(handleClose);
        }
    });
    const [cdOpen, setCdOpen] = useState(false);
    const [selectedColleges, setSelectedColleges] = useState<string[]>(item.linked_colleges || []);

    const toggleCollege = (c: College, add: boolean) => {
        if (c.id === undefined) return;
        if (add) setSelectedColleges([...selectedColleges, c.id]);
        else setSelectedColleges(selectedColleges.filter(id => c.id !== id));
    };

    if (item === null) return null;

    return (
        <Dialog open={open} onClose={handleClose}>
            <DialogTitle>Gérer les collèges de l'item {item.number}</DialogTitle>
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
                <Button color={"primary"} onClick={() => setCdOpen(true)}
                        disabled={mutation.isPending} loading={mutation.isPending}>
                    Ajouter un collège
                </Button>
                <Button variant={"contained"}
                        color={"success"}
                        onClick={() => mutation.mutate(selectedColleges)}
                        disabled={mutation.isPending}
                        loading={mutation.isPending}>
                    Sauvegarder et fermer
                </Button>
            </DialogActions>
            <CreateCollegeDialog open={cdOpen} handleClose={() => setCdOpen(false)}/>
        </Dialog>
    );
};

export default CollegesDialog;