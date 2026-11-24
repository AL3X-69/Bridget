import {get, patch} from "./api.ts";
import {useQuery} from "@tanstack/react-query";

type ItemDifficulty = "EASY" | "NORMAL" | "HARD";

export interface Item {
    id: string,
    number: number,
    title: string,
    linked_courses?: string[],
    main_college?: string,
    linked_colleges?: string[],
    seen?: string,
    initial_qcm_done?: string,
    scheduled_date?: string,
    difficulty?: ItemDifficulty,
    next_review?: string
}

export const itemsQuery = {queryKey: ["items"], queryFn: () => get<Item[]>("/api/items")};
export const useItems = () => useQuery(itemsQuery);
export const updateItemColleges = (newColleges: string[], itemNumber: number): Promise<Item> =>
    patch(`/api/items/${itemNumber}/colleges`, newColleges);
export const setItemSeen = (itemNumber: number, date?: string, diffculty?: ItemDifficulty): Promise<Item> =>
    patch(`/api/items/${itemNumber}/seen`, {date, difficulty: diffculty || "NORMAL"});
export const scheduleItem = (itemNumber: number, date?: string): Promise<Item> =>
    patch(`/api/items/${itemNumber}/schedule`, {date});
export const setQcmDone = (itemNumber: number, date?: string): Promise<Item> =>
    patch(`/api/items/${itemNumber}/qcm`, {date});