import {FC, useState, MouseEvent, Fragment} from "react";
import {DataGrid, GridColDef} from "@mui/x-data-grid";
import {useMutation, useQueries, useQueryClient} from "@tanstack/react-query";
import {fetchItems, Item, scheduleItem, setItemSeen, updateItemColleges} from "../api/items.ts";
import {Checkbox, Chip, ListItemIcon, ListItemText, Menu, MenuItem, PopoverPosition, Typography} from "@mui/material";
import {Icon} from "@iconify/react/dist/iconify.js";
import CollegesDialog from "../components/modals/CollegesDialog.tsx";
import {College, fetchColleges} from "../api/colleges.ts";
import "./Items.scss";
import {formatDate, parse} from "date-fns";
import DateDialog from "../components/modals/DateDialog.tsx";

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
                    Vu le {formatDate(parse(params.value, "yyyy-MM-dd", new Date()), "dd/MM/yy")}
                </Typography>
            }
        </>)
    }
];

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
    const [dateOpen, setDateOpen] = useState<null | "schedule" | "seen">(null);
    const client = useQueryClient();
    const mutation = useMutation({
        mutationFn: (variables: { n: number, date: Date }) =>  dateOpen === "seen"
            ? setItemSeen(variables.n, formatDate(variables.date, "yyyy-MM-dd"))
            : scheduleItem(variables.n, formatDate(variables.date, "yyyy-MM-dd")),
        onSuccess: data => {
            client.setQueryData(["items", data.number], data);
            client.invalidateQueries({queryKey: ["items"]}).then(() => {
                setDateOpen(null);
                setAnchor(undefined);
            });
        }
    });
    const itemCollegesMutation = useMutation({
        mutationFn: (colleges: string[]) => updateItemColleges(colleges, selectedRow!.number),
        onSuccess: item => {
            client.setQueryData(["items", item.number], item);
            client.invalidateQueries({queryKey: ["items"]}).then(() => {
                setCdOpen(false);
                setAnchor(undefined);
            });
        }
    });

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

            {
                selectedRow && (
                    <Fragment key={selectedRow.number}>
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
                            <MenuItem onClick={() => setDateOpen("seen")}
                                      disabled={selectedRow.seen != undefined}>
                                <ListItemIcon>
                                    <Icon icon={"mdi:check-all"}/>
                                </ListItemIcon>
                                <ListItemText>
                                    Marquer comme vu
                                </ListItemText>
                            </MenuItem>
                            <MenuItem onClick={() => setDateOpen("schedule")}
                                      disabled={selectedRow.seen != undefined}>
                                <ListItemIcon>
                                    <Icon icon={"mdi:calendar-edit"}/>
                                </ListItemIcon>
                                <ListItemText>
                                    Programmer
                                </ListItemText>
                            </MenuItem>
                        </Menu>
                        <CollegesDialog open={cdOpen}
                                        handleClose={() => {
                                            setCdOpen(false);
                                            setAnchor(undefined);
                                        }}
                                        allowCreation={true}
                                        handleSubmit={itemCollegesMutation.mutate}
                                        initialSelection={selectedRow.linked_colleges.map(c => c.id)
                                            .filter(s => s != undefined)}/>
                        <DateDialog query={dateOpen == "seen"
                            ? "A quelle date le cours a t'il été vu ?"
                            : "Quand voulez vous programmer l'item ?"}
                                    open={dateOpen !== null}
                                    processResult={d => mutation.mutate({n: selectedRow.number, date: d})}
                                    handleClose={() => setDateOpen(null)}/>
                    </Fragment>
                )
            }

        </div>
    );
};

export default Items;