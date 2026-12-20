function AIButton({ user, file, setGenerating, generating }) {

    function beginAI() {
        const button = document.getElementById("eval_button")
        button.innerHTML = "Loading... Please Wait"
        alert("Please wait a few minutes. Do not leave this web site")
        setGenerating(true)
    }

    if (user.type === "underwriter") {
        if (file.status === "APPLIED") {
            return (
                <button disabled={generating} id="eval_button" onClick={() => { beginAI(); }}>
                    <b>Begin AI Evaluation</b>
                </button>
            );
        } else if (file.status != "APPLIED") {
            return (
                <div id="ai_overview_area">
                    <h2>AI Deliberation Information</h2>
                    <div>{file.ai_deliberation}</div>
                </div>
            );
        }
    } else {
        return (null);
    }
}

export default AIButton;