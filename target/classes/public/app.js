/**
 * Logique frontend principale de l'application Puzzle Hub.
 * Gère l'interaction de l'utilisateur, l'affichage et les appels à l'API.
 */
// --- Gestion de l'état ---
let currentGame = 'taquin'; // 'taquin' ou 'ronde'
let isKidsMode = false;
let taquinGrid = [];
let taquinMoves = 0;
let isSolvingTaquin = false;
let solutionSteps = [];
let currentStepIndex = 0;
let isAutoSolving = false;

const emojiMap = {
    1: '🐶', 2: '🐱', 3: '🐰', 4: '🦊',
    5: '🐻', 6: '🐼', 7: '🐨', 8: '🐯',
    9: '🦁', 10: '🐮', 11: '🐷', 12: '🐸',
    13: '🐵', 14: '🐥', 15: '🦄'
};

let rondeBases = []; // Tableau de tableaux [[couleur1, couleur2], ...]
let rondeSelectedBrick = null; // { base: i, index: j }
let rondeMoves = 0;
let rondeDifficulty = 4; // 4, 5, ou 6 bases

let isSolvingRonde = false;
let rondeSolutionSteps = [];
let rondeCurrentStepIndex = 0;
let isRondeAutoSolving = false;

// --- Éléments DOM ---
const taquinView = document.getElementById('taquin-view');
const rondeView = document.getElementById('ronde-view');
const boardElement = document.getElementById('game-board');
const rondeBoardElement = document.getElementById('ronde-board');
const moveCountElement = document.getElementById('move-count');
const statusElement = document.getElementById('status');

// --- Initialisation ---
async function init() {
    setupEventListeners();
    await switchGame('taquin');
}

function setupEventListeners() {
    document.getElementById('switch-taquin').onclick = () => switchGame('taquin');
    document.getElementById('switch-ronde').onclick = () => switchGame('ronde');
    document.getElementById('mode-toggle').onclick = toggleKidsMode;

    document.getElementById('shuffle-btn').onclick = fetchNewTaquinBoard;
    document.getElementById('solve-btn').onclick = solveTaquin;

    document.getElementById('prev-step-btn').onclick = prevStep;
    document.getElementById('next-step-btn').onclick = nextStep;
    document.getElementById('auto-solve-btn').onclick = startAutoSolve;

    document.getElementById('ronde-reset-btn').onclick = resetRonde;
    document.getElementById('ronde-shuffle-btn').onclick = shuffleRonde;
    document.getElementById('ronde-solve-btn').onclick = solveRonde;
    
    document.getElementById('ronde-prev-step-btn').onclick = prevRondeStep;
    document.getElementById('ronde-next-step-btn').onclick = nextRondeStep;
    document.getElementById('ronde-auto-solve-btn').onclick = startRondeAutoSolve;

    document.querySelectorAll('.diff-btn').forEach(btn => {
        btn.onclick = () => {
            const b = parseInt(btn.dataset.bases);
            setRondeDifficulty(b);
        };
    });
}

function toggleKidsMode() {
    isKidsMode = !isKidsMode;
    document.body.classList.toggle('kids-mode', isKidsMode);
    document.getElementById('mode-toggle').innerText = isKidsMode ? '🧩' : '🧒';

    if (currentGame === 'taquin') renderTaquin();
    else renderRonde();
}

async function switchGame(game) {
    currentGame = game;

    // Basculer les boutons
    document.getElementById('switch-taquin').classList.toggle('active', game === 'taquin');
    document.getElementById('switch-ronde').classList.toggle('active', game === 'ronde');

    // Basculer les vues
    taquinView.classList.toggle('hidden', game !== 'taquin');
    rondeView.classList.toggle('hidden', game !== 'ronde');

    if (game === 'taquin') {
        if (taquinGrid.length === 0) await fetchNewTaquinBoard();
        else renderTaquin();
    } else {
        if (rondeBases.length === 0) resetRonde();
        else renderRonde();
    }

    updateStats();
}

function updateStats() {
    moveCountElement.innerText = (currentGame === 'taquin') ? taquinMoves : rondeMoves;
}

// --- Logique Taquin ---
async function fetchNewTaquinBoard() {
    statusElement.innerText = "Chargement du plateau...";
    try {
        const response = await fetch('/api/random');
        const data = await response.json();
        taquinGrid = data.grid;
        taquinMoves = 0;
        renderTaquin();
        statusElement.innerText = isKidsMode ? "Oh, des animaux ! Jouons !" : "Prêt à jouer au Taquin !";
    } catch (e) {
        statusElement.innerText = "Erreur de connexion au serveur.";
    }
}

function renderTaquin() {
    boardElement.innerHTML = '';
    updateStats();

    taquinGrid.forEach((row, r) => {
        row.forEach((val, c) => {
            const tile = document.createElement('div');
            tile.className = 'tile' + (val === 0 ? ' empty' : '');

            if (val !== 0) {
                if (isKidsMode) {
                    const emoji = document.createElement('span');
                    emoji.className = 'tile-emoji';
                    emoji.innerText = emojiMap[val] || '';

                    const num = document.createElement('span');
                    num.className = 'tile-number';
                    num.innerText = val;

                    tile.appendChild(emoji);
                    tile.appendChild(num);
                } else {
                    tile.innerText = val;
                }
            }

            tile.onclick = () => handleTaquinMove(r, c);
            boardElement.appendChild(tile);
        });
    });
}

function handleTaquinMove(r, c) {
    if (isSolvingTaquin) return;

    let emptyR, emptyC;
    taquinGrid.forEach((row, ir) => {
        row.forEach((val, ic) => {
            if (val === 0) { emptyR = ir; emptyC = ic; }
        });
    });

    const isAdjacent = (Math.abs(r - emptyR) + Math.abs(c - emptyC)) === 1;

    if (isAdjacent) {
        taquinGrid[emptyR][emptyC] = taquinGrid[r][c];
        taquinGrid[r][c] = 0;
        taquinMoves++;
        renderTaquin();
        checkTaquinWin();
    }
}

function checkTaquinWin() {
    const flat = taquinGrid.flat();
    const win = flat.slice(0, 15).every((v, i) => v === i + 1) && flat[15] === 0;
    if (win) {
        statusElement.innerText = "Taquin complété !";
    }
}

async function solveTaquin() {
    if (isSolvingTaquin) return;
    isSolvingTaquin = true;
    boardElement.classList.add('solving');
    statusElement.innerText = "Recherche d'une solution A*...";

    try {
        const response = await fetch('/api/solve', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ grid: taquinGrid })
        });

        if (!response.ok) throw new Error();

        solutionSteps = await response.json();
        currentStepIndex = 0;

        document.getElementById('taquin-controls').classList.add('hidden');
        document.getElementById('step-controls').classList.remove('hidden');

        updateStepView();
    } catch (e) {
        statusElement.innerText = "Erreur lors de la résolution.";
        isSolvingTaquin = false;
        boardElement.classList.remove('solving');
    }
}

function updateStepView() {
    taquinGrid = solutionSteps[currentStepIndex];
    renderTaquin();

    statusElement.innerText = `Solution : Étape ${currentStepIndex} / ${solutionSteps.length - 1}`;

    document.getElementById('prev-step-btn').disabled = (currentStepIndex === 0 || isAutoSolving);
    document.getElementById('next-step-btn').disabled = (currentStepIndex === solutionSteps.length - 1 || isAutoSolving);

    const autoBtn = document.getElementById('auto-solve-btn');
    if (currentStepIndex === solutionSteps.length - 1) {
        statusElement.innerText = "Taquin résolu !";
        boardElement.classList.remove('solving');
        autoBtn.innerText = 'Terminer';
        autoBtn.onclick = exitSolving;
        autoBtn.disabled = false;
    } else {
        boardElement.classList.add('solving');
        autoBtn.innerText = 'Automatique';
        autoBtn.onclick = startAutoSolve;
        autoBtn.disabled = isAutoSolving;
    }
}

function nextStep() {
    if (currentStepIndex < solutionSteps.length - 1 && !isAutoSolving) {
        currentStepIndex++;
        updateStepView();
    }
}

function prevStep() {
    if (currentStepIndex > 0 && !isAutoSolving) {
        currentStepIndex--;
        updateStepView();
    }
}

async function startAutoSolve() {
    if (isAutoSolving) return;
    isAutoSolving = true;

    // Update view to disable navigation buttons during animation
    updateStepView();

    while (currentStepIndex < solutionSteps.length - 1 && isAutoSolving) {
        currentStepIndex++;
        updateStepView();
        await new Promise(r => setTimeout(r, 200));
    }

    isAutoSolving = false;
    updateStepView(); // Re-enable or switch to finish mode
}

function exitSolving() {
    isSolvingTaquin = false;
    isAutoSolving = false;
    boardElement.classList.remove('solving');
    document.getElementById('taquin-controls').classList.remove('hidden');
    document.getElementById('step-controls').classList.add('hidden');
    checkTaquinWin();
}

// --- Logique Ronde ---
function setRondeDifficulty(b) {
    rondeDifficulty = b;
    document.querySelectorAll('.diff-btn').forEach(btn => {
        btn.classList.toggle('active', parseInt(btn.dataset.bases) === b);
    });
    resetRonde();
}

function resetRonde() {
    rondeBases = Array.from({ length: rondeDifficulty }, (_, i) => [i, i]);
    rondeBases[0].pop(); // Un emplacement vide (2n - 1 briques au total)
    rondeMoves = 0;
    rondeSelectedBrick = null;
    statusElement.innerText = `Ronde : ${rondeDifficulty} couleurs. Rangez-les !`;
    renderRonde();
}

function shuffleRonde() {
    // Mélange de base : aplatir toutes les briques et redistribuer
    const allBricks = rondeBases.flat();
    for (let i = allBricks.length - 1; i > 0; i--) {
        const j = Math.floor(Math.random() * (i + 1));
        [allBricks[i], allBricks[j]] = [allBricks[j], allBricks[i]];
    }

    // Remplir les bases
    const newBases = Array.from({ length: rondeDifficulty }, () => []);
    let count = 0;
    for (let i = 0; i < rondeDifficulty; i++) {
        while (newBases[i].length < 2 && count < allBricks.length) {
            newBases[i].push(allBricks[count++]);
        }
    }
    rondeBases = newBases;
    rondeMoves = 0;
    rondeSelectedBrick = null;
    statusElement.innerText = "Plateau mélangé.";
    renderRonde();
}

function renderRonde() {
    rondeBoardElement.innerHTML = '';
    updateStats();

    const radius = 120; // px
    const centerX = rondeBoardElement.offsetWidth / 2;
    const centerY = rondeBoardElement.offsetHeight / 2;

    rondeBases.forEach((bricks, i) => {
        const base = document.createElement('div');
        base.className = `base color-target-${i}`;

        // Position circulaire
        const angle = (i / rondeDifficulty) * Math.PI * 2 - Math.PI / 2;
        const x = centerX + Math.cos(angle) * radius - 40; // 40 est la moitié de la largeur de la base
        const y = centerY + Math.sin(angle) * radius - 40;

        base.style.left = `${x}px`;
        base.style.top = `${y}px`;

        // Ajouter les briques
        bricks.forEach((colorIdx, j) => {
            const brick = document.createElement('div');
            const isSelected = rondeSelectedBrick && rondeSelectedBrick.base === i && rondeSelectedBrick.index === j;
            brick.className = `brick color-${colorIdx}` + (isSelected ? ' selected' : '');

            brick.onclick = (e) => {
                e.stopPropagation();
                handleBrickClick(i, j);
            };
            base.appendChild(brick);
        });

        base.onclick = (e) => {
            e.stopPropagation();
            handleBaseClick(i);
        };
        rondeBoardElement.appendChild(base);
    });
}

function handleBrickClick(baseIdx, brickIdx) {
    if (isSolvingRonde) return;
    if (rondeSelectedBrick && rondeSelectedBrick.base === baseIdx && rondeSelectedBrick.index === brickIdx) {
        rondeSelectedBrick = null;
    } else {
        rondeSelectedBrick = { base: baseIdx, index: brickIdx };
    }
    renderRonde();
}

function handleBaseClick(index) {
    if (isSolvingRonde) return;
    if (rondeSelectedBrick === null) return;

    const from = rondeSelectedBrick.base;
    const to = index;

    if (from === to) {
        rondeSelectedBrick = null;
        renderRonde();
        return;
    }

    // Vérifier l'adjacence dans le cercle
    const diff = Math.abs(from - to);
    const isAdjacent = (diff === 1 || diff === rondeDifficulty - 1);

    // Vérifier si "to" a de la place (max 2 briques)
    const hasSpace = rondeBases[to].length < 2;

    if (isAdjacent && hasSpace) {
        // Déplacer la brique spécifique
        const brick = rondeBases[from].splice(rondeSelectedBrick.index, 1)[0];
        rondeBases[to].push(brick);
        rondeMoves++;
        rondeSelectedBrick = null;
        renderRonde();
        checkRondeWin();
    } else {
        // Désélectionner ou continuer la sélection si le clic était invalide
        rondeSelectedBrick = null;
        renderRonde();
    }
}

function checkRondeWin() {
    let correctBricks = 0;
    rondeBases.forEach((bricks, i) => {
        bricks.forEach(c => { if (c === i) correctBricks++; });
    });

    if (correctBricks === (rondeDifficulty * 2 - 1)) {
        statusElement.innerText = "Incroyable ! Ronde complétée.";
    }
}

async function solveRonde() {
    if (isSolvingRonde) return;
    isSolvingRonde = true;
    rondeBoardElement.classList.add('solving');
    statusElement.innerText = "Recherche d'une solution A*...";

    try {
        const response = await fetch('/api/solve-ronde', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ bases: rondeBases })
        });

        if (!response.ok) throw new Error();

        rondeSolutionSteps = await response.json();
        rondeCurrentStepIndex = 0;

        document.getElementById('ronde-controls').classList.add('hidden');
        document.getElementById('ronde-step-controls').classList.remove('hidden');

        updateRondeStepView();
    } catch (e) {
        statusElement.innerText = "Erreur lors de la résolution.";
        isSolvingRonde = false;
        rondeBoardElement.classList.remove('solving');
    }
}

function updateRondeStepView() {
    rondeBases = rondeSolutionSteps[rondeCurrentStepIndex];
    rondeSelectedBrick = null;
    renderRonde();

    statusElement.innerText = `Solution : Étape ${rondeCurrentStepIndex} / ${rondeSolutionSteps.length - 1}`;

    document.getElementById('ronde-prev-step-btn').disabled = (rondeCurrentStepIndex === 0 || isRondeAutoSolving);
    document.getElementById('ronde-next-step-btn').disabled = (rondeCurrentStepIndex === rondeSolutionSteps.length - 1 || isRondeAutoSolving);

    const autoBtn = document.getElementById('ronde-auto-solve-btn');
    if (rondeCurrentStepIndex === rondeSolutionSteps.length - 1) {
        statusElement.innerText = "Ronde complétée !";
        rondeBoardElement.classList.remove('solving');
        autoBtn.innerText = 'Terminer';
        autoBtn.onclick = exitRondeSolving;
        autoBtn.disabled = false;
    } else {
        rondeBoardElement.classList.add('solving');
        autoBtn.innerText = 'Automatique';
        autoBtn.onclick = startRondeAutoSolve;
        autoBtn.disabled = isRondeAutoSolving;
    }
}

function nextRondeStep() {
    if (rondeCurrentStepIndex < rondeSolutionSteps.length - 1 && !isRondeAutoSolving) {
        rondeCurrentStepIndex++;
        updateRondeStepView();
    }
}

function prevRondeStep() {
    if (rondeCurrentStepIndex > 0 && !isRondeAutoSolving) {
        rondeCurrentStepIndex--;
        updateRondeStepView();
    }
}

async function startRondeAutoSolve() {
    if (isRondeAutoSolving) return;
    isRondeAutoSolving = true;

    updateRondeStepView();

    while (rondeCurrentStepIndex < rondeSolutionSteps.length - 1 && isRondeAutoSolving) {
        rondeCurrentStepIndex++;
        updateRondeStepView();
        await new Promise(r => setTimeout(r, 400));
    }

    isRondeAutoSolving = false;
    updateRondeStepView();
}

function exitRondeSolving() {
    isSolvingRonde = false;
    isRondeAutoSolving = false;
    rondeBoardElement.classList.remove('solving');
    document.getElementById('ronde-controls').classList.remove('hidden');
    document.getElementById('ronde-step-controls').classList.add('hidden');
    checkRondeWin();
}

// Clic global pour désélectionner
window.onclick = () => {
    if (rondeSelectedBrick !== null) {
        rondeSelectedBrick = null;
        renderRonde();
    }
};

init();
