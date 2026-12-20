function Decision({ user, file, setRuling }) {

    if (user.type === "underwriter") {
        if (file.status === "AI DELIBERATED") {
            return (
                <div id="the_buttons">
                    <button id="approve_button" onClick={() => { setRuling("APPROVED") }}>
                        <b>APPROVE</b>
                    </button>
                    <button id="cond_approve_button" onClick={() => { setRuling("APPROVED CONDITIONALLY") }}>
                        <b>CONDITIONALLY APPROVE</b>
                    </button>
                    <button id="deny_button" onClick={() => { setRuling("DENIED") }}>
                        <b>DENY</b>
                    </button>
                </div>
            );
        }
    } else {
        return (null);
    }
}

export default Decision;