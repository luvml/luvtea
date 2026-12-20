import module java.base;
import module java.compiler;

/**
 * java -cp "<luvtea classes>;<luvml>;<luvx-base>;<luvx-char_sequence>" -Dteavm=<teavm-cli.jar> Grader.java tasks.txt checks.js answers/run1.txt [more answers...]
 * An answer file has one section per task: a line "== NN", then the members of the class TNN (fields, view method, and main that mounts the page into #app);
 * import lines at the top of a section are hoisted. Verdicts: OK, COMPILE (javac), BUILD (TeaVM), WRONG (the page in headless Chrome did not do what the task says), MISSING.
 */
public class Grader {
	static final String HEADER = String.join("\n", "package graded;", "import static luvml.A.*;", "import static luvml.E.*;", "import static luvml.Frags.*;", "import luvx.Frag_I;", "import luvtea.App;",
		"import org.teavm.jso.JSBody;", "import org.teavm.jso.JSObject;", "import org.teavm.jso.browser.Window;", "import org.teavm.jso.dom.html.*;", "import java.util.*;", "");
	static final Path HERE = Path.of(System.getProperty("here", "."));
	record Task(String id, String text) {}

	public static void main(String[] args) throws Exception {
		var tasks = tasks(Path.of(args[0])); var checks = sections(Path.of(args[1])); var matrix = new TreeMap<String, StringBuilder>();
		for (var i = 2; i < args.length; i++) grade(tasks, checks, Path.of(args[i])).forEach((t, r) -> matrix.computeIfAbsent(t, k -> new StringBuilder()).append(" ").append(r.equals("OK") ? "." : r.substring(0, 1)));
		if (args.length > 3) {
			System.out.println("== per task (. right, C compile, B build, W wrong, M missing)");
			matrix.forEach((t, s) -> { if (s.toString().replace(" .", "").length() > 0) System.out.println(t + s + "   " + tasks.get(t).text().replaceAll("\\. .*", "")); });
		}
	}

	static Map<String, Task> tasks(Path p) throws IOException {
		var m = new TreeMap<String, Task>();
		for (var l : Files.readAllLines(p)) { var x = Pattern.compile("^(\\d+): (.*)$").matcher(l); if (x.matches()) m.put(x.group(1), new Task(x.group(1), x.group(2))); }
		return m;
	}
	static Map<String, String> sections(Path p) throws IOException {
		var m = new TreeMap<String, String>(); String id = null; var b = new StringBuilder();
		for (var l : Files.readAllLines(p)) {
			var x = Pattern.compile("^==\\s*T?(\\d+)\\s*$").matcher(l);
			if (x.matches()) { if (id != null) m.put(id, b.toString()); id = x.group(1); b = new StringBuilder(); }
			else if (id != null && !l.startsWith("```")) b.append(l).append('\n');
		}
		if (id != null) m.put(id, b.toString());
		return m;
	}
	static String source(String id, String body) {
		var imports = new StringBuilder(); var rest = new StringBuilder();
		for (var l : body.split("\n")) (l.startsWith("import ") ? imports : rest).append(l).append('\n');
		var whole = Pattern.compile("(?m)^\\s*(public\\s+)?(final\\s+)?class\\s+T" + id + "\\b").matcher(rest).find();
		return HEADER + imports + (whole ? rest : "public class T" + id + " {\n" + rest + "}\n");
	}
	static Map<String, String> grade(Map<String, Task> tasks, Map<String, String> checks, Path file) throws Exception {
		var answers = sections(file); var verdict = new TreeMap<String, String>(); var detail = new TreeMap<String, String>();
		var work = Files.createTempDirectory("tea-grader"); var src = work.resolve("src/graded"); Files.createDirectories(src); var out = work.resolve("out");
		for (var id : tasks.keySet()) if (!answers.containsKey(id)) verdict.put(id, "MISSING");
		var live = new TreeSet<>(answers.keySet()); live.retainAll(tasks.keySet());
		for (var round = 0; round < 40; round++) {
			var diags = new DiagnosticCollector<JavaFileObject>(); Files.createDirectories(out);
			var units = new ArrayList<JavaFileObject>();
			for (var id : live) units.add(unit("graded/T" + id + ".java", source(id, answers.get(id))));
			units.add(unit("graded/Main.java", main(live)));
			var ok = javax.tools.ToolProvider.getSystemJavaCompiler().getTask(null, null, diags, List.of("-d", out.toString(), "-cp", System.getProperty("java.class.path"), "-Xmaxerrs", "1000", "-proc:none"), null, units).call();
			if (ok) break;
			var bad = new TreeSet<String>();
			for (var d : diags.getDiagnostics()) if (d.getKind() == Diagnostic.Kind.ERROR && d.getSource() != null) {
				var m = Pattern.compile("graded/T(\\d+)").matcher(d.getSource().getName());
				if (m.find()) { bad.add(m.group(1)); detail.merge(m.group(1), "line " + d.getLineNumber() + ": " + d.getMessage(Locale.ROOT).lines().limit(2).collect(Collectors.joining(" ")), (a, b) -> a); }
			}
			if (bad.isEmpty()) throw new IllegalStateException("javac failed without a task: " + diags.getDiagnostics());
			bad.forEach(id -> verdict.put(id, "COMPILE")); live.removeAll(bad); out = work.resolve("out" + round);
		}
		var js = work.resolve("web"); Files.createDirectories(js); var dirOf = new TreeMap<String, Path>();
		if (!live.isEmpty()) {
			var together = teavm(out, js, "graded.Main", "all.js"); page(js, "all.js");
			for (var id : new ArrayList<>(live)) {
				if (together) { dirOf.put(id, js); continue; }
				var one = work.resolve("web-" + id); Files.createDirectories(one); page(one, "one.js");
				if (teavm(out, one, "graded.T" + id, "one.js")) dirOf.put(id, one); else { verdict.put(id, "BUILD"); detail.put(id, lastTeaVMError); live.remove(id); }
			}
		}
		try (var b = live.isEmpty() ? null : new Browser()) {
			for (var id : live) {
				var url = dirOf.get(id).resolve("page.html").toUri() + "#" + id;
				b.open("about:blank"); Thread.sleep(150); b.open(url); Thread.sleep(500);
				String r;
				try { r = b.eval("(async () => { try { " + checks.get(id) + " return 'ok'; } catch (e) { return 'FAIL ' + e.message; } })()"); } catch (Exception e) { r = "FAIL " + e.getMessage(); }
				var errs = String.join(" ", b.errors);
				if (r.equals("ok") && errs.isEmpty()) verdict.put(id, "OK");
				else { verdict.put(id, "WRONG"); detail.put(id, r + (errs.isEmpty() ? "" : "  PAGE ERRORS " + errs.substring(0, Math.min(300, errs.length())))); }
			}
		}
		var score = verdict.values().stream().filter("OK"::equals).count();
		System.out.println("== " + file.getFileName() + ": " + score + " of " + tasks.size());
		verdict.forEach((id, v) -> { if (!v.equals("OK")) System.out.println(id + " " + v + (detail.containsKey(id) ? "  " + detail.get(id) : "") + "   " + tasks.get(id).text().replaceAll("\\. .*", "")); });
		return verdict;
	}
	static String lastTeaVMError = "";
	static void page(Path dir, String script) throws IOException {
		for (var f : List.of("lib.js", "harness.js")) Files.copy(HERE.resolve(f), dir.resolve(f), StandardCopyOption.REPLACE_EXISTING);
		Files.writeString(dir.resolve("page.html"), "<!DOCTYPE html><meta charset=utf-8><div id=\"app\"></div><script src=\"lib.js\"></script><script src=\"harness.js\"></script><script src=\"" + script + "\"></script><script>boot([])</script>");
	}
	static boolean teavm(Path classes, Path target, String main, String fileName) throws Exception {
		var cp = System.getProperty("teavm") + File.pathSeparator + System.getProperty("java.class.path") + File.pathSeparator + classes;
		var p = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", "java").toString(), "-cp", cp, "org.teavm.cli.TeaVMRunner", "-d", target.toString(), "-f", fileName, "-e", "boot", main).redirectErrorStream(true).start();
		var text = new String(p.getInputStream().readAllBytes()); p.waitFor();
		var good = text.contains("successfully built") && !text.contains("ERROR");
		if (!good) lastTeaVMError = text.lines().filter(l -> l.contains("ERROR") || l.contains("error")).limit(3).collect(Collectors.joining(" | "));
		return good;
	}
	static String main(Collection<String> ids) {
		var b = new StringBuilder("package graded;\npublic class Main { public static void main(String[] a) { switch (org.teavm.jso.browser.Window.current().getLocation().getHash()) {\n");
		for (var id : ids) b.append("case \"#").append(id).append("\": T").append(id).append(".main(a); break;\n");
		return b.append("default: } } }\n").toString();
	}
	static JavaFileObject unit(String name, String code) {
		return new SimpleJavaFileObject(URI.create("string:///" + name), JavaFileObject.Kind.SOURCE) { @Override public CharSequence getCharContent(boolean b) { return code; } };
	}
}
