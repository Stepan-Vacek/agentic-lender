import { MyFooter, MyHeader } from "./Reusables";
import IndividualFile from "./IndividualFile";
import { getDTI, getRisk } from "./functions"

export default function Landing(user, setlogged, files, setFiles, window, setWindow, lock, setLock, shock, setShock, staticWindow, setStaticWindow) {

    function handleLogOff(setlogged) {
        setlogged(false);
    }

    if (lock === false) {
        if (user.type === "broker") {
            setFiles(files.filter(file => file.assigned_broker === user.id))
        }
        setShock(0)
        setLock(true)
    }

    function setWindows(file) {
        setWindow(file)
        setStaticWindow(file)
    }

    const list = files.map(file =>
        <div class="pipeline_file" onClick={() => setWindows(file)}>
            <h2>{file.name} [{file.id}]</h2>
            <h3 style={{ color: 'red', fontWeight: 'bold' }} >{file.status}</h3>
            <p class="dti">DTI: {getDTI(file)}%</p>
            <p class="risk" style={{ color: file.risk_level === "Very Low" ? 'green' : 'red' }}>Risk: {getRisk(getDTI(file))}</p>
            <small>{file.date_filed}</small>
        </div>
    )
    if (window === null) {
        return (
            <div>
                <MyHeader />
                <section id="center">
                    <h1>Good Afternoon, {user.title} {user.lname}!</h1>
                    <h2>You have {files.length} file{files.length != 1 ? "s" : ""}.</h2>
                    <div id="pipeline">
                        {list}
                    </div>
                    <div>
                        <button onClick={() => handleLogOff(setlogged)}>
                            [Log Off]
                        </button>
                    </div>

                </section>
                <MyFooter />
            </div>
        )
    } else {
        return IndividualFile(window, setWindow, shock, setShock, staticWindow);
    }

}
;