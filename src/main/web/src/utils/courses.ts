import {Course} from "../providers/DataProvider.tsx";
import {isBefore, parseJSON} from "date-fns";

export const isLate = (c: Course) => !isDone(c) && isBefore(parseJSON(c.end_time), Date.now());
export const isDone = (c: Course) => c.written || c.page === "NONE";
export const isWaiting = (c: Course) => !isDone(c);
