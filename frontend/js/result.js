const result = storage.get("quizResult");

// redirect if no result found
if (!result) {
    window.location.href = "../index.html";
}

const scoreCircle = document.getElementById("scoreCircle");
const scoreNumber = document.getElementById("scoreNumber");
const playerGreeting = document.getElementById("playerGreeting");
const motivationalMsg = document.getElementById("motivationalMsg");
const correctCount = document.getElementById("correctCount");
const wrongCount = document.getElementById("wrongCount");
const timeTaken = document.getElementById("timeTaken");
const reviewBtn = document.getElementById("reviewBtn");
const reviewSection = document.getElementById("reviewSection");
const reviewList = document.getElementById("reviewList");

// fill in the stats
const wrong = result.totalQuestions - result.correctCount;
correctCount.textContent = result.correctCount;
wrongCount.textContent = wrong;
timeTaken.textContent = result.timeTakenSeconds ? result.timeTakenSeconds + "s" : "—";

// player greeting
const name = result.playerName || "Player";
playerGreeting.textContent = `Good job, ${name}!`;

// color the score circle based on percentage
if (result.percentage >= 80) {
    scoreCircle.classList.add("score-great");
} else if (result.percentage >= 50) {
    scoreCircle.classList.add("score-ok");
} else {
    scoreCircle.classList.add("score-low");
}

// motivational message based on score
function getMotivationalMsg(percentage) {
    if (percentage === 100) return "Perfect score! You nailed every single one.";
    if (percentage >= 80) return "Great work! You clearly know your stuff.";
    if (percentage >= 60) return "Solid effort! A little more practice and you'll ace it.";
    if (percentage >= 40) return "Not bad! Keep studying and try again.";
    return "Don't give up — every attempt makes you better.";
}

motivationalMsg.textContent = getMotivationalMsg(result.percentage);

// animate the score number counting up
function animateScore(target) {
    let current = 0;
    const step = Math.ceil(target / 30); // 30 steps
    const interval = setInterval(() => {
        current = Math.min(current + step, target);
        scoreNumber.textContent = current + "%";
        if (current >= target) clearInterval(interval);
    }, 30);
}

animateScore(result.percentage);

// --- review answers toggle ---
let reviewOpen = false;

reviewBtn.addEventListener("click", () => {
    reviewOpen = !reviewOpen;

    if (reviewOpen) {
        buildReview();
        reviewSection.style.display = "block";
        reviewBtn.textContent = "Hide Review";
    } else {
        reviewSection.style.display = "none";
        reviewBtn.textContent = "Review Answers";
    }
});

function buildReview() {
    // only build once
    if (reviewList.children.length > 0) return;

    result.outcomes.forEach((item, index) => {
        const block = document.createElement("div");
        block.className = "review-card";

        const isCorrect = item.correct;

        block.innerHTML = `
            <div class="review-header">
                <span class="review-num">Q${index + 1}</span>
                <span class="review-status ${isCorrect ? "status-correct" : "status-wrong"}">
                    ${isCorrect ? "✓ Correct" : "✗ Wrong"}
                </span>
            </div>
            <p class="review-question">${item.questionText}</p>
            <div class="review-answers">
                <span class="review-answer your-answer ${isCorrect ? "answer-correct" : "answer-wrong"}">
                    Your answer: <strong>${item.submittedOption || "Skipped"}</strong>
                </span>
                ${!isCorrect ? `<span class="review-answer correct-answer">Correct: <strong>${item.correctOption}</strong></span>` : ""}
            </div>
        `;

        reviewList.appendChild(block);
    });
}
