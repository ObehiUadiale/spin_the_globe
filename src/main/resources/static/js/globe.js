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

    // Globe for the passport
    if (document.querySelector(".passport-globe")) {
        const destinations = [];
        document.querySelectorAll(".saved-place[data-lat][data-lng]")
            .forEach(place => {
                destinations.push({
                    name: place.querySelector("strong").textContent,
                    lat: Number(place.dataset.lat),
                    lng: Number(place.dataset.lng),
                    link: place
                });
            });

        if (destinations.length === 0) {
            label.textContent = "Your saved destinations";
            return;
        }

        controls.enableZoom = true;

        // Adding gold markers to the globe
        globe.pointsData(destinations)
            .pointLat("lat")
            .pointLng("lng")
            .pointColor(() => "#ffd166")
            .pointAltitude(0.04)
            .pointRadius(0.7)
            .pointLabel("name")
            .onPointClick(destination => {
                destination.link.click();
            });
        let currentDestination;

        // Move the globe towards a destination
        function showDestination(destination) {
            currentDestination = destination;
            globe.pointOfView({
                lat: destination.lat,
                lng: destination.lng,
                altitude: 1.6
            }, reduceMotion ? 0 : 1500);

            label.textContent = destination.name;

            document.querySelectorAll(".saved-place")
                .forEach(place => {
                    place.classList.remove("selected");
                });

            destination.link.classList.add("selected");
        }

        // Start at the most recently saved destination
        showDestination(destinations[0]);

        // Move the globe when hovering over a destination
        destinations.forEach(destination => {
            destination.link.addEventListener("mouseenter", () => {
                showDestination(destination);
            });
            destination.link.addEventListener("focus", () => {
                showDestination(destination);
            });
        });

        return;
    }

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