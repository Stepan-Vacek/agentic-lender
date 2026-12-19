import { MyFooter, LogOffHeader } from "./Reusables";
import IndividualFile from "./IndividualFile";
import { getDTI, getRisk } from "./functions"

export default function Landing(user, setLogged, files, setFiles, window, setWindow, lock, setLock, shock, setShock, staticWindow, setStaticWindow) {

    // These are colours that correspond to different risk classes, for easy ID
    let colorsDict = {};
    colorsDict["Very Low"] = "ForestGreen";
    colorsDict["Low"] = "SeaGreen";
    colorsDict["Medium-Low"] = "Olive";
    colorsDict["Medium"] = "SaddleBrown";
    colorsDict["High"] = "FireBrick";
    colorsDict["Very High"] = "DarkRed";
    colorsDict["Extreme"] = "DarkMagenta";

    function setWindows(file) {
        setWindow(file)
        setStaticWindow(file)
    }

    const list = files.map(file => {
        const dti = getDTI(file);
        const risk = getRisk(dti);
        return (<div key={file.id} class="pipeline_file" style={{ borderLeftColor: colorsDict[file.risk_level] }} onClick={() => setWindows(file)}>
            <h3 style={{ color: 'red', fontWeight: 'bold' }} >{file.status}</h3>
            <h2>{file.name} [{file.id}]</h2>
            <p class="dti" >DTI: {dti}%</p>
            <p class="risk" style={{ color: colorsDict[risk] }}>Risk: {risk}</p>
            <small>{file.date_filed}</small>
        </div>)
    }

    )
    if (window === null) {

        const d = new Date();
        let hour = d.getHours();
        let greeting;

        if (hour > 5 && hour < 12) greeting = "Morning"
        else if (hour >= 12 && hour < 17) greeting = "Afternoon"
        else greeting = "Evening"
        

        return (
            <div>
                <LogOffHeader set={setLogged} />
                <section id="center">
                    <h1 id="welcome">Good {greeting}, {user.title} {user.lname}!</h1>
                    <h2>You have {files.length} file{files.length != 1 ? "s" : ""}.</h2>
                    <div id="pipeline">
                        {list}
                    </div>
                </section>
                <MyFooter />
            </div>
        )
    } else {
        return IndividualFile(window, setWindow, shock, setShock, staticWindow, setLogged);
    }

}
;