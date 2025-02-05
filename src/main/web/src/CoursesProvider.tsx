import {createContext, FC, ReactNode, useContext, useEffect, useState} from "react";

export interface Course {
    id: string;
    startTime: number;
    endTime: number;
    location: string;
    subject: Subject | null;
    name: string;
    page: string;
    written: boolean;
    writtenOn: number;
    reviews: Review[]
}

export interface Subject {
    id: string;
    name: string;
    color: string;
    emoji: string;
    keywords: string[];
    page: string;
}

export interface Review {
    date: number;
    number: number;
    qcm: boolean;
    rereading: boolean;
    qcmEfficiency: number;
    done: boolean;
}

interface CoursesContextValue {
    courses: Course[],
    refresh: () => Promise<void>
}

const CoursesContext = createContext<CoursesContextValue>({
    courses: [],
    refresh: async () => {}
});

const CoursesProvider: FC<{children: ReactNode}> = ({children}) => {
    const [courses, setCourses] = useState<Course[]>([]);

    const fetchData = () => fetch("/api/courses")
        .then(res => res.json())
        .then(data => setCourses(data));

    useEffect(() => {
        fetchData().then();
    }, []);

    return (
        <CoursesContext.Provider value={{
            courses,
            refresh: fetchData
        }}>
            {children}
        </CoursesContext.Provider>
    );
};

export default CoursesProvider;

export const useCourses = () => useContext(CoursesContext);
