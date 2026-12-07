// AI Generated
(() => {
  const lcdDisplay = document.getElementById("lcd-display");
  const lcdExpression = document.getElementById("lcd-expression");
  const ind2nd = document.getElementById("ind-2nd");
  const indAngle = document.getElementById("ind-angle");
  const indMem = document.getElementById("ind-mem");
  const indSci = document.getElementById("ind-sci");
  const indErr = document.getElementById("ind-err");
  const indSolar = document.getElementById("ind-solar");

  const solarSlider = document.getElementById("solar-slider");
  const solarLuxReadout = document.getElementById("solar-lux-readout");
  const solarThumbShadow = document.getElementById("solar-thumb-shadow");
  const btnCoverSolar = document.getElementById("btn-cover-solar");

  const btnSound = document.getElementById("btn-sound");
  const btnTape = document.getElementById("btn-tape");
  const paperTape = document.getElementById("paper-tape");
  const tapeList = document.getElementById("tape-list");

  let soundEnabled = false;
  let audioCtx = null;
  let savedSolarBeforeCover = 88;
  let solarCovered = false;
  let actionQueue = Promise.resolve();

  function enqueueAction(task) {
    actionQueue = actionQueue.then(task, task);
    return actionQueue;
  }

  function playPiezoBeep(isAccent = false) {
    if (!soundEnabled) return;
    try {
      if (!audioCtx) {
        audioCtx = new (window.AudioContext || window.webkitAudioContext)();
      }
      const osc = audioCtx.createOscillator();
      const gain = audioCtx.createGain();
      osc.type = "square";
      osc.frequency.value = isAccent ? 1320 : 2240;
      gain.gain.setValueAtTime(0.035, audioCtx.currentTime);
      gain.gain.exponentialRampToValueAtTime(0.0001, audioCtx.currentTime + 0.035);
      osc.connect(gain);
      gain.connect(audioCtx.destination);
      osc.start();
      osc.stop(audioCtx.currentTime + 0.038);
    } catch {
      // Ignore audio errors in restricted browsers
    }
  }

  function renderSnapshot(snap) {
    if (!snap) return;

    document.body.setAttribute("data-era", snap.eraTheme || "ERA_80S");
    document.querySelectorAll("[data-era-choice]").forEach((btn) => {
      const code = "ERA_" + btn.getAttribute("data-era-choice");
      btn.classList.toggle("active", code === snap.eraTheme);
    });

    lcdDisplay.textContent = snap.display ?? "";
    lcdExpression.textContent = snap.expression ?? "";

    indAngle.textContent = snap.angleMode || "DEG";
    indAngle.classList.toggle("active", !snap.lowPower);
    ind2nd.classList.toggle("active", Boolean(snap.secondActive) && !snap.lowPower);
    indMem.classList.toggle("active", Boolean(snap.memoryActive) && !snap.lowPower);
    indSci.classList.toggle("active", Boolean(snap.sciNotation) && !snap.lowPower);
    indErr.classList.toggle("active", Boolean(snap.error) && !snap.lowPower);
    indSolar.classList.toggle("active", snap.solarLevel >= 25);

    // Realistic solar LCD contrast physics!
    const lux = typeof snap.solarLevel === "number" ? snap.solarLevel : 88;
    solarSlider.value = String(lux);
    solarLuxReadout.textContent = `${lux}% LUX`;
    solarThumbShadow.style.width = `${Math.max(0, 100 - lux)}%`;

    if (snap.lowPower) {
      lcdDisplay.style.opacity = "0.08";
      lcdExpression.style.opacity = "0.35";
    } else if (lux < 35) {
      const contrast = Math.max(0.22, lux / 35);
      lcdDisplay.style.opacity = contrast.toFixed(2);
      lcdExpression.style.opacity = (contrast * 0.85).toFixed(2);
    } else {
      lcdDisplay.style.opacity = "1";
      lcdExpression.style.opacity = "0.85";
    }

    const history = Array.isArray(snap.history) ? snap.history : [];
    btnTape.textContent = `TAPE (${history.length})`;
    renderHistory(history);
  }

  function renderHistory(history) {
    tapeList.innerHTML = "";
    if (!history.length) {
      const li = document.createElement("li");
      li.className = "tape-empty";
      li.textContent = "No calculations recorded yet.";
      tapeList.appendChild(li);
      return;
    }
    history.slice().reverse().forEach((entry) => {
      const li = document.createElement("li");
      li.className = "tape-item";
      li.innerHTML = `<div class="tape-expr"></div><div class="tape-res"></div>`;
      li.querySelector(".tape-expr").textContent = `${entry.expression} =`;
      li.querySelector(".tape-res").textContent = entry.result;
      li.addEventListener("click", async () => {
        await sendKey("AC");
        for (const ch of String(entry.result)) {
          if ((ch >= "0" && ch <= "9") || ch === ".") {
            await sendKey(ch);
          } else if (ch === "-") {
            await sendKey("+/-");
          }
        }
      });
      tapeList.appendChild(li);
    });
  }

  async function apiPost(url, payload) {
    const res = await fetch(url, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload),
    });
    if (!res.ok) return null;
    return res.json();
  }

  function sendKey(key) {
    playPiezoBeep(key === "AC" || key === "=");
    return enqueueAction(async () => {
      const snap = await apiPost("/api/press", { key });
      renderSnapshot(snap);
    });
  }

  function updateSolar(level) {
    return enqueueAction(async () => {
      const snap = await apiPost("/api/solar", { level: Number(level) });
      renderSnapshot(snap);
    });
  }

  document.querySelectorAll("[data-key]").forEach((btn) => {
    btn.addEventListener("click", () => {
      sendKey(btn.getAttribute("data-key"));
    });
  });

  document.querySelectorAll("[data-era-choice]").forEach((btn) => {
    btn.addEventListener("click", () => {
      playPiezoBeep(true);
      const era = btn.getAttribute("data-era-choice");
      enqueueAction(async () => {
        const snap = await apiPost("/api/era", { era });
        renderSnapshot(snap);
      });
    });
  });

  solarSlider.addEventListener("input", () => {
    solarCovered = Number(solarSlider.value) < 10;
    btnCoverSolar.classList.toggle("covered", solarCovered);
    updateSolar(Number(solarSlider.value));
  });

  btnCoverSolar.addEventListener("click", () => {
    if (!solarCovered) {
      savedSolarBeforeCover = Math.max(40, Number(solarSlider.value) || 88);
      solarCovered = true;
      btnCoverSolar.classList.add("covered");
      updateSolar(4);
    } else {
      solarCovered = false;
      btnCoverSolar.classList.remove("covered");
      updateSolar(savedSolarBeforeCover);
    }
  });

  btnSound.addEventListener("click", () => {
    soundEnabled = !soundEnabled;
    btnSound.setAttribute("aria-pressed", String(soundEnabled));
    btnSound.textContent = soundEnabled ? "BEEP ON" : "BEEP OFF";
    btnSound.classList.toggle("active", soundEnabled);
    if (soundEnabled) playPiezoBeep(true);
  });

  btnTape.addEventListener("click", () => {
    const isHidden = paperTape.hasAttribute("hidden");
    if (isHidden) {
      paperTape.removeAttribute("hidden");
      btnTape.setAttribute("aria-expanded", "true");
      btnTape.classList.add("active");
    } else {
      paperTape.setAttribute("hidden", "");
      btnTape.setAttribute("aria-expanded", "false");
      btnTape.classList.remove("active");
    }
  });

  // Full physical keyboard support
  window.addEventListener("keydown", (e) => {
    if (e.target && e.target.tagName === "INPUT") return;
    const k = e.key;
    let mapped = null;
    if (k >= "0" && k <= "9") mapped = k;
    else if (k === ".") mapped = ".";
    else if (k === "+") mapped = "+";
    else if (k === "-") mapped = "-";
    else if (k === "*") mapped = "*";
    else if (k === "/") { e.preventDefault(); mapped = "/"; }
    else if (k === "^") mapped = "POW";
    else if (k === "(" || k === ")" || k === "%") mapped = k;
    else if (k === "Enter" || k === "=") { e.preventDefault(); mapped = "="; }
    else if (k === "Backspace") mapped = "DEL";
    else if (k === "Escape") mapped = "AC";
    else if (k.toLowerCase() === "s") mapped = "SIN";
    else if (k.toLowerCase() === "c") mapped = "COS";
    else if (k.toLowerCase() === "t") mapped = "TAN";
    else if (k.toLowerCase() === "l") mapped = "LOG";
    else if (k.toLowerCase() === "p") mapped = "PI";

    if (mapped) {
      const btn = document.querySelector(`[data-key="${CSS.escape(mapped)}"]`);
      if (btn) {
        btn.classList.add("pressed");
        setTimeout(() => btn.classList.remove("pressed"), 90);
      }
      sendKey(mapped);
    }
  });

  // Load initial state from embedded Java server
  fetch("/api/state")
    .then((r) => r.json())
    .then(renderSnapshot)
    .catch(() => {});
})();
