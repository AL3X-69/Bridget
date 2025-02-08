import {createContext, FC, ReactNode, useContext, useEffect, useState} from "react";

export interface Course {
    id: string;
    start_time: string;
    end_time: string;
    location: string;
    subject: Subject | null;
    name: string;
    page: string;
    written: boolean;
    written_on: string;
    reviews: Review[]
}

export interface Subject {
    id: string;
    name: string;
    color: string;
    emoji: string;
    icon: string;
    keywords: string[];
    page: string;
}

export interface Review {
    date: number;
    number: number;
    qcm: boolean;
    rereading: boolean;
    qcm_efficiency: number;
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
        .then((data: Course[]) => setCourses(data.sort((a, b) => Date.parse(a.start_time) - Date.parse(b.start_time))));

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
