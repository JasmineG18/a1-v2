import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;


public class BBoardClient extends JFrame {

    private BoardView boardView = new BoardView();
    private JTextArea console = new JTextArea(15, 40);
    private BoardConnection connection;

    private int boardW, boardH, noteW, noteH;

    public BBoardClient() {
        setTitle("Bulletin Board");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        console.setEditable(false);

        JPanel buttons = new JPanel();
        String[] labels = {"Connect","POST","GET","PIN","UNPIN","SHAKE","CLEAR"};
        for (String lbl : labels) {
            JButton btn = new JButton(lbl);
            btn.addActionListener(e -> handleCommand(lbl));
            buttons.add(btn);
        }

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, boardView, new JScrollPane(console));
        split.setResizeWeight(0.7);
        add(split, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void handleCommand(String cmd) {
        switch(cmd) {
            case "Connect": connect(); break;
            case "POST": post(); break;
            case "GET": sendCmd("GET"); break;
            case "PIN": pin(true); break;
            case "UNPIN": pin(false); break;
            case "SHAKE": sendCmd("SHAKE"); break;
            case "CLEAR": sendCmd("CLEAR"); break;
        }
    }

    private void connect() {
        try {
            String host = JOptionPane.showInputDialog(this,"Host","localhost");
            int port = Integer.parseInt(JOptionPane.showInputDialog(this,"Port","4554"));
            connection = new BoardConnection(host, port);

            String handshake = connection.handshake();
            console.append("Connected: " + handshake + "\n");
            parseHandshake(handshake);
            boardView.setDimensions(boardW, boardH, noteW, noteH);
            refresh();
        } catch(Exception e){ console.append("Connection failed: "+e.getMessage()+"\n"); }
    }

    private void post() {
        if (!isConnected()) { console.append("Not connected.\n"); return; }
        JTextField xF = new JTextField(); JTextField yF = new JTextField();
        JTextField cF = new JTextField(); JTextField mF = new JTextField();
        Object[] fields = {"x:",xF,"y:",yF,"colour:",cF,"message:",mF};
        if (JOptionPane.showConfirmDialog(this,fields,"POST",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION) return;
        sendCmd("POST "+xF.getText()+" "+yF.getText()+" "+cF.getText()+" "+mF.getText());
    }

    private void pin(boolean p) {
        if (!isConnected()) { console.append("Not connected.\n"); return; }
        JTextField xF = new JTextField(); JTextField yF = new JTextField();
        Object[] fields = {"x:",xF,"y:",yF};
        if (JOptionPane.showConfirmDialog(this,fields,p?"PIN":"UNPIN",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION) return;
        sendCmd((p?"PIN ":"UNPIN ")+xF.getText()+" "+yF.getText());
    }

    private void sendCmd(String cmd) {
        if (!isConnected()) { console.append("Not connected.\n"); return; }
        try {
            console.append(">> "+cmd+"\n");
            List<String> resp = connection.send(cmd);
            resp.forEach(s->console.append(s+"\n"));
            if (cmd.startsWith("POST")||cmd.startsWith("PIN")||cmd.startsWith("UNPIN")||cmd.equals("SHAKE")||cmd.equals("CLEAR")) refresh();
        } catch(Exception e){ console.append("Disconnected.\n"); }
    }

    private void refresh() {
        if (!isConnected()) return;
        try {
            List<String> lines = connection.send("GET");
            if (lines.size()==1 && (lines.get(0).startsWith("OK")||lines.get(0).startsWith("ERROR"))) {
                boardView.setNotes(new ArrayList<>()); return;
            }
            List<ClientNote> notes = new ArrayList<>();
            for(String l:lines) {
                ClientNote n = parseNoteLine(l); if(n!=null) notes.add(n);
            }
            boardView.setNotes(notes);
        } catch(Exception ignored){}
    }

    private ClientNote parseNoteLine(String line){
        try {
            String[] p=line.split(" ",5);
            return new ClientNote(
                    Integer.parseInt(p[0]), Integer.parseInt(p[1]),
                    p[2], p[3].equals("PINNED"), p[4]
            );
        } catch(Exception e){ return null; }
    }

    private void parseHandshake(String hs) {
        String[] p=hs.split("\\s+");
        boardW=Integer.parseInt(p[0]); boardH=Integer.parseInt(p[1]);
        noteW=Integer.parseInt(p[2]); noteH=Integer.parseInt(p[3]);
    }

    private boolean isConnected(){return connection!=null && connection.connected();}
    public static void main(String[] args){ SwingUtilities.invokeLater(BBoardClient::new);}
}
