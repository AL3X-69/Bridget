import {type FC, useState} from "react";
import {
    Button,
    ButtonGroup,
    Checkbox,
    Chip,
    FormControlLabel,
    FormGroup,
    Grid,
    Paper, type PopoverPosition,
    Stack,
    Typography
} from "@mui/material";
import {Icon} from "@iconify/react/dist/iconify.js";
import {
    addDays,
    compareAsc,
    differenceInDays,
    format,
    formatDate,
    isBefore,
    isToday,
    startOfDay,
    startOfWeek
} from "date-fns";
import {getFirstNonNull, range} from "../utils/arrays.ts";
import {fr} from "date-fns/locale/fr";
import {type Item, scheduleItem, useItems} from "../api/items.ts";
import {parseDate, sameDay} from "../utils/dates.ts";
import {type College, useColleges} from "../api/colleges.ts";
import ItemSearchDialog from "../components/modals/ItemSearchDialog.tsx";
import {useMutation, useQueryClient} from "@tanstack/react-query";
import "./Scheduler.scss";
import {wrapText} from "../utils/text.ts";
import {getTextColor, hexToRgba} from "../utils/style.ts";
import ItemMenu from "../components/ItemMenu.tsx";

const getStatusIcon = (item: Item) => {
    if (!item.seen) return "mdi-notebook-check";
    else if (!item.initial_qcm_done) return "mdi-checkbox-multiple-outline";
    else if (item.next_review && !isBefore(new Date(), parseDate(item.next_review))) return "mdi-history";
    else return "mdi-check";
};

const getStatusText = (item: Item) => {
    if (!item.seen) return "En attente de première lecture";
    else if (!item.initial_qcm_done) return "En attente des QCMs";
    else if (item.next_review && !isBefore(new Date(), parseDate(item.next_review))) return "En attente de révision";
    else return "Vu en 1ere lecture";
};

const ItemPaper: FC<{ item: Item, colleges: College[], hint?: string }> = ({item, colleges, hint}) => {
    const mc = colleges.find(c => c.id === item.main_college);
    const [anchor, setAnchor] = useState<PopoverPosition | null>(null);
    if (mc === undefined) return null;

    // TODO: impl review mode for item menu
    return (
        <Paper sx={{bgcolor: mc.color, padding: 1, display: "flex", flexDirection: "column"}} className={"item-paper"}
               onContextMenu={e => {
                   e.preventDefault();
                   setAnchor({
                       left: e.clientX - 2,
                       top: e.clientY - 4
                   });
               }}>
            <Typography sx={{color: getTextColor(mc.color)}}>
                {`Item ${item.number} - ${wrapText(item.title, 100)}`}
            </Typography>
            {
                <Typography variant={"caption"} sx={{color: getTextColor(mc.color)}}>
                    {hint && <span style={{color: "red"}}>{`${hint} | `}</span>}
                    {getStatusText(item)}
                </Typography>
            }
            <Typography variant={"caption"} sx={{color: hexToRgba(getTextColor(mc.color), 0.75), fontStyle: "italic"}}>
                {mc.name}
            </Typography>
            <Icon icon={getStatusIcon(item)} className={"icon"} color={getTextColor(mc.color)} fontSize={"25"}/>
            {anchor && <ItemMenu item={item} anchor={anchor} handleClose={() => setAnchor(null)}/>}
        </Paper>
    );
};

const hasNextReview = (i: Item): i is Item & { next_review: string } => i.next_review !== undefined;
const isScheduled = (i: Item): i is Item & { scheduled_date: string } => i.scheduled_date !== undefined;

interface SchedulerOptions {
    includeLate: boolean
}

const Scheduler: FC = () => {
    const [today] = useState(() => startOfDay(new Date()));
    const [offset, setOffset] = useState(0);
    const wkStart = addDays(startOfWeek(today, {locale: fr}), 7 * offset);
    const [selectedDate, setSelectedDate] = useState<Date | null>(null);
    const itemsQuery = useItems();
    const collegesQuery = useColleges();
    const client = useQueryClient();
    const mutation = useMutation({
        mutationFn: (variables: {
            n: number,
            d: Date
        }) => scheduleItem(variables.n, formatDate(variables.d, "yyyy-MM-dd")),
        onSuccess: data => {
            client.setQueryData(["items", data.number], data);
            client.invalidateQueries({queryKey: ["items"]})
                .then()
                .catch(err => console.error("Failed to invalidate queries", err));
        }
    });
    const [options, setOptions] = useState<SchedulerOptions>({
        includeLate: true
    });

    if (itemsQuery.isPending || collegesQuery.isLoading) return (<p>Loading...</p>);

    if (!itemsQuery.isSuccess || !collegesQuery.isSuccess) return (<p color={"red"}>Error: cannot load data</p>);

    const items = itemsQuery.data;
    const colleges = collegesQuery.data;
    const awaitingFilter = (i: Item) => i.scheduled_date == undefined
        && i.seen == undefined
        && colleges.find(c => c.id === i.main_college)?.current === true;

    return (
        <>
            <Stack direction={"row"} spacing={2}>
                <Typography color={"error"}>
                    {items.filter(awaitingFilter).length} items waiting to be scheduled
                    <br/>
                    {differenceInDays(new Date(2027, 1, 26), today)} days left until final exam
                </Typography>
                <ButtonGroup variant="contained" aria-label="Basic button group">
                    <Button onClick={() => setOffset(offset - 1)}>
                        <Icon icon={"mdi-chevron-left"}/>
                    </Button>
                    <Button disabled={offset === 0} onClick={() => setOffset(0)}>This week</Button>
                    <Button onClick={() => setOffset(offset + 1)}>
                        <Icon icon={"mdi-chevron-right"}/>
                    </Button>
                </ButtonGroup>
                <FormGroup>
                    <FormControlLabel control={
                                           <Checkbox checked={options.includeLate}
                                                     onChange={(e) => setOptions({
                                                         ...options,
                                                         includeLate: e.target.checked
                                                     })}/>
                                      } label="Include late reviews"/>
                </FormGroup>
            </Stack>
            <Grid container columns={15} sx={{
                '--Grid-borderWidth': '1px',
                borderTop: 'var(--Grid-borderWidth) solid',
                borderLeft: 'var(--Grid-borderWidth) solid',
                borderColor: 'divider',
                '& > div': {
                    borderRight: 'var(--Grid-borderWidth) solid',
                    borderBottom: 'var(--Grid-borderWidth) solid',
                    borderColor: 'divider',
                    padding: 1
                },
                width: "100%",
                mt: 2
            }}>
                <Grid size={1}/>
                {range(7).map(i => addDays(wkStart, i)).map(d => (
                    <Grid size={2} key={d.toString()} sx={{position: "relative"}}>
                        {
                            isToday(d) && <Chip color={"error"}
                                                label={"TODAY"}
                                                size={"small"}
                                                sx={{
                                                    fontWeight: 700,
                                                    fontSize: 10,
                                                    position: "absolute",
                                                    right: 5,
                                                    "& > .MuiChip-icon": {fontSize: 12}
                                                }}
                                                icon={<Icon icon={"mdi:record"} className={"blinking"}/>}/>
                        }
                        <Typography variant={"h5"}>
                            {format(d, "iii", {locale: fr})}
                        </Typography>
                        <Typography variant={"h3"}>
                            {format(d, "dd")}
                        </Typography>
                        <Typography variant={"h6"} color={"textDisabled"}>
                            {format(d, "LLL", {locale: fr})}
                        </Typography>
                    </Grid>
                ))}
                <Grid size={1}>
                    Items en première lecture
                </Grid>
                {range(7).map(i => addDays(wkStart, i)).map(d => (
                    <Grid size={2} key={d.toString()} sx={{gap: 1, display: "flex", flexDirection: "column"}}>
                        {items.filter(i => i.scheduled_date != null && sameDay(i.scheduled_date, d))
                            .map(i => <ItemPaper item={i} colleges={colleges} key={i.id}/>)}
                        {
                            isToday(d) && <>
                                {items.filter(i => i.seen && !i.initial_qcm_done)
                                    .map(i => <ItemPaper item={i} colleges={colleges} key={i.id}/>)}
                                {
                                    options.includeLate && items.filter(isScheduled)
                                        .filter(i => i.seen == undefined && isBefore(i.scheduled_date, today))
                                        .toSorted((a, b) => getFirstNonNull(compareAsc(a.scheduled_date, b.scheduled_date), a.number - b.number))
                                        .map(i => <ItemPaper item={i} colleges={colleges} key={i.id}
                                                             hint={`Initialement prévu le ${format(i.scheduled_date, "dd/MM")}`}/>)
                                }
                            </>
                        }
                        {
                            !isBefore(d, today) && <>
                                <Paper component={Button} variant={"outlined"} sx={{
                                    bgcolor: "transparent",
                                    color: "gray",
                                    borderStyle: "dashed",
                                    width: "100%",
                                    fontSize: "8pt",
                                }} onClick={() => setSelectedDate(d)}>
                                    Schedule item
                                </Paper>
                            </>
                        }
                    </Grid>
                ))}
                <Grid size={1}>
                    Items en révision
                </Grid>
                {
                    range(7).map(i => addDays(wkStart, i)).map(d => (
                        <Grid size={2} key={d.toString()} sx={{gap: 1, display: "flex", flexDirection: "column"}}>
                            {items.filter(i => i.next_review && sameDay(i.next_review, d))
                                .map(i => <ItemPaper item={i} colleges={colleges} key={i.id}/>)}
                            {
                                isToday(d) && options.includeLate && items.filter(hasNextReview)
                                    .filter(i => isBefore(i.next_review, today))
                                    .toSorted((a, b) => getFirstNonNull(compareAsc(a.next_review, b.next_review), a.number - b.number))
                                    .map(i => <ItemPaper item={i} colleges={colleges} key={i.id}
                                                         hint={`Retard de ${differenceInDays(today, i.next_review)} jours`}/>)
                            }
                        </Grid>
                    ))
                }
            </Grid>
            <ItemSearchDialog open={selectedDate !== null} handleClose={() => setSelectedDate(null)}
                              handleSubmit={(i) => {
                                  console.log(selectedDate);
                                  if (selectedDate === null) return;
                                  mutation.mutate({n: i.number, d: selectedDate});
                                  setSelectedDate(null);
                              }}
                              filter={awaitingFilter}/>
        </>
    )
        ;
};

export default Scheduler;
