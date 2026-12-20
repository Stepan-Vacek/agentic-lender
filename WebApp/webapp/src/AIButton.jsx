function AIButton({ user }) {
    if (user.type === "underwriter") {
        return (
            <p>AI button goes here</p>
        );
    } else {
        return (null);
    }
}

export default AIButton;