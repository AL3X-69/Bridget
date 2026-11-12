import {lazy, StrictMode, Suspense} from 'react';
import {createRoot} from 'react-dom/client';
import './index.scss';
import Home from "./routes/Home.tsx";
import {createTheme, ThemeProvider} from "@mui/material";
import DialogProvider from "./providers/DialogProvider.tsx";
import { createBrowserRouter, redirect, RouterProvider } from "react-router";
import {checkAuth, requireAuth} from "./auth/auth.ts";
import DataOutlet from "./components/DataOutlet.tsx";

const Courses = lazy(() => import("./routes/Courses.tsx"));
const Login = lazy(() => import("./routes/Login.tsx"));
const Items = lazy(() => import("./routes/Items.tsx"));
const Scheduler = lazy(() => import("./routes/Scheduler.tsx"));

const router = createBrowserRouter([
    {
        path: "/",
        element: <DataOutlet/>,
        loader: requireAuth,
        children: [
            {
                index: true,
                element: <Home/>,
            },
            {
                path: "/courses",
                element: <Courses/>
            },
            {
                path: "/items",
                element: <Items/>
            },
            {
                path: "/scheduler",
                element: <Scheduler/>
            }
        ],
    },
    {
        path: "/login",
        loader: async () => {
            const loggedIn = await checkAuth();
            if (loggedIn) {
                throw redirect("/");
            }
            return null;
        },
        element: <Login/>
    }
]);

const darkTheme = createTheme({
    palette: {
        mode: 'dark',
    },
});


createRoot(document.getElementById('root')!).render(
    <StrictMode>
        <ThemeProvider theme={darkTheme}>
            <DialogProvider>
                <Suspense fallback={"loading"}>
                    <RouterProvider router={router}/>
                </Suspense>
            </DialogProvider>
        </ThemeProvider>
    </StrictMode>,
);
