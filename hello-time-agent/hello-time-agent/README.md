# Hello Time Agent — ADK Java Quickstart

A minimal Java agent using **Google ADK (Agent Development Kit)** that tells
the current local time in any city. Built from the official ADK Java quickstart.

---

## Project Structure

```
hello-time-agent/
├── src/main/java/com/example/agent/
│   ├── HelloTimeAgent.java     ← Agent definition + getCurrentTime() tool
│   └── AgentCliRunner.java     ← CLI entry point (chat in terminal)
├── pom.xml                     ← Maven config with ADK dependencies
├── .env                        ← Your API key (never commit!)
├── .gitignore
└── README.md
```

---

## Prerequisites

| Tool    | Required version | Check with          |
|---------|-----------------|---------------------|
| Java    | 17 or later     | `java -version`     |
| Maven   | 3.9 or later    | `mvn -version`      |

---

## Step 1 — Get a Gemini API Key

1. Go to **https://aistudio.google.com/app/apikey**
2. Sign in with your Google account
3. Click **"Create API key"**
4. Copy the key (starts with `AIza...`)
5. Paste it into your `.env` file:

```bash
export GOOGLE_API_KEY="AIzaYOUR_KEY_HERE"
```

> The free tier is sufficient — no billing required.

---

## Step 2 — Load your API key

```bash
# macOS / Linux
source .env

# Windows (use env.bat instead)
# Create env.bat with: set GOOGLE_API_KEY=YOUR_KEY_HERE
# Then run: env.bat
```

---

## Step 3 — Run (Option A): Terminal CLI

```bash
mvn compile exec:java
```

Example conversation:
```
You > What time is it in Bangalore?
Agent > The current time in Bangalore is 03:45 PM, Tuesday 15 Apr 2025 (IST, UTC+05:30)

You > What about London?
Agent > The current time in London is 10:15 AM, Tuesday 15 Apr 2025 (BST, UTC+01:00)

You > quit
Goodbye!
```

Supported cities: Bangalore, Hyderabad, Mumbai, Delhi, Chennai,
New York, London, Tokyo, Sydney, Paris, Dubai, Singapore,
Berlin, San Francisco, Chicago, Toronto, Moscow, Beijing, Seoul

---

## Step 4 — Run (Option B): Web Dev UI

```bash
mvn compile exec:java \
  -Dexec.mainClass="com.google.adk.web.AdkWebServer" \
  -Dexec.args="--adk.agents.source-dir=target --server.port=8000"
```

Then open **http://localhost:8000** in your browser.
Select `hello-time-agent` from the dropdown and start chatting.

> The web UI is for development only — do not use in production.

---

## How it works

```
User: "What time is it in Tokyo?"
          ↓
    LlmAgent (Gemini 2.0 Flash)
    reasons: "I should call getCurrentTime()"
          ↓
    FunctionTool.create() → calls getCurrentTime("Tokyo")
          ↓
    Java method returns Map { city, time, timezone, status }
          ↓
    Agent receives tool result, composes final answer
          ↓
    Event stream → finalResponse() → printed to user
```

---

## Extending this project

To add more tools, annotate any Java method with `@Schema` and
register it with `.tools(FunctionTool.create(...))`:

```java
@Schema(description = "Convert currency amounts")
public static Map<String, String> convertCurrency(
    @Schema(name = "amount", description = "Amount to convert") double amount,
    @Schema(name = "from",   description = "Source currency, e.g. USD") String from,
    @Schema(name = "to",     description = "Target currency, e.g. INR") String to
) {
    // Your logic here
    return Map.of("result", "...");
}
```

---

## Resources

- [ADK Java Quickstart](https://google.github.io/adk-docs/get-started/java/)
- [ADK Java GitHub](https://github.com/google/adk-java)
- [Gemini API Keys](https://aistudio.google.com/app/apikey)
- [ADK Samples](https://github.com/google/adk-samples)
