import {FC, useEffect, useState} from "react";
import "./TodayPlanning.scss";
import {Course, useCourses} from "../CoursesProvider.tsx";
import {List, ListItem, ListItemText, ListSubheader} from "@mui/material";

const DAYS = ["Sun.", "Mon.", "Tue.", "Wed.", "Thu.", "Fri.", "Sat."];

const floorDate = (d: Date) => {
    d.setHours(0, 0, 0, 0);
    return d;
};
const formatNumber = (n: number): string => n.toString().padStart(2, "0");
const formatDate = (d: Date) =>
    `${DAYS[d.getDay()]} ${formatNumber(d.getDate())}/${formatNumber(d.getMonth() + 1)};`;
const sameDay = (d1: Date, d2: Date): boolean => d1.getFullYear() === d2.getFullYear()
    && d1.getMonth() === d2.getMonth() && d1.getDate() === d2.getDate();

const TodayPlanning: FC = () => {
    const [data, setData] = useState<Record<number, Course[]>>({});
    const now = new Date();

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
            <List
                sx={{
                    width: '100%',
                    maxWidth: 360,
                    bgcolor: 'background.paper',
                    position: 'relative',
                    overflow: 'auto',
                    maxHeight: 300,
                    '& ul': { padding: 0 },
                }}
                subheader={<li />}
            >
                {Object.keys(data).map((day) => (
                    <li key={`section-${day}`}>
                        <ul>
                            <ListSubheader>{formatDate(new Date(day))}</ListSubheader>
                            {data[parseInt(day)].map((item) => (
                                <ListItem key={`item-${day}-${item.id}`}>
                                    <ListItemText primary={`Item ${item}`} />
                                </ListItem>
                            ))}
                        </ul>
                    </li>
                ))}
            </List>

        </div>
    );
};

export default TodayPlanning;
