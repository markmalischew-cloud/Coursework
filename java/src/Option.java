package game;

public record Option(String label, String tag, boolean enabled) { public Option(String label, String tag) { this(label, tag, true); } }
