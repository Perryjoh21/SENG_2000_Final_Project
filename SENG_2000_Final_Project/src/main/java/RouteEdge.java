/**
 * Represents a directed, weighted transit route between two campus nodes.
 */
public class RouteEdge {
    private CampusNode source;
    private CampusNode destination;
    private int transitCost;
    private boolean isPassable;

    public RouteEdge(CampusNode source, CampusNode destination, int transitCost) {
        this.source = source;
        this.destination = destination;
        this.transitCost = transitCost;
        this.isPassable = true; // Route is open by default
    }

    public CampusNode getDestination() {
        return destination;
    }

    public int getTransitCost() {
        return transitCost;
    }

    public boolean isPassable() {
        return isPassable && destination.isActive();
    }

    public void setPassable(boolean passable) {
        isPassable = passable;
    }
}