import {FC, useEffect, useState} from "react";
import {Box, List, ListItem, ListItemButton, ListItemIcon, ListItemText, Modal, Typography} from "@mui/material";
import {Subject} from "../../CoursesProvider.tsx";

interface SubjectModalProps {
    open: boolean,
    handleClose: () => void,
    handleSuccess: (subject: Subject) => void,
}

const SubjectModal: FC<SubjectModalProps> = ({open, handleClose}) => {
    const [subjects, setSubjects] = useState<Subject[]>([]);

    useEffect(() => {
        fetch("/api/subjects")
            .then(res => res.json())
            .then(data => setSubjects(data));
    }, []);

    return (
        <Modal open={open}
            onClose={handleClose}
            aria-labelledby="modal-modal-title">
            <Box>
                <Typography id="modal-modal-title" variant="h6" component="h2">
                    Select a subject
                </Typography>
                <List>
                    {subjects.map(subject => (
                        <ListItem key={subject.id}>
                            <ListItemButton>
                                <ListItemIcon>
                                </ListItemIcon>
                                <ListItemText primary={subject.name} />
                            </ListItemButton>
                        </ListItem>
                    ))}
                </List>
            </Box>
        </Modal>
    );
};

export default SubjectModal;