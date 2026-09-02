import {get, post} from "./api.ts";

export interface College {
    id?: string;
    name: string;
    color: string;
    emoji: string;
    icon: string;
    keywords: string[];
    page?: string;
}

export const fetchColleges = () => get<College[]>("/api/colleges");
export const addCollege = (college: College) => post("/api/colleges", college);
