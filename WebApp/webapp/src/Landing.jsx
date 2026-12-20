import { MyFooter, LogOffHeader } from "./Reusables";
import IndividualFile from "./IndividualFile";
import { getDTI, getRisk } from "./functions"

export default function Landing(user, setLogged, files, window, setWindow, shock, setShock, staticWindow, setStaticWindow, generating, setGenerating, setRuling) {

    
    if (!window) {

        const d = new Date();
        let hour = d.getHours();
        let greeting;

        if (hour > 5 && hour < 12) greeting = "Morning"
        else if (hour >= 12 && hour < 17) greeting = "Afternoon"
        else greeting = "Evening"

        // These are colours that correspond to different risk classes, for easy ID
        let colorsDict = {};
        colorsDict["Very Low"] = "LimeGreen";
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
            const trimmed = file.id.slice(0, 6)
            return (<div key={file.id} className="pipeline_file" style={{ borderLeftColor: colorsDict[risk] }} onClick={() => setWindows(file)}>
                <h3 style={{ color: 'red', fontWeight: 'bold' }} >{file.status}</h3>
                <h2>{file.name} [{trimmed}]</h2>
                <p className="dti" >DTI: {dti}%</p>
                <p className="risk" style={{ color: colorsDict[risk] }}>Risk: {risk}</p>
                <small>{file.date_filed}</small>
            </div>)
        })

        return (
            <div>
                <LogOffHeader set={setLogged} isOff={false} />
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
        return IndividualFile(window, setWindow, shock, setShock, staticWindow, setLogged, user, generating, setGenerating, setRuling);
    }

}
;