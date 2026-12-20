
import { MyFooter, LogOffHeader } from "./Reusables";
import BigFile from "./BigFile";
import AIButton from "./AIButton";
import Decision from "./Decision";
import AuditPack from "./AuditPack";

export default function IndividualFile(window, setWindow, shock, setShock, staticWindow, setLogged, user, generating, setGenerating, setRuling) {

    // Stress Testing related

    function openNav() {
        document.getElementById("stress_sidebar").style.width = "20%";
        document.getElementById("center").style.width = "80%";
        document.getElementById("center").style.marginLeft = "250px";
        if (document.getElementById("eval_button")) {
            document.getElementById("eval_button").setAttribute("disabled", "disabled");
        }

    }

    function closeNav() {
        document.getElementById("stress_sidebar").style.width = "0";
        document.getElementById("center").style.width = "100%";
        document.getElementById("center").style.marginLeft = "0";
        if (document.getElementById("eval_button")) {
            document.getElementById("eval_button").removeAttribute("disabled");
        }
    }

    const CURRENT_AVG_INTEREST_RATE = 3.5;

    function onResetShock(e) {
        e.preventDefault();
        setShock(0);
        document.getElementById("shock").value = null;
        setWindow(staticWindow);
    }

    function onApplyShock(e) {
        e.preventDefault();
        var windowCopy = structuredClone(staticWindow);
        windowCopy.debt = (windowCopy.debt / CURRENT_AVG_INTEREST_RATE) * (CURRENT_AVG_INTEREST_RATE + (shock * 0.001));
        setWindow(windowCopy);
    }

    function handleShockChange(e) {
        if (e.target.value < 0) {
            setShock(0)
        }
        else {
            setShock(e.target.value)
        }
    }

    return (
        <div id="content">
            <LogOffHeader set={setLogged} isOff={generating} />
            <div>
                <div id="stress_sidebar" style={{ width: '0%' }} >
                    <button type="button" className="closebtn" onClick={closeNav}>&times;</button>
                    <br></br>
                    <h3 style={{ fontWeight: 'bold' }}>Stress Testing Console</h3>
                    <div>
                        <label htmlFor="shock">Interest rate shock (ppi)</label> <br></br>
                        <input type="number" placeholder="100" id="shock" name="shock" min="0" max="500" step="10" onChange={handleShockChange}></input>
                        <br></br>
                        <button onClick={(e) => onResetShock(e)}>Reset</button>
                        <button onClick={(e) => onApplyShock(e)}>Apply</button>
                    </div>
                </div>
                <section id="center">
                    <button disabled={generating}  className="backButton" onClick={
                        () => { setWindow(null); closeNav(); }
                    }>&larr; Back</button>
                    <h2 style={{ fontWeight: 'bold' }}>Loan Application Details</h2>
                    <h3><span style={{fontWeight: 'bold'}}>Application status</span>: {window.status}</h3>
                    <BigFile object={window} />
                    <AIButton user={user} file={window} setGenerating={setGenerating} generating={generating} />
                    <Decision user={user} file={window} setRuling={setRuling} />
                    <AuditPack user={user} file={window} />
                    <button disabled={generating} className="button" className="openbtn" style={{ width: '250px' }} onClick={openNav}>Open Stress Testing Console</button>
                    <MyFooter />
                </section>
            </div>
        </div>
    )
}