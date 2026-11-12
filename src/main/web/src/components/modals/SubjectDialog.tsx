import {type FC, useState} from "react";
import {
    Avatar,
    Button, Dialog, DialogActions, DialogContent, DialogTitle,
    List,
    ListItem,
    ListItemButton,
    ListItemIcon,
    ListItemText
} from "@mui/material";
import {useData} from "../../providers/DataProvider.tsx";
import {Icon} from "@iconify/react";
import SubjectCreationDialog from "./SubjectCreationDialog.tsx";
import type {Subject} from "../../types/data.ts";

interface SubjectModalProps {
    open: boolean,
    handleClose: () => void,
    handleSuccess: (subject: Subject) => void,
}

const SubjectDialog: FC<SubjectModalProps> = ({open, handleClose, handleSuccess}) => {
    const [subjectCreationOpen, setSubjectCreationOpen] = useState(false);
    const [working, setWorking] = useState(false);
    const data = useData();

    return (
        <Dialog open={open} onClose={handleClose}>
            <DialogTitle>
                Select a subject
            </DialogTitle>
            <DialogContent>
                <List>
                    {data.subjects.map(subject => (
                        <ListItem key={subject.id}>
                            <ListItemButton onClick={() => {
                                setWorking(true);
                                handleSuccess(subject)
                            }} disabled={working}>
                                <ListItemIcon>
                                    <Avatar sx={{bgcolor: subject.color}}>
                                        <Icon icon={subject.icon}/>
                                    </Avatar>
                                </ListItemIcon>
                                <ListItemText primary={subject.name}/>
                            </ListItemButton>
                        </ListItem>
                    ))}
                </List>
            </DialogContent>
            <DialogActions>
                <Button onClick={handleClose} disabled={working}>Cancel</Button>
                <Button onClick={() => setSubjectCreationOpen(true)} disabled={working}>Create new</Button>
            </DialogActions>
            <SubjectCreationDialog open={subjectCreationOpen}
                                   handleClose={() => setSubjectCreationOpen(false)}
                                   handleSuccess={() => data.refresh().then(() => setSubjectCreationOpen(false))}/>
        </Dialog>
    );
};

export default SubjectDialog;