import { Outlet } from "react-router";
import {QueryClient, QueryClientProvider} from "@tanstack/react-query";
import {LocalizationProvider} from "@mui/x-date-pickers";
import {AdapterDateFns} from "@mui/x-date-pickers/AdapterDateFns";
import {fr} from "date-fns/locale/fr";

const queryClient = new QueryClient({
    defaultOptions: {
        queries: {
            staleTime: 60000
        }
    }
});

const DataOutlet = () => ((
    <QueryClientProvider client={queryClient}>
        <LocalizationProvider dateAdapter={AdapterDateFns} adapterLocale={fr}>
            <Outlet/>
        </LocalizationProvider>
    </QueryClientProvider>
));

export default DataOutlet;