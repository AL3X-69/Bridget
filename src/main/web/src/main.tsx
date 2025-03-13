import {StrictMode} from 'react';
import {createRoot} from 'react-dom/client';
import './index.scss';
import {createBrowserRouter, RouterProvider} from "react-router";
import Home from "./routes/Home.tsx";
import DataProvider from "./providers/DataProvider.tsx";
import {createTheme, ThemeProvider} from "@mui/material";
import DialogProvider from "./providers/DialogProvider.tsx";
import Courses from "./routes/Courses.tsx";

const router = createBrowserRouter([
    {
        path: "/",
        element: <Home/>
    },
    {
        path: "/courses",
        element: <Courses/>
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
                <DataProvider>
                    <RouterProvider router={router}/>
                </DataProvider>
            </DialogProvider>
        </ThemeProvider>
    </StrictMode>,
);
