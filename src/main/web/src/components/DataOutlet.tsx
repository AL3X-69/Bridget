import { Outlet } from "react-router";
import DataProvider from "../providers/DataProvider.tsx";

const DataOutlet = () => ((
    <DataProvider>
        <Outlet/>
    </DataProvider>
));

export default DataOutlet;