document.addEventListener("DOMContentLoaded", loadHistory);

let allHistoryItems = [];

async function loadHistory() {
    const message = document.getElementById("historyMessage");
    const lostCount = document.getElementById("lostHistoryCount");
    const foundCount = document.getElementById("foundHistoryCount");

    try {
        const [lostResponse, foundResponse, handoverResponse] =
    await Promise.all([
        fetch("/api/items/history/lost"),
        fetch("/api/items/history/found"),
        fetch("/api/handovers")
    ]);

        if (!lostResponse.ok ||
    !foundResponse.ok ||
    !handoverResponse.ok) {
    throw new Error("Unable to load history records.");
}

        const lostItems = await lostResponse.json();
        const foundItems = await foundResponse.json();
        const handovers = await handoverResponse.json();
renderHandoverHistory(handovers);

        allHistoryItems = [
            ...lostItems.map(item => ({
                id: item.lostId,
                type: "Lost",
                itemName: item.itemName,
                color: item.color,
                date: item.dateLost,
                status: item.status
            })),
            ...foundItems.map(item => ({
                id: item.foundId,
                type: "Found",
                itemName: item.itemName,
                color: item.color,
                date: item.dateFound,
                status: item.status
            }))
        ];

        lostCount.textContent = lostItems.length;
        foundCount.textContent = foundItems.length;

        message.textContent =
            `Loaded ${allHistoryItems.length} historical item records.`;

        renderHistory();

    } catch (error) {
        console.error("History loading error:", error);
        message.textContent =
            "Unable to load history. Please check that the backend is running.";
        lostCount.textContent = "—";
        foundCount.textContent = "—";
    }
}

function renderHistory() {
    const tableBody = document.getElementById("historyTableBody");
    const message = document.getElementById("historyMessage");

    const selectedType =
        document.getElementById("historyType").value;

    const searchText =
        document.getElementById("historySearch").value
            .trim()
            .toLowerCase();

    const selectedStatus =
        document.getElementById("historyStatus").value;

    const filteredItems = allHistoryItems.filter(item => {
        const matchesType =
            selectedType === "all" ||
            item.type.toLowerCase() === selectedType;

        const matchesSearch =
            item.itemName.toLowerCase().includes(searchText) ||
            String(item.id).includes(searchText);

        const matchesStatus =
            selectedStatus === "all" ||
            item.status.trim().toLowerCase() ===
                selectedStatus.toLowerCase();

        return matchesType && matchesSearch && matchesStatus;
    });

    tableBody.replaceChildren();

    filteredItems.sort((a, b) => {
        return new Date(b.date) - new Date(a.date) || b.id - a.id;
    });

    for (const item of filteredItems) {
        const row = document.createElement("tr");

        const values = [
            `${item.type} #${item.id}`,
            item.type,
            item.itemName,
            item.color || "—",
            item.date || "—",
            item.status
        ];

        for (const value of values) {
    const cell = document.createElement("td");
    cell.textContent = value;
    row.appendChild(cell);
}

const actionCell = document.createElement("td");
const detailsButton = document.createElement("button");

detailsButton.textContent = "View Details";
detailsButton.type = "button";

detailsButton.addEventListener("click", () => {
    const params = new URLSearchParams({
        type: item.type.toLowerCase(),
        id: String(item.id)
    });

    window.location.href = `item-history.html?${params.toString()}`;
});

actionCell.appendChild(detailsButton);
row.appendChild(actionCell);

tableBody.appendChild(row);
    }

    message.textContent =
        `Showing ${filteredItems.length} of ${allHistoryItems.length} records.`;
}

document.getElementById("historyType")
    .addEventListener("change", renderHistory);

document.getElementById("historySearch")
    .addEventListener("input", renderHistory);

document.getElementById("historyStatus")
    .addEventListener("change", renderHistory);
    function renderHandoverHistory(handovers) {
    const tableBody = document.getElementById("handoverTableBody");
    const message = document.getElementById("handoverMessage");

    tableBody.replaceChildren();

    if (!handovers.length) {
        message.textContent = "No handover records found.";
        return;
    }

    for (const handover of handovers) {
        const row = document.createElement("tr");

        const values = [
            handover.handoverId,
            handover.claimId,
            handover.handoverDate || "—",
            handover.handoverLocation || "—",
            handover.remarks || "—"
        ];

        for (const value of values) {
            const cell = document.createElement("td");
            cell.textContent = value;
            row.appendChild(cell);
        }

        tableBody.appendChild(row);
    }

    message.textContent =
        `Showing ${handovers.length} handover records.`;
}