async function loadDashboard() {
    try {
        const lostResponse = await fetch("http://localhost:8080/api/items/lost");
        const foundResponse = await fetch("http://localhost:8080/api/items/found");

        const lostItems = await lostResponse.json();
        const foundItems = await foundResponse.json();

        document.getElementById("lostCount").textContent = lostItems.length;
        document.getElementById("foundCount").textContent = foundItems.length;

    } catch (error) {
        console.error("Error loading dashboard data:", error);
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