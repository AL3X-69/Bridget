import {Item} from "./items.ts";
import {get} from "./api.ts";
import {useQuery} from "@tanstack/react-query";

export const useTodayReviews = () => useQuery({queryKey: ["reviews", "today"], queryFn: () => get<Item[]>("/api/reviews/today")});