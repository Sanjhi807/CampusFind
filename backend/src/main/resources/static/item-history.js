document.addEventListener("DOMContentLoaded", loadItemHistory);

async function loadItemHistory() {
    const message = document.getElementById("itemHistoryMessage");
    const details = document.getElementById("itemDetails");

    const params = new URLSearchParams(window.location.search);
    const type = params.get("type");
    const id = Number(params.get("id"));

    if (!["lost", "found"].includes(type) ||
        !Number.isInteger(id) || id <= 0) {
        message.textContent =
            "Invalid item selection. Please return to History and select an item.";
        return;
    }

    try {
        const [lostResponse, foundResponse, matchesResponse,
               claimsResponse, handoversResponse] = await Promise.all([
            fetch("/api/items/history/lost"),
            fetch("/api/items/history/found"),
            fetch("/api/matches"),
            fetch("/api/claims"),
            fetch("/api/handovers")
        ]);

        if (!lostResponse.ok || !foundResponse.ok ||
            !matchesResponse.ok || !claimsResponse.ok ||
            !handoversResponse.ok) {
            throw new Error("One or more history APIs could not be loaded.");
        }

        const [lostItems, foundItems, matches, claims, handovers] =
            await Promise.all([
                lostResponse.json(),
                foundResponse.json(),
                matchesResponse.json(),
                claimsResponse.json(),
                handoversResponse.json()
            ]);

        const items = type === "lost" ? lostItems : foundItems;

        const item = items.find(record =>
            Number(type === "lost" ? record.lostId : record.foundId) === id
        );

        if (!item) {
            message.textContent = "The selected item was not found.";
            return;
        }

        showItemDetails(item, type, id);
        showRelatedMatches(matches, type, id);
        showRelatedClaims(claims, handovers, type, id);

        message.textContent =
            `History loaded for ${item.itemName} (${type} item #${id}).`;

    } catch (error) {
        console.error("Item history error:", error);
        message.textContent =
            "Unable to load item history. Check that the backend is running.";
    }
}

function showItemDetails(item, type, id) {
    const container = document.getElementById("itemDetails");

    const fields = [
        ["Item ID", `${type === "lost" ? "Lost" : "Found"} #${id}`],
        ["Record Type", type === "lost" ? "Lost Item" : "Found Item"],
        ["Item Name", item.itemName],
        ["Color", item.color],
        ["Description", item.description],
        ["Date", type === "lost" ? item.dateLost : item.dateFound],
        ["Current Status", item.status]
    ];

    container.replaceChildren();

    for (const [label, value] of fields) {
        const paragraph = document.createElement("p");
        const strong = document.createElement("strong");

        strong.textContent = `${label}: `;
        paragraph.appendChild(strong);
        paragraph.appendChild(
            document.createTextNode(
                value === null || value === undefined || value === ""
                    ? "—"
                    : String(value)
            )
        );

        container.appendChild(paragraph);
    }
}

function showRelatedMatches(matches, type, id) {
    const container = document.getElementById("itemMatches");
    container.replaceChildren();

    const related = matches.filter(match =>
        Number(type === "lost" ? match.lostId : match.foundId) === id
    );

    if (related.length === 0) {
        container.textContent = "No related matches were returned by the matches API.";
        return;
    }

    const table = document.createElement("table");
    const header = table.createTHead().insertRow();

    for (const label of [
        "Match ID", "Related Item", "Match Date", "Score", "Status"
    ]) {
        const th = document.createElement("th");
        th.textContent = label;
        header.appendChild(th);
    }

    const body = table.createTBody();

    for (const match of related) {
        const row = body.insertRow();

        const relatedItem = type === "lost"
            ? `Found #${match.foundId} — ${match.foundItemName}`
            : `Lost #${match.lostId} — ${match.lostItemName}`;

        for (const value of [
            match.matchId,
            relatedItem,
            match.matchDate,
            match.matchScore,
            match.matchStatus
        ]) {
            row.insertCell().textContent =
                value === null || value === undefined ? "—" : String(value);
        }
    }

    container.appendChild(table);
}

function showRelatedClaims(claims, handovers, type, id) {
    const container = document.getElementById("itemClaims");
    container.replaceChildren();

    if (type === "lost") {
        container.textContent =
            "Claims and handovers are linked to found items. Check the related found item to view its claim history.";
        return;
    }

    const relatedClaims = claims.filter(claim =>
        Number(claim.foundId) === id
    );

    if (relatedClaims.length === 0) {
        container.textContent = "No claims were found for this item.";
        return;
    }

    for (const claim of relatedClaims) {
        const section = document.createElement("section");
        const heading = document.createElement("h4");

        heading.textContent = `Claim #${claim.claimId}`;
        section.appendChild(heading);

        const claimFields = [
            ["Claim Date", claim.claimDate],
            ["Claimant User ID", claim.userId],
            ["Claim Status", claim.claimStatus],
            ["Ownership Proof", claim.ownershipProof]
        ];

        for (const [label, value] of claimFields) {
            const paragraph = document.createElement("p");
            paragraph.textContent =
                `${label}: ${
                    value === null || value === undefined || value === ""
                        ? "—"
                        : value
                }`;
            section.appendChild(paragraph);
        }

        const relatedHandovers = handovers.filter(handover =>
            Number(handover.claimId) === Number(claim.claimId)
        );

        if (relatedHandovers.length > 0) {
            const handoverHeading = document.createElement("h5");
            handoverHeading.textContent = "Handover Records";
            section.appendChild(handoverHeading);

            for (const handover of relatedHandovers) {
                const paragraph = document.createElement("p");
                paragraph.textContent =
                    `Handover #${handover.handoverId} | ` +
                    `Date: ${handover.handoverDate || "—"} | ` +
                    `Location: ${handover.handoverLocation || "—"} | ` +
                    `Staff: ${handover.staffName || "—"} | ` +
                    `Remarks: ${handover.remarks || "—"}`;

                section.appendChild(paragraph);
            }
        } else {
            const paragraph = document.createElement("p");
            paragraph.textContent = "No handover record for this claim.";
            section.appendChild(paragraph);
        }

        container.appendChild(section);
    }
}