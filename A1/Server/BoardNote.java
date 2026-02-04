import java.util.*;

public class BoardNote {

    private final int x, y, w, h;
    private final String color, content;
    private final List<Pin> pins = new ArrayList<>();

    public BoardNote(int x, int y, int w, int h, String color, String content) {
        this.x = x; this.y = y;
        this.w = w; this.h = h;
        this.color = color; this.content = content;
    }

    public boolean contains(int px, int py) { return px >= x && px < x + w && py >= y && py < y + h; }
    public boolean fullyOverlaps(BoardNote other) {
        return x == other.x && y == other.y && w == other.w && h == other.h;
    }

    public void addPin(int px, int py) { pins.add(new Pin(px, py)); }
    public boolean removePin(int px, int py) { return pins.removeIf(p -> p.x == px && p.y == py); }
    public boolean isPinned() { return !pins.isEmpty(); }

    @Override
    public String toString() {
        return x + " " + y + " " + color + " " + (isPinned() ? "PINNED" : "UNPINNED") + " " + content;
    }
}
