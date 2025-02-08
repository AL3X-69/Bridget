import {StrictMode} from 'react';
import {createRoot} from 'react-dom/client';
import './index.scss';
import {createBrowserRouter, RouterProvider} from "react-router";
import Home from "./routes/Home.tsx";
import CoursesProvider from "./CoursesProvider.tsx";
import {createTheme, ThemeProvider} from "@mui/material";

const router = createBrowserRouter([
    {
        path: "/",
        element: <Home/>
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
            <CoursesProvider>
                <RouterProvider router={router}/>
            </CoursesProvider>
        </ThemeProvider>
    </StrictMode>,
);
