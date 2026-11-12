import {type FC, useEffect, useState} from "react";
import "./TodayPlanning.scss";
import {useData} from "../providers/DataProvider.tsx";
import {List} from "@mui/material";
import CourseListItem from "./CourseListItem.tsx";
import {isLate} from "../utils/courses.ts";
import {parseJSON} from "date-fns";
import type {Course} from "../types/data.ts";

const LateCourses: FC = () => {
    const [data, setData] = useState<Course[]>([]);
    const d = useData();

    useEffect(() => {
        setData(d.courses.filter(isLate)
            .sort((a, b) => a.id.localeCompare(b.id))
            .sort((a, b) => parseJSON(a.start_time).getTime() - parseJSON(b.start_time).getTime()));
    }, [d.courses]);

    return (
        <List sx={{bgcolor: "background.paper"}}
              className={"side-panel"}
              component="nav">
            <List component="div" disablePadding>
                {data.map(c => (<CourseListItem key={c.id} showDate course={c}/>))}
            </List>
        </List>
    );
};

export default LateCourses;
