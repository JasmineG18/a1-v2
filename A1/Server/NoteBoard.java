import java.util.*;

public class NoteBoard {

    private final int width, height, noteW, noteH;
    private final Set<String> colors;
    private final List<BoardNote> notes = new ArrayList<>();

    public NoteBoard(int w, int h, int nw, int nh, Set<String> colors) {
        this.width = w; this.height = h;
        this.noteW = nw; this.noteH = nh;
        this.colors = colors;
    }

    public synchronized String handshake() {
        return width + " " + height + " " + noteW + " " + noteH + " " + String.join(" ", colors);
    }

    public synchronized String postNote(String command) throws BoardException {
        String[] parts = command.split(" ", 5);
        if (parts.length < 5) throw BoardError.INVALID_FORMAT.ex();

        int x = Integer.parseInt(parts[1]);
        int y = Integer.parseInt(parts[2]);
        String color = parts[3];
        String msg = parts[4];

        if (!colors.contains(color)) throw BoardError.COLOR_NOT_ALLOWED.ex();
        if (x < 0 || y < 0 || x + noteW > width || y + noteH > height)
            throw BoardError.OUT_OF_BOUNDS.ex();

        BoardNote candidate = new BoardNote(x, y, noteW, noteH, color, msg);

        boolean overlap = notes.stream().anyMatch(n -> n.fullyOverlaps(candidate));
        if (overlap) throw BoardError.COMPLETE_OVERLAP.ex();

        notes.add(candidate);
        return "OK POSTED";
    }

    public synchronized String pinNote(String command) throws BoardException {
        String[] p = command.split(" ");
        if (p.length != 3) throw BoardError.INVALID_FORMAT.ex();

        int x = Integer.parseInt(p[1]);
        int y = Integer.parseInt(p[2]);
        boolean found = false;

        for (BoardNote n : notes) {
            if (n.contains(x, y)) { n.addPin(x, y); found = true; }
        }

        if (!found) throw BoardError.NO_NOTE_AT_POS.ex();
        return "OK PINNED";
    }

    public synchronized String unpinNote(String command) throws BoardException {
        String[] p = command.split(" ");
        if (p.length != 3) throw BoardError.INVALID_FORMAT.ex();

        int x = Integer.parseInt(p[1]);
        int y = Integer.parseInt(p[2]);
        boolean removed = notes.stream().anyMatch(n -> n.removePin(x, y));

        if (!removed) throw BoardError.PIN_NOT_FOUND.ex();
        return "OK UNPINNED";
    }

    public synchronized String shakeBoard() {
        notes.removeIf(n -> !n.isPinned());
        return "OK SHAKEN";
    }

    public synchronized String clearBoard() {
        notes.clear();
        return "OK CLEARED";
    }

    public synchronized String getNotes() {
        StringBuilder sb = new StringBuilder();
        for (BoardNote n : notes) sb.append(n).append("\n");
        return sb.length() == 0 ? "OK No notes" : sb.toString().trim();
    }
}
