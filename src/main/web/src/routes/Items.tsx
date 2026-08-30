import {FC} from "react";
import {DataGrid, GridColDef} from "@mui/x-data-grid";
import {useQuery} from "@tanstack/react-query";
import {fetchItems} from "../api/items.ts";
import {Checkbox} from "@mui/material";

const COLUMNS: GridColDef[] = [
    {
        field: "number",
        headerName: "N°",
        maxWidth: 80
    },
    {
        field: "title",
        headerName: "Titre",
        minWidth: 400
    },
    {
        field: "linked_colleges",
        headerName: "Collèges"
    },
    {
        field: "seen",
        headerName: "Vu",
        renderCell: params => (
            <Checkbox checked={params.value} disabled/>
        )
    }
];

const Items: FC = () => {
    const query = useQuery({queryKey: ["items"], queryFn: fetchItems});

    if (!query.isSuccess) return (
        <p>Loading...</p>
    );

    return (
        <DataGrid columns={COLUMNS}
                  rows={query.data}
                  sx={{width: "100%"}}
                  autosizeOnMount
                  autosizeOptions={{
                      expand: true
                  }}
                  initialState={{
                      sorting: {
                          sortModel: [{field: 'number', sort: 'asc'}],
                      },
                  }}/>
    );
};

export default Items;