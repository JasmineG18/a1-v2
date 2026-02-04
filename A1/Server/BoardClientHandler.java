import java.io.*;
import java.net.*;
import java.util.*;

public class BoardClientHandler implements Runnable {

    private final Socket client;
    private final NoteBoard board;
    private final Map<String, Command> commands = new HashMap<>();

    public BoardClientHandler(Socket client, NoteBoard board) {
        this.client = client; this.board = board;
        commands.put("POST", board::postNote);
        commands.put("GET", c -> board.getNotes());
        commands.put("PIN", board::pinNote);
        commands.put("UNPIN", board::unpinNote);
        commands.put("SHAKE", c -> board.shakeBoard());
        commands.put("CLEAR", c -> board.clearBoard());
    }

    @Override
    public void run() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
             PrintWriter out = new PrintWriter(client.getOutputStream(), true)) {

            out.println(board.handshake());

            String line;
            while ((line = in.readLine()) != null) {
                String resp = handle(line.trim());
                out.println(resp);
                if (line.startsWith("DISCONNECT")) break;
            }
        } catch (IOException ignored) {}
    }

    private String handle(String cmd) {
        try {
            String key = cmd.split("\\s+")[0];
            Command action = commands.get(key);
            if (action == null) return BoardError.INVALID_FORMAT.msg("Unknown command");
            return action.run(cmd);
        } catch (BoardException e) { return e.getMessage(); }
    }

    @FunctionalInterface
    private interface Command { String run(String cmd) throws BoardException; }
}
