import {createContext, type FC, type ReactNode, useContext, useEffect, useState} from "react";
import type {Course, Subject} from "../types/data.ts";
import {authenticatedFetch} from "../auth/auth.ts";

interface DataContextValue {
    courses: Course[],
    subjects: Subject[],
    refresh: () => Promise<void>
}

const DataContext = createContext<DataContextValue>({
    courses: [],
    subjects: [],
    refresh: async () => {
    }
});

const DataProvider: FC<{ children: ReactNode }> = ({children}) => {
    const [courses, setCourses] = useState<Course[]>([]);
    const [subjects, setSubjects] = useState<Subject[]>([]);

    const fetchData = () => Promise.all([
        authenticatedFetch("/api/courses"),
        authenticatedFetch("/api/subjects")
    ]).then(results => Promise.all(results.map(r => r.json())))
        .then(dataArray => {
            const [courseData, subjectData] = dataArray as [Course[], Subject[]];
            setCourses(courseData.sort((a, b) => Date.parse(a.start_time)
                - Date.parse(b.start_time)));
            setSubjects(subjectData);
        });

    useEffect(() => {
        fetchData().then();
    }, []);

    return (
        <DataContext.Provider value={{
            courses,
            subjects,
            refresh: fetchData
        }}>
            {children}
        </DataContext.Provider>
    );
};

export default DataProvider;

export const useData = () => useContext(DataContext);
