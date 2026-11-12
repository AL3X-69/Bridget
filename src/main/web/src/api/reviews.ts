import {get} from "./api.ts";
import {useQuery} from "@tanstack/react-query";
import type {Item} from "./items.ts";

export const useTodayReviews = () => useQuery({queryKey: ["reviews", "today"], queryFn: () => get<Item[]>("/api/reviews/today")});