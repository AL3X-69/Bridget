import {createContext, FC, ReactNode, useContext, useEffect, useState} from "react";

export interface Course {
    id: string;
    start_time: string;
    end_time: string;
    location: string;
    subject: Subject | null;
    name: string;
    page: string | null;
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

interface DataContextValue {
    courses: Course[],
    subjects: Subject[],
    refresh: () => Promise<void>
}

export const DEFAULT_SUBJECT: Subject = {
    id: "",
    name: "Inconnu",
    color: "#909090",
    emoji: "",
    icon: "mdi:question-mark",
    keywords: [],
    page: ""
}

const DataContext = createContext<DataContextValue>({
    courses: [],
    subjects: [],
    refresh: async () => {}
});

const DataProvider: FC<{children: ReactNode}> = ({children}) => {
    const [courses, setCourses] = useState<Course[]>([]);
    const [subjects, setSubjects] = useState<Subject[]>([]);

    const fetchData = () => Promise.all([
        fetch("/api/courses"),
        fetch("/api/subjects")
    ]).then(results => Promise.all(results.map(r => r.json())))
        .then(dataArray => {
            const [courseData, subjectData] = dataArray as [Course[], Subject[]];
            setCourses(courseData.sort((a, b) => Date.parse(a.start_time)
                - Date.parse(b.start_time)));
            setSubjects(subjectData);
        } );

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
