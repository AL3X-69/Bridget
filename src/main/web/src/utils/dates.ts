import {isSameDay, parse} from "date-fns";

export const parseDate = (s: string) => parse(s, "yyyy-MM-dd", new Date());
export const sameDay = (s: string, ref: string | Date)=> {
    if (typeof ref === "string") return s === ref;
    else return isSameDay(parseDate(s), ref);
};
