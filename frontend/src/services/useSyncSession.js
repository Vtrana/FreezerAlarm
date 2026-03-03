import {useEffect, useState} from "react";
import axios from "axios";
import API from "./api";

export const useSyncSession = () => {
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const alreadyChecked = sessionStorage.getItem("sessionChecked");

        if (alreadyChecked) {
            setLoading(false);
            return;
        }

        const syncSession = async () => {
            try {
                const res = await API.get("/auth/session-user", {
                    withCredentials: true,
                });

                const data = res.data;

                if (data.isLoggedIn === "true") {
                    sessionStorage.setItem("isLoggedIn", "true");
                    sessionStorage.setItem("username", data.username || "");
                    sessionStorage.setItem("role", data.role || "");
                    sessionStorage.setItem("email", data.email || "");
                } else {
                    sessionStorage.clear();
                }
                sessionStorage.setItem("sessionChecked", "true"); // ✅ prevent repeat
            } catch (err) {
                console.error("Session fetch failed", err);
                sessionStorage.clear();
            } finally {
                setLoading(false);
            }
        };

        syncSession();
    }, []);


    return loading;
};
export default useSyncSession;