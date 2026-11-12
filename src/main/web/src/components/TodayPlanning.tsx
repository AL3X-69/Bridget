import {type FC, useEffect, useState, Fragment} from "react";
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
    const [data, setData] = useState<Record<number, Course[]>>({});
    const d = useData();

    useEffect(() => {
        const nowFirstHour = floorDate(new Date());
        const r: Record<number, Course[]> = {};
        d.courses.filter(c => Date.parse(c.end_time) > nowFirstHour.getTime())
            .forEach(c => {
                const d = floorDate(parseJSON(c.start_time)).getTime();
                if (r[d] == undefined) r[d] = [];
                r[d].push(c);
            });

        setData(r);
    }, [d.courses]);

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
