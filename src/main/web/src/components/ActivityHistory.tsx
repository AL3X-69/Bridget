import {FC, useMemo, useState} from "react";
import {fetchItems} from "../api/items.ts";
import {useQuery} from "@tanstack/react-query";
import {addDays, eachWeekOfInterval, format, interval} from "date-fns";
import {range} from "../utils/arrays.ts";
import {Skeleton, Tooltip} from "@mui/material";
import {interpolateGradient} from "../utils/style.ts";

import "./ActivityHistory.scss";

const SESSION_START = new Date("2026-09-01");
const dayStr = (week: Date, day: number) => format(addDays(week, day), "yyyy-MM-dd");

const ActivityHistory: FC = () => {
    const itemsQuery = useQuery({queryKey: ["items"], queryFn: fetchItems});
    const [today] = useState(() => new Date());
    const iv = interval(SESSION_START, today);
    const columns = eachWeekOfInterval(iv, {
        weekStartsOn: 1
    });

    const itemsPerDays = useMemo(() => {
        if (!itemsQuery.isSuccess) return null;
        const r: Record<string, number> = {};

        for (const item of itemsQuery.data) {
            const day = item.seen;
            if (!day) continue;
            r[day] = (r[day] ?? 0) + 1;
        }

        return r;
    }, [itemsQuery]);

    if (itemsPerDays == null) return <Skeleton height={400}/>;
    const max = Math.max(...Object.values(itemsPerDays));
    console.log(itemsPerDays);

    return <div className={"activity-history"}>
        {["L", "M", "M", "J", "V", "S", "D"].map(((s, i) =>
                <div className={"activity-history-day"} key={s + i} style={{gridColumn: 1, gridRow: i + 2}}>
                    {s}
                </div>
        ))}
        {columns.map((week, i) => range(7).map((day) => {
                const date = addDays(week, day);
                const s = dayStr(week, day);
                if (date < SESSION_START || date > new Date() || itemsPerDays[s] == null)
                    return <div className={"activity-history-day"} key={s}
                                style={{gridColumn: i + 2, gridRow: day + 2}}/>;
                return <Tooltip title={`${itemsPerDays[s]} items - ${s}`}
                                key={s}>
                    <div className={"activity-history-day"}
                         style={{
                             gridColumn: i + 2,
                             gridRow: day + 2,
                             backgroundColor: interpolateGradient("#808080", "#0088FF",
                                 itemsPerDays[s] / max)
                         }}/>
                </Tooltip>;
            })
        )}
    </div>;
};

export default ActivityHistory;