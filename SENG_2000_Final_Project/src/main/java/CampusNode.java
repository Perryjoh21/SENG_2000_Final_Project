/**
 * Represents a physical unit or location within the healthcare campus.
 */
public class CampusNode {
    private String id;
    private boolean isActive;

    public CampusNode(String id) {
        this.id = id;
        this.isActive = true; // Nodes are active by default
    }

    public String getId() {
        return id;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        CampusNode that = (CampusNode) obj;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}