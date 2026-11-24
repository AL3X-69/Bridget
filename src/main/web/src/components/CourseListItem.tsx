import {type FC} from "react";
import {type Course, DEFAULT_SUBJECT} from "../types/data.ts";
import {Avatar, ListItem, ListItemIcon, ListItemText} from "@mui/material";
import {Icon} from "@iconify/react/dist/iconify.js";
import {format, parseJSON} from "date-fns";

const CourseListItem: FC<{ course: Course, showDate?: boolean }> = ({course, showDate}) => {
    let name = `${format(parseJSON(course.start_time), "kk:mm")} → ${format(parseJSON(course.end_time), "kk:mm")}: ${course.name}`;
    if (showDate) name = format(parseJSON(course.start_time), "dd/MM") + ": " + name;


    return (
        <ListItem sx={{pl: 4}} key={course.id}>
            <ListItemIcon>
                <Avatar sx={{bgcolor: (course.subject || DEFAULT_SUBJECT).color}}>
                    <Icon icon={(course.subject || DEFAULT_SUBJECT).icon} fontSize={"1.75rem"}/>
                </Avatar>
            </ListItemIcon>
            <ListItemText
                primary={name}
                secondary={`${course.location} (${course.id})`}
            />
        </ListItem>
    );
};

export default CourseListItem;