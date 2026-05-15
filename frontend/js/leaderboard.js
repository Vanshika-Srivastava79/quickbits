const categoryFilter = document.getElementById("categoryFilter");
const loadBtn = document.getElementById("loadBtn");
const statusMsg = document.getElementById("statusMsg");
const tableWrap = document.getElementById("tableWrap");

// check if we just came from a quiz result — highlight that attempt
const lastResult = storage.get("quizResult");
const highlightAttemptId = lastResult ? lastResult.attemptId : null;

// load on page open
loadLeaderboard();

loadBtn.addEventListener("click", loadLeaderboard);

async function loadLeaderboard() {
    const category = categoryFilter.value;

    statusMsg.textContent = "Loading...";
    tableWrap.innerHTML = "";
    loadBtn.disabled = true;

    try {
        let url = "/quiz/leaderboard?limit=20";
        if (category) url += `&category=${encodeURIComponent(category)}`;

        const rows = await apiFetch(url);

        if (rows.length === 0) {
            statusMsg.textContent = "No results yet. Be the first!";
            return;
        }

        statusMsg.textContent = "";
        tableWrap.innerHTML = buildTable(rows);

    } catch (err) {
        statusMsg.textContent = "Could not load leaderboard. Is the server running?";
    } finally {
        loadBtn.disabled = false;
    }
}

function buildTable(rows) {
    const medals = ["🥇", "🥈", "🥉"];

    const tableRows = rows.map(row => {
        const isHighlighted = row.attemptId === highlightAttemptId;
        const rankDisplay = row.rank <= 3 ? medals[row.rank - 1] : row.rank;
        const percentage = row.totalQuestions > 0
            ? Math.round((row.score / row.totalQuestions) * 100)
            : 0;

        return `
            <tr class="${isHighlighted ? "highlighted-row" : ""}">
                <td>${rankDisplay}</td>
                <td>${row.playerName || "Anonymous"}</td>
                <td>${row.category}</td>
                <td>${row.score} / ${row.totalQuestions}</td>
                <td>${percentage}%</td>
                <td>${row.timeTakenSeconds ? row.timeTakenSeconds + "s" : "—"}</td>
            </tr>
        `;
    }).join("");

    return `
        <table>
            <thead>
                <tr>
                    <th>Rank</th>
                    <th>Player</th>
                    <th>Category</th>
                    <th>Score</th>
                    <th>%</th>
                    <th>Time</th>
                </tr>
            </thead>
            <tbody>
                ${tableRows}
            </tbody>
        </table>
    `;
}
