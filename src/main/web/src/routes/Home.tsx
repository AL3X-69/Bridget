import {FC, useEffect, useState} from "react";
import "./Home.scss";
import {
    Paper,
    Grid,
    Stack,
    Typography,
    List,
    ListItem,
    ListItemAvatar,
    Avatar,
    IconButton,
    ListItemText, Skeleton, LinearProgress
} from "@mui/material";
import bridget from "../assets/bridget-guilty-gear.gif";
import {Icon} from "@iconify/react/dist/iconify.js";
import {format, isToday, parseJSON} from "date-fns";
import {fr} from "date-fns/locale/fr";
import {useQuery} from "@tanstack/react-query";
import {Course, fetchCourses} from "../api/courses.ts";
import {College, fetchColleges} from "../api/colleges.ts";
import CollegesDialog from "../components/modals/CollegesDialog.tsx";
import {Box} from "@mui/system";
import {fetchItems, Item} from "../api/items.ts";
import ActivityHistory from "../components/ActivityHistory.tsx";

const formatDate = (c: Course) => {
    const start = parseJSON(c.start);
    const end = parseJSON(c.end);
    return `${format(start, "EEEE", {locale: fr})} de ${format(start, "HH:mm")} à ${format(end, "HH:mm")}`;
};

const formatLocation = (c: Course) => {
    if (c.location == undefined) return "";
    return c.location.replaceAll(" (prévoir pc)", "");
};

const getCollegeProgress = (items: Item[], c: College) => {
    const collegeItems = items.filter(i => i.linked_colleges?.includes(c.id!));
    const seenItems = collegeItems.filter(i => i.seen);
    return [seenItems, collegeItems];
};

const computeCollegeProgress = (items: Item[], c: College) => {
    const [seenItems, collegeItems] = getCollegeProgress(items, c);
    return seenItems.length / collegeItems.length * 100;
};

const getCompletionText = (items: Item[], c: College) => {
    const [seen, full] = getCollegeProgress(items, c);
    return `${seen.length} / ${full.length} (${Math.round(computeCollegeProgress(items, c))}%)`;
};

/*
 * Home Page widgets :
 * Bridget Tamagotchi status (yay)
 * Recently seen items, upcoming, etc...
 * Graphs
 * Agenda (upcoming classes)
 */
const Home: FC = () => {
    const coursesQuery = useQuery({queryKey: ["courses"], queryFn: fetchCourses});
    const itemsQuery = useQuery({queryKey: ["items"], queryFn: fetchItems});
    const collegesQuery = useQuery({queryKey: ["colleges"], queryFn: fetchColleges});
    const [open, setOpen] = useState(false);
    const [sessionColleges, setSessionColleges] = useState<string[]>(() => {
        const data = localStorage.getItem("session-colleges");
        if (data !== null) return JSON.parse(data);
        return [];
    });

    useEffect(() => {
        localStorage.setItem("session-colleges", JSON.stringify(sessionColleges));
    }, [sessionColleges]);

    return (
        <main id="home">
            <Grid container spacing={2} sx={{m: 2}}>
                <Grid size={4}>
                    <Stack direction={"column"} spacing={2}>
                        <Paper>
                            <Typography variant={"h5"} sx={{m: 2, mb: 0}}>
                                Today planning
                            </Typography>
                            <List>
                                <ListItem secondaryAction={
                                               <IconButton
                                                  onClick={() =>
                                                      window.open("https://www.edn.fr/app/trainings/ancrage", "_blank")
                                                          ?.focus()
                                                  }>
                                                  <Icon icon={"mdi:external-link"}/>
                                              </IconButton>
                                          }>
                                    <ListItemAvatar>
                                        <Avatar sx={{bgcolor: "#0040E2"}}>
                                            <Icon icon={"mdi:anchor"}/>
                                        </Avatar>
                                    </ListItemAvatar>
                                    <ListItemText>
                                        Ancrages
                                    </ListItemText>
                                </ListItem>
                                {coursesQuery.isSuccess && coursesQuery.data.filter(v => isToday(parseJSON(v.start)))
                                    .map(c =>
                                        <ListItem sx={{ph: 2}} secondaryAction={
                                                                   <IconButton>
                                                                       <Icon
                                                                           icon="mdi:dots-vertical"/>
                                                                   </IconButton>
                                                               } key={c.name}>
                                            <ListItemAvatar>
                                                <Avatar>
                                                    <Icon icon={"healthicons:gynecology"} fontSize={"1.75rem"}/>
                                                </Avatar>
                                            </ListItemAvatar>
                                            <ListItemText
                                                primary={c.name}
                                                secondary={`${formatLocation(c)} | ${formatDate(c)}`}
                                            />
                                        </ListItem>
                                    )}
                                {itemsQuery.isSuccess && collegesQuery.isSuccess && itemsQuery.data
                                    .filter(v => v.scheduled_date !== undefined && isToday(parseJSON(v.scheduled_date)))
                                    .map(i =>
                                        <ListItem sx={{ph: 2}} secondaryAction={
                                                                   <IconButton>
                                                                       <Icon
                                                                           icon="mdi:dots-vertical"/>
                                                                   </IconButton>
                                                               } key={i.id}>
                                            <ListItemAvatar>
                                                <Avatar sx={{bgcolor: collegesQuery.data.find(c => c.id === i.main_college)?.color}}>
                                                    <Icon icon={collegesQuery.data.find(c => c.id === i.main_college)?.icon || "mdi:file-document"}
                                                          fontSize={"1.75rem"}/>
                                                </Avatar>
                                            </ListItemAvatar>
                                            <ListItemText
                                                primary={`Item ${i.number}`}
                                                secondary={i.title}
                                            />
                                        </ListItem>
                                    )}
                            </List>
                        </Paper>
                        <Paper sx={{position: "relative"}}>
                            <IconButton sx={{position: "absolute", top: 8, right: 8}} onClick={() => setOpen(true)}>
                                <Icon icon={"mdi:cog"}/>
                            </IconButton>
                            <Typography variant={"h5"} sx={{m: 2, mb: 0}}>
                                Collèges du semestre
                            </Typography>
                            <List>
                                {
                                    collegesQuery.isSuccess ? sessionColleges
                                        .map(id => collegesQuery.data.find(c => c.id === id))
                                        .filter(item => item !== undefined)
                                        .map(c => (
                                            <ListItem key={c.id}>
                                                <ListItemAvatar>
                                                    <Avatar sx={{bgcolor: c.color}}>
                                                        <Icon icon={c.icon}/>
                                                    </Avatar>
                                                </ListItemAvatar>
                                                <Stack direction={"column"} sx={{width: "100%"}}>
                                                    <ListItemText primary={c.name}/>
                                                    {
                                                        itemsQuery.isSuccess &&
                                                        <Box sx={{width: "100%", color: c.color, display: "flex",
                                                            alignItems: "center", gap: 1}}>
                                                            <Box sx={{flexGrow: 1}}>
                                                                <LinearProgress
                                                                    variant="determinate"
                                                                    color={"inherit"}
                                                                    value={computeCollegeProgress(itemsQuery.data, c)}
                                                                />
                                                            </Box>
                                                            <Typography variant="caption">
                                                                {getCompletionText(itemsQuery.data, c)}
                                                            </Typography>
                                                        </Box>
                                                    }
                                                </Stack>
                                            </ListItem>
                                        )) : collegesQuery.isPending ? <Skeleton height={100}/>
                                        : <p style={{color: "red"}}>Failed to load colleges</p>
                                }
                                <CollegesDialog open={open} handleClose={() => setOpen(false)}
                                                key={`${open}`}
                                                handleSubmit={colleges => {
                                                    setSessionColleges(colleges);
                                                    setOpen(false);
                                                }}
                                                initialSelection={sessionColleges}/>
                            </List>
                        </Paper>
                    </Stack>
                </Grid>
                <Grid size={4}>
                    <Stack direction={"column"} spacing={2}>
                        <Paper>
                            <Typography variant={"h5"} sx={{m: 2}}>
                                Activity Graph
                            </Typography>
                            <ActivityHistory/>
                        </Paper>
                        <Paper>
                            <Typography variant={"h5"} sx={{m: 2}}>
                                Upcoming classes
                            </Typography>
                        </Paper>
                    </Stack>
                </Grid>
                <Grid size={4} component={Paper}>
                    <img src={bridget} alt="bridget"/>
                </Grid>
            </Grid>
        </main>
    );
};

export default Home;