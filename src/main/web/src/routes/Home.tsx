import {FC} from "react";
import "./Home.scss";
import TodayPlanning from "../components/TodayPlanning.tsx";
import {
    Paper,
    Stack,
    Table, TableBody,
    TableCell,
    TableContainer, TableFooter,
    TableHead,
    TableRow,
    Typography
} from "@mui/material";
import CourseTable from "../components/CourseTable.tsx";
import {ArcElement, Chart, ChartData, Legend, Tooltip} from "chart.js";
import {useData} from "../providers/DataProvider.tsx";
import {Pie} from "react-chartjs-2";
import {addDays, differenceInDays, isBefore, isSameDay, startOfToday, startOfTomorrow} from "date-fns";
import LateCourses from "../components/LateCourses.tsx";
import {isDone, isWaiting} from "../utils/courses.ts";
import {hexToRgba} from "../utils/style.ts";
import type {Course} from "../types/data.ts";
import {DEFAULT_SUBJECT} from "../types/data.ts";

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

const getDaysRatio = (courses: Course[], days: number): number[] => {
    const r = [];
    let toDoCourses = courses.filter(c => isWaiting(c) && isBefore(c.end_time, startOfToday())).length;

    for (let i = 0; i < days; i++) {
        const ratio = Math.ceil(toDoCourses / (days - i));
        toDoCourses += courses.filter(c => isSameDay(c.end_time, addDays(Date.now(), i))).length - ratio;
        r.push(ratio);
    }

    return r;
};

const getDoneRatio = (courses: Course[]) => courses.filter(isDone).length / courses.length;

const Home: FC = () => {
    const data = useData();
    const filteredData = data.courses.filter(v => v.page !== "NONE");
    const beforeData = filteredData.filter(v => isBefore(v.end_time, Date.now()));
    const doneToday = data.courses.filter(c => isSameDay(c.written_on, new Date()));
    const ratios = getDaysRatio(filteredData.filter(isWaiting), differenceInDays(Date.parse("2025-12-16"), Date.now()));
    const ratio = ratios[0];

    return (
        <main id="home">
            <TodayPlanning/>
            <Stack className={"center-panel"} direction="column" alignItems={"center"} justifyItems={"flex-start"}
                   height={"100%"}>
                {/*<Stack direction="row" alignItems={"center"} gap={"5px"} width={"100%"}>
                    <Typography>Quick Actions :</Typography>
                    <ButtonGroup variant="contained">
                        <Button>Show awaiting writing</Button>
                        <Button>Show all</Button>
                        <Button onClick={data.refresh}>Refresh</Button>
                    </ButtonGroup>
                </Stack>*/}
                <CourseTable/>
                <Stack direction="row" sx={{maxHeight: "450px"}}>
                    <Pie data={buildData(beforeData, "awaiting_writing")}/>
                    <Pie data={buildData(beforeData, "normal")}/>
                </Stack>
                <Typography mt={2}>
                    Total : {filteredData.length} ({beforeData.length}) &rArr;
                    Done
                    : {filteredData.filter(isDone).length} ({Math.round(filteredData.filter(isDone).length / filteredData.length * 100)}%)
                    Waiting
                    : {filteredData.filter(isWaiting).length} ({Math.round(filteredData.filter(isWaiting).length / filteredData.length * 100)}%)
                </Typography>
                <Typography sx={{color: doneToday.length >= ratio ? "green" : "red"}} mb={2}>
                    Ratio actuel : {ratio} cours/j &rArr; Aujourd'hui
                    : {doneToday.length} ({doneToday / ratio * 100}%)
                </Typography>
                <TableContainer component={Paper}
                                sx={{overflowX: "auto", mb: 2, maxWidth: "900px", overflowY: "visible"}}>
                    <Table>
                        <TableHead>
                            <TableRow>
                                {
                                    ratios.map((_, i) => (<TableCell>J+{i}</TableCell>))
                                }
                            </TableRow>
                        </TableHead>
                        <TableBody>
                            <TableRow>
                                {
                                    ratios.map(r => (<TableCell>{r}</TableCell>))
                                }
                            </TableRow>
                        </TableBody>
                    </Table>
                </TableContainer>
                {/*<TableContainer component={Paper} sx={{mb: 2}}>
                    <Table>
                        <TableHead>
                            <TableRow>
                                <TableCell>UE</TableCell>
                                <TableCell>Total courses</TableCell>
                                <TableCell>Waiting courses</TableCell>
                                <TableCell>Done courses</TableCell>
                                <TableCell>Disabled courses</TableCell>
                            </TableRow>
                        </TableHead>
                        <TableBody>
                            {
                                Object.entries(sortCoursesBySubject(filteredData))
                                    .filter(([, c]) => c.length > 0)
                                    .sort(([, a], [, b]) => b.length - a.length)
                                    .map(([s, c]) => (
                                        <TableRow>
                                            <TableCell>{s}</TableCell>
                                            <TableCell>{c.length} ({Math.round(c.length / filteredData.length * 100)}%)</TableCell>
                                            <TableCell>{c.filter(isWaiting).length} ({Math.round((1 - getDoneRatio(c)) * 100)}%)</TableCell>
                                            <TableCell>{c.filter(isDone).length} ({Math.round(getDoneRatio(c) * 100)}%)</TableCell>
                                            <TableCell>N/A</TableCell>
                                        </TableRow>
                                    ))
                            }
                        </TableBody>
                        <TableFooter>
                            <TableCell>Total</TableCell>
                            <TableCell>{filteredData.length}</TableCell>
                            <TableCell>{filteredData.filter(isWaiting).length}</TableCell>
                            <TableCell>{filteredData.filter(isDone).length}</TableCell>
                            <TableCell>N/A</TableCell>
                        </TableFooter>
                    </Table>
                </TableContainer>*/}
            </Stack>
            <LateCourses/>
        </main>
    );
};

export default Home;