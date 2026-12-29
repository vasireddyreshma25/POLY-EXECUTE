(() => {
    "use strict";

    const state = {
        languages: [],
        languageMap: new Map(),
        currentLanguage: "java",
        activeTab: "stdout",
        isRunning: false
    };

    const el = {
        languageSelect: document.getElementById("languageSelect"),
        selectedLanguageBadge: document.getElementById("selectedLanguageBadge"),
        sampleSelect: document.getElementById("sampleSelect"),
        activeFileName: document.getElementById("activeFileName"),
        editorCursorMeta: document.getElementById("editorCursorMeta"),
        codeEditor: document.getElementById("codeEditor"),
        highlightedCode: document.getElementById("highlightedCode"),
        codeHighlight: document.getElementById("codeHighlight"),
        lineNumbers: document.getElementById("lineNumbers"),
        stdinInput: document.getElementById("stdinInput"),
        runCodeBtn: document.getElementById("runCodeBtn"),
        runSpinner: document.getElementById("runSpinner"),
        runBtnIcon: document.getElementById("runBtnIcon"),
        runBtnLabel: document.getElementById("runBtnLabel"),
        clearEditorBtn: document.getElementById("clearEditorBtn"),
        resetTemplateBtn: document.getElementById("resetTemplateBtn"),
        copyCodeBtn: document.getElementById("copyCodeBtn"),
        clearStdinBtn: document.getElementById("clearStdinBtn"),
        clearOutputBtn: document.getElementById("clearOutputBtn"),
        statusBadge: document.getElementById("statusBadge"),
        compileTimeMetric: document.getElementById("compileTimeMetric"),
        execTimeMetric: document.getElementById("execTimeMetric"),
        resultBanner: document.getElementById("resultBanner"),
        stdoutConsole: document.getElementById("stdoutConsole"),
        compileErrorConsole: document.getElementById("compileErrorConsole"),
        runtimeErrorConsole: document.getElementById("runtimeErrorConsole"),
        tabStdout: document.getElementById("tabStdout"),
        tabCompileError: document.getElementById("tabCompileError"),
        tabRuntimeError: document.getElementById("tabRuntimeError"),
        sandboxStatusText: document.getElementById("sandboxStatusText"),
        historyList: document.getElementById("historyList"),
        historyCount: document.getElementById("historyCount"),
        historyFilterSelect: document.getElementById("historyFilterSelect"),
        refreshHistoryBtn: document.getElementById("refreshHistoryBtn"),
        clearHistoryBtn: document.getElementById("clearHistoryBtn"),
        toggleHistoryBtn: document.getElementById("toggleHistoryBtn"),
        historyPanel: document.getElementById("historyPanel")
    };

    const KEYWORDS = {
        c: new Set(["auto", "break", "case", "char", "const", "continue", "default", "do", "double", "else", "enum", "extern", "float", "for", "goto", "if", "inline", "int", "long", "register", "restrict", "return", "short", "signed", "sizeof", "static", "struct", "switch", "typedef", "union", "unsigned", "void", "volatile", "while", "NULL"]),
        cpp: new Set(["alignas", "alignof", "and", "auto", "bool", "break", "case", "catch", "char", "class", "const", "constexpr", "continue", "default", "delete", "do", "double", "else", "enum", "explicit", "export", "extern", "false", "float", "for", "friend", "goto", "if", "inline", "int", "long", "mutable", "namespace", "new", "noexcept", "nullptr", "operator", "private", "protected", "public", "return", "short", "signed", "sizeof", "static", "struct", "switch", "template", "this", "throw", "true", "try", "typedef", "typename", "union", "unsigned", "using", "virtual", "void", "volatile", "while", "std", "cout", "cin", "endl", "vector", "string"]),
        java: new Set(["abstract", "assert", "boolean", "break", "byte", "case", "catch", "char", "class", "const", "continue", "default", "do", "double", "else", "enum", "extends", "final", "finally", "float", "for", "if", "implements", "import", "instanceof", "int", "interface", "long", "native", "new", "null", "package", "private", "protected", "public", "return", "short", "static", "strictfp", "super", "switch", "synchronized", "this", "throw", "throws", "transient", "true", "false", "try", "var", "void", "volatile", "while", "String", "System", "Scanner", "Arrays"]),
        python: new Set(["False", "None", "True", "and", "as", "assert", "async", "await", "break", "class", "continue", "def", "del", "elif", "else", "except", "finally", "for", "from", "global", "if", "import", "in", "is", "lambda", "nonlocal", "not", "or", "pass", "raise", "return", "try", "while", "with", "yield", "print", "len", "range", "int", "str", "list", "dict", "set", "tuple"]),
        javascript: new Set(["async", "await", "break", "case", "catch", "class", "const", "continue", "debugger", "default", "delete", "do", "else", "export", "extends", "false", "finally", "for", "function", "if", "import", "in", "instanceof", "let", "new", "null", "return", "static", "super", "switch", "this", "throw", "true", "try", "typeof", "undefined", "var", "void", "while", "with", "yield", "console", "JSON", "Math", "Array", "Number", "String", "require"])
    };

    async function init() {
        bindEvents();
        await Promise.all([loadLanguages(), loadCapabilities(), loadHistory()]);
        applyLanguageSelection(el.languageSelect.value, true);
    }

    function bindEvents() {
        el.languageSelect.addEventListener("change", () => {
            applyLanguageSelection(el.languageSelect.value, true);
        });

        el.sampleSelect.addEventListener("change", () => {
            const idx = el.sampleSelect.value;
            if (idx === "") return;
            const langMeta = state.languageMap.get(state.currentLanguage);
            if (!langMeta || !langMeta.samples || !langMeta.samples[Number(idx)]) return;
            const sample = langMeta.samples[Number(idx)];
            setEditorCode(sample.code);
            el.stdinInput.value = sample.sampleInput || "";
        });

        el.codeEditor.addEventListener("input", () => {
            renderEditorView();
            updateCursorMeta();
        });

        el.codeEditor.addEventListener("scroll", syncEditorScroll);
        el.codeEditor.addEventListener("click", updateCursorMeta);
        el.codeEditor.addEventListener("keyup", updateCursorMeta);

        el.codeEditor.addEventListener("keydown", (event) => {
            if ((event.ctrlKey || event.metaKey) && event.key === "Enter") {
                event.preventDefault();
                runCode();
                return;
            }
            if (event.key === "Tab") {
                event.preventDefault();
                const start = el.codeEditor.selectionStart;
                const end = el.codeEditor.selectionEnd;
                const val = el.codeEditor.value;
                el.codeEditor.value = val.substring(0, start) + "    " + val.substring(end);
                el.codeEditor.selectionStart = el.codeEditor.selectionEnd = start + 4;
                renderEditorView();
                updateCursorMeta();
            }
        });

        el.runCodeBtn.addEventListener("click", runCode);
        el.clearEditorBtn.addEventListener("click", () => {
            setEditorCode("");
            el.codeEditor.focus();
        });
        el.resetTemplateBtn.addEventListener("click", () => {
            applyLanguageSelection(state.currentLanguage, true);
        });
        el.copyCodeBtn.addEventListener("click", copyCode);
        el.clearStdinBtn.addEventListener("click", () => {
            el.stdinInput.value = "";
        });
        el.clearOutputBtn.addEventListener("click", resetOutputPanel);

        [el.tabStdout, el.tabCompileError, el.tabRuntimeError].forEach((btn) => {
            btn.addEventListener("click", () => switchOutputTab(btn.dataset.tab));
        });

        el.historyFilterSelect.addEventListener("change", loadHistory);
        el.refreshHistoryBtn.addEventListener("click", loadHistory);
        el.clearHistoryBtn.addEventListener("click", clearAllHistory);

        el.toggleHistoryBtn.addEventListener("click", () => {
            el.historyPanel.scrollIntoView({ behavior: "smooth", block: "start" });
        });
    }

    async function loadLanguages() {
        try {
            const res = await fetch("/api/languages");
            if (!res.ok) throw new Error("Failed to fetch language metadata");
            state.languages = await res.json();
            state.languageMap.clear();
            state.languages.forEach((lang) => state.languageMap.set(lang.id, lang));
        } catch (err) {
            console.error(err);
        }
    }

    async function loadCapabilities() {
        try {
            const res = await fetch("/api/system/capabilities");
            if (!res.ok) throw new Error("Unavailable");
            const data = await res.json();
            el.sandboxStatusText.textContent =
                `Sandbox: ${data.activeSandboxStrategy} | ${data.timeoutSeconds}s / ${data.memoryLimitMb}MB`;
        } catch {
            el.sandboxStatusText.textContent = "Sandbox: Connected";
        }
    }

    function applyLanguageSelection(langId, updateTemplate) {
        state.currentLanguage = langId;
        const meta = state.languageMap.get(langId);

        if (meta) {
            el.selectedLanguageBadge.textContent = meta.displayName;
            el.activeFileName.textContent = langId === "java" ? "Main.java" : `main${meta.extension}`;
            if (updateTemplate) {
                setEditorCode(meta.defaultTemplate || "");
            }
            populateSampleDropdown(meta.samples || []);
        } else {
            el.selectedLanguageBadge.textContent = langId.toUpperCase();
        }
        renderEditorView();
    }

    function populateSampleDropdown(samples) {
        el.sampleSelect.innerHTML = '<option value="">Load sample...</option>';
        samples.forEach((sample, idx) => {
            const opt = document.createElement("option");
            opt.value = String(idx);
            opt.textContent = sample.title;
            el.sampleSelect.appendChild(opt);
        });
    }

    function setEditorCode(code) {
        el.codeEditor.value = code;
        renderEditorView();
        updateCursorMeta();
    }

    function renderEditorView() {
        const code = el.codeEditor.value;
        const lines = code.split("\n").length;
        let gutterText = "";
        for (let i = 1; i <= lines; i++) {
            gutterText += (i === lines ? i : i + "\n");
        }
        el.lineNumbers.textContent = gutterText;
        el.highlightedCode.innerHTML = highlightCode(code, state.currentLanguage) + "\n";
        syncEditorScroll();
    }

    function syncEditorScroll() {
        el.codeHighlight.scrollTop = el.codeEditor.scrollTop;
        el.codeHighlight.scrollLeft = el.codeEditor.scrollLeft;
        el.lineNumbers.scrollTop = el.codeEditor.scrollTop;
    }

    function updateCursorMeta() {
        const pos = el.codeEditor.selectionStart || 0;
        const textBefore = el.codeEditor.value.substring(0, pos);
        const lines = textBefore.split("\n");
        const ln = lines.length;
        const col = lines[lines.length - 1].length + 1;
        el.editorCursorMeta.textContent = `Ln ${ln}, Col ${col}`;
    }

    function highlightCode(source, lang) {
        const kwSet = KEYWORDS[lang] || KEYWORDS.java;
        const tokens = [];
        let i = 0;
        const n = source.length;

        while (i < n) {
            const ch = source[i];
            const next = source[i + 1];

            // Line comments
            if ((lang !== "python" && ch === "/" && next === "/") || (lang === "python" && ch === "#")) {
                let end = source.indexOf("\n", i);
                if (end === -1) end = n;
                tokens.push(`<span class="tok-cmt">${escapeHtml(source.slice(i, end))}</span>`);
                i = end;
                continue;
            }

            // Block comments
            if (lang !== "python" && ch === "/" && next === "*") {
                let end = source.indexOf("*/", i + 2);
                end = end === -1 ? n : end + 2;
                tokens.push(`<span class="tok-cmt">${escapeHtml(source.slice(i, end))}</span>`);
                i = end;
                continue;
            }

            // C / C++ preprocessor directives
            if ((lang === "c" || lang === "cpp") && ch === "#") {
                let end = source.indexOf("\n", i);
                if (end === -1) end = n;
                tokens.push(`<span class="tok-pre">${escapeHtml(source.slice(i, end))}</span>`);
                i = end;
                continue;
            }

            // Strings
            if (ch === '"' || ch === "'" || (lang === "javascript" && ch === "`")) {
                const quote = ch;
                let j = i + 1;
                while (j < n) {
                    if (source[j] === "\\") {
                        j += 2;
                        continue;
                    }
                    if (source[j] === quote) {
                        j++;
                        break;
                    }
                    if (source[j] === "\n" && quote !== "`") break;
                    j++;
                }
                tokens.push(`<span class="tok-str">${escapeHtml(source.slice(i, j))}</span>`);
                i = j;
                continue;
            }

            // Numbers
            if (/[0-9]/.test(ch) && (i === 0 || !/[A-Za-z0-9_]/.test(source[i - 1]))) {
                let j = i + 1;
                while (j < n && /[0-9a-fA-FxX._]/.test(source[j])) j++;
                tokens.push(`<span class="tok-num">${escapeHtml(source.slice(i, j))}</span>`);
                i = j;
                continue;
            }

            // Identifiers / Keywords
            if (/[A-Za-z_]/.test(ch)) {
                let j = i + 1;
                while (j < n && /[A-Za-z0-9_]/.test(source[j])) j++;
                const word = source.slice(i, j);
                if (kwSet.has(word)) {
                    tokens.push(`<span class="tok-kw">${escapeHtml(word)}</span>`);
                } else if (source[j] === "(") {
                    tokens.push(`<span class="tok-fn">${escapeHtml(word)}</span>`);
                } else {
                    tokens.push(escapeHtml(word));
                }
                i = j;
                continue;
            }

            tokens.push(escapeHtml(ch));
            i++;
        }

        return tokens.join("");
    }

    function escapeHtml(str) {
        return str
            .replace(/&/g, "&amp;")
            .replace(/</g, "&lt;")
            .replace(/>/g, "&gt;")
            .replace(/"/g, "&quot;");
    }

    async function runCode() {
        if (state.isRunning) return;

        const sourceCode = el.codeEditor.value;
        if (!sourceCode.trim()) {
            renderErrorResult({
                status: "VALIDATION_ERROR",
                message: "Source code cannot be empty. Please write a program before running."
            });
            return;
        }

        setRunningState(true);

        try {
            const res = await fetch("/api/execute", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({
                    language: state.currentLanguage,
                    sourceCode: sourceCode,
                    stdinInput: el.stdinInput.value
                })
            });

            const payload = await res.json();
            if (!res.ok) {
                renderErrorResult(payload);
            } else {
                renderExecutionResult(payload);
            }
            await loadHistory();
        } catch (err) {
            renderErrorResult({
                status: "INTERNAL_ERROR",
                message: "Unable to reach execution server: " + err.message
            });
        } finally {
            setRunningState(false);
        }
    }

    function setRunningState(running) {
        state.isRunning = running;
        el.runCodeBtn.disabled = running;
        el.runSpinner.hidden = !running;
        el.runBtnIcon.hidden = running;
        el.runBtnLabel.textContent = running ? "RUNNING..." : "RUN";
        if (running) {
            el.statusBadge.className = "status-badge status-warning";
            el.statusBadge.textContent = "EXECUTING";
            el.resultBanner.className = "result-banner banner-idle";
            el.resultBanner.textContent = "Compiling and executing inside sandbox...";
        }
    }

    function renderExecutionResult(res) {
        const isSuccess = Boolean(res.success);
        el.statusBadge.className = `status-badge ${isSuccess ? "status-success" : "status-error"}`;
        el.statusBadge.textContent = res.status || (isSuccess ? "SUCCESS" : "FAILED");

        el.resultBanner.className = `result-banner ${isSuccess ? "banner-success" : "banner-error"}`;
        el.resultBanner.textContent = res.message || (isSuccess ? "Execution succeeded." : "Execution failed.");

        el.execTimeMetric.textContent = `Time: ${res.executionTimeMs ?? 0} ms`;
        if (res.compilationTimeMs && res.compilationTimeMs > 0) {
            el.compileTimeMetric.hidden = false;
            el.compileTimeMetric.textContent = `Compile: ${res.compilationTimeMs} ms`;
        } else {
            el.compileTimeMetric.hidden = true;
        }

        el.stdoutConsole.textContent = res.stdout ? res.stdout : "(No standard output)";
        el.compileErrorConsole.textContent = res.compileError ? res.compileError : "No compilation errors.";
        el.runtimeErrorConsole.textContent = res.runtimeError ? res.runtimeError : "No runtime errors.";

        el.tabCompileError.classList.toggle("has-error", Boolean(res.compileError));
        el.tabRuntimeError.classList.toggle("has-error", Boolean(res.runtimeError));

        if (res.compileError) {
            switchOutputTab("compileError");
        } else if (res.runtimeError) {
            switchOutputTab("runtimeError");
        } else {
            switchOutputTab("stdout");
        }
    }

    function renderErrorResult(err) {
        el.statusBadge.className = "status-badge status-error";
        el.statusBadge.textContent = err.status || "ERROR";
        el.resultBanner.className = "result-banner banner-error";
        el.resultBanner.textContent = err.message || "Request failed.";
        el.execTimeMetric.textContent = "Time: 0 ms";
        el.compileTimeMetric.hidden = true;
        el.stdoutConsole.textContent = "(No standard output)";
        el.compileErrorConsole.textContent = "No compilation errors.";
        el.runtimeErrorConsole.textContent = err.message || "Execution request failed.";
        el.tabRuntimeError.classList.add("has-error");
        switchOutputTab("runtimeError");
    }

    function switchOutputTab(tab) {
        state.activeTab = tab;
        el.tabStdout.classList.toggle("active", tab === "stdout");
        el.tabCompileError.classList.toggle("active", tab === "compileError");
        el.tabRuntimeError.classList.toggle("active", tab === "runtimeError");

        el.stdoutConsole.hidden = tab !== "stdout";
        el.compileErrorConsole.hidden = tab !== "compileError";
        el.runtimeErrorConsole.hidden = tab !== "runtimeError";
    }

    function resetOutputPanel() {
        el.statusBadge.className = "status-badge status-idle";
        el.statusBadge.textContent = "READY";
        el.resultBanner.className = "result-banner banner-idle";
        el.resultBanner.innerHTML = 'Select a language, write your program, and click <strong>RUN</strong> to execute.';
        el.execTimeMetric.textContent = "Time: --";
        el.compileTimeMetric.hidden = true;
        el.stdoutConsole.textContent = "No output yet.";
        el.compileErrorConsole.textContent = "No compilation errors.";
        el.runtimeErrorConsole.textContent = "No runtime errors.";
        el.tabCompileError.classList.remove("has-error");
        el.tabRuntimeError.classList.remove("has-error");
        switchOutputTab("stdout");
    }

    async function copyCode() {
        try {
            await navigator.clipboard.writeText(el.codeEditor.value);
            const original = el.copyCodeBtn.textContent;
            el.copyCodeBtn.textContent = "Copied!";
            setTimeout(() => { el.copyCodeBtn.textContent = original; }, 1400);
        } catch {
            el.codeEditor.select();
        }
    }

    async function loadHistory() {
        try {
            const filter = el.historyFilterSelect.value;
            const query = filter ? `?language=${encodeURIComponent(filter)}&limit=30` : "?limit=30";
            const res = await fetch(`/api/history${query}`);
            if (!res.ok) return;
            const items = await res.json();
            renderHistoryList(items);
        } catch (err) {
            console.error("Failed to load history", err);
        }
    }

    function renderHistoryList(items) {
        el.historyCount.textContent = String(items.length);
        if (!items.length) {
            el.historyList.innerHTML =
                '<div class="history-empty">No executions recorded yet. Run a program to save it here.</div>';
            return;
        }

        el.historyList.innerHTML = "";
        items.forEach((item) => {
            const card = document.createElement("div");
            card.className = "history-item";
            card.title = "Click to load code and output into editor";

            const statusCls = item.success ? "history-status-ok" : "history-status-fail";
            const timeLabel = formatTimestamp(item.executedAt);

            card.innerHTML = `
                <div class="history-item-top">
                    <span class="history-lang">${escapeHtml(item.languageDisplayName || item.language)}</span>
                    <div>
                        <span class="history-status-pill ${statusCls}">${escapeHtml(item.status)}</span>
                        <button type="button" class="history-delete-btn" title="Delete entry">&times;</button>
                    </div>
                </div>
                <div class="history-preview">${escapeHtml(item.codePreview || "(empty)")}</div>
                <div class="history-meta">
                    <span>${item.executionTimeMs} ms</span>
                    <span>${escapeHtml(timeLabel)}</span>
                </div>
            `;

            const deleteBtn = card.querySelector(".history-delete-btn");
            deleteBtn.addEventListener("click", (e) => {
                e.stopPropagation();
                deleteHistoryItem(item.id);
            });

            card.addEventListener("click", () => loadHistoryDetail(item.id));
            el.historyList.appendChild(card);
        });
    }

    async function loadHistoryDetail(id) {
        try {
            const res = await fetch(`/api/history/${id}`);
            if (!res.ok) return;
            const detail = await res.json();

            el.languageSelect.value = detail.language;
            applyLanguageSelection(detail.language, false);
            setEditorCode(detail.sourceCode || "");
            el.stdinInput.value = detail.stdinInput || "";

            const isCompileErr = detail.status === "COMPILATION_ERROR";
            renderExecutionResult({
                success: detail.success,
                status: detail.status,
                message: detail.summaryMessage,
                stdout: detail.stdoutOutput || "",
                compileError: isCompileErr ? (detail.errorOutput || "") : "",
                runtimeError: !isCompileErr ? (detail.errorOutput || "") : "",
                executionTimeMs: detail.executionTimeMs,
                compilationTimeMs: detail.compilationTimeMs
            });
        } catch (err) {
            console.error("Failed to load history detail", err);
        }
    }

    async function deleteHistoryItem(id) {
        try {
            await fetch(`/api/history/${id}`, { method: "DELETE" });
            await loadHistory();
        } catch (err) {
            console.error("Failed to delete history item", err);
        }
    }

    async function clearAllHistory() {
        try {
            await fetch("/api/history", { method: "DELETE" });
            await loadHistory();
        } catch (err) {
            console.error("Failed to clear history", err);
        }
    }

    function formatTimestamp(isoString) {
        if (!isoString) return "";
        try {
            const d = new Date(isoString);
            return d.toLocaleTimeString([], { hour: "2-digit", minute: "2-digit", second: "2-digit" });
        } catch {
            return "";
        }
    }

    document.addEventListener("DOMContentLoaded", init);
})();
