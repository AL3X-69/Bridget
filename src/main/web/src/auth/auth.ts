import {redirect} from "react-router";

export const login = async (username: string, password: string) => {
    const r = await fetch("/auth/login", {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
        },
        body: JSON.stringify({
            username,
            password
        })
    });

    const success = r.status === 200;

    if (success) {
        const jwt: string = (await r.json())["token"];
        localStorage.setItem("jwt", jwt);
    }

    return success;
};

export const checkAuth = (): Promise<boolean> => new Promise(resolve => {
    authenticatedFetch("/auth/me")
        .then(r => resolve(r.ok))
        .catch(() => resolve(false));
});
export const requireAuth = async () => {
    const loggedIn = await checkAuth();

    if (!loggedIn) {
        localStorage.removeItem("jwt");
        throw redirect("/login");
    }

    return null;
};

export const authenticatedFetch = (url: string, init?: RequestInit): Promise<Response> => new Promise((resolve, reject) => {
    const jwt = localStorage.getItem("jwt");
    if (jwt === null) {
        reject(new Error("Unauthorized"));
        return;
    }

    fetch(url, {
        headers: {
            Accept: "application/json",
            Authorization: "Bearer " + jwt
        },
        ...init
    }).then(async r => {
        if (r.ok) resolve(r);
        else if (r.status === 401) {
            localStorage.removeItem("jwt");
            redirect("/login");
            reject(new Error("Unauthorized"));
        } else reject(new Error("Non-ok status code: " + r.status));
    }).catch(reject);
});