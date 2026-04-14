package com.example.agent;

import com.google.adk.agents.BaseAgent;
import com.google.adk.agents.LlmAgent;
import com.google.adk.tools.Annotations.Schema;
import com.google.adk.tools.FunctionTool;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * HelloTimeAgent — ADK Java Quickstart
 *
 * This agent tells the current time in any city.
 * It uses a FunctionTool (getCurrentTime) to look up the timezone
 * and return the actual current time.
 *
 * ROOT_AGENT is the required public static field name that AdkWebServer
 * scans for when you launch the dev web UI.
 */
public class HelloTimeAgent {

    public static BaseAgent ROOT_AGENT = initAgent();

    private static BaseAgent initAgent() {
        return LlmAgent.builder()
                .name("hello-time-agent")
                .description("Tells the current time in a specified city")
                .instruction("""
                        You are a helpful assistant that tells the current time in any city.
                        When a user asks for the time in a city:
                        1. Use the 'getCurrentTime' tool with the city name.
                        2. Return the result clearly to the user.
                        If the city is not found, let the user know politely.
                        """)
                .model("gemini-2.0-flash")
                .tools(FunctionTool.create(HelloTimeAgent.class, "getCurrentTime"))
                .build();
    }

    /**
     * Returns the current local time for a given city.
     * Uses Java's ZoneId to resolve real timezone offsets.
     *
     * Note: @Schema annotations describe the tool to Gemini —
     * write them clearly, as they become part of the LLM prompt.
     */
    @Schema(description = "Get the current local time for a given city")
    public static Map<String, String> getCurrentTime(
            @Schema(name = "city", description = "Name of the city, e.g. Bangalore, London, New York")
            String city
    ) {
        // Map common city names to IANA timezone IDs
        Map<String, String> cityToTimezone = Map.ofEntries(
                Map.entry("bangalore",     "Asia/Kolkata"),
                Map.entry("hyderabad",     "Asia/Kolkata"),
                Map.entry("mumbai",        "Asia/Kolkata"),
                Map.entry("delhi",         "Asia/Kolkata"),
                Map.entry("chennai",       "Asia/Kolkata"),
                Map.entry("new york",      "America/New_York"),
                Map.entry("london",        "Europe/London"),
                Map.entry("tokyo",         "Asia/Tokyo"),
                Map.entry("sydney",        "Australia/Sydney"),
                Map.entry("paris",         "Europe/Paris"),
                Map.entry("dubai",         "Asia/Dubai"),
                Map.entry("singapore",     "Asia/Singapore"),
                Map.entry("berlin",        "Europe/Berlin"),
                Map.entry("san francisco", "America/Los_Angeles"),
                Map.entry("chicago",       "America/Chicago"),
                Map.entry("toronto",       "America/Toronto"),
                Map.entry("moscow",        "Europe/Moscow"),
                Map.entry("beijing",       "Asia/Shanghai"),
                Map.entry("shanghai",      "Asia/Shanghai"),
                Map.entry("seoul",         "Asia/Seoul")
        );

        String key = city.toLowerCase().trim();
        String zoneId = cityToTimezone.getOrDefault(key, null);

        if (zoneId == null) {
            return Map.of(
                    "city",   city,
                    "status", "error",
                    "message", "City not found. Try: Bangalore, London, New York, Tokyo, Sydney, Dubai, etc."
            );
        }

        ZonedDateTime now = ZonedDateTime.now(ZoneId.of(zoneId));
        String formattedTime = now.format(DateTimeFormatter.ofPattern("hh:mm a, EEEE dd MMM yyyy"));
        String timezone = now.format(DateTimeFormatter.ofPattern("z (OOOO)"));

        return Map.of(
                "city",     city,
                "time",     formattedTime,
                "timezone", timezone,
                "status",   "success"
        );
    }
}
