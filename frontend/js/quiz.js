const quizData = storage.get("activeQuiz");

if (!quizData || !Array.isArray(quizData.questions)) {
    window.location.href = "../index.html";
}

const questions = quizData.questions;
const totalQuestions = questions.length;

let currentIndex = 0;
let answers = [];
let timerInterval = null;
let secondsLeft = 15;

const categoryLabel  = document.getElementById("categoryLabel");
const questionCounter = document.getElementById("questionCounter");
const progressDots   = document.getElementById("progressDots");
const timerBar       = document.getElementById("timerBar");
const timerText      = document.getElementById("timerText");
const questionNum    = document.getElementById("questionNum");
const questionText   = document.getElementById("questionText");
const optionsGrid    = document.getElementById("optionsGrid");

categoryLabel.textContent = quizData.category;

// build progress dots once
function buildDots() {
    progressDots.innerHTML = "";
    for (let i = 0; i < totalQuestions; i++) {
        const dot = document.createElement("div");
        dot.className = "dot";
        dot.id = "dot-" + i;
        progressDots.appendChild(dot);
    }
}

function updateDots(index) {
    for (let i = 0; i < totalQuestions; i++) {
        const dot = document.getElementById("dot-" + i);
        dot.className = "dot";
        if (i < index) dot.classList.add("done");
        else if (i === index) dot.classList.add("active");
    }
}

function showQuestion(index) {
    const q = questions[index];

    questionCounter.textContent = `${index + 1} / ${totalQuestions}`;
    questionNum.textContent = `Question ${index + 1}`;
    questionText.textContent = q.questionText;
    updateDots(index);

    optionsGrid.innerHTML = "";
    const letters = ["A", "B", "C", "D"];
    const texts   = [q.optionA, q.optionB, q.optionC, q.optionD];

    letters.forEach((letter, i) => {
        const btn = document.createElement("button");
        btn.className = "option-btn";
        btn.innerHTML = `<span class="option-letter">${letter}</span>${texts[i]}`;
        btn.addEventListener("click", () => handleAnswer(letter, btn));
        optionsGrid.appendChild(btn);
    });

    startTimer();
}

function startTimer() {
    clearInterval(timerInterval);
    secondsLeft = 15;
    updateTimerUI();

    timerInterval = setInterval(() => {
        secondsLeft--;
        updateTimerUI();
        if (secondsLeft <= 0) {
            clearInterval(timerInterval);
            saveAnswer("");
            goToNext();
        }
    }, 1000);
}

function updateTimerUI() {
    timerText.textContent = secondsLeft + "s";
    timerBar.style.width = (secondsLeft / 15 * 100) + "%";
    timerBar.classList.toggle("danger", secondsLeft <= 5);
}

function handleAnswer(letter, clickedBtn) {
    clearInterval(timerInterval);
    optionsGrid.querySelectorAll(".option-btn").forEach(b => b.disabled = true);
    clickedBtn.classList.add("selected");
    saveAnswer(letter);
    setTimeout(() => goToNext(), 600);
}

function saveAnswer(letter) {
    answers.push({ questionId: questions[currentIndex].id, selectedOption: letter });
}

function goToNext() {
    currentIndex++;
    if (currentIndex >= totalQuestions) {
        submitQuiz();
    } else {
        showQuestion(currentIndex);
    }
}

async function submitQuiz() {
    const timeTaken = totalQuestions * 15 - secondsLeft;

    try {
        const result = await apiFetch("/quiz/submit", {
            method: "POST",
            body: JSON.stringify({
                attemptId: quizData.attemptId,
                timeTakenSeconds: timeTaken,
                answers: answers
            })
        });

        storage.set("quizResult", result);
        storage.remove("activeQuiz");
        window.location.href = "./result.html";

    } catch (err) {
        questionText.textContent = "Couldn't save your result. Please check your connection.";
        optionsGrid.innerHTML = `<a href="../index.html" class="btn btn-outline" style="margin-top:1rem">Go Home</a>`;
    }
}

buildDots();
showQuestion(0);
