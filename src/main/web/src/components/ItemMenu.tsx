import {ListItemIcon, ListItemText, Menu, MenuItem, type PopoverPosition} from "@mui/material";
import {Icon} from "@iconify/react/dist/iconify.js";
import CollegesDialog from "./modals/CollegesDialog";
import DateDialog from "./modals/DateDialog.tsx";
import {type FC, useState, type MouseEvent} from "react";
import {type Item, scheduleItem, setItemSeen, setQcmDone, updateItemColleges} from "../api/items.ts";
import {useMutation, useQueryClient} from "@tanstack/react-query";
import {formatDate} from "date-fns";

interface ItemMenuProps {
    item: Item,
    anchor: PopoverPosition | undefined,
    handleClose: () => void,

}

const ItemMenu: FC<ItemMenuProps> = ({item, anchor, handleClose}) => {
    const [dateOpen, setDateOpen] = useState<null | "schedule" | "seen" | "qcm">(null);
    const client = useQueryClient();
    const [cdOpen, setCdOpen] = useState<boolean>(false);
    const mutation = useMutation({
        mutationFn: (variables: { n: number, date: Date }) => dateOpen === "seen"
            ? setItemSeen(variables.n, formatDate(variables.date, "yyyy-MM-dd")) : dateOpen === "schedule"
                ? scheduleItem(variables.n, formatDate(variables.date, "yyyy-MM-dd"))
                : setQcmDone(variables.n, formatDate(variables.date, "yyyy-MM-dd")),
        onSuccess: data => {
            client.setQueryData(["items", data.number], data);
            client.invalidateQueries({queryKey: ["items"]}).then(() => {
                setDateOpen(null);
                handleClose();
            }).catch(err => console.error("Failed to invalidate queries", err));
        }
    });
    const itemCollegesMutation = useMutation({
        mutationFn: (colleges: string[]) => updateItemColleges(colleges, item.number),
        onSuccess: i => {
            client.setQueryData(["items", i.number], i);
            client.invalidateQueries({queryKey: ["items"]}).then(() => {
                setCdOpen(false);
                handleClose();
            }).catch(err => console.error("Failed to invalidate queries", err));
        }
    });

    return (
        <>
            <Menu
                open={anchor !== undefined}
                onClose={handleClose}
                anchorReference="anchorPosition"
                anchorPosition={anchor}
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
                          disabled={item.seen != undefined}>
                    <ListItemIcon>
                        <Icon icon={"mdi:check-all"}/>
                    </ListItemIcon>
                    <ListItemText>
                        Marquer comme vu
                    </ListItemText>
                </MenuItem>
                <MenuItem onClick={() => setDateOpen("qcm")}
                          disabled={item.seen == undefined || item.initial_qcm_done != undefined}>
                    <ListItemIcon>
                        <Icon icon={"mdi-checkbox-multiple-outline"}/>
                    </ListItemIcon>
                    <ListItemText>
                        Marquer les QCMs comme fait
                    </ListItemText>
                </MenuItem>
                <MenuItem onClick={() => setDateOpen("schedule")}
                          disabled={item.seen != undefined}>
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
                                handleClose();
                            }}
                            allowCreation={true}
                            handleSubmit={itemCollegesMutation.mutate}
                            initialSelection={item.linked_colleges || []}/>
            <DateDialog query={dateOpen === "seen" ? "A quelle date le cours a t'il été vu ?" : dateOpen === "schedule"
                ? "Quand voulez vous programmer l'item ?" : "Date de réalisation des QCMs ?"}
                        open={dateOpen !== null}
                        processResult={d => mutation.mutate({n: item.number, date: d})}
                        handleClose={() => setDateOpen(null)}/>
        </>
    );
};

export default ItemMenu;