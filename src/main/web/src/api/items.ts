import {get, patch} from "./api.ts";

export interface Item {
    id: string,
    number: number,
    title: string,
    linked_courses?: string[],
    main_college?: string,
    linked_colleges?: string[],
    seen?: string,
    scheduled_date?: string,
}

export const fetchItems = () => get<Item[]>("/api/items");
export const updateItemColleges = (newColleges: string[], itemNumber: number): Promise<Item> =>
    patch(`/api/items/${itemNumber}/colleges`, newColleges);
export const setItemSeen = (itemNumber: number, date?: string): Promise<Item> =>
    patch(`/api/items/${itemNumber}/seen`, {date});
export const scheduleItem = (itemNumber: number, date?: string): Promise<Item> =>
    patch(`/api/items/${itemNumber}/schedule`, {date});
