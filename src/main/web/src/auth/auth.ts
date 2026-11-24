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

interface AuthenticatedFetchInit extends RequestInit {
    headers: Record<string, string>
}

export const authenticatedFetch = async (url: string, init?: AuthenticatedFetchInit): Promise<Response> => {
    const jwt = localStorage.getItem("jwt");
    if (jwt === null) throw new Error("Unauthorized");

    const r = await fetch(url, {
        ...init,
        headers: {
            Accept: "application/json",
            Authorization: "Bearer " + jwt,
            ...init?.headers
        }
    });

    if (r.ok) return r;
    else if (r.status === 401) {
        localStorage.removeItem("jwt");
        setTimeout(() => { // TODO: store current page and redirect after login
            window.location.href = "/login";
        }, 100);
        throw new Error("Unauthorized");
    } else throw new Error("Non-ok status code: " + r.status);
};