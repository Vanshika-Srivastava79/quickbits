const nameInput = document.getElementById("playerName");
const startBtn = document.getElementById("startBtn");
const errorMsg = document.getElementById("errorMsg");
const pills = document.querySelectorAll(".pill");

let selectedCategory = null;

// pill selection logic
pills.forEach(pill => {
    pill.addEventListener("click", () => {
        pills.forEach(p => p.classList.remove("active"));
        pill.classList.add("active");
        selectedCategory = pill.dataset.value;
        hideError();
    });
});

// show error message
function showError(msg) {
    errorMsg.textContent = msg;
    errorMsg.style.display = "block";
}

function hideError() {
    errorMsg.style.display = "none";
}

// start the quiz
startBtn.addEventListener("click", async () => {
    const playerName = nameInput.value.trim();

    if (!playerName) {
        showError("Please enter your name.");
        nameInput.focus();
        return;
    }

    if (!selectedCategory) {
        showError("Please pick a category.");
        return;
    }

    startBtn.disabled = true;
    startBtn.textContent = "Starting...";

    try {
        const quizData = await apiFetch("/quiz/start", {
            method: "POST",
            body: JSON.stringify({
                playerName: playerName,
                category: selectedCategory,
                questionCount: 10
                // no difficulty, no timeLimitSeconds — backend handles those now
            })
        });

        // save quiz data and go to quiz page
        storage.set("activeQuiz", quizData);
        storage.remove("quizResult");
        window.location.href = "./quiz.html";

    } catch (err) {
        showError(err.message || "Something went wrong. Please try again.");
        startBtn.disabled = false;
        startBtn.textContent = "Start Quiz";
    }
});
