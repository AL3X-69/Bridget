import {FC} from "react";
import "./Home.scss";
import TodayPlanning from "../components/TodayPlanning.tsx";

const Home: FC = () => {
    return (
        <>
            <h1>Home</h1>
            <main id="home">
                <TodayPlanning/>
            </main>
        </>
    );
};

export default Home;