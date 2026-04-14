package com.example.agent;

import com.google.adk.agents.RunConfig;
import com.google.adk.events.Event;
import com.google.adk.runner.InMemoryRunner;
import com.google.adk.sessions.Session;
import com.google.genai.types.Content;
import com.google.genai.types.Part;
import io.reactivex.rxjava3.core.Flowable;

import java.util.Scanner;

import static java.nio.charset.StandardCharsets.UTF_8;

/**
 * AgentCliRunner — Run and chat with HelloTimeAgent from the terminal.
 *
 * HOW IT WORKS:
 *  1. InMemoryRunner wraps your agent and manages execution
 *  2. A Session holds one user's conversation context in RAM
 *  3. runAsync() triggers the agent loop (may call tools multiple times)
 *  4. Events stream back — we filter for finalResponse() to print the answer
 *
 * RUN:
 *   source .env
 *   mvn compile exec:java -Dexec.mainClass="com.example.agent.AgentCliRunner"
 */
public class AgentCliRunner {

    public static void main(String[] args) {

        // Default RunConfig — controls streaming mode, max turns, etc.
        RunConfig runConfig = RunConfig.builder().build();

        // InMemoryRunner: sessions stored in RAM (perfect for dev/testing)
        InMemoryRunner runner = new InMemoryRunner(HelloTimeAgent.ROOT_AGENT);

        // Create a session for "user1234" — in production, use real user IDs
        Session session = runner
                .sessionService()
                .createSession(runner.appName(), "user1234")
                .blockingGet();

        System.out.println("========================================");
        System.out.println("  Hello Time Agent — ADK Java Quickstart");
        System.out.println("  Type a city name to get the local time.");
        System.out.println("  Type 'quit' to exit.");
        System.out.println("========================================");

        try (Scanner scanner = new Scanner(System.in, UTF_8)) {
            while (true) {
                System.out.print("\nYou > ");
                String userInput = scanner.nextLine().trim();

                if (userInput.isEmpty()) continue;
                if ("quit".equalsIgnoreCase(userInput)) {
                    System.out.println("Goodbye!");
                    break;
                }

                // Wrap plain text into the Content type Gemini expects
                Content userMsg = Content.fromParts(Part.fromText(userInput));

                // runAsync triggers the agent loop — returns a stream of Events
                Flowable<Event> events = runner.runAsync(
                        session.userId(),
                        session.id(),
                        userMsg,
                        runConfig
                );

                System.out.print("\nAgent > ");

                // blockingForEach subscribes synchronously (fine for CLI)
                // In a web app, you'd subscribe reactively instead
                events.blockingForEach(event -> {
                    if (event.finalResponse()) {
                        System.out.println(event.stringifyContent());
                    }
                });
            }
        }
    }
}
