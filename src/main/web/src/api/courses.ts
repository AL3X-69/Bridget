import {get} from "./api.ts";

export interface Course {
    name: string;
    location: string;
    start: string;
    end: string;
}

export const fetchCourses = () => get<Course[]>("/api/courses/direct");