import java.io.*;
import java.net.*;
import java.util.*;

public class BoardConnection {
    private Socket sock; private BufferedReader in; private PrintWriter out;

    public BoardConnection(String host,int port) throws IOException {
        sock=new Socket(host,port);
        in=new BufferedReader(new InputStreamReader(sock.getInputStream(),"UTF-8"));
        out=new PrintWriter(new OutputStreamWriter(sock.getOutputStream(),"UTF-8"),true);
    }

    public List<String> send(String cmd) throws IOException {
        out.println(cmd);
        return readBlock();
    }

    public String handshake() throws IOException { return in.readLine(); }

    private List<String> readBlock() throws IOException {
        List<String> lines=new ArrayList<>();
        String first=in.readLine();
        if(first==null) throw new IOException("Socket closed");
        lines.add(first);
        if(first.startsWith("OK")||first.startsWith("ERROR")) return lines;

        int old=sock.getSoTimeout();
        sock.setSoTimeout(80);
        while(true){
            try{
                String nxt=in.readLine();
                if(nxt==null||nxt.trim().isEmpty()||nxt.startsWith("OK")||nxt.startsWith("ERROR")) break;
                lines.add(nxt);
            } catch(SocketTimeoutException e){ break; }
        }
        sock.setSoTimeout(old); return lines;
    }

    public boolean connected(){ return sock!=null && sock.isConnected() && !sock.isClosed(); }
}
