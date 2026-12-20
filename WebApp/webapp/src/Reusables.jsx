export function MyFooter() {

    return (
        <footer>
            <small>Munster Technological University.</small>
            <br></br>
            <small>Please note this application is not in any way,
                shape or form a real system for actual financial data.
                Do not enter any genuine private information.</small>
        </footer>
    )
}

export function LogOffHeader({ set, isOff }) {

    function handleLogOff(set) {
        set(false);
    }

    return (
        <header id="my_header">
            <button disabled={isOff} id="sign_off_button" onClick={
                () => { handleLogOff(set); }
            }>Sign Out</button>
            <h1>* AGENTIC LENDER</h1>
            <div className="clears"></div>
        </header>
    )
}


export function SimpleHeader() {

    return (
        <header id="my_header">
            <h1>* AGENTIC LENDER</h1>
        </header>
    )
}

