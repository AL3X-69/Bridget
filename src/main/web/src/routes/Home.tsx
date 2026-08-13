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
    ListItemText
} from "@mui/material";
import bridget from "../assets/bridget-guilty-gear.gif";
import {Icon} from "@iconify/react/dist/iconify.js";
import {authenticatedFetch} from "../auth/auth.ts";
import {format, parseJSON} from "date-fns";

interface Course {
    name: string;
    location: string;
    start: string;
    end: string;
}

const formatDate = (c: Course) => {
    const start = parseJSON(c.start);
    const end = parseJSON(c.end);
    return `${format(start, "dd/MM HH/mm")} - ${format(end, "HH/mm")}`;
}

/*
 * Home Page widgets :
 * Bridget Tamagotchi status (yay)
 * Recently seen items, upcoming, etc...
 * Graphs
 * Agenda (upcoming classes)
 */
const Home: FC = () => {
    const [courses, setCourses] = useState<Course[]>([]);

    useEffect(() => {
        authenticatedFetch("/api/courses/direct")
            .then(r => r.json())
            .then(setCourses);
    }, []);

    return (
        <main id="home">
            <Grid container spacing={2} sx={{m: 2}}>
                <Grid size={4}>
                    <Stack direction={"column"} spacing={2}>
                        <Paper>
                            <Typography variant={"h5"}>
                                Upcoming classes
                            </Typography>
                            <List>
                                {courses.map((c, i) => <ListItem sx={{ph: 2}} secondaryAction={
                                    <IconButton onClick={() => {}}>
                                        <Icon icon="mdi:dots-vertical"/>
                                    </IconButton>
                                } key={i}>
                                    <ListItemAvatar>
                                        <Avatar>
                                            <Icon icon={"healthicons:gynecology"} fontSize={"1.75rem"}/>
                                        </Avatar>
                                    </ListItemAvatar>
                                    <ListItemText
                                        primary={c.name}
                                        secondary={`${c.location} | ${formatDate(c)}`}
                                    />
                                </ListItem>)}
                            </List>
                        </Paper>
                        <Paper>
                            <Typography variant={"h5"}>
                                Upcoming classes
                            </Typography>
                        </Paper>
                    </Stack>
                </Grid>
                <Grid size={4}>
                    <Stack direction={"column"} spacing={2}>
                        <Paper>
                            <Typography variant={"h5"}>
                                Upcoming classes
                            </Typography>
                        </Paper>
                        <Paper>
                            <Typography variant={"h5"}>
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