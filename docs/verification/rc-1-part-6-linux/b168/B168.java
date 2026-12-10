import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
public class B168 {
  static Window w; static Component child; static String kind;
  static void p(String why){
    long t=System.currentTimeMillis()%100000;
    Insets i=w instanceof Frame f? f.getInsets():((JFrame)w).getInsets();
    System.out.println(t+" "+why+" frame="+w.getBounds()+" ext="+(w instanceof Frame f2?f2.getExtendedState():0)+" insets="+i+" child="+child.getSize()+" @"+child.getLocation());
  }
  public static void main(String[] a) throws Exception {
    kind=a[0];
    ComponentAdapter ca=new ComponentAdapter(){
      public void componentResized(ComponentEvent e){p("RESIZED "+e.getComponent().getClass().getSimpleName());}
      public void componentMoved(ComponentEvent e){p("MOVED "+e.getComponent().getClass().getSimpleName());}};
    SwingUtilities.invokeAndWait(()->{
      if(kind.equals("frame")){ Frame f=new Frame("B168-awt"); Canvas c=new Canvas(); c.setBackground(Color.RED); f.add(c); w=f; child=c; f.setSize(1350,830);}
      else { JFrame f=new JFrame("B168-swing"); JPanel c=new JPanel(); c.setBackground(Color.BLUE); c.setPreferredSize(new Dimension(1350,830)); f.add(c); f.pack(); w=f; child=c;}
      w.addComponentListener(ca); child.addComponentListener(ca);
      w.addWindowStateListener(e->p("STATE "+e.getNewState()));
      w.setLocation(100,100); w.setVisible(true);
    });
    for(int n=0;n<40;n++){ Thread.sleep(1000); SwingUtilities.invokeLater(()->p("TICK")); }
    System.exit(0);
  }
}
