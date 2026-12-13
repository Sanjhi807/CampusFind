
async function loadDashboard() {
    try {
        const response = await fetch("/api/dashboard/stats");

        if (!response.ok) {
            throw new Error("Failed to load dashboard statistics");
        }

        const stats = await response.json();

        document.getElementById("lostCount").textContent =
            stats.lostCount;

        document.getElementById("foundCount").textContent =
            stats.foundCount;

        document.getElementById("claimCount").textContent =
            stats.claimCount;

        document.getElementById("matchCount").textContent =
            stats.matchCount;

    } catch (error) {
        console.error("Error loading dashboard:", error);
    }
}

function showMessage(action) {
    const messageBox = document.getElementById("messageBox");

    messageBox.textContent =
        action + " page will be connected in the next steps.";

    messageBox.classList.add("show");

    setTimeout(() => {
        messageBox.classList.remove("show");
    }, 2500);
}

loadDashboard();
