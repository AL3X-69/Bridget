import {get, post} from "./api.ts";
import {useQuery} from "@tanstack/react-query";

export interface College {
    id?: string;
    name: string;
    color: string;
    emoji: string;
    icon: string;
    keywords: string[];
    page?: string;
    current: boolean;
}

export const collegesQuery = {queryKey: ["colleges"], queryFn: () => get<College[]>("/api/colleges")};
export const useColleges = () => useQuery(collegesQuery);
export const addCollege = (college: College) => post("/api/colleges", college);
