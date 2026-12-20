import module java.base;
import module java.net.http;

/** Chrome's headless shell with a profile of its own, spoken to over the DevTools protocol. Only what the grader needs. */
final class Browser implements AutoCloseable {
	static final String EXE = Objects.requireNonNull(System.getProperty("browser"), "give -Dbrowser=<chrome or chrome-headless-shell executable>");
	final HttpClient http = HttpClient.newHttpClient(); final Process process; final Path profile; final WebSocket socket;
	final Map<Integer, CompletableFuture<String>> waiting = new ConcurrentHashMap<>(); final AtomicInteger ids = new AtomicInteger();
	volatile boolean lost;
	final List<String> requests = new CopyOnWriteArrayList<>(), errors = new CopyOnWriteArrayList<>();

	Browser() throws Exception {
		int port; try (var s = new ServerSocket(0)) { port = s.getLocalPort(); }
		profile = Files.createTempDirectory("grader-profile-");
		process = new ProcessBuilder(EXE, "--headless=new", "--disable-gpu", "--no-sandbox", "--no-first-run", "--disable-extensions", "--disable-sync", "--disable-background-networking", "--remote-allow-origins=*", "--remote-debugging-port=" + port, "--user-data-dir=" + profile, "about:blank").redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.DISCARD).start();
		String target = null;
		for (var i = 0; i < 360 && target == null; i++) try {
			var list = http.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/json/list")).build(), HttpResponse.BodyHandlers.ofString()).body();
			var m = Pattern.compile("\"type\": \"page\"[\\s\\S]*?\"webSocketDebuggerUrl\": \"([^\"]+)\"").matcher(list); if (m.find()) target = m.group(1); else Thread.sleep(250);
		} catch (IOException e) { Thread.sleep(250); }
		if (target == null) throw new IOException("the browser did not start");
		socket = http.newWebSocketBuilder().buildAsync(URI.create(target), new WebSocket.Listener() {
			final StringBuilder text = new StringBuilder();
			@Override public void onError(WebSocket w, Throwable t) { lost = true; }
			@Override public CompletionStage<?> onClose(WebSocket w, int code, String why) { lost = true; return null; }
			@Override public CompletionStage<?> onText(WebSocket w, CharSequence data, boolean last) { text.append(data); if (last) { message(text.toString()); text.setLength(0); } w.request(1); return null; }
		}).get(60, TimeUnit.SECONDS);
		send("Runtime.enable", "{}"); send("Network.enable", "{}"); send("Network.setCacheDisabled", "{\"cacheDisabled\":true}"); send("Page.enable", "{}");
	}
	void message(String m) {
		var id = Pattern.compile("^\\{\"id\":(\\d+)").matcher(m);
		if (id.find()) { var f = waiting.remove(Integer.parseInt(id.group(1))); if (f != null) f.complete(m); return; }
		if (m.startsWith("{\"method\":\"Network.requestWillBeSent\"")) { var u = Pattern.compile("\"request\":\\{\"url\":\"([^\"]+)\"").matcher(m); if (u.find()) requests.add(u.group(1)); }
		if (m.startsWith("{\"method\":\"Runtime.consoleAPICalled\"") && m.contains("\"type\":\"error\"")) errors.add("console.error " + m.substring(0, Math.min(400, m.length())));
		if (m.startsWith("{\"method\":\"Runtime.exceptionThrown\"")) errors.add(m.substring(0, Math.min(600, m.length())));
	}
	String send(String method, String params) throws Exception {
		var id = ids.incrementAndGet(); var f = new CompletableFuture<String>(); waiting.put(id, f);
		socket.sendText("{\"id\":" + id + ",\"method\":\"" + method + "\",\"params\":" + params + "}", true).get(60, TimeUnit.SECONDS);
		return f.get(90, TimeUnit.SECONDS);
	}
	void open(String url) throws Exception { requests.clear(); errors.clear(); send("Page.navigate", "{\"url\":\"" + url + "\"}"); }
	/** The string a piece of JavaScript gives. */
	String eval(String js) throws Exception {
		var quoted = js.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\t", " ");
		var m = send("Runtime.evaluate", "{\"returnByValue\":true,\"awaitPromise\":true,\"expression\":\"" + quoted + "\"}");
		var v = Pattern.compile("\"result\":\\{\"result\":\\{\"type\":\"string\",\"value\":\"((?:[^\"\\\\]++|\\\\.)*+)\"").matcher(m);
		if (!v.find()) throw new IOException("the page answered " + m.substring(0, Math.min(300, m.length())));
		return v.group(1).replace("\\\"", "\"").replace("\\\\", "\\");
	}
	@Override public void close() throws Exception {
		process.descendants().forEach(ProcessHandle::destroyForcibly); process.destroyForcibly().waitFor(); Thread.sleep(300);
		try (var all = Files.walk(profile)) { all.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete()); }
	}
}
