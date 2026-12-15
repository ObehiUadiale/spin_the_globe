const earth = document.getElementById("earth-overlay");

earth.addEventListener("click", () => {
    earth.classList.add("spin");

    earth.addEventListener("animationend", () => {
        earth.classList.remove("spin");
    }, { once: true });
});