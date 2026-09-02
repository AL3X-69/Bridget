import {authenticatedFetch} from "../auth/auth.ts";

export const get = <T>(url: string): Promise<T> => authenticatedFetch(url).then(res => res.json());
export const post = <T>(url: string, body: T): Promise<T> => authenticatedFetch(url, {
    method: "POST",
    headers: {
        "Content-Type": "application/json",
    },
    body: JSON.stringify(body)
}).then(r => r.json());
export const patch = <T>(url: string, body: unknown): Promise<T> => authenticatedFetch(url, {
    method: "PATCH",
    headers: {
        "Content-Type": "application/json",
    },
    body: JSON.stringify(body)
}).then(r => r.json());
