import {FC, useState, MouseEvent} from "react";
import {DataGrid, GridColDef} from "@mui/x-data-grid";
import {useQueries} from "@tanstack/react-query";
import {fetchItems, Item} from "../api/items.ts";
import {Checkbox, Chip, ListItemIcon, ListItemText, Menu, MenuItem, PopoverPosition} from "@mui/material";
import {Icon} from "@iconify/react/dist/iconify.js";
import CollegesDialog from "../components/modals/CollegesDialog.tsx";
import {College, fetchColleges} from "../api/colleges.ts";
import "./Items.scss";

interface FullItem extends Omit<Item, "linked_colleges" | "main_college"> {
    linked_colleges: College[];
    main_college?: College;
}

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
        headerName: "Collèges",
        cellClassName: "chips",
        renderCell: params => params.value.map((c: College) => (
            <Chip label={c.name}
                  color={"primary"}
                  key={c.id}
                  sx={c.id === params.row.main_college.id ? {bgcolor: c.color} : {color: c.color, borderColor: c.color}}
                  variant={c.id === params.row.main_college.id ? "filled" : "outlined"}/>
        ))
    },
    {
        field: "seen",
        headerName: "Vu",
        renderCell: params => (
            <Checkbox checked={params.value} disabled/>
        )
    }
];

const fullToSimpleItem = (i: FullItem) => ({
    ...i,
    main_college: i.main_college?.id,
    linked_colleges: i.linked_colleges.map(c => c.id!)
});

const Items: FC = () => {
    const items = useQueries({
        queries: [
            {queryFn: fetchItems, queryKey: ["items"]},
            {queryFn: fetchColleges, queryKey: ["colleges"]}
        ],
        combine: ([itemsQuery, collegesQuery]) => {
            const items = itemsQuery.data;
            const colleges = collegesQuery.data;
            if (items === undefined || colleges === undefined) return undefined;
            const fullItems: FullItem[] = [];
            for (const item of items) {
                fullItems.push({
                    ...item,
                    main_college: colleges.find(c => c.id === item.main_college),
                    linked_colleges: (item.linked_colleges || []).map(s => colleges.find(c => c.id === s)!)
                });
            }
            return fullItems;
        }
    });
    const [selectedRow, setSelectedRow] = useState<FullItem | null>(null);
    const [anchor, setAnchor] = useState<PopoverPosition>();
    const [cdOpen, setCdOpen] = useState<boolean>(false);

    const handleContextMenu = (event: MouseEvent) => {
        event.preventDefault();
        if (items === undefined) return;

        const id = event.currentTarget?.getAttribute("data-id");
        const item = items.find(item => item.id === id);
        if (item === undefined) return;

        setSelectedRow(item);
        setAnchor({
            left: event.clientX - 2,
            top: event.clientY - 4
        });
    };

    const handleClose = () => {
        setAnchor(undefined);
        setSelectedRow(null);
    };

    if (items === undefined) return (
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
                      rows={items}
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
                        onContextMenu: (event: MouseEvent) => {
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
            {
                selectedRow && <CollegesDialog open={cdOpen}
                                               key={selectedRow.number}
                                               handleClose={() => {
                                                   setCdOpen(false);
                                                   setAnchor(undefined);
                                               }}
                                               item={fullToSimpleItem(selectedRow)}/>
            }
        </div>
    );
};

export default Items;