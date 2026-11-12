import {type FC, useState, type MouseEvent} from "react";
import {DataGrid, type GridColDef} from "@mui/x-data-grid";
import {useQueries} from "@tanstack/react-query";
import {type Item, itemsQuery} from "../api/items.ts";
import {Checkbox, Chip, type PopoverPosition, Typography} from "@mui/material";
import {type College, collegesQuery} from "../api/colleges.ts";
import "./Items.scss";
import {formatDate} from "date-fns";
import {parseDate} from "../utils/dates.ts";
import ItemMenu from "../components/ItemMenu.tsx";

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
        renderCell: params => (<>
            <Checkbox checked={params.value !== undefined} disabled/>
            {
                params.value && <Typography variant="caption">
                    Vu le {formatDate(parseDate(params.value), "dd/MM/yy")}
                </Typography>
            }
        </>)
    }
];

const simplifyItem = (fi: FullItem): Item => ({
    ...fi,
    main_college: fi.main_college?.id,
    linked_colleges: fi.linked_colleges.map(c => c.id).filter(c => c !== undefined)
});


const Items: FC = () => {
    const items = useQueries({
        queries: [
            itemsQuery,
            collegesQuery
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

    // TODO: add buttons for difficulty on seen modal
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
            {
                selectedRow && <ItemMenu item={simplifyItem(selectedRow)} anchor={anchor} handleClose={handleClose}/>
            }
        </div>
    );
};

export default Items;