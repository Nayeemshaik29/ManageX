package com.managex.web;

import org.springframework.stereotype.Component;

/** Small helpers the templates use for badge colours and labels: ${@ui.priorityClass(t.priority)}. */
@Component("ui")
public class Ui {
    public String priorityClass(String p) {
        return switch (p == null ? "" : p.toLowerCase()) {
            case "critical" -> "bg-danger";
            case "high" -> "bg-warning";
            case "medium" -> "bg-info";
            default -> "bg-secondary";
        };
    }

    public String statusClass(String s) {
        return switch (s == null ? "" : s.toLowerCase()) {
            case "completed" -> "bg-success";
            case "in_progress" -> "bg-primary";
            case "pending" -> "bg-warning";
            default -> "bg-secondary";
        };
    }

    public String label(String s) { return s == null ? "" : s.replace('_', ' ').toUpperCase(); }

    /** Only plain http(s) links are ever put into a link; anything else becomes "#". */
    public String link(String url) {
        if (url == null) return "#";
        String l = url.trim().toLowerCase();
        return (l.startsWith("https://") || l.startsWith("http://")) ? url.trim() : "#";
    }

    public String score(double v) { return String.format("%.1f", v); }
}
