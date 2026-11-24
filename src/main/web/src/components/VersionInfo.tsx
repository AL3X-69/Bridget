import {type FC, useEffect, useState} from "react";

interface ApiInfo {
    version: string,
    commit: string,
    commit_abbrev: string,
    branch: string,
    commit_time: string,
    commit_message: string,
    commit_author: string
}

const VersionInfo: FC = () => {
    const [info , setInfo] = useState<ApiInfo | null>(null);

    useEffect(() => {
        fetch("/api")
            .then(r => r.json())
            .then(data => setInfo(data))
            .catch(err => console.error("Failed to fetch api info", err));
    }, []);

    if (info == null) return null;

    return (
        <p style={{fontSize: "12pt", color: "rgba(255, 255, 255, 0.4)", textAlign: "center"}}>
            v{info.version} - commit {info.commit_abbrev} on branch {info.branch} by {info.commit_author}
        </p>
    );
};

export default VersionInfo;
