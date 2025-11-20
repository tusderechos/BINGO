/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bingo.UI;

/**
 *
 * @author Hp
 */

import bingo.model.*;
import bingo.net.*;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.border.EmptyBorder;

public class VentanaHost extends JFrame {
    //Red / estado logico
    private final ManejoNetwork manejoNetwork;
    private GameMode ModoActual;
    private final List<Jugador> Jugadores;
    private boolean JuegoEmpezado;
    
    //Componentes visuales
    private JLabel LblPelotaActual;
    private JLabel LblContadorPelotas;
    private JLabel ChipModo;
    private JTextArea AreaLog;
    private JTextArea AreaHistoria;
    private JButton BtnMostrarPelota;
    private JButton BtnEmpezarJuego;
    private JToggleButton BtnModoLinea;
    private JToggleButton BtnModoFull;
    private ButtonGroup GrupoModo;
    private JList<String> ListJugadores;
    private DefaultListModel<String> ListModelJugadores;
    private PelotaPanel Pelota;
    
    public VentanaHost(ManejoNetwork manejoNetwork) {
        this.manejoNetwork = manejoNetwork;
        this.ModoActual = GameMode.LINE;
        this.Jugadores = new ArrayList<>();
        this.JuegoEmpezado = false;
        
        SetupUI();
    }
    
    private void SetupUI() {
        setTitle("BINGO HOST - Sala de Juego");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(TemasUI.FONDO); //hice cambio aqui
        
        
        add(CrearHeader(), BorderLayout.NORTH);
        
        
        JSplitPane Split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, CrearColumnaIzquierda(), CrearColumnaDerecha());
        Split.setDividerLocation(560);
        Split.setBorder(BorderFactory.createEmptyBorder());
        add(Split, BorderLayout.CENTER);
        
        
        pack();
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }
    
    private JComponent CrearHeader() {
        ChipModo = UIKit.Chip((ModoActual == GameMode.LINE) ? "LINEA" : "FULL HOUSE", new Color(255, 255, 255, 60), Color.WHITE);
        
        
        JPanel Derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        Derecha.setOpaque(false);
        Derecha.add(ChipModo);
        
        return new UIKit.Header("BINGO 75", Derecha);
    }
    
    private JComponent CrearColumnaIzquierda() {
        JPanel col = new JPanel(new BorderLayout(16, 16));
        col.setOpaque(false);
        col.setBorder(new EmptyBorder(16, 16, 16, 8));
        
        
        //Carton: control del juego
        JPanel Tarjeta = new UIKit.Carton();
        Tarjeta.setLayout(new BorderLayout(12, 12));
        Tarjeta.add(PanelInfoActual(), BorderLayout.NORTH);
        Tarjeta.add(PanelBotones(), BorderLayout.CENTER);
        Tarjeta.add(PanelHistorial(), BorderLayout.SOUTH);
        
        
        col.add(Tarjeta, BorderLayout.CENTER);
        
        return col;
    }
    
    private JComponent CrearColumnaDerecha() {
        JPanel col = new JPanel(new GridLayout(2, 1, 0, 16));
        col.setOpaque(false);
        col.setBorder(new EmptyBorder(16, 8, 16, 16));
        
        //Jugadores
        JPanel TarjetaJugadores = new UIKit.Carton();
        TarjetaJugadores.setLayout(new BorderLayout(8, 8));
        TarjetaJugadores.add(UIKit.SeccionTitulo("Jugadores Conectados"), BorderLayout.NORTH);
        
        
        ListModelJugadores = new DefaultListModel<>();
        ListJugadores = new JList<>(ListModelJugadores);
        ListJugadores.setFont(new Font("Arial", Font.PLAIN, 14));
        
        
        TarjetaJugadores.add(UIKit.ScrollMasiso(ListJugadores), BorderLayout.CENTER);
        
        
        //Log
        JPanel TarjetaLog = new UIKit.Carton();
        TarjetaLog.setLayout(new BorderLayout(8, 8));
        TarjetaLog.add(UIKit.SeccionTitulo("Log de Eventos"), BorderLayout.NORTH);
        
        
        AreaLog = new JTextArea(16, 30);
        AreaLog.setEditable(false);
        AreaLog.setFont(new Font("Monospaced", Font.PLAIN, 12));
        TarjetaLog.add(UIKit.ScrollMasiso(AreaLog), BorderLayout.CENTER);
        
        
        col.add(TarjetaJugadores);
        col.add(TarjetaLog);
        
        return col;
    }
    
    private JPanel PanelInfoActual() {
        JPanel p = new JPanel(new BorderLayout(12, 12));
        p.setOpaque(false);
        
        
        //Pelota
        Pelota = new PelotaPanel();
        p.add(Pelota, BorderLayout.WEST);
        
        
        //Texto a la derecha
        JPanel Info = new JPanel();
        Info.setOpaque(false);
        Info.setLayout(new BoxLayout(Info, BoxLayout.Y_AXIS));
        
        
        LblPelotaActual = new JLabel("Ultima Pelota: ---");
        LblPelotaActual.setForeground(TemasUI.OSCURA ? TemasUI.TEXTO : TemasUI.TEXTO_INV);
        LblPelotaActual.setFont(LblPelotaActual.getFont().deriveFont(Font.BOLD, 20f));
        
        
        LblContadorPelotas = new JLabel("Pelotas Restantes: 75");
        LblContadorPelotas.setForeground(TemasUI.OSCURA ? TemasUI.TEXTO : TemasUI.TEXTO_INV);
        LblContadorPelotas.setFont(LblContadorPelotas.getFont().deriveFont(Font.BOLD, 16f)); //CAMBIO AQUI
        
        
        Info.add(LblPelotaActual);
        Info.add(Box.createVerticalStrut(8));
        Info.add(LblContadorPelotas);
        
        
        p.add(Info, BorderLayout.CENTER);
        
        return p;
    }
    
    private JPanel PanelBotones() {
        JPanel Grid = new JPanel(new GridLayout(2, 3, 12, 12));
        Grid.setOpaque(false);
        
        
        BtnEmpezarJuego = UIKit.Primario("Iniciar Juego");
        BtnEmpezarJuego.setToolTipText("Comienza el juego");
        
        BtnMostrarPelota = UIKit.Neutral("Sacar Pelota");
        BtnMostrarPelota.setToolTipText("Saca la siguiente pelota");
        
        JButton BtnResetear = UIKit.Peligro("Resetear Juego");
        BtnResetear.setToolTipText("Reinicia el juego");
        
        
        BtnMostrarPelota.setEnabled(false);
        
        
        GrupoModo = new ButtonGroup();
        
        
        BtnModoLinea = UIKit.ModoToggle("Modo Linea", ModoActual == GameMode.LINE, null);
        BtnModoFull = UIKit.ModoToggle("Modo Full House", ModoActual == GameMode.FULL_HOUSE, null);
        
        
        GrupoModo.add(BtnModoLinea);
        GrupoModo.add(BtnModoFull);
        
        
        Grid.add(BtnEmpezarJuego);
        Grid.add(BtnMostrarPelota);
        Grid.add(new JLabel()); //Hueco
        Grid.add(BtnModoLinea);
        Grid.add(BtnModoFull);
        Grid.add(BtnResetear);
        
        
        //Listeners
        BtnEmpezarJuego.addActionListener(e -> EmpezarJuego());
        BtnMostrarPelota.addActionListener(e -> MostrarPelota());
        BtnResetear.addActionListener(e -> ReiniciarJuego());
        
        
        java.awt.event.ItemListener ToggleManejo = ev -> {
            UIKit.EstilizarToggleModo(BtnModoLinea);
            UIKit.EstilizarToggleModo(BtnModoFull);
            
            //Cambia modo solo si se esta seleccionando uno
            if (ev.getStateChange() == java.awt.event.ItemEvent.SELECTED) {
                if (ev.getSource() == BtnModoLinea) {
                    setModoJuego(GameMode.LINE);
                } else if (ev.getSource() == BtnModoFull) {
                    setModoJuego(GameMode.FULL_HOUSE);
                }
            }
        };
        
        BtnModoLinea.addItemListener(ToggleManejo);
        BtnModoFull.addItemListener(ToggleManejo);
        
        MarcarModoActivo();
        return Grid;
    }
    
    private JPanel PanelHistorial() {
        JPanel Tarjeta = new UIKit.Carton();
        Tarjeta.setLayout(new BorderLayout(8, 8));
        Tarjeta.add(UIKit.SeccionTitulo("Historial de Pelotas"), BorderLayout.NORTH);
        
        
        AreaHistoria = new JTextArea(8, 30);
        AreaHistoria.setEditable(false);
        AreaHistoria.setFont(new Font("Monospaced", Font.PLAIN, 12));
        
        
        Tarjeta.add(UIKit.ScrollMasiso(AreaHistoria), BorderLayout.CENTER);
        
        return Tarjeta;
    }
    
    /*
        ---- Botones / Logica visible ----
    */
    
    private void EmpezarJuego() {
        if (!JuegoEmpezado) {
            manejoNetwork.EmpezarJuego();
            JuegoEmpezado = true;
            setBtnMostrarPelotaEnabled(true);
            BtnEmpezarJuego.setText("Juego Iniciado");
            BtnEmpezarJuego.setEnabled(false);
            BtnModoLinea.setEnabled(false); //POSIBLE BORRAR ESTO
            BtnModoFull.setEnabled(false);
            
            LogEvent("juego Iniciado - Modo: " + ModoActual.getDisplayName());
        }
    }
    
    private void MostrarPelota() {
        int Numero = manejoNetwork.SacarPelota();
        
        if (Numero != -1) {
            String PelotaConLetra = GenerarLetra(Numero) + " - " + Numero;
            LblPelotaActual.setText("Ultima Pelota: " + PelotaConLetra);
            
            try {
                LblContadorPelotas.setText("Pelotas Restantes: " + manejoNetwork.server.getPelotasRestantes());
            } catch (Exception e) {
                //Por si el servidor no es accesible, se mantiene compatibilidad con la clase actual
            }
            
            if (Pelota != null) {
                Pelota.setPelota(Numero);
            }
            
            ActualizarHistorial();
            LogEvent("Pelota Sacada: " + PelotaConLetra);
            
            setBtnMostrarPelotaEnabled(false);
            new javax.swing.Timer(300, ev -> setBtnMostrarPelotaEnabled(true)) {{
               setRepeats(false);
               start();
            }};
        } else {
            setBtnMostrarPelotaEnabled(false);
            LogEvent("No hay mas bolas en el bombo");
        }
    }
    
    private void setModoJuego(GameMode Modo) {
        if (!JuegoEmpezado) {
            this.ModoActual = Modo;
            manejoNetwork.ConfigurarModoJuego(Modo == GameMode.LINE ? Protocolo.RECLAMAR_LINEA : Protocolo.RECLAMAR_FULL_HOUSE);
            
            if (ChipModo != null) {
                ChipModo.setText(Modo == GameMode.LINE ? "LINEA" : "FULL HOUSE");
            }
            
            MarcarModoActivo();
            LogEvent("Modo cambiado a: " + Modo.getDisplayName());
        } else {
            LogEvent("No se puede cambiar el modo durante el juego");
        }
    }
    
    public void ReiniciarJuego() {
        manejoNetwork.ReiniciarJuego();
        JuegoEmpezado = false;
        BtnEmpezarJuego.setText("Iniciar Juego");
        BtnEmpezarJuego.setEnabled(true);
        setBtnMostrarPelotaEnabled(false);
        AreaHistoria.setText("");
        LblPelotaActual.setText("Ultima Pelota: ---");
        LblContadorPelotas.setText("Pelotas Restantes: 75");
        BtnModoLinea.setEnabled(true);
        BtnModoFull.setEnabled(true);
        MarcarModoActivo();
        
        if (ChipModo != null) {
            ChipModo.setText(ModoActual == GameMode.LINE ? "LINEA" : "FULL HOUSE");
        }
        
        if (Pelota != null) {
            Pelota.setPelota(-1);
        }
        
        LogEvent("Juego reiniciado");
    }
    
    private void ActualizarHistorial() {
        StringBuilder sb = new StringBuilder();
        
        try {
            int[] Historial = manejoNetwork.server.getHistorialNumeros();
            for (int i = 0; i < Historial.length; i++) {
                int Numero = Historial[i];

                sb.append(String.format("%-6s", GenerarLetra(Numero) + " - " + Numero));
                if ((i + 1) % 8 == 0) {
                    sb.append("\n");
                }
            }
        } catch (Exception e) {
            //Por si el server no es accesible directamente
        }
        
        AreaHistoria.setText(sb.toString());
    }
    
    public String GenerarLetra(int Numero) {
        if (Numero <= 15) {
            return "B";
        }
        if (Numero <= 30) {
            return "I";
        }
        if (Numero <= 45) {
            return "N";
        }
        if (Numero <= 60) {
            return "G";
        }
        if (Numero <= 75) {
            return "O";
        }
        return "X";
    }
    
    private void LogEvent(String Mensaje) {
        AreaLog.append(java.time.LocalTime.now().toString().substring(0, 8) + " - " + Mensaje + "\n");
        AreaLog.setCaretPosition(AreaLog.getDocument().getLength());
    }
    
    /*
        ---- Utilidades Publicas ----
    */
    
    public void AgregarJugador(String Nombre) {
        SwingUtilities.invokeLater(() -> ListModelJugadores.addElement(Nombre));
    }
    
    public void EliminarJugador(String Nombre) {
        SwingUtilities.invokeLater(() -> ListModelJugadores.removeElement(Nombre));
    }
    
    /*
        ---- Helpers de UI ----
    */
    
    private void MarcarModoActivo() {
        if (BtnModoLinea ==  null || BtnModoFull == null) {
            return;
        }
        //Volver ambos a neutral
        BtnModoLinea.setSelected(ModoActual == GameMode.LINE);
        BtnModoFull.setSelected(ModoActual == GameMode.FULL_HOUSE);
        
        //Resaltar el activo
        UIKit.EstilizarToggleModo(BtnModoLinea);
        UIKit.EstilizarToggleModo(BtnModoFull);
    }
    
    private void setBtnMostrarPelotaEnabled(boolean enabled) {
        BtnMostrarPelota.setEnabled(enabled);
        
        if (enabled) {
            UIKit.EstilizarPrimario(BtnMostrarPelota);
        } else {
            UIKit.EstilizarNeutral(BtnMostrarPelota);
        }
    }
}
