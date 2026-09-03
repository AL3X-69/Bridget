import {authenticatedFetch} from "../auth/auth.ts";

type Body = Record<string, unknown> | unknown[];

export const get = <T>(url: string): Promise<T> => authenticatedFetch(url).then(res => res.json());
export const post = <B, T = B>(url: string, body: B): Promise<T> => authenticatedFetch(url, {
    method: "POST",
    headers: {
        "Content-Type": "application/json",
    },
    body: JSON.stringify(body)
}).then(r => r.json());
export const patch = <T>(url: string, body?: Body): Promise<T> => authenticatedFetch(url, {
    method: "PATCH",
    headers: {
        "Content-Type": "application/json",
    },
    body: body && JSON.stringify(body)
}).then(r => r.json());
