import bridget from "../assets/bridget-guilty-gear.gif";
import {login} from "../auth/auth.ts";
import {Alert, Button, Stack, TextField} from "@mui/material";
import {type SubmitEventHandler, useState} from "react";
import {useNavigate} from "react-router";
import "./Login.scss";
import VersionInfo from "../components/VersionInfo.tsx";

const Login = () => {
    const navigate = useNavigate();
    const [status, setStatus] = useState<number>(0);
    const [username, setUsername] = useState<string>("");
    const [password, setPassword] = useState<string>("");
    const authenticate: SubmitEventHandler<HTMLFormElement> = e => {
        e.preventDefault();
        setStatus(1);
        login(username, password).then(r => {
            if (r) return navigate("/");
            else setStatus(2);
        }).catch(err => console.log("failed login", err));
    };

    return ((
        <Stack direction={"column"} sx={{height: "100%"}} className={"login-form"}>
            {
                status === 2 && (
                    <Alert variant="filled" severity="error">
                        Informations de connexion invalides
                    </Alert>
                )
            }
            <img src={bridget} alt={"Bridget GIF"}/>
            <form onSubmit={authenticate}>
                <TextField
                    required
                    id="username"
                    label="Nom d'utilisateur"
                    margin="dense"
                    disabled={status === 1}
                    error={status === 2}
                    value={username}
                    onChange={e => setUsername(e.target.value)}
                />
                <TextField
                    required
                    id="password"
                    label="Mot de passe"
                    type="password"
                    margin="dense"
                    disabled={status === 1}
                    error={status === 2}
                    value={password}
                    onChange={e => setPassword(e.target.value)}
                />
                <Button
                    variant="contained"
                    fullWidth
                    type="submit"
                    loading={status === 1}
                >Se connecter</Button>
            </form>
            <VersionInfo/>
        </Stack>
    ));
};

export default Login;