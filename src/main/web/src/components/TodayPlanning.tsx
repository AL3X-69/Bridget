import {type FC, useState, Fragment, useMemo} from "react";
import "./TodayPlanning.scss";
import {useData} from "../providers/DataProvider.tsx";
import {List, ListItem, ListItemText} from "@mui/material";
import {format, parseJSON} from "date-fns";
import CourseListItem from "./CourseListItem.tsx";
import type {Course} from "../types/data.ts";

const floorDate = (d: Date) => {
    d.setHours(0, 0, 0, 0);
    return d;
};

const TodayPlanning: FC = () => {
    const dataCtx = useData();
    const [now] = useState(() => new Date());

    const data = useMemo(() => {
        const nowFirstHour = floorDate(now).getTime();
        const grouped: Record<number, Course[]> = {};

        for (const course of dataCtx.courses) {
            if (parseJSON(course.end_time).getTime() <= nowFirstHour) continue;

            const day = floorDate(parseJSON(course.start_time)).getTime();
            (grouped[day] ??= []).push(course);
        }
        return grouped;
    }, [dataCtx.courses, now]);

    return (
        <>
            <List sx={{bgcolor: "background.paper"}}
                  className={"side-panel"}
                  component="nav">
                {Object.keys(data).slice(0, 8).map((day) => (
                    <Fragment key={day}>
                        <ListItem>
                            <ListItemText
                                sx={{fontWeight: "800"}}
                                primary={format(new Date(parseInt(day)), "EEEE dd/MM")}
                            />
                        </ListItem>
                        <List component="div" disablePadding>
                            {data[parseInt(day)].map(c => (
                                <CourseListItem key={c.id} course={c}/>
                            ))}
                        </List>
                    </Fragment>
                ))}
            </List>
        </>
    );
};

export default TodayPlanning;
