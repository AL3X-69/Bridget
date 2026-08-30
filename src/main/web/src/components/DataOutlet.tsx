import { Outlet } from "react-router";
import {QueryClient, QueryClientProvider} from "@tanstack/react-query";

const queryClient = new QueryClient();

const DataOutlet = () => ((
    <QueryClientProvider client={queryClient}>
        <Outlet/>
    </QueryClientProvider>
));

export default DataOutlet;