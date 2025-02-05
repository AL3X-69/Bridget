import {StrictMode} from 'react';
import {createRoot} from 'react-dom/client';
import './index.scss';
import {createBrowserRouter, RouterProvider} from "react-router";
import Home from "./routes/Home.tsx";
import CoursesProvider from "./CoursesProvider.tsx";

const router = createBrowserRouter([
    {
        path: "/",
        element: <Home/>
    }
]);

createRoot(document.getElementById('root')!).render(
    <StrictMode>
        <CoursesProvider>
            <RouterProvider router={router}/>
        </CoursesProvider>
    </StrictMode>,
);
