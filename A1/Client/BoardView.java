import javax.swing.*;
import java.awt.*;
import java.util.*;

public class BoardView extends JPanel {

    private int boardW=200, boardH=100, noteW=20, noteH=10;
    private java.util.List<ClientNote> notes=new ArrayList<>();

    public BoardView(){ setPreferredSize(new Dimension(700,350)); }

    public void setDimensions(int w,int h,int nw,int nh){ boardW=w; boardH=h; noteW=nw; noteH=nh; repaint();}
    public void setNotes(java.util.List<ClientNote> notes){ this.notes=new ArrayList<>(notes); repaint();}

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        g.setColor(new Color(245,245,245));
        g.fillRect(0,0,getWidth(),getHeight());
        g.setColor(Color.DARK_GRAY);
        g.drawRect(5,5,getWidth()-10,getHeight()-10);

        double sx=(getWidth()-10.0)/boardW;
        double sy=(getHeight()-10.0)/boardH;

        for(ClientNote n:notes) drawNote(g,n,sx,sy);
    }

    private void drawNote(Graphics g, ClientNote n, double sx, double sy){
        int px=5+(int)(n.x*sx), py=5+(int)(n.y*sy);
        int pw=(int)(noteW*sx), ph=(int)(noteH*sy);

        g.setColor(colorMap(n.colour));
        g.fillRect(px,py,pw,ph);
        g.setColor(Color.BLACK); g.drawRect(px,py,pw,ph);

        if(n.pinned){ g.setColor(Color.RED); g.fillOval(px+pw-10,py+2,8,8); }
        String msg=n.message.length()>25?n.message.substring(0,25)+"...":n.message;
        g.setColor(Color.BLACK); g.drawString(msg,px+4,py+14);
    }

    private Color colorMap(String c){
        switch(c.toLowerCase()){
            case "red": return new Color(255,220,220);
            case "green": return new Color(220,255,220);
            case "yellow": return new Color(255,255,200);
            case "white": return Color.WHITE;
            case "blue": return new Color(200,220,255);
            case "pink": return new Color(255,200,230);
            case "orange": return new Color(255,220,180);
            case "purple": return new Color(230,200,255);
            case "cyan": return new Color(200,255,255);
            default: return new Color(230,230,230);
        }
    }
}
