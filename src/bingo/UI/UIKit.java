/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bingo.UI;

/**
 *
 * @author Hp
 */

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public final class UIKit {
    
    private static final String HOVER_KEY = "ui.hover.adapter";
    
    private UIKit() {
        
    }
    
    private static class ToggleModo extends JToggleButton {
        private boolean Hover = false;
        
        public ToggleModo(String Texto, boolean Seleccionado) {
            super(Texto, Seleccionado);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setFont(TemasUI.H3.deriveFont(Font.BOLD, 14f));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMargin(new Insets(12, 18, 12, 18));
            
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    Hover = true;
                    repaint();
                }
                @Override
                public void mouseExited(java.awt.event.MouseEvent e) {
                    Hover = false;
                    repaint();
                }
            });
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            TemasUI.HabilitarAA(g2);

            int w = getWidth();
            int h = getHeight();
            int r = TemasUI.RADIO;

            //Paleta segun el estado
            Color bg;
            Color fg;
            Color border;
            
            if (!isEnabled()) {
                bg = TemasUI.OSCURA ? new Color(255,255,255,20) : new Color(0,0,0,10);
                fg = TemasUI.OSCURA ? TemasUI.TEXTO : TemasUI.TEXTO_INV;
                border = TemasUI.BORDES;
            } else if (isSelected()) {
                bg = TemasUI.PRIMARIO;
                fg = Color.WHITE;
                border = TemasUI.PRIMARIO_D;
            } else {
                bg = TemasUI.OSCURA ? new Color(255,255,255,18) : Color.WHITE;
                if (Hover) bg = TemasUI.OSCURA ? new Color(255,255,255,28) : new Color(247,247,247);
                fg = TemasUI.OSCURA ? TemasUI.TEXTO : TemasUI.TEXTO_INV;
                border = TemasUI.BORDES;
            }

            //Fondo + borde redondeado
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, w, h, r, r);
            g2.setColor(border);
            g2.drawRoundRect(0, 0, w - 1, h - 1, r, r);

            //Texto centrado
            g2.setColor(fg);
            var fm = g2.getFontMetrics();
            int tx = (w - fm.stringWidth(getText())) / 2;
            int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(getText(), tx, ty);
        }
    }
    
    public static class Flasher {
        private final int DurationMs;
        private final Color FlashBG;
        private final Color FlashBorder;
        private final boolean[][] Flashing = new boolean[5][5];
        
        public Flasher(int DurationMs, Color FlashBG, Color FlashBorder) {
            this.DurationMs = DurationMs;
            this.FlashBG = FlashBG;
            this.FlashBorder = FlashBorder;
        }
        
        public boolean isFlashing(int f, int c) {
            return Flashing[f][c];
        }
        
        public Color getFlashBG() {
            return FlashBG;
        }

        public Color getFlashBorder() {
            return FlashBorder;
        }
        
        public void Clear() {
            for (int f = 0; f < 5; f++) {
                for (int c = 0; c < 5; c++) {
                    Flashing[f][c] = false;
                }
            }
        }
        
        /*
            Enciende el flash en todas las celdascuto numero == numero
        */
        public void FlashNumber(int Numero, JButton[][] Botones, bingo.model.BingoCard Carton, Runnable repaint) {
            if (Carton == null || Botones == null) {
                return;
            }
            
            for (int f = 0; f < 5; f++) {
                for (int c = 0; c < 5; c++) {
                    if (f == 2 && c == 2) {
                        continue; //El centro libre
                    }
                    
                    if (Carton.getNumero(f, c) == Numero) {
                        Flashing[f][c] = true;
                        
                        final int rf = f;
                        final int rc = c;
                        
                        javax.swing.Timer t = new javax.swing.Timer(DurationMs, e -> {
                            Flashing[rf][rc] = false;
                            if (repaint != null) {
                                SwingUtilities.invokeLater(repaint);
                            }
                        });
                        
                        t.setRepeats(false);
                        t.start();
                    }
                }
            }
            
            if (repaint != null) {
                repaint.run();
            }
        }
    }
    
    //Panel con esquinas redondeadas
    public static class Carton extends JPanel {
        public Carton() {
            setOpaque(false);
            setBackground(TemasUI.CARTON_FONDO);
            setBorder(new EmptyBorder(14, 16, 16, 16));
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            TemasUI.HabilitarAA(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setColor(TemasUI.CARTON_FONDO);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), TemasUI.RADIO, TemasUI.RADIO);
            g2.setColor(TemasUI.BORDES);
            g2.drawRoundRect(0, 0, getWidth(), getHeight(), TemasUI.RADIO, TemasUI.RADIO);
            super.paintComponent(g);
        }
    }
    
    //Header con gradiente
    public static class Header extends JPanel {
        private final String Titulo;
        private final JComponent Derecha;
        
        public Header(String Titulo, JComponent Derecha) {
            this.Titulo = Titulo;
            this.Derecha = Derecha;
            setOpaque(false);
            setBorder(new EmptyBorder(16, 22, 16, 22));
            setLayout(new BorderLayout(10, 10));
            
            JLabel Lbl = new JLabel(Titulo); 
            Lbl.setFont(TemasUI.H1);
            Lbl.setForeground(Color.WHITE);
            add(Lbl, BorderLayout.WEST);
            
            if (Derecha != null) {
                add(Derecha, BorderLayout.EAST);
            }
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            TemasUI.HabilitarAA(g);
            Graphics2D g2 = (Graphics2D) g;
            GradientPaint gp = new GradientPaint(0, 0, TemasUI.PRIMARIO, getWidth(), getHeight(), TemasUI.SECUNDARIO);
            g2.setPaint(gp);
            g2.fillRect(0, 0, getWidth(), getHeight());
            super.paintComponent(g);
        }
    }
    
    //Titulo de seccion
    public static JLabel SeccionTitulo(String Texto) {
        JLabel texto = new JLabel(Texto);
        texto.setFont(TemasUI.H2);
        texto.setForeground(TemasUI.OSCURA ? TemasUI.TEXTO : new Color(0x22, 0x22, 0x22));
        
        return texto;
    }
    
    public static JLabel Chip(String Texto, Color BG, Color FG) {
        JLabel texto = new JLabel(Texto, SwingConstants.CENTER);
        texto.setOpaque(true);
        texto.setBackground(BG);
        texto.setForeground(FG);
        texto.setFont(TemasUI.H3);
        texto.setBorder(new EmptyBorder(6, 12, 6, 12));
        
        return texto;
    }
    
    public static JPanel BingoHeader(Font font) {
        JPanel row = new JPanel(new GridLayout(1, 5, 6, 0));
        row.setOpaque(false);
        
        String[] L = {"B", "I", "N", "G", "O"};
        Color[] C = {
            new Color(0x42A5F5), //B
            new Color(0x5C6BC0), //I
            new Color(0x66BB6A), //N
            new Color(0x26A69A), //G
            new Color(0xFB8C00), //O
        };
        
        for (int i = 0; i < 5; i++) {
            JPanel p = new JPanel(new BorderLayout());
            p.setOpaque(true);
            p.setBackground(C[i]);
            
            JLabel Lbl = new JLabel(L[i], SwingConstants.CENTER);
            Lbl.setForeground(Color.WHITE);
            Lbl.setFont(font != null ? font : new Font("SansSerif", Font.BOLD, 20));
            Lbl.setBorder(new EmptyBorder(8, 0, 8, 0));
            
            p.add(Lbl, BorderLayout.CENTER);
            row.add(p);
        }
        
        return row;
    }
    
    public static class GradientButton extends JButton {
        private Color Base;
        private Color Hover;
        private Color Pressed;
        private Color Border;
        private Color FG;
        private int Radius = 12;
        private boolean Outline;

        public GradientButton(String text, Color Base, Color Hover, Color Pressed, Color Border, Color FG, boolean Outline) {
            super(text);
            this.Base = Base;
            this.Hover = Hover;
            this.Pressed = Pressed;
            this.Border = Border;
            this.FG = FG;
            this.Outline = Outline;
            
            setOpaque(false);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorder(new EmptyBorder(10, 18, 10, 18));
            setFont(TemasUI.H3.deriveFont(Font.BOLD, 16f));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setForeground(FG);
            
            //Rollover
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    repaint();
                }
                @Override
                public void mouseExited(MouseEvent e) {
                    repaint();
                }
                @Override
                public void mousePressed(MouseEvent e) {
                    repaint();
                }
                @Override
                public void mouseReleased(MouseEvent e) {
                    repaint();
                }
            });
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            TemasUI.HabilitarAA(g);
            Graphics2D g2d = (Graphics2D) g.create();
            
            boolean Dis = !isEnabled();
            boolean Roll = getModel().isRollover();
            boolean Press = getModel().isArmed() && getModel().isPressed();
            
            int w = getWidth();
            int h = getHeight();
            
            int x = 0;
            int y = 0;
            int r = Radius;
            
            //Sombrita tuani
            g2d.setColor(new Color(0, 0, 0, 28));
            g2d.fillRoundRect(x, y + 2, w, h - 2, r, r);
            
            //Colores
            Color Top;
            Color Bottom;
            Color Brd;
            
            if (Outline) {
                Color BG = Color.WHITE;
                
                if (Dis) {
                    BG = new Color(245, 246, 247);
                } else if (Press) {
                    BG = new Color(245, 246, 248);
                } else if (Roll) {
                    BG = new Color(251, 252, 253);
                }
                
                Top = Bottom = BG;
                Brd = Dis ? new Color(220, 224, 228) : Border;
            } else {
                Color b = Dis ? Desaturate(Base, 0.35f) : (Press ? Pressed : Roll ? Hover : Base); 
                Top = Lighten(b, 0.06f);
                Bottom = Darken(b, 0.06f);
                Brd = Darken(b, 0.18f);
            }
            
            //Fondo
            g2d.setPaint(new GradientPaint(0, 0, Top, 0, h, Bottom));
            g2d.fillRoundRect(x, y, w, h - 2, r, r);
            
            //Borde
            g2d.setColor(Brd);
            g2d.setStroke(new BasicStroke(1.2f));
            g2d.drawRoundRect(x, y, w - 1, h - 3, r, r);
            
            //Focus ring
            if (isFocusOwner() && isEnabled()) {
                g2d.setColor(new Color(255, 255, 255, 150));
                g2d.setStroke(new BasicStroke(2f));
                g2d.drawRoundRect(x + 2, y + 2, w - 5, h - 7, r - 3, r - 3);
            }
            
            g2d.dispose();
            super.paintComponent(g);
        }
    }
    
    //Helpers de color
    private static Color Lighten(Color c, float f) {
        int r = Math.min(255, Math.round(c.getRed() + (255 - c.getRed()) * f));
        int g = Math.min(255, Math.round(c.getGreen() + (255 - c.getGreen()) * f));
        int b = Math.min(255, Math.round(c.getBlue() + (255 - c.getBlue()) * f));
        
        return new Color(r, g, b, c.getAlpha());
    }
    private static Color Darken(Color c, float f) {
        int r = Math.max(0, Math.round(c.getRed() * (1 - f)));
        int g = Math.max(0, Math.round(c.getGreen()* (1 - f)));
        int b = Math.max(0, Math.round(c.getBlue()* (1 - f)));
        
        return new Color(r, g, b, c.getAlpha());
    }
    private static Color Desaturate(Color c, float amt) {
        float[] Hsb = Color.RGBtoHSB(c.getRed(), c.getGreen(), c.getBlue(), null);
        Hsb[1] = Math.max(0f, Hsb[1] - amt);
        
        return Color.getHSBColor(Hsb[0], Hsb[1], Hsb[2]);
    }
    
    //Otras cosas utiles
    private static JButton MakeLleno(String texto, Color base) {
        return new GradientButton(texto, base, Lighten(base, 0.05f), Darken(base, 0.05f), Darken(base, 0.20f), Color.WHITE, false);
    }
    private static JButton MakeOutline(String texto, Color color) {
        return new GradientButton(texto, Color.WHITE, Color.WHITE, Color.WHITE, color, color, true);
    }
    private static void setHover(AbstractButton b, MouseAdapter adapter) {
        Object viejo = b.getClientProperty(HOVER_KEY);
        
        if (viejo instanceof MouseAdapter) {
            b.removeMouseListener((MouseAdapter) viejo);
        }
        b.putClientProperty(HOVER_KEY, adapter);
        if (adapter != null) {
            b.addMouseListener(adapter);
        }
    }
    
    /*
        BOTONES
    */
    public static JButton Primario(String Texto) {
        return MakeLleno(Texto, TemasUI.PRIMARIO);
    }
    
    public static JButton Peligro(String Texto) {
        return MakeLleno(Texto, TemasUI.PELIGRO);
    }
    
    public static JButton Neutral(String Texto){
        JButton b = MakeOutline(Texto, new Color(0x3A3F45));
        //Por defecto tendra un borde gris del tema
        ((GradientButton)b).Border = TemasUI.BORDES;
        ((GradientButton)b).FG = new Color(0x222222); 
        
        return b;
    }
    
    public static JButton Plano(String Texto) {
        return Neutral(Texto);
    }
    
    public static void BotonBase(AbstractButton b) {
        for (var ml : b.getMouseListeners()) {
            b.removeMouseListener(ml);
        }
        
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setFont(TemasUI.H3.deriveFont(Font.BOLD, 16f));
        b.setOpaque(true);
        b.setBorder(new EmptyBorder(10, 18, 10, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }
    
    //Toggle para los modos
    public static void EstilizarToggleModo(JToggleButton b) {
        b.repaint();
    }
    
    public static JToggleButton ModoToggle(String Texto, boolean Seleccionado, javax.swing.event.ChangeListener RepaintListener) {
        ToggleModo t = new ToggleModo(Texto, Seleccionado);
        
        if (RepaintListener != null) {
            t.addChangeListener(RepaintListener);
        }
        
        return t;
    }
    
    /*
        ESTILOS BASE
    */
    
    public static void EstilizarPrimario(JButton b) {
        CopiarEstilo(b, Primario(b.getText()));
    }
    
    public static void EstilizarPeligro(JButton b) {
        CopiarEstilo(b, Peligro(b.getText()));
    }
    
    public static void EstilizarNeutral(JButton b) {
        if (b == null) {
            return;
        }
        
        if (TemasUI.OSCURA) {
            b.setBackground(new Color(0x252A33));
            b.setForeground(TemasUI.TEXTO);
            b.setBorder(BorderFactory.createLineBorder(TemasUI.BORDES));
            b.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    b.setBackground(new Color(0x2E3540));
                }
                @Override
                public void mouseExited(MouseEvent e) {
                    b.setBackground(new Color(0x252A33));
                }
            });
        } else {
            b.setBackground(Color.WHITE);
            b.setForeground(new Color(0x222222));
            b.setBorder(BorderFactory.createLineBorder(TemasUI.BORDES));
            b.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    b.setBackground(new Color(0xF7F7F7));
                }
                @Override
                public void mouseExited(MouseEvent e) {
                    b.setBackground(Color.WHITE);
                }
            });
        }
    }
    
    private static void CopiarEstilo(JButton Destino, JButton Estilizado) {
        //Se copian propiedades claves del boton estilizado
        Destino.setContentAreaFilled(false);
        Destino.setOpaque(false);
        Destino.setFocusPainted(false);
        Destino.setBorder(Estilizado.getBorder());
        Destino.setFont(Estilizado.getFont());
        Destino.setCursor(Estilizado.getCursor());
        Destino.setForeground(Estilizado.getForeground());
        
        //Transferir el painter via UI delegando la pintura al Estilizado
        Destino.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                //Pintamos como el Estilizado
                Estilizado.setSize(c.getSize());
                Estilizado.getModel().setArmed(((AbstractButton)c).getModel().isArmed());
                Estilizado.getModel().setPressed(((AbstractButton)c).getModel().isPressed());
                Estilizado.getModel().setRollover(((AbstractButton)c).getModel().isRollover());
                Estilizado.setEnabled(c.isEnabled());
                Estilizado.setText(((AbstractButton)c).getText());
                Estilizado.paint(g);
            }
        });
        
        //Evento Hover para repintar
        Destino.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                Destino.repaint();
            }
            @Override
            public void mouseExited(MouseEvent e) {
                Destino.repaint();
            }
            @Override
            public void mousePressed(MouseEvent e) {
                Destino.repaint();
            }
            @Override
            public void mouseReleased(MouseEvent e) {
                Destino.repaint();
            }
        });
    }
    
    //TOGGLES
    public static void MarcarToggleActivo(JButton b) {
        EstilizarPrimario(b);
    }
    public static void MarcarToggleInactivo(JButton b) {
        EstilizarNeutral(b);
    }
    
    //ScrollPane sin el borde feo
    public static JScrollPane ScrollMasiso(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(TemasUI.CARTON_FONDO);
        
        return sp;
    }
    
    public static void EstilizarTextoEnCard(JComponent c) {
        if (c instanceof JLabel l) {
            l.setForeground(TemasUI.OSCURA ? TemasUI.TEXTO_INV : TemasUI.TEXTO);
        } else if (c instanceof JTextArea ta) {
            ta.setForeground(TemasUI.OSCURA ? TemasUI.TEXTO_INV : TemasUI.TEXTO);
        }
    }
}
