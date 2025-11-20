/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bingo.UI;

/**
 *
 * @author Hp
 */

import java.awt.*;
import javax.swing.*;

public class PelotaPanel extends JPanel {
    private String Letra = "-";
    private String Numero = "--";
    
    public PelotaPanel() {
        setPreferredSize(new Dimension(120, 120));
        setOpaque(false);
    }
    
    public void setPelota(int n) {
        if (n >= 1 && n <= 75) {
            if (n <= 15) {
                Letra = "B";
            } else if (n <= 30) {
                Letra = "I";
            } else if (n <= 45) {
                Letra = "N";
            } else if (n <= 60) {
                Letra = "G";
            } else {
                Letra = "O";
            }
            Numero = String.valueOf(n);
        } else {
            Letra = "-";
            Numero = "--";
        }
        repaint();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        int w = getWidth();
        int h = getHeight();
        int d = Math.min(w, h) - 6;
        int x = (w - d) / 2;
        int y = (h - d) / 2;
        
        
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        
        //Sombra
        g2d.setColor(new Color(0, 0, 0, 35));
        g2d.fillOval(x + 4, y + 6, d, d);
        
        
        //Gradiente
        GradientPaint grad = new GradientPaint(x, y, new Color(0x42, 0xA5, 0xF5), x, y + y, new Color(0x1E, 0x88, 0xE5));
        g2d.setPaint(grad);
        g2d.fillOval(x, y, d, d);
        
        
        //Borde
        g2d.setColor(new Color(255, 255, 255, 190));
        g2d.setStroke(new BasicStroke(3f));
        g2d.drawOval(x, y, d, d);
        
        
        //Letra
        g2d.setColor(Color.WHITE);
        g2d.setFont(getFont().deriveFont(Font.BOLD, d * 0.28f));
        var fm = g2d.getFontMetrics();
        int xx = x + (d - fm.stringWidth(Letra)) / 2;
        int yy = y + (int)(d * 0.42);
        g2d.drawString(Letra, xx, yy);
        
        
        //Numero
        g2d.setFont(getFont().deriveFont(Font.BOLD, d * 0.38f));
        fm = g2d.getFontMetrics();
        int xxx = x + (d - fm.stringWidth(Numero)) / 2;
        int yyy = y + (int)(d * 0.78);
        g2d.drawString(Numero, xxx, yyy);
    }
}
