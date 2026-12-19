import { MyFooter, LogOffHeader } from "./Reusables";
import IndividualFile from "./IndividualFile";
import { getDTI, getRisk } from "./functions"

export default function Landing(user, setLogged, files, setFiles, window, setWindow, lock, setLock, shock, setShock, staticWindow, setStaticWindow) {

    if (lock === false) {
        if (user.type === "broker") {
            setFiles(files.filter(file => file.assigned_broker === user.id))
        }
        setShock(0)
        setLock(true)
    }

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

    const list = files.map(file =>
        <div key={file.id} class="pipeline_file" style={{ borderLeftColor: colorsDict[file.risk_level] }} onClick={() => setWindows(file)}>
            <h3 style={{ color: 'red', fontWeight: 'bold' }} >{file.status}</h3>
            <h2>{file.name} [{file.id}]</h2>
            <p class="dti" >DTI: {getDTI(file)}%</p>
            <p class="risk" style={{ color: colorsDict[file.risk_level] }}>Risk: {getRisk(getDTI(file))}</p>
            <small>{file.date_filed}</small>
        </div>
    )
    if (window === null) {
        return (
            <div>
                <LogOffHeader set={setLogged} />
                <section id="center">
                    <h1 id="welcome">Good Afternoon, {user.title} {user.lname}!</h1>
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