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

public final class TemasUI {
    private TemasUI() {
        
    }
    
    public static boolean OSCURA = true;
    
    //Colores Base
    public static Color FONDO;
    public static Color CARTON_FONDO;
    public static Color TEXTO;
    public static Color TEXTO_INV;
    public static Color BORDES;
    
    public static Color PRIMARIO;
    public static Color PRIMARIO_D;
    public static Color SECUNDARIO;
    public static Color PELIGRO;
    
    //Carton
    public static Color CELDA_MARCADO;
    public static Color CELDA_BORDE;
    public static Color CELDA_BORDE_HL;
    
    //Tipografias
    public static final Font H1 = new Font("Arial", Font.BOLD, 22);
    public static final Font H2 = new Font("Arial", Font.BOLD, 16);
    public static final Font H3 = new Font("Arial", Font.BOLD, 13);
    public static final Font MONO = new Font("Monospaced", Font.PLAIN, 12);
    
    
    //Radios y sombras
    public static final int RADIO = 16;
    
    static {
        AplicarPaleta(OSCURA);
    }
    
    public static void AplicarPaleta(boolean Oscura) {
        OSCURA = Oscura;
        
        if (Oscura) {
            //Oscuro
            FONDO = new Color(0x111318);
            CARTON_FONDO = new Color(0x1B1E24);
            BORDES = new Color(0x2A2F36);
            TEXTO = new Color(0xE6E8EE);
            TEXTO_INV = new Color(0x222222);
            
            PRIMARIO = new Color(0x1E88E5);
            PRIMARIO_D = new Color(0x1565C0);
            SECUNDARIO = new Color(0x3949AB);
            PELIGRO = new Color(0xE53935);
            
            CELDA_BORDE = new Color(0x2A2F36);
            CELDA_MARCADO = new Color(0x2F855A); 
            CELDA_BORDE_HL = new Color(0x43A047);
        } else {
            //Claro
            FONDO = new Color(0xF5F7FA);
            CARTON_FONDO = Color.WHITE;
            BORDES = new Color(0xE6E8EC);
            TEXTO = new Color(0x222222);
            TEXTO_INV = TEXTO;
            
            PRIMARIO = new Color(0x2196F3);
            PRIMARIO_D = new Color(0x1976D2);
            SECUNDARIO = new Color(0x5C6BC0);
            PELIGRO = new Color(0xF44336);
            
            CELDA_BORDE = new Color(0xE0E0E0);
            CELDA_MARCADO = new Color(0xFFECB3);
            CELDA_BORDE_HL = new Color(0xFFC107);
        }
    }
    
    //Utilidad
    public static void HabilitarAA(Graphics g) {
        if (g instanceof Graphics2D g2d) {
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        }
    }
}
