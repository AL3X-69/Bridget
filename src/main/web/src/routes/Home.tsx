import {FC} from "react";
import "./Home.scss";
import TodayPlanning from "../components/TodayPlanning.tsx";
import {Button, ButtonGroup, Stack, Typography} from "@mui/material";
import CourseTable from "../components/CourseTable.tsx";
import {ArcElement, Chart, ChartData, Legend, Tooltip} from "chart.js";
import {Course, DEFAULT_SUBJECT, useData} from "../providers/DataProvider.tsx";
import {Pie} from "react-chartjs-2";
import {isBefore} from "date-fns";
import LateCourses from "../components/LateCourses.tsx";
import {isDone} from "../utils/courses.ts";

Chart.register(ArcElement, Tooltip, Legend);

const sortCoursesBySubject = (courses: Course[]) => {
    const r: Record<string, Course[]> = {};
    r[DEFAULT_SUBJECT.name] = [];
    for (let course of courses) {
        if (course.subject != null) {
            if (r[course.subject.name] == undefined) r[course.subject.name] = [];
            r[course.subject.name].push(course);
        } else r[DEFAULT_SUBJECT.name].push(course);
    }
    return r;
}

const buildData = (courses: Course[], type: "normal" | "awaiting_writing"): ChartData<"pie"> => {
    const sortedCourses = sortCoursesBySubject(courses);
    if (type == "awaiting_writing") {
        return {
            labels: ["Done", "Awaiting Writing"],
            datasets: [{
                data: [courses.filter(isDone).length, courses.filter(c => !isDone(c)).length],
                backgroundColor: ["rgba(75, 192, 192, 0.2)", "rgba(255, 99, 132, 0.2)"],
                borderColor: ["rgba(75, 192, 192, 1)", "rgba(255, 99, 132, 1)"],
            }]
        }
    } else {
        return {
            labels: Object.keys(sortedCourses),
            datasets: [{
                data: Object.values(sortedCourses).map(v => v.length)
            }]
        }
    }
}

const Home: FC = () => {
    const data = useData();

    return (
        <main id="home">
            <TodayPlanning/>
            <Stack className={"center-panel"} direction={"column"}>
                <Stack direction="row" alignItems={"center"} gap={"5px"} width={"100%"}>
                    <Typography>Quick Actions :</Typography>
                    <ButtonGroup variant="contained">
                        <Button>Show awaiting writing</Button>
                        <Button>Show all</Button>
                        <Button onClick={data.refresh}>Refresh</Button>
                    </ButtonGroup>
                </Stack>
                <CourseTable/>
                <Stack direction={"row"}>
                    <Pie data={buildData(data.courses.filter(v => isBefore(v.end_time, Date.now())), "awaiting_writing")}/>
                </Stack>
            </Stack>
            <LateCourses/>
        </main>
    );
};

export default Home;