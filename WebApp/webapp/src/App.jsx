import { useEffect, useState } from "react";
import './App.css'
import bcrypt from "bcryptjs";
import LogIn from "./Login";
import Landing from "./Landing";

export default function App() {
    // user details (db)
    const [user, setUser] = useState([]);
    // username
    const [name, setName] = useState("");
    // user password (hashed)
    const [pass, setPass] = useState("");
    // logged status
    const [logged, setLogged] = useState(false);
    // login submission status
    const [submit, setSubmit] = useState(false);
    // login form name error variable
    const [nameErr, setNameErr] = useState("");
    // login form password error variable
    const [passErr, setPassErr] = useState("");
    // list of all files (db)
    const [files, setFiles] = useState([]);
    // current file
    const [window, setWindow] = useState(null);
    // current file (immutable)
    const [staticWindow, setStaticWindow] = useState(null);
    // shock (stress test console)
    const [shock, setShock] = useState(null);
    // AI valuation generation
    const [generating, setGenerating] = useState(false);
    // current AI job id (only one in memory at a time; users can't leave page while ai is generating)
    const [jobId, setJobId] = useState("");

    const [ruling, setRuling] = useState("");

    function isAssigned(obj) {
        return obj.assigned_broker === user.id;
    }

    useEffect(() => {
        if (ruling) {
            try {
                fetch("/mortgage_records/" + window.id, {
                    method: 'PUT',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify({
                        status: ruling
                    })
                }).then(() => {
                    setWindow(prevWindow => ({
                        ...prevWindow,
                        status: ruling
                    }))
                    setRuling("")
                    fetch("/mortgage_records", { method: 'GET' })
                        .then(response => response.json())
                        .then(data => {
                            if (user.type === "broker") {
                                var filtered = data.filter(isAssigned)
                                setFiles(filtered)
                            }
                            else {
                                setFiles(data)
                            }
                        });
                })
            } catch (e) {
                alert(JSON.stringify(e))
            }
        }
    }, [ruling])

    // Effect concerned with generating and setting AI deliberation.
    useEffect(() => {
        // Runs every minute
        const interval = setInterval(() => {
            if (generating) {
                if (jobId) {
                    try {
                        fetch("/api/mortgage-assessment/" + jobId, {
                            method: 'GET'
                        })
                            .then(response => response.json())
                            .then(data => {
                                // Only if the job is completed do we do anything, otherwise wait more
                                if (data.status === "completed") {
                                    setWindow(prevWindow => ({
                                        ...prevWindow,
                                        ai_deliberation: data.report,
                                        status: "AI DELIBERATED"
                                    }))
                                    // put the thing back in the database!
                                    let report = data.report.replace("€", "&euro;")
                                    report = report.replace("'", "\\'")
                                    fetch("/mortgage_records/" + window.id, {
                                        method: 'PUT',
                                        headers: {
                                            'Content-Type': 'application/json'
                                        },
                                        body: JSON.stringify({
                                            ai_deliberation: report,
                                            status: "AI DELIBERATED"
                                        })
                                    })
                                    setJobId("")
                                    alert("AI Deliberation Complete.")
                                    fetch("/mortgage_records", { method: 'GET' })
                                        .then(response => response.json())
                                        .then(data => {
                                            if (user.type === "broker") {
                                                var filtered = data.filter(isAssigned)
                                                setFiles(filtered)
                                            }
                                            else {
                                                setFiles(data)
                                            }
                                        });
                                    // Unlocks all the buttons, the user is free
                                    setGenerating(false);
                                } else if (data.status === "failed") {
                                    alert("AI Deliberation Failed. Kaggle is probably down.")
                                    setJobId("")
                                    setGenerating(false);
                                }
                                else {
                                    console.log("[AI] AI Deliberation Status (30 sec. check-in): " + data.status + ", " + data.message)
                                }
                            });
                    } catch (e) {
                        alert(JSON.stringify(e))
                    }
                } else {
                    // This should run once per AI deliberation: actually sending the request
                    try {
                        fetch("/api/mortgage-assessment", {
                            method: 'POST',
                            headers: {
                                'Content-Type': 'application/json'
                            },
                            body: JSON.stringify({
                                net_monthly_income: window.income,
                                living_expenses: window.living_expenses,
                                existing_debts: window.debt,
                                mortgage_amount: window.loan_amount,
                                mortgage_term: window.mortgage_term,
                                asking_price: window.asking_price,
                                bedrooms: window.property.bedroom_count,
                                bathrooms: window.property.bathroom_count,
                                floor_area: window.property.square_footage,
                                property_type: window.property.property_type,
                                county: window.property.county,
                                ber_rating: window.property.ber_rating
                            })
                        })
                            .then(response => response.json())
                            .then(data => {
                                setJobId(data.job_id)
                                console.log("[AI] AI Deliberation posted, response: " + data.message)
                            });
                    } catch (e) {
                        alert(JSON.stringify(e))
                    }
                }
            }
        }, 30000);
        return () => clearInterval(interval);
    }, [generating, jobId, window])

    //Effect concerned with setting files once logged in.
    useEffect(() => {
        if (logged) {
            try {
                fetch("/mortgage_records", { method: 'GET' })
                    .then(response => response.json())
                    .then(data => {
                        if (user.type === "broker") {
                            var filtered = data.filter(isAssigned)
                            setFiles(filtered)
                        }
                        else {
                            setFiles(data)
                        }
                        setShock(0)
                    });
            } catch (e) {
                alert(JSON.stringify(e))
            }
        }
    }, [logged]);

    //useEffect(() => {
    //    try {
    //        fetch("/web_users", {
    //            method: 'POST',
    //            headers: { 'Content-Type': 'application/json' },
    //            body: JSON.stringify({
    //                company: "ALS Brokers p.l.c.",
    //                email: "eva.grimsdottir@als.brokers.ie",
    //                fname: "Eva",
    //                lname: "Grimsdottir",
    //                hash: "$2a$12$ykbs/m2iGZyMRCrzFJXjRuZQww9yJzYu8ArW8gVV3wIkieAQjGYJm",
    //                id: "egrimmsdottir",
    //                title: "Ms.",
    //                type: "broker"
    //            })
    //        })
    //        alert("SENT")
    //    }
    //    catch (e) {
    //        alert(JSON.stringify(e))
    //    }
    //})

    // Effect concerned with logging in.
    useEffect(() => {
        try {
            fetch("/web_users/" + name, { method: 'GET' })
                .then(response => response.json())
                .then(data => {
                    if (Object.keys(data).includes("hash")) {
                        if (bcrypt.compareSync(pass, data.hash)) {
                            setUser({
                                "fname": data.fname,
                                "lname": data.lname,
                                "email": data.email,
                                "company": data.company,
                                "id": data.id,
                                "title": data.title,
                                "type": data.type
                            })
                            setWindow(null)
                            setLogged(true)
                        }
                        else {
                            alert("Name and password do not match.")
                        }
                    }
                    else {
                        alert("Name and password do not match.")
                    }
                    setSubmit(false)
                });
        } catch (e) {
            alert(JSON.stringify(e))
        }
    }, [submit]);

    if (!logged) {
        return LogIn(setName, setPass, name, pass, setSubmit, nameErr, setNameErr, passErr, setPassErr);
    }
    else {
        return Landing(user, setLogged, files, window, setWindow, shock, setShock, staticWindow, setStaticWindow, generating, setGenerating, setRuling);
    }
}