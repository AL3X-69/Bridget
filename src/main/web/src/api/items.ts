import {get} from "./api.ts";

export interface Item {
    id: string,
    number: number,
    title: string,
    linked_courses: string[],
    main_college: string,
    linked_colleges: string[],
    seen: boolean,
}

export const fetchItems = () => get<Item[]>("/api/items");
