(function () {
    // ----- Success messages fade out after a few seconds -----
    document.querySelectorAll(".groups-page .success").forEach(function (msg) {
        setTimeout(function () {
            msg.classList.add("fade-out");
            setTimeout(function () { msg.remove(); }, 600); // after the fade finishes
        }, 5000);
    });

    // ----- Live updates -----
    if (!document.querySelector("[data-live]")) return;

    var INTERVAL_MS = 15000;
    var timer = null;

    function refresh() {
        fetch(location.href, { headers: { "Accept": "text/html" }, cache: "no-store" })
            .then(function (res) {
                if (!res.ok) throw new Error("HTTP " + res.status);
                return res.text();
            })
            .then(function (html) {
                var fresh = new DOMParser().parseFromString(html, "text/html");
                document.querySelectorAll("[data-live]").forEach(function (part) {
                    var match = fresh.querySelector('[data-live="' + part.dataset.live + '"]');
                    // only swap if it actually changed, so nothing flickers
                    if (match && match.innerHTML !== part.innerHTML) {
                        part.innerHTML = match.innerHTML;
                    }
                });
            })
            .catch(function () { /* offline or logged out: keep what's on screen */ });
    }

    function start() { if (!timer) timer = setInterval(refresh, INTERVAL_MS); }
    function stop() { clearInterval(timer); timer = null; }

    document.addEventListener("visibilitychange", function () {
        if (document.hidden) {
            stop();
        } else {
            refresh();
            start();
        }
    });

    if (!document.hidden) start();
})();