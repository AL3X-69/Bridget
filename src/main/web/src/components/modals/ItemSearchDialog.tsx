import {type FC, useState} from "react";
import {type Item, useItems} from "../../api/items.ts";
import {Autocomplete, Button, Dialog, DialogActions, DialogContent, DialogTitle, TextField} from "@mui/material";
import {wrapText} from "../../utils/text.ts";

interface ItemSearchDialogProps {
    open: boolean,
    filter?: (item: Item) => boolean,
    handleClose: () => void,
    handleSubmit: (item: Item) => void
}

const ItemSearchDialog: FC<ItemSearchDialogProps> = ({open, handleClose, handleSubmit, filter}) => {
    const itemsQuery = useItems();
    const [selectedItem, setSelectedItem] = useState<Item | null>(null);


    if (itemsQuery.isPending) return (<p>Loading...</p>);
    if (!itemsQuery.isSuccess) return (<p color={"red"}>Error: cannot load items</p>);

    let items = itemsQuery.data.toSorted((a, b) => a.number - b.number);
    if (filter) items = items.filter(filter);

    // TODO: customize render to show item number (+college icon maybe?)
    return (
        <Dialog open={open} onClose={handleClose}>
            <DialogTitle>Séléction d'un item</DialogTitle>
            <DialogContent sx={{px: 0}}>
                <Autocomplete renderInput={params => <TextField {...params} label={"Item"}/>}
                              value={selectedItem}
                              getOptionLabel={(i: Item) => `Item ${i.number} : ${wrapText(i.title, 60)}`}
                              onChange={(_, i) => setSelectedItem(i)}
                              options={items}/>
            </DialogContent>
            <DialogActions>
                <Button variant={"outlined"}
                        onClick={() => {
                            handleClose();
                        }}>
                    Annuler
                </Button>
                <Button variant={"contained"}
                        color={"success"}
                        disabled={selectedItem == null}
                        onClick={() => handleSubmit(selectedItem!)}>
                    Sauvegarder et fermer
                </Button>
            </DialogActions>
        </Dialog>
    );
};

export default ItemSearchDialog;