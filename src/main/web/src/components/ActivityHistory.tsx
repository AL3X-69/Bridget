import {type FC, Fragment, useMemo, useState} from "react";
import {addDays, eachWeekOfInterval, format, isAfter, isBefore, startOfDay} from "date-fns";
import {fr} from "date-fns/locale";
import {Skeleton, Tooltip} from "@mui/material";
import {useItems} from "../api/items.ts";
import {range} from "../utils/arrays.ts";
import {interpolateGradient} from "../utils/style.ts";

import "./ActivityHistory.scss";

const SESSION_START = new Date(2026, 8, 1);
const WEEK_DAYS = ["L", "M", "M", "J", "V", "S", "D"];
const COLOR_MIN = "#808080";
const COLOR_MAX = "#0088FF";

const dayKey = (d: Date) => format(d, "yyyy-MM-dd");

/** Label du mois à afficher au-dessus d'une colonne (semaine contenant un 1er, ou première colonne). */
const monthLabel = (week: Date, col: number): string | null => {
    const first = range(7).map(d => addDays(week, d)).find(d => d.getDate() === 1);
    const anchor = first ?? (col === 0 ? SESSION_START : null);
    return anchor ? format(anchor, "MMM", {locale: fr}) : null;
};

const ActivityHistory: FC = () => {
    const {data: items, isSuccess} = useItems();
    const [today] = useState(() => startOfDay(new Date()));

    const weeks = useMemo(
        () => eachWeekOfInterval({start: SESSION_START, end: today}, {weekStartsOn: 1}),
        [today]
    );

    const {countPerDay, max} = useMemo(() => {
        const counts: Record<string, number> = {};
        let max = 0;
        for (const {seen} of items ?? []) {
            if (!seen) continue;
            const n = counts[seen] = (counts[seen] ?? 0) + 1;
            if (n > max) max = n;
        }
        return {countPerDay: counts, max};
    }, [items]);

    if (!isSuccess) return <Skeleton height={400}/>;

    return <div className="activity-history">
        {WEEK_DAYS.map((label, i) =>
            <div className="activity-history-label" key={i} style={{gridColumn: 1, gridRow: i + 2}}>
                {label}
            </div>
        )}

        {weeks.map((week, col) => {
            const month = monthLabel(week, col);
            return <Fragment key={dayKey(week)}>
                {month && <div className="activity-history-label" style={{gridColumn: col + 2, gridRow: 1}}>
                    {month}
                </div>}

                {range(7).map(day => {
                    const date = addDays(week, day);
                    const style = {gridColumn: col + 2, gridRow: day + 2};

                    // Hors période : cellule invisible
                    if (isBefore(date, SESSION_START) || isAfter(date, today))
                        return <div key={day} className="activity-history-day activity-history-day--hidden"
                                    style={style}/>;

                    const key = dayKey(date);
                    const count = countPerDay[key] ?? 0;
                    const title = `${count} item${count > 1 ? "s" : ""} – ${format(date, "EEEE d MMMM", {locale: fr})}`;

                    return <Tooltip title={title} key={key}>
                        <div className={`activity-history-day${count === 0 ? " activity-history-day--empty" : ""}`}
                             aria-label={title}
                             style={{
                                 ...style,
                                 // sqrt : un pic isolé n'écrase pas toutes les autres journées
                                 backgroundColor: count === 0
                                     ? undefined
                                     : interpolateGradient(COLOR_MIN, COLOR_MAX, Math.sqrt(count / max))
                             }}/>
                    </Tooltip>;
                })}
            </Fragment>;
        })}
    </div>;
};

export default ActivityHistory;