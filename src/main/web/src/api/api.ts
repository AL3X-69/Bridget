import {authenticatedFetch} from "../auth/auth.ts";

export const get = <T>(url: string): Promise<T> => authenticatedFetch(url).then(res => res.json());