/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package app;

/**
 *
 * @author Hp
 */

import bingo.UI.*;
import bingo.net.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MenuPrincipal extends JFrame {
    private String NombreJugador = "";
    private JTextField TxtNombre;
    private JTextField TxtHost;
    private JTextField TxtPuerto;
    private VentanaHost ventanaHost;
    private VentanaCliente ventanaCliente;
    ManejoNetwork manejoNetwork = new ManejoNetwork();
    
    public MenuPrincipal() {
        InicializarUI();
    }
    
    public void InicializarUI() {
        setTitle("BINGO - Menu Principal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 600);
        setLocationRelativeTo(null);
        setResizable(false);
        
        //Panel principal con fondo
        JPanel PanelPrincipal = new JPanel();
        PanelPrincipal.setLayout(new BorderLayout());
        PanelPrincipal.setBackground(new Color(41, 128, 185));
        
        
        //Header con titulo
        JPanel PanelHeader = CrearHeader();
        PanelPrincipal.add(PanelHeader, BorderLayout.NORTH);
        
        
        //Panel central con las opciones
        JPanel PanelCentral = CrearPanelCentral();
        PanelPrincipal.add(PanelCentral, BorderLayout.CENTER);
        
        
        //Panel de abajo
        JPanel PanelInferior = CrearInferior();
        PanelPrincipal.add(PanelInferior, BorderLayout.SOUTH);
        
        add(PanelPrincipal);
    }
    
    private JPanel CrearHeader() {
        JPanel Header = new JPanel();
        Header.setBackground(new Color(52, 73, 94));
        Header.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        Header.setLayout(new BoxLayout(Header, BoxLayout.Y_AXIS));
        
        
        JLabel Titulo = new JLabel("BINGO DE 75 BOLAS");
        Titulo.setFont(new Font("Arial", Font.BOLD, 28));
        Titulo.setForeground(Color.WHITE);
        Titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        
        JLabel Subtitulo = new JLabel("Selecciona tu rol en el juego");
        Subtitulo.setFont(new Font("Arial", Font.PLAIN, 14));
        Subtitulo.setForeground(new Color(189, 195, 199));
        Subtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        
        Header.add(Titulo);
        Header.add(Box.createVerticalStrut(10));
        Header.add(Subtitulo);
        
        return Header;
    }
    
    private JPanel CrearPanelCentral() {
        JPanel Central = new JPanel();
        Central.setBackground(new Color(41, 128, 185));
        Central.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        Central.setLayout(new BoxLayout(Central, BoxLayout.Y_AXIS));
        
        
        //Panel para nombre
        JPanel PanelNombre = CrearPanelNombre();
        Central.add(PanelNombre);
        Central.add(Box.createVerticalStrut(20));
        
        
        //Panel para conexion
        JPanel PanelConexion = CrearPanelConexion();
        Central.add(PanelConexion);
        Central.add(Box.createVerticalStrut(30));
        
        
        //Panel para botones principales
        JPanel PanelBotones = CrearPanelBotones();
        Central.add(PanelBotones);
        
        return Central;
    }
    
    private JPanel CrearPanelNombre() {
        JPanel Panel = new JPanel();
        Panel.setBackground(Color.WHITE);
        Panel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(127, 140, 141), 2), "Tu Informacion", 0, 0, new Font("Arial", Font.BOLD, 12), new Color(52, 73, 94)));
        Panel.setLayout(new GridBagLayout());
        Panel.setMaximumSize(new Dimension(400, 80));
        
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        
        JLabel LblNombre = new JLabel("Nombre:");
        LblNombre.setFont(new Font("Arial", Font.BOLD, 12));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        Panel.add(LblNombre, gbc);
        
        
        TxtNombre = new JTextField(20);
        TxtNombre.setFont(new Font("Arial", Font.PLAIN, 12));
        TxtNombre.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1), BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        Panel.add(TxtNombre, gbc);
        
        return Panel;
    }
    
    private JPanel CrearPanelConexion() {
        JPanel Panel = new JPanel();
        Panel.setBackground(Color.WHITE);
        Panel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(127, 140, 141), 2), "Configuracion de Conexion", 0, 0, new Font("Arial", Font.BOLD, 12), new Color(52, 73, 94)));
        Panel.setLayout(new GridBagLayout());
        Panel.setMaximumSize(new Dimension(400, 120));
        
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        
        
        //Host
        JLabel LblHost = new JLabel("Host:");
        LblHost.setFont(new Font("Arial", Font.BOLD, 12));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        Panel.add(LblHost, gbc);
        
        
        TxtHost = new JTextField("localhost", 15);
        TxtHost.setFont(new Font("Arial", Font.PLAIN, 12));
        TxtHost.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1), BorderFactory.createEmptyBorder(6, 6, 6, 6)));
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        Panel.add(TxtHost, gbc);
        
        
        //Puerto
        JLabel LblPuerto = new JLabel("Puerto: ");
        LblPuerto.setFont(new Font("Arial", Font.BOLD, 12));
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        Panel.add(LblPuerto, gbc);
        
        
        TxtPuerto = new JTextField("12345", 15);
        TxtPuerto.setFont(new Font("Arial", Font.PLAIN, 12));
        TxtPuerto.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1), BorderFactory.createEmptyBorder(6, 6, 6, 6)));
        
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        Panel.add(TxtPuerto, gbc);
        
        return Panel;
    }
    
    private JPanel CrearPanelBotones() {
        JPanel Panel = new JPanel();
        Panel.setBackground(new Color(41, 128, 185));
        Panel.setLayout(new GridBagLayout());
        
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        
        //Boton Host
        JButton BtnHost = new JButton("SER HOST");
        BtnHost.setFont(new Font("Arial", Font.BOLD, 14));
        BtnHost.setBackground(new Color(231, 76, 60));
        BtnHost.setForeground(Color.BLACK);
        BtnHost.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
        BtnHost.setFocusPainted(false);
        BtnHost.setCursor(new Cursor(Cursor.HAND_CURSOR));
        BtnHost.setPreferredSize(new Dimension(300, 50));
        
        
        BtnHost.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                IniciarComoHost();
            }
        });
        
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        Panel.add(BtnHost, gbc);
        
        
        //Boton Jugador
        JButton BtnJugador = new JButton("UNIRSE COMO JUGADOR");
        BtnJugador.setFont(new Font("Arial", Font.BOLD, 14));
        BtnJugador.setBackground(new Color(46, 204, 113));
        BtnJugador.setForeground(Color.BLACK);
        BtnJugador.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
        BtnJugador.setFocusPainted(false);
        BtnJugador.setCursor(new Cursor(Cursor.HAND_CURSOR));
        BtnJugador.setPreferredSize(new Dimension(300, 50));
        
        
        BtnJugador.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                UnirseComoJugador();
            }
        });
        
        
        gbc.gridy = 1;
        Panel.add(BtnJugador, gbc);
        
        return Panel;
    }
    
    private JPanel CrearInferior() {
        JPanel Inferior = new JPanel();
        Inferior.setBackground(new Color(52, 73, 94));
        Inferior.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        Inferior.setLayout(new FlowLayout(FlowLayout.CENTER));
        
        
        JButton BtnCreditos = new JButton("Creditos");
        BtnCreditos.setFont(new Font("Arial", Font.PLAIN, 12));
        BtnCreditos.setBackground(new Color(127, 140, 141));
        BtnCreditos.setForeground(Color.BLACK);
        BtnCreditos.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        BtnCreditos.setFocusPainted(false);
        BtnCreditos.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        
        BtnCreditos.addActionListener(e -> MostrarCreditos());
        
        
        JButton BtnSalir = new JButton("Salir");
        BtnSalir.setFont(new Font("Arial", Font.PLAIN, 12));
        BtnSalir.setBackground(new Color(127, 140, 141));
        BtnSalir.setForeground(Color.BLACK);
        BtnSalir.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        BtnSalir.setFocusPainted(false);
        BtnSalir.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        
        BtnSalir.addActionListener(e -> SalirJuego());
        
        
        Inferior.add(BtnCreditos);
        Inferior.add(Box.createHorizontalStrut(20));
        Inferior.add(BtnSalir);
        
        return Inferior;
    }
    
    private boolean ValidarDatos() {
        NombreJugador = TxtNombre.getText().trim();
        
        if (NombreJugador.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor ingresa tu nombre", "Campo requerido", JOptionPane.WARNING_MESSAGE);
            TxtNombre.requestFocus();
            return false;
        }
        
        String PuertoText = TxtPuerto.getText().trim();
        try {
            int Puerto = Integer.parseInt(PuertoText);
            
            if (Puerto <= 0 || Puerto > 65535) {
                throw new NumberFormatException();
            }
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "El puerto debe ser un numero entre 1 y 65535", "Puerto invalido", JOptionPane.ERROR_MESSAGE);
            TxtPuerto.requestFocus();
            return false;
        }
        
        return true;
    }
    
    public void IniciarComoHost() {
        if (!ValidarDatos()) {
            return;
        }
        
        int Puerto = Integer.parseInt(TxtPuerto.getText().trim());
        
        //Callback para el servidor
        Server.ServerCallBack Callback = new Server.ServerCallBack() {
            
            @Override
            public void onJugadorConectado(String Nombre) {
                SwingUtilities.invokeLater(() -> {
                    if (ventanaHost != null) {
                        ventanaHost.AgregarJugador(Nombre);
                    }
                    System.out.println("Jugador conectado: " + Nombre);
                });
            }
            
            @Override
            public void onJugadorIdo(String Nombre) {
                SwingUtilities.invokeLater(() -> {
                    if (ventanaHost != null) {
                        ventanaHost.EliminarJugador(Nombre);
                    }
                    System.out.println("Jugador desconectado: " + Nombre);
                });
            }
            
            @Override
            public void onJuegoGanado(String Nombre, String Tipo) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(MenuPrincipal.this, Nombre + " gano con: " + Tipo, "Tenemos ganador!", JOptionPane.INFORMATION_MESSAGE);
                });
            }
            
            @Override
            public void onReclamoRecibido(String Nombre, String Tipo, boolean Valido) {
                SwingUtilities.invokeLater(() -> {
                    String Mensaje = "Reclamo de " + Nombre + " (" + Tipo + "): " + (Valido ? "VALIDO" : "INVALIDO");
                    System.out.println(Mensaje);
                });
            }
        };
        
        //Dialogo de carga
        JDialog DialogoCarga = CrearDialogoCarga("Iniciando servidor...");
        
        //Timer
        Timer TimerdeTimeout = new Timer(10000, e -> {
            if (DialogoCarga.isDisplayable()) {
                DialogoCarga.dispose();
                JOptionPane.showMessageDialog(this, "Timeout iniciando el servidor.\nVerifica que el puerto no este en uso.", "Error de timeout", JOptionPane.ERROR_MESSAGE);
            }
        });
        TimerdeTimeout.setRepeats(false);
        
        //Iniciar servidor en hilo separado
        new Thread(() -> {
            try {
                boolean Iniciado = manejoNetwork.IniciarComoHost(Puerto, Callback);
                
                SwingUtilities.invokeLater(() -> {
                    TimerdeTimeout.stop();
                    if (DialogoCarga.isDisplayable()) {
                        DialogoCarga.dispose();
                    }
                    
                    if (Iniciado) {
                        JOptionPane.showMessageDialog(this, "Servidor iniciado exitosamente en el puerto " + Puerto + "\nEsperando jugadores...", "Servidor activo", JOptionPane.INFORMATION_MESSAGE);
                        
                        //Abrir ventana de Host
                        AbrirVentanaHost();
                    } else {
                        JOptionPane.showMessageDialog(this, "Error iniciando el servidor.\nVerifica que el puerto no este en uso.", "Error de servidor", JOptionPane.ERROR_MESSAGE);
                    }
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    TimerdeTimeout.stop();
                    if (DialogoCarga.isDisplayable()) {
                        DialogoCarga.dispose();
                    }
                    JOptionPane.showMessageDialog(this, "Error inesperado: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    e.printStackTrace();
                });
            }
        }).start();
        
        TimerdeTimeout.start();
        DialogoCarga.setVisible(true);
    }
    
    public void UnirseComoJugador() {
        if (!ValidarDatos()) {
            return;
        }
        
        String Host = TxtHost.getText().trim();
        int Puerto = Integer.parseInt(TxtPuerto.getText().trim());
        
        this.setVisible(false);
        new VentanaCliente(Host, Puerto, NombreJugador).setVisible(true);
    }
    
    private JDialog CrearDialogoCarga(String Mensaje) {
        JDialog Dialogo = new JDialog(this, "Conectando", true);
        Dialogo.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        Dialogo.setSize(300, 120);
        Dialogo.setLocationRelativeTo(this);
        Dialogo.setResizable(false);
        
        
        JPanel Panel = new JPanel();
        Panel.setLayout(new BoxLayout(Panel, BoxLayout.Y_AXIS));
        Panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        
        JLabel LblMensaje = new JLabel(Mensaje);
        LblMensaje.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        
        JProgressBar ProgressBar = new JProgressBar();
        ProgressBar.setIndeterminate(true);
        ProgressBar.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        
        JButton BtnCancelar = new JButton("CANCELAR");
        BtnCancelar.setAlignmentX(Component.CENTER_ALIGNMENT);
        BtnCancelar.addActionListener(e -> Dialogo.dispose());
        
        
        Panel.add(LblMensaje);
        Panel.add(Box.createVerticalStrut(15));
        Panel.add(ProgressBar);
        Panel.add(Box.createVerticalStrut(15));
        Panel.add(BtnCancelar);
        
        
        Dialogo.add(Panel);
        
        return Dialogo;
    }
    
    private void AbrirVentanaHost() {
        this.setVisible(false);
        TemasUI.AplicarPaleta(true); //true = Oscuro ; false = Claro
        ventanaHost = new VentanaHost(manejoNetwork);
        ventanaHost.setVisible(true);
        System.out.println("Abrir ventana Host para: " + NombreJugador);
    }
    
    private void AbrirVentanaCliente(String Host, int Puerto) {
        this.setVisible(false);
        new VentanaCliente(Host, Puerto, NombreJugador).setVisible(true);
        System.out.println("Abrir ventana Cliente para: " + NombreJugador);
    }
    
    private void MostrarCreditos() {
        JDialog dialogoCreditos = new JDialog(this, "Creditos", true);
        dialogoCreditos.setSize(400, 300);
        dialogoCreditos.setLocationRelativeTo(this);
        
        JTextArea textArea = new JTextArea();
        textArea.setText(
            "BINGO DE 75 PELOTAS\n\n" +
            "Desarrollado como proyecto de programacion\n\n" +
            "Caracteristicas:\n" +
            "• Juego multijugador en red\n" +
            "• Soporte para hasta 16 jugadores\n" +
            "• Modos: Linea y Carton completo\n" +
            "• Interfaz grafica amigable\n\n" +
            "Reglas del Bingo tradicional americano\n" +
            "Columnas: B(1-15), I(16-30), N(31-45), G(46-60), O(61-75)"
        );
        textArea.setEditable(false);
        textArea.setFont(new Font("Arial", Font.PLAIN, 12));
        textArea.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        dialogoCreditos.add(new JScrollPane(textArea));
        dialogoCreditos.setVisible(true);
    }
    
    public void SalirJuego() {
        int Opcion = JOptionPane.showConfirmDialog(this, "Estas seguro que deseas salir?", "Confirmar Salida", JOptionPane.YES_NO_OPTION);
        
        if (Opcion == JOptionPane.YES_OPTION) {
            manejoNetwork.Limpiar();
            System.exit(0);
        }
    }
    
    public static void main(String[] args) {
        // Configurar look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Usar look and feel por defecto
        }
        
        SwingUtilities.invokeLater(() -> {
            new MenuPrincipal().setVisible(true);
        });
    }
}
