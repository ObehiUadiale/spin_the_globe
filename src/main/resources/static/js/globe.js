(function () {
    const canvas = document.getElementById("stg-globe-canvas");
    const label = document.getElementById("stg-globe-label");

    // If the globe library didn't load (e.g. no internet), quietly do nothing
    if (!canvas || typeof Globe === "undefined") return;

    const reduceMotion = window.matchMedia("(prefers-reduced-motion: reduce)").matches;

    const globe = new Globe(canvas)
        .globeImageUrl("https://cdn.jsdelivr.net/npm/three-globe/example/img/earth-blue-marble.jpg")
        .backgroundColor("rgba(0,0,0,0)")
        .width(canvas.clientWidth)
        .height(canvas.clientWidth);

    const controls = globe.controls();
    controls.enableZoom = false;
    globe.pointOfView({ altitude: 1.8 });

    function startIdleSpin() {
        controls.autoRotate = !reduceMotion;
        controls.autoRotateSpeed = 0.6;
    }

    function spinFast() {
        controls.autoRotate = !reduceMotion;
        controls.autoRotateSpeed = 25;
    }

    // Keep the globe the right size if the window changes
    window.addEventListener("resize", () => {
        globe.width(canvas.clientWidth).height(canvas.clientWidth);
    });

    startIdleSpin();

    // When the form is submitted: spin fast, then really submit
    const form = document.querySelector("form");
    if (!form) return;
    const button = form.querySelector('button[type="submit"]');
    const originalButtonText = button ? button.textContent : "";
    const originalLabelText = label.textContent;

    form.addEventListener("submit", (event) => {
        event.preventDefault();
        spinFast();
        label.textContent = "Spinning the globe…";
        if (button) {
            button.disabled = true;
            button.textContent = "Spinning…";
        }
        // On narrow screens, bring the globe into view first
        canvas.scrollIntoView({ behavior: reduceMotion ? "auto" : "smooth", block: "center" });
        setTimeout(() => form.submit(), reduceMotion ? 0 : 1800);
    });
    window.addEventListener("pageshow", (event) => {
        if (event.persisted) {
            startIdleSpin();
            label.textContent = originalLabelText;
            if (button) {
                button.disabled = false;
                button.textContent = originalButtonText;
            }
        }
    });
})();