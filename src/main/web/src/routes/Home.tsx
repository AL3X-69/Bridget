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
import {hexToRgba} from "../utils/style.ts";

Chart.register(ArcElement, Tooltip, Legend);

const sortCoursesBySubject = (courses: Course[]) => {
    const r: Record<string, Course[]> = {};
    r[DEFAULT_SUBJECT.name] = [];
    for (const course of courses) {
        if (course.subject != null) {
            if (r[course.subject.name] == undefined) r[course.subject.name] = [];
            r[course.subject.name].push(course);
        } else r[DEFAULT_SUBJECT.name].push(course);
    }
    return r;
};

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
        };
    } else {
        return {
            labels: Object.keys(sortedCourses),
            datasets: [{
                data: Object.values(sortedCourses).map(v => v.length),
                backgroundColor: Object.keys(sortedCourses).map(s => {
                    const firstCourse = sortedCourses[s][0];
                    if (!firstCourse) return;
                    if (!firstCourse.subject) return "rgba(128, 128, 128, 0.2)";
                    return hexToRgba(firstCourse.subject.color, 0.2);
                }),
                borderColor: Object.keys(sortedCourses).map(s => {
                    const firstCourse = sortedCourses[s][0];
                    if (!firstCourse) return;
                    if (!firstCourse.subject) return "rgb(128, 128, 128)";
                    return firstCourse.subject.color;
                })
            }]
        };
    }
};

const Home: FC = () => {
    const data = useData();
    const beforeData = data.courses.filter(v => isBefore(v.end_time, Date.now()));
    const filteredData = beforeData.filter(v => v.page !== "NONE");

    return (
        <main id="home">
            <TodayPlanning/>
            <Stack className={"center-panel"} direction={"column"} alignItems={"center"} justifyItems={"flex-start"}
                   height={"100%"}>
                <Stack direction="row" alignItems={"center"} gap={"5px"} width={"100%"}>
                    <Typography>Quick Actions :</Typography>
                    <ButtonGroup variant="contained">
                        <Button>Show awaiting writing</Button>
                        <Button>Show all</Button>
                        <Button onClick={data.refresh}>Refresh</Button>
                    </ButtonGroup>
                </Stack>
                <CourseTable/>
                <Stack direction={"row"} sx={{maxHeight: "500px"}}>
                    <Pie data={buildData(filteredData, "awaiting_writing")}/>
                    <Pie data={buildData(filteredData, "normal")}/>
                </Stack>
                <Typography>
                    Total : {filteredData.length} ({beforeData.length}) &rArr;
                    Done
                    : {filteredData.filter(isDone).length} ({Math.round(filteredData.filter(isDone).length / filteredData.length * 100)}%)
                    Waiting
                    : {filteredData.filter(c => !isDone(c)).length} ({Math.round(filteredData.filter(c => !isDone(c)).length / filteredData.length * 100)}%)
                </Typography>
                <Typography>
                    Total : {filteredData.length} ({beforeData.length}) &rArr;
                    {
                        Object.entries(sortCoursesBySubject(filteredData)).filter(([_, c]) => c.length > 0)
                            .map(([s, c]) => {
                                return (<>
                                    {s} : {c.length} ({Math.round(c.length / filteredData.length * 100)}%) 
                                </>);
                            })
                    }
                </Typography>
            </Stack>
            <LateCourses/>
        </main>
    );
};

export default Home;