package com.group12.artisticfilters;
import javax.swing.*; import java.awt.*;
public class HistogramPanel extends JPanel {
    private final int[] hist; public HistogramPanel(int[] hist){this.hist=hist; setPreferredSize(new Dimension(620,360));}
    @Override protected void paintComponent(Graphics g){ super.paintComponent(g); int w=getWidth()-60,h=getHeight()-60,x0=40,y0=getHeight()-35; int max=1; for(int v:hist) max=Math.max(max,v);
        g.drawString("Grayscale Histogram", 230, 20); g.drawLine(x0,y0,x0+w,y0); g.drawLine(x0,y0,x0,y0-h);
        for(int i=0;i<256;i++){ int bar=(int)(hist[i]*(h-10)/(double)max); int x=x0+(int)(i*w/256.0); g.drawLine(x,y0,x,y0-bar); }
        g.drawString("0",x0,y0+18); g.drawString("255",x0+w-20,y0+18); g.drawString("Intensity",x0+w/2-25,y0+30); }
}
