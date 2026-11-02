import {get} from "./api.ts";
import {useQuery} from "@tanstack/react-query";

export interface Course {
    name: string;
    location: string;
    start: string;
    end: string;
}

export const useCourses = () => useQuery({queryKey: ["courses"], queryFn:() => get<Course[]>("/api/courses/direct")});