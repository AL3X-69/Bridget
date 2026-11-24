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

export const DEFAULT_SUBJECT: Subject = {
    id: "",
    name: "Inconnu",
    color: "#909090",
    emoji: "",
    icon: "mdi:question-mark",
    keywords: [],
    page: ""
};