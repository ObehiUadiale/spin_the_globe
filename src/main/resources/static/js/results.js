window.addEventListener("load", () => {

    const magnifier =
        document.getElementById("magnifier");

    const intro =
        document.getElementById("intro-screen");

    const destination =
        document.getElementById("destination-found");

    const results =
        document.querySelector(".results-container");

    magnifier.style.left = "65%";
    magnifier.style.top = "20%";

    setTimeout(() => {

        magnifier.style.left = "75%";
        magnifier.style.top = "60%";

    }, 1200);

    setTimeout(() => {

        magnifier.style.left = "25%";
        magnifier.style.top = "55%";

    }, 2400);

    setTimeout(() => {

        // Tell the map that the destination has been found
        intro.classList.add("found");

        // Reveal the destination message
        destination.style.opacity = "1";
        destination.style.transform =
            "translate(-50%, -50%) scale(1)";

    }, 3600);

    setTimeout(() => {

        // Fade out the searching screen
        intro.classList.add("fade-out");

        // Reveal the results
        results.classList.remove("hidden");

        // Completely remove the intro after fading
        setTimeout(() => {
            intro.style.display = "none";
        }, 1000);

    }, 5500);

});