import java.io.*;
import java.net.*;
import java.util.*;

public class BoardServer {

    public static void main(String[] args) throws IOException {
        if (args.length < 6) {
            System.err.println("Usage: java BoardServer <port> <boardW> <boardH> <noteW> <noteH> <colors...>");
            System.exit(1);
        }

        int port = Integer.parseInt(args[0]);
        int boardW = Integer.parseInt(args[1]);
        int boardH = Integer.parseInt(args[2]);
        int noteW  = Integer.parseInt(args[3]);
        int noteH  = Integer.parseInt(args[4]);

        Set<String> colors = new HashSet<>();
        for (int i = 5; i < args.length; i++) colors.add(args[i]);

        NoteBoard board = new NoteBoard(boardW, boardH, noteW, noteH, colors);

        ServerSocket server = new ServerSocket(port);
        System.out.println("Board server started on port " + port);

        while (true) {
            Socket client = server.accept();
            new Thread(new BoardClientHandler(client, board)).start();
        }
    }
}
