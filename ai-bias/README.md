# Measuring what a model writes for luvtea

The same method as luvml's and luvs's `ai-bias` folders: a small model writes code from task texts, a program checks it, and each mistake several runs share is fixed in the names, the messages or the guide. Here a task is a small page, and the check is whether the page works in a browser.

- `tasks.txt`: 25 pages (state, events, lists, forms, drawing on a canvas, calling a JavaScript library). `tasks2.txt`: 10 more, kept back until the end. `lib.js` is the page's own JavaScript library (`mathlib`, `store`, `Gauge`, `Meter`).
- `checks.js`, `checks2.js`: per task, what a user does on the page (click, type, press a key, draw) and what must show. `harness.js` has the helpers they use.
- `Grader.java`: puts each answer into a class `TNN`, compiles all of them with javac (an answer javac refuses is dropped with its message), builds the rest with TeaVM 0.17 and runs each check in headless Chrome. Verdicts: OK, COMPILE, BUILD, WRONG, MISSING.
- `refs.txt`, `refs2.txt`: one working answer per task, to prove the checks (all 35 pass).
- `answers/`: the answers of each run (`min*` with the minimal prompt, `gui*` with `luvtea_guide.md`; 1 and 2 against the code and guide before the changes, 3 and 4 after, 5 and 6 the held-out set). `guide-baseline.md` is the guide as it was.
- `results/`: the grader's output per run.

## Run it

Needs JDK 21+ (the grader uses the JDK's compiler), a TeaVM 0.17 command line jar (the fat `teavm-cli` jar), Chrome, luvtea compiled to `target/classes`, and luvml 2.7, luvx-base 2.7 and luvx-char_sequence 2.5 in the local Maven repository.

    TEAVM_CLI=<teavm-cli.jar> BROWSER=<chrome or chrome-headless-shell> ./grade.sh tasks.txt checks.js answers/gui3-tasks.txt

Several answer files in one call print a table of the misses per task.

## The two prompts

Both give the model the task file only, no tools but Read and Write, no compiling, and ask for one file with a section `== NN` per task: the members of a class `TNN` (fields, the view method, and a `main` that mounts the page into the element with the id `app`), with extra `import` lines at the top of a section. The file the sections go into starts with `import static luvml.A.*; import static luvml.E.*; import static luvml.Frags.*; import luvx.Frag_I; import luvtea.App; import org.teavm.jso.JSBody; import org.teavm.jso.JSObject; import org.teavm.jso.browser.Window; import org.teavm.jso.dom.html.*; import java.util.*;`

- **minimal:** a paragraph saying luvml writes HTML as Java calls (elements in `luvml.E`, attributes in `luvml.A`) and luvtea runs it in the browser, plus the counter example of the README.
- **guide:** "read `GUIDE.md` first; it is the only documentation you may read", with `luvtea_guide.md` as `GUIDE.md`.
