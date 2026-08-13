import bridget from "../assets/bridget-guilty-gear.gif";
import {login} from "../auth/auth.ts";
import {Alert, Button, Stack, TextField} from "@mui/material";
import {useState} from "react";
import {useNavigate} from "react-router";
import "./Login.scss";

const Login = () => {
    const navigate = useNavigate();
    const [status, setStatus] = useState<number>(0);
    const [username, setUsername] = useState<string>("");
    const [password, setPassword] = useState<string>("");

    const authenticate = () => {
        setStatus(1);
        login(username, password)
            .then(r => {
                if (r) navigate("/");
                else setStatus(2);
            });
    };

    return ((
        <Stack direction={"column"} height={"100%"} justifyContent={"center"} className={"login-form"}>
            {
                status === 2 && (
                    <Alert variant="filled" severity="error">
                        Informations de connexion invalides
                    </Alert>
                )
            }
            <img src={bridget} alt={"Bridget GIF"}/>
            <TextField
                required
                id="username"
                label="Nom d'utilisateur"
                margin="normal"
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
                margin="normal"
                disabled={status === 1}
                error={status === 2}
                value={password}
                onChange={e => setPassword(e.target.value)}
            />
            <Button
                variant="contained"
                fullWidth
                onClick={authenticate}
                loading={status === 1}
            >Se connecter</Button>
        </Stack>
    ));
};

export default Login;