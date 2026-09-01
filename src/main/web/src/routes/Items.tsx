import {FC, useState} from "react";
import {DataGrid, GridColDef} from "@mui/x-data-grid";
import {useQuery} from "@tanstack/react-query";
import {fetchItems, Item} from "../api/items.ts";
import {Checkbox, ListItemIcon, ListItemText, Menu, MenuItem, PopoverPosition} from "@mui/material";
import {Icon} from "@iconify/react/dist/iconify.js";
import CollegesDialog from "../components/CollegesDialog.tsx";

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
    const [selectedRow, setSelectedRow] = useState<Item | null>(null);
    const [anchor, setAnchor] = useState<PopoverPosition>();
    const [cdOpen, setCdOpen] = useState<boolean>(false);

    const handleContextMenu = (event: React.MouseEvent) => {
        event.preventDefault();
        if (!query.isSuccess) return;
        for (const item of query.data) {
            if (item.id === event.currentTarget?.getAttribute("data-id")) {
                setSelectedRow(item);
                break;
            }
        }
        if (selectedRow == null) return;
        setAnchor({
            left: event.clientX - 2,
            top: event.clientY - 4
        });

    };

    const handleClose = () => {
        setAnchor(undefined);
        setSelectedRow(null);
    };

    if (!query.isSuccess) return (
        <p>Loading...</p>
    );

    return (
        <div style={{width: "100%"}}>
            <DataGrid columns={COLUMNS}
                      slotProps={{
                          row: {
                              onContextMenu: handleContextMenu
                          }
                      }}
                      rows={query.data}
                      autosizeOnMount
                      autosizeOptions={{
                          expand: true
                      }}
                      initialState={{
                          sorting: {
                              sortModel: [{field: 'number', sort: 'asc'}],
                          },
                      }}/>
            <Menu
                open={anchor !== undefined}
                onClose={handleClose}
                anchorReference="anchorPosition"
                anchorPosition={
                    anchor
                }
                slotProps={{
                    root: {
                        onContextMenu: (event: React.MouseEvent) => {
                            event.preventDefault();
                            handleClose();
                        },
                    },
                }}
            >
                <MenuItem onClick={() => setCdOpen(true)}>
                    <ListItemIcon>
                        <Icon icon={"mdi:bookshelf"}/>
                    </ListItemIcon>
                    <ListItemText>
                        Gérer les collèges liés
                    </ListItemText>
                </MenuItem>
            </Menu>
            <CollegesDialog open={cdOpen} handleClose={() => setCdOpen(false)} item={selectedRow!}/>
        </div>
    );
};

export default Items;