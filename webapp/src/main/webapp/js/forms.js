document.querySelectorAll("form").forEach(f =>
    f.addEventListener("submit", () => {
        f.style.pointerEvents = "none";
    })
);
