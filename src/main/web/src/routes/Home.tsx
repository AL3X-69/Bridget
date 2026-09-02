import {FC} from "react";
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
    ListItemText
} from "@mui/material";
import bridget from "../assets/bridget-guilty-gear.gif";
import {Icon} from "@iconify/react/dist/iconify.js";
import {format, isToday, parseJSON} from "date-fns";
import {fr} from "date-fns/locale/fr";
import {useQuery} from "@tanstack/react-query";
import {Course, fetchCourses} from "../api/courses.ts";

const formatDate = (c: Course) => {
    const start = parseJSON(c.start);
    const end = parseJSON(c.end);
    return `${format(start, "EEEE", {locale: fr})} de ${format(start, "HH:mm")} à ${format(end, "HH:mm")}`;
};

const formatLocation = (c: Course) => {
    if (c.location == undefined) return "";
    return c.location.replaceAll(" (prévoir pc)", "");
};

/*
 * Home Page widgets :
 * Bridget Tamagotchi status (yay)
 * Recently seen items, upcoming, etc...
 * Graphs
 * Agenda (upcoming classes)
 */
const Home: FC = () => {
    /*const [courses, setCourses] = useState<Course[]>([]);

    useEffect(() => {
        authenticatedFetch("/api/courses/direct?l=5")
            .then(r => r.json())
            .then(setCourses);
    }, []);*/

    const query = useQuery({queryKey: ["courses"], queryFn: fetchCourses});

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
                                            window.open("https://www.edn.fr/app/trainings/ancrage", "_blank")?.focus()}>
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
                                {query.isSuccess && query.data.filter(v => isToday(parseJSON(v.start))).map((c, i) =>
                                    <ListItem sx={{ph: 2}} secondaryAction={
                                        <IconButton>
                                            <Icon
                                                icon="mdi:dots-vertical"/>
                                        </IconButton>
                                    } key={i}>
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
                            </List>
                        </Paper>
                        <Paper>
                            <Typography variant={"h5"} sx={{m: 2, mb: 0}}>
                                Collèges
                            </Typography>

                        </Paper>
                    </Stack>
                </Grid>
                <Grid size={4}>
                    <Stack direction={"column"} spacing={2}>
                        <Paper>
                            <Typography variant={"h5"} sx={{m: 2}}>
                                Activity Graph
                            </Typography>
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