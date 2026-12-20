function Decision({ user, file }) {

    if (user.type === "underwriter") {
        if (file.status === "AI DELIBERATED") {
            return (
                <div id="the_buttons">
                    <button id="approve_button" onClick={() => { }}>
                        <b>APPROVE</b>
                    </button>
                    <button id="cond_approve_button" onClick={() => { }}>
                        <b>CONDITIONALLY APPROVE</b>
                    </button>
                    <button id="deny_button" onClick={() => { }}>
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