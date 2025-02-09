import {FC, useEffect, useState, MouseEvent} from "react";
import "./TodayPlanning.scss";
import {Course, useCourses} from "../CoursesProvider.tsx";
import {
    Avatar,
    IconButton,
    List,
    ListItem,
    ListItemIcon,
    ListItemText, Menu, MenuItem,
} from "@mui/material";
import {Icon} from "@iconify/react";
import SubjectModal from "./modals/SubjectModal.tsx";

const DAYS = ["Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"];

const floorDate = (d: Date) => {
    d.setHours(0, 0, 0, 0);
    return d;
};
const formatNumber = (n: number): string => n.toString().padStart(2, "0");
const formatDate = (d: Date) =>
    `${DAYS[d.getDay()]} ${formatNumber(d.getDate())}/${formatNumber(d.getMonth() + 1)}`;
const formatTime = (d: Date) => `${formatNumber(d.getHours())}:${formatNumber(d.getMinutes())}`;
const sameDay = (d1: Date, d2: Date): boolean => d1.getFullYear() === d2.getFullYear()
    && d1.getMonth() === d2.getMonth() && d1.getDate() === d2.getDate();

const TodayPlanning: FC = () => {
    const [data, setData] = useState<Record<number, Course[]>>({});
    const [anchorEl, setAnchorEl] = useState<null | HTMLElement>(null);
    const [selectedCourse, setSelectedCourse] = useState<Course | null>(null);
    const [subjectModalOpen, setSubjectModalOpen] = useState(false);
    const now = new Date();
    const open = Boolean(anchorEl);

    const handleCourseClick = (event: MouseEvent<HTMLButtonElement>, course: Course) => {
        setAnchorEl(event.currentTarget);
        setSelectedCourse(course);
    };

    const handleClose = () => {
        setAnchorEl(null);
        setSelectedCourse(null);
    };

    const courses = useCourses();

    useEffect(() => {
        const nowFirstHour = floorDate(new Date());
        const r: Record<number, Course[]> = {};
        courses.courses.filter(c => Date.parse(c.end_time) > nowFirstHour.getTime())
            .forEach(c => {
                const d = floorDate(new Date(c.start_time)).getTime();
                if (r[d] == undefined) r[d] = [];
                console.log(d);
                r[d].push(c);
            });

        setData(r);
    }, [courses.courses]);

    return (
        <div className="planning">
            <List sx={{bgcolor: "background.paper", width: "100%", height: "600px", overflowY: "auto"}} component="nav">
                {Object.keys(data).slice(0, 8).map((day) => (
                    <>
                        <ListItem secondaryAction={
                            <IconButton edge="end" aria-label="delete">
                            </IconButton>
                        }>
                            <ListItemText
                                sx={{fontWeight: "800"}}
                                primary={formatDate(new Date(parseInt(day)))}
                            />
                        </ListItem>
                        <List component="div" disablePadding>
                            {data[parseInt(day)].map(c => (
                                <ListItem sx={{pl: 4}} secondaryAction={
                                    <IconButton onClick={e => handleCourseClick(e, c)}>
                                        <Icon icon="mdi:dots-vertical"/>
                                    </IconButton>
                                } key={c.id}>
                                    <ListItemIcon>
                                        <Avatar sx={{bgcolor: "#FF0000"}}>
                                            <Icon icon={"mdi:heart-pulse"}/>
                                        </Avatar>
                                    </ListItemIcon>
                                    <ListItemText
                                        primary={`${formatTime(new Date(c.start_time))} → ${formatTime(new Date(c.end_time))}: ${c.name}`}
                                        secondary={c.location}
                                    />
                                </ListItem>
                            ))}
                        </List>
                    </>
                ))}
            </List>
            <Menu id="course-menu"
                  anchorEl={anchorEl}
                  open={open}
                  onClose={handleClose}>
                {
                    selectedCourse?.subject ?
                        selectedCourse.page ? <>
                            <MenuItem onClick={handleClose}>Link page</MenuItem>
                            <MenuItem onClick={handleClose}>Create page</MenuItem>
                        </> : <>
                            <MenuItem onClick={handleClose}>View page</MenuItem>
                            {
                                !selectedCourse.written && <MenuItem onClick={handleClose}>Mark as written</MenuItem>
                            }
                        </> : <MenuItem>Set Subject</MenuItem>
                }
            </Menu>
            <SubjectModal open={subjectModalOpen}
                          handleClose={() => setSubjectModalOpen(false)}
                          handleSuccess={() => setSubjectModalOpen(false)}/>
        </div>
    );
};

export default TodayPlanning;
