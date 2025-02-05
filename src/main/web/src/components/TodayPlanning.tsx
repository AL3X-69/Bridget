import {FC, useEffect, useState} from "react";
import "./TodayPlanning.scss";
import {Course, useCourses} from "../CoursesProvider.tsx";

const DAYS = ["Sun.", "Mon.", "Tue.", "Wed.", "Thu.", "Fri.", "Sat."];

const floorDate = (d: Date) => {
    d.setHours(0, 0, 0, 0);
    return d;
};
const formatNumber = (n: number): string => n.toString().padStart(2, "0");
const formatDate = (d: Date) => `${formatNumber(d.getDate())}/${formatNumber(d.getMonth() + 1)};`;
const sameDay = (d1: Date, d2: Date): boolean => d1.getFullYear() === d2.getFullYear()
    && d1.getMonth() === d2.getMonth() && d1.getDate() === d2.getDate();

const TodayPlanning: FC = () => {
    const [data, setData] = useState<Record<number, Course[]>>({});
    const now = new Date();

    const courses = useCourses();

    useEffect(() => {
        const nowFirstHour = floorDate(new Date());
        const r: Record<number, Course[]> = {};
        courses.courses.filter(c => c.endTime > nowFirstHour.getTime()).forEach(c => {
            const d = floorDate(new Date(c.startTime)).getTime();
            if (r[d] == undefined) r[d] = [];
            r[d].push(c);
        });

        setData(r);
    }, [courses.courses]);

    return (
        <div className="planning">
            {
                Object.entries(data).map(([day, cs]) => (
                    <>
                        <div className="row header">
                            {sameDay(now, new Date(day)) && <div className={"today"}>TODAY</div>}
                            <div className={"date"}>
                                {`${DAYS[new Date(day).getDay()]} ${formatDate(new Date(day))}`}
                            </div>
                            <div className={"divider"}></div>
                        </div>
                        <div className="row list">

                        </div>
                    </>
                ))
            }

        </div>
    );
};

export default TodayPlanning;
