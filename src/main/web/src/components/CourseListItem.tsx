import {FC, useState, MouseEvent} from "react";
import {Course, DEFAULT_SUBJECT, useData} from "../providers/DataProvider.tsx";
import {Avatar, IconButton, ListItem, ListItemIcon, ListItemText, Menu, MenuItem} from "@mui/material";
import SubjectDialog from "./modals/SubjectDialog.tsx";
import {Icon} from "@iconify/react/dist/iconify.js";
import {format, parseJSON} from "date-fns";
import {useDialog} from "../providers/DialogProvider.tsx";

const CourseListItem: FC<{ course: Course, showDate?: boolean }> = ({course, showDate}) => {
    const [anchorEl, setAnchorEl] = useState<null | HTMLElement>(null);
    const [subjectModalOpen, setSubjectModalOpen] = useState(false);
    const open = Boolean(anchorEl);
    const data = useData();
    const dialog = useDialog();

    let name = `${format(parseJSON(course.start_time), "kk:mm")} → ${format(parseJSON(course.end_time), "kk:mm")}: ${course.name}`;
    if (showDate) name = format(parseJSON(course.start_time), "dd/MM") + ": " + name;

    const handleCourseClick = (event: MouseEvent<HTMLButtonElement>) => {
        setAnchorEl(event.currentTarget);
    };

    const handleClose = () => {
        setAnchorEl(null);
    };

    return (
        <ListItem sx={{pl: 4}} secondaryAction={
            <IconButton onClick={handleCourseClick}>
                <Icon icon="mdi:dots-vertical"/>
            </IconButton>
        } key={course.id}>
            <ListItemIcon>
                <Avatar sx={{bgcolor: (course.subject || DEFAULT_SUBJECT).color}}>
                    <Icon icon={(course.subject || DEFAULT_SUBJECT).icon} fontSize={"1.75rem"}/>
                </Avatar>
            </ListItemIcon>
            <ListItemText
                primary={name}
                secondary={`${course.location} (${course.id})`}
            />
            <Menu id="course-menu"
                  anchorEl={anchorEl}
                  open={open}
                  onClose={handleClose}>
                {
                    course.page != null ? <>
                        <MenuItem onClick={() => {
                            if (course.page) window.open("https://www.notion.so/alex6/" + course.page, "_blank")
                                ?.focus();
                        }}>
                            View page
                        </MenuItem>
                        {
                            !course.written && <MenuItem onClick={() => {
                                handleClose();
                                fetch(`/api/courses/${course.id}/close`, {
                                    method: "POST",
                                    headers: {
                                        "Content-Type": "application/json",
                                    }
                                }).then(data.refresh);
                            }}>
                                Mark as written
                            </MenuItem>
                        }
                    </> : <>
                        <MenuItem onClick={() => dialog.ask("Please enter notion page id")
                            .then(([r, close]) =>
                                fetch("/api/courses/" + course.id, {
                                    method: "PATCH",
                                    headers: {
                                        "Content-Type": "application/json",
                                    },
                                    body: JSON.stringify({
                                        page: r
                                    })
                                }).then(data.refresh).then(handleClose).then(close))
                        }>
                            Link page
                        </MenuItem>
                        <MenuItem onClick={() => {
                            handleClose();
                            fetch(`/api/courses/${course.id}/create`, {
                                method: "POST",
                                headers: {
                                    "Content-Type": "application/json",
                                }
                            }).then(d => d.json())
                                .then((c: Course) => {
                                    if (c.page)
                                        window.open("https://www.notion.so/alex6/" + c.page, "_blank")?.focus();
                                }).then(data.refresh);
                        }}>
                            Create page
                        </MenuItem>
                        <MenuItem onClick={() => {
                            handleClose();
                            fetch(`/api/courses/${course.id}`, {
                                method: "DELETE",
                                headers: {
                                    "Content-Type": "application/json",
                                }
                            }).then(data.refresh);
                        }}>
                            Delete course
                        </MenuItem>
                    </>
                }
                {
                    !course.page && <MenuItem onClick={() => {
                        handleClose();
                        fetch("/api/courses/" + course.id, {
                            method: "PATCH",
                            headers: {
                                "Content-Type": "application/json",
                            },
                            body: JSON.stringify({
                                page: "NONE"
                            })
                        }).then(data.refresh)
                            .then();
                    }}>Disable page</MenuItem>
                }
                {!course.written && <MenuItem onClick={() => {
                    handleClose();
                    dialog.askNumber("Enter split amount")
                        .then(([n, close]) => fetch(`/api/courses/${course.id}/split`, {
                            method: "POST",
                            headers: {
                                "Content-Type": "application/json",
                            },
                            body: JSON.stringify({n})
                        }).then(data.refresh).then(close));
                }}>Split course</MenuItem>}
                <MenuItem onClick={() => dialog.ask("Please enter new name")
                    .then(([r, close]) =>
                        fetch("/api/courses/" + course.id, {
                            method: "PATCH",
                            headers: {
                                "Content-Type": "application/json",
                            },
                            body: JSON.stringify({
                                name: r
                            })
                        }).then(data.refresh).then(handleClose).then(close))
                }>
                    Rename page
                </MenuItem>
                <MenuItem onClick={() => {
                    setSubjectModalOpen(true);
                }}>
                    Set Subject
                </MenuItem>
            </Menu>
            <SubjectDialog open={subjectModalOpen}
                           handleClose={() => setSubjectModalOpen(false)}
                           handleSuccess={sub => {
                               fetch("/api/courses/" + course.id, {
                                   method: "PATCH",
                                   headers: {
                                       "Content-Type": "application/json",
                                   },
                                   body: JSON.stringify({
                                       subjectId: sub.id
                                   })
                               }).then(() => {
                                   setSubjectModalOpen(false);
                                   handleClose();
                                   return data.refresh();
                               }).then();
                           }}/>
        </ListItem>
    );
};

export default CourseListItem;