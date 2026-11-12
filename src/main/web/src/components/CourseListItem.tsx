import {type FC, type MouseEvent, useState} from "react";
import {type Course, DEFAULT_SUBJECT} from "../types/data.ts";
import {Avatar, IconButton, ListItem, ListItemIcon, ListItemText} from "@mui/material";
import {Icon} from "@iconify/react/dist/iconify.js";
import {format, parseJSON} from "date-fns";
import CourseMenu from "./CourseMenu.tsx";

const CourseListItem: FC<{ course: Course, showDate?: boolean }> = ({course, showDate}) => {
    const [anchorEl, setAnchorEl] = useState<undefined | HTMLElement>(undefined);

    let name = `${format(parseJSON(course.start_time), "kk:mm")} → ${format(parseJSON(course.end_time), "kk:mm")}: ${course.name}`;
    if (showDate) name = format(parseJSON(course.start_time), "dd/MM") + ": " + name;

    const handleCourseClick = (event: MouseEvent<HTMLButtonElement>) => {
        setAnchorEl(event.currentTarget);
    };

    const handleClose = () => {
        setAnchorEl(undefined);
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
            <CourseMenu anchorEl={anchorEl} open={anchorEl != null} course={course} handleClose={handleClose}/>
        </ListItem>
    );
};

export default CourseListItem;