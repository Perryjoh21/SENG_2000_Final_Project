/**
 * Represents an operational alert within the campus network.
 * Implements Comparable to allow natural ordering by severity (highest first).
 */
public class Alert implements Comparable<Alert> {
    private String message;
    private int severityScore; // 0 (Routine) to 100 (Critical)
    private long timestamp;    // Used to break ties for identical severities

    public Alert(String message, int severityScore) {
        this.message = message;
        this.severityScore = severityScore;
        this.timestamp = System.nanoTime();
    }

    public String getMessage() {
        return message;
    }

    public int getSeverityScore() {
        return severityScore;
    }

    @Override
    public int compareTo(Alert other) {
        // Higher severity comes first
        int severityComparison = Integer.compare(other.severityScore, this.severityScore);
        
        // If severities are identical, the older alert (smaller timestamp) comes first
        if (severityComparison == 0) {
            return Long.compare(this.timestamp, other.timestamp);
        }
        return severityComparison;
    }
}
