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
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.border.EmptyBorder;
import java.util.Arrays;
import javax.swing.border.Border;

public class VentanaCliente extends JFrame {
    //Red
    private final ManejoNetwork manejoNetwork;
    
    //Estado UI/Juego
    private BingoCard bingoCard;
    private final String NombreJugador;
    private String ModoActual = null;
    private boolean JuegoActivo = false;
    private int PelotasRestantes = 75;
    private final boolean[] NumerosCantados = new boolean[75];
    
    //Colores pal carton
    private static final Color COLOR_CELDA = TemasUI.CELDA_BORDE;
    private static final Color COLOR_MARCADA = TemasUI.CELDA_MARCADO;
    private static final Color COLOR_BORDE_NORMAL = TemasUI.CELDA_BORDE;
    private static final Color COLOR_BORDE_MARK = TemasUI.CELDA_BORDE_HL;
    
    //Componentes
    private JButton[][] BotonesCarton;
    private JLabel LblUltimaPelota;
    private JLabel LblCuentaPelotas;
    private JLabel LblInformacionJugador;
    private JTextArea AreaHistorial;
    private JButton BtnReclamarLinea;
    private JButton BtnReclamarFull;
    private JTextArea AreaEstado;
    
    //Chip de modo para el Header
    private JLabel ChipModo;
    
    //Iluminacion temporal cuando se canta un numero
    private final UIKit.Flasher flasher = new UIKit.Flasher(800, new Color(255, 249, 196), new Color(255, 213, 79));
    
    
    
    public VentanaCliente(String Host, int Puerto, String NombreJugador) {
        this.NombreJugador = NombreJugador;
        this.BotonesCarton = new JButton[5][5];
        this.manejoNetwork = new ManejoNetwork();
        
        SetupUI(NombreJugador);
        ActualizarVistaCarton();
        
        boolean Conectado = manejoNetwork.ConectarComoCliente(Host, Puerto, NombreJugador, new Cliente.ClientCallback() {
            @Override
            public void onConexionEstablecida() {
                SwingUtilities.invokeLater(() -> {
                    AnadirEstado("Conectado al servidor...");
                });
            }

            @Override
            public void onConexionPerdida() {
                SwingUtilities.invokeLater(() -> {
                    AnadirEstado("Se perdio la conexion con el servidor");
                });
            }

            @Override
            public void onBienvenidaRecibida(String IDJugador) {
                SwingUtilities.invokeLater(() -> {
                    AnadirEstado("Bienvenido al juego! tu ID: " + IDJugador);
                    LblInformacionJugador.setText("Jugador: " + NombreJugador + "(ID: " + IDJugador + ")");
                });
            }

            @Override
            public void onCartonRecibido(int[] NumerosCarton) {
                SwingUtilities.invokeLater(() -> {
                    AnadirEstado("Carton recibido del servidor");
                    
                    //Creacion del carton a partir de los numeros recibidos
                    bingoCard = new BingoCard(NumerosCarton);
                    
                    //Repintar todo
                    ActualizarVistaCarton();
                    ActualizarBotonesReclamo();
                });
            }

            @Override
            public void onModoJuegoElegido(String ModoJuego) {
                SwingUtilities.invokeLater(() -> {
                    ModoActual = ModoJuego;
                    AnadirEstado("Modo de Juego: " + ModoJuego);
                    if (ChipModo != null) {
                        ChipModo.setText(ModoJuego.equals(Protocolo.RECLAMAR_LINEA) ? "LINEA" : "FULL HOUSE");
                    }
                    ActualizarBotonesReclamo();
                });
            }

            @Override
            public void onJuegoEmpezado() {
                SwingUtilities.invokeLater(() -> {
                    JuegoActivo = true;
                    PelotasRestantes = 75; //Se reajusta al recibir el Historial
                    Arrays.fill(NumerosCantados, false);
                    setCartonInteractivo(true);
                    AnadirEstado("El juego ha comenzado!");
                    ActualizarBotonesReclamo();
                });
            }

            @Override
            public void onNumeroSacado(int Numero) {
                SwingUtilities.invokeLater(() -> {
                    if (Numero >= 1 && Numero <= 75) {
                        NumerosCantados[Numero - 1] = true;
                    }
                    
                    flasher.FlashNumber(Numero, BotonesCarton, bingoCard, VentanaCliente.this::ActualizarVistaCarton);
                    
//                    MarcarNumero(Numero); //COMENTAR ESTA LINEA ANTES DE DEFENDER
                    AnadirAHistorial("Salio el numero: " + Numero);
                    PelotasRestantes = Math.max(0, PelotasRestantes - 1);
                    ActualizarUltimaPelota(getLetra(Numero) + " - " + Numero, PelotasRestantes);
                    ActualizarBotonesReclamo();
                });
            }

            @Override
            public void onHistorialRecibido(int[] Historial) {
                SwingUtilities.invokeLater(() -> {
                    for (int n : Historial) {
                        if (n >= 1 && n <= 75) {
                            NumerosCantados[n - 1] = true;
                        }
                    }
                    PelotasRestantes = 75 - Historial.length;
                    LblCuentaPelotas.setText("Pelotas Restantes: " + PelotasRestantes);
                    AnadirEstado("Historial cargado");
                    ActualizarBotonesReclamo();
                });
            }

            @Override
            public void onListaJugadoresActualizada(String[] NombresJugadores) {
                SwingUtilities.invokeLater(() -> {
                    AnadirEstado("Jugadores conectados: " + String.join(", ", NombresJugadores));
                });
            }

            @Override
            public void onGanarAnunciado(String IDJugador, String TipoGanado) {
                SwingUtilities.invokeLater(() -> {
                    AnadirEstado("Jugador: " + IDJugador + " ha ganado con " + TipoGanado + "!");
                });
            }

            @Override
            public void onJuegoTerminado() {
                SwingUtilities.invokeLater(() -> {
                    JuegoActivo = false;
                    flasher.Clear();
                    Arrays.fill(NumerosCantados, false);
                    AnadirEstado("El juego ha terminado");
                    setCartonInteractivo(false);
                    LimpiarCartonAlTerminar();
                });
            }

            @Override
            public void onErrorRecibido(String MensajeError) {
                SwingUtilities.invokeLater(() -> {
                    AnadirEstado("Error del servidor: " + MensajeError);
                });
            }

            @Override
            public void onReclamoRespuesta(boolean Aceptado) {
                SwingUtilities.invokeLater(() -> {
                    AnadirEstado(Aceptado ? "Tu reclamo fue ACEPTADO!" : "Tu reclamo fue RECHAZADO!");
                });
            }

            @Override
            public void onJuegoReiniciado() {
                SwingUtilities.invokeLater(() -> {
                    Arrays.fill(NumerosCantados, false);
                    LimpiarCartonAlTerminar();
                    ActualizarVistaCarton();
                    flasher.Clear();
                    
                    //Deshabilitar reclamos
                    BtnReclamarLinea.setEnabled(false);
                    BtnReclamarFull.setEnabled(false);
                    
                    AnadirEstado("Reinicio recibido del servidor");
                });
            }
        });
        
        if (!Conectado) {
            AnadirEstado("No se pudo conectar al servidor");
        }
    }
    
    private void SetupUI(String nombreJugador) {
        //Fondo general
        getContentPane().setBackground(TemasUI.FONDO);
        setTitle("BINGO - " + nombreJugador);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        
        
        //Header con chip de modo
        ChipModo = UIKit.Chip("Conectando...", new Color(255, 255, 255, 60), Color.WHITE);
        JPanel HeaderDerecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        HeaderDerecha.setOpaque(false);
        HeaderDerecha.add(ChipModo);
        var Header = new UIKit.Header("BINGO 75", HeaderDerecha);
        add(Header, BorderLayout.NORTH);
        
        
        //Panel principal (izquierda)
        JPanel PanelPrincipal = new JPanel(new BorderLayout(16, 16));
        PanelPrincipal.setOpaque(false);
        PanelPrincipal.setBorder(new EmptyBorder(16, 16, 16, 8));
        
        
        //Panel superior - Informacion del juego
        JPanel PanelSuperior = CrearPanelSuperior();
        PanelPrincipal.add(PanelSuperior, BorderLayout.NORTH);
        
        
        //Panel central - Carton de bingo
        JPanel PanelCarton = CrearPanelCarton();
        PanelPrincipal.add(PanelCarton, BorderLayout.CENTER);
        
        
        //Panel inferior - Botones y estado
        JPanel PanelInferior = CrearPanelInferior();
        PanelPrincipal.add(PanelInferior, BorderLayout.SOUTH);
        
        
        //Panel derecho - Historial y estado
        JPanel PanelDerecho = CrearPanelDerecho();
        
        
        JSplitPane PanelPartido = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, PanelPrincipal, PanelDerecho);
        PanelPartido.setBorder(BorderFactory.createEmptyBorder());
        PanelPartido.setDividerLocation(730);
        
        
        add(PanelPartido, BorderLayout.CENTER);
        
        
        pack();
        setLocationRelativeTo(null);
    }
    
    private JPanel CrearPanelSuperior() {
        var Carton = new UIKit.Carton();
        Carton.setLayout(new GridLayout(3, 1, 4, 4));
        
        
        LblInformacionJugador = new JLabel("Jugador: " + NombreJugador + " (ID: ---)", SwingConstants.LEFT);
        LblInformacionJugador.setFont(TemasUI.H3.deriveFont(Font.BOLD, 16f));
        LblInformacionJugador.setForeground(TemasUI.TEXTO);
        
        
        LblUltimaPelota = new JLabel("Ultima pelota: ---", SwingConstants.LEFT);
        LblUltimaPelota.setFont(TemasUI.H2);
        LblUltimaPelota.setForeground(TemasUI.TEXTO);
        
        
        LblCuentaPelotas = new JLabel("Esperando inicio de juego....", SwingConstants.LEFT);
        LblCuentaPelotas.setFont(TemasUI.H3);
        LblCuentaPelotas.setForeground(TemasUI.TEXTO);
        
        
        Carton.add(LblInformacionJugador);
        Carton.add(LblUltimaPelota);
        Carton.add(LblCuentaPelotas);
        
        return Carton;
    }
    
    private JPanel CrearPanelCarton() {
        var Wrapper = new UIKit.Carton();
        Wrapper.setLayout(new BorderLayout(8, 8));
        
        
        //Header que diga B-I-N-G-O (ahora con colorcitos bien trucaos)
        JPanel HeaderRow = new JPanel(new GridLayout(1, 5, 6, 0));
        HeaderRow.setOpaque(false);
        AnadirCeldaHeader(HeaderRow, "B", new Color(0x42, 0xA5, 0xF5));
        AnadirCeldaHeader(HeaderRow, "I", new Color(0x5C, 0x6B, 0xC0));
        AnadirCeldaHeader(HeaderRow, "N", new Color(0x66, 0xBB, 0x6A));
        AnadirCeldaHeader(HeaderRow, "G", new Color(0x26, 0xA6, 0xA1));
        AnadirCeldaHeader(HeaderRow, "O", new Color(0xFB, 0x8C, 0x00));
        Wrapper.add(HeaderRow, BorderLayout.NORTH);
        
        
        //Grid del carton
        JPanel PanelGrid = new JPanel(new GridLayout(5, 5, 6, 6));
        PanelGrid.setOpaque(false);
        PanelGrid.setBorder(new EmptyBorder(6, 6, 6, 6));
        
        for (int fila = 0; fila < 5; fila++) {
            for (int col = 0; col < 5; col++) {
                JButton Boton = new JButton();
                Boton.setPreferredSize(new Dimension(86, 86));
                Boton.setFont(new Font("Arial", Font.BOLD, 18));
                
                Boton.setOpaque(true);
                Boton.setContentAreaFilled(true);
                Boton.setFocusPainted(false);
                Boton.setBackground(COLOR_CELDA);
                Boton.setBorder(BorderFactory.createLineBorder(COLOR_BORDE_NORMAL, 1));
                
                //Centro gratis
                if (fila == 2 && col == 2) {
                    Boton.setText("FREE");
                    Boton.setBackground(COLOR_MARCADA);
                    Boton.setBorder(BorderFactory.createLineBorder(COLOR_BORDE_MARK, 2));
                    Boton.setEnabled(false);
                } else {                    
                    final int f = fila, c = col;
                    Boton.addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseEntered(MouseEvent e) {
                            if (Boton.isEnabled()) {
                                Boton.setBackground(new Color(0xF8, 0xF9, 0xFB));
                            }
                        }
                        @Override
                        public void mouseExited(MouseEvent e) {
                            ActualizarVistaCarton(); //repinta segun marcado real
                        }
                    });
                    
                    Boton.addActionListener(e -> {
                        if (bingoCard == null) {
                            return; //Aun no llega el carton en este punto
                        }
                        
                        if (!JuegoActivo) {
                            flashBorder(Boton, Color.GRAY);
                            AnadirEstado("Espera a que comience el juego.");
                            return;
                        }
                        
                        String Texto = Boton.getText();
                        
                        if (Texto == null || Texto.isEmpty() || "FREE".equals(Texto)) {
                            return;
                        }
                        
                        try {
                            int Num = Integer.parseInt(Texto);
                            
                            if (Num < 1 || Num > 75 || !NumerosCantados[Num - 1]) {
//                                flashBorder(Boton, Color.RED);
                                Color prev = Boton.getBackground();
                                Boton.setBackground(new Color(255, 205, 210)); //Rojito suave
                                new javax.swing.Timer(180, ev -> {
                                    Boton.setBackground(prev);
                                }).start();
                                AnadirEstado("No puedes marcar " + Num + ": Ese numero no ha salido");
                                return;
                            }
                            
                            if (!bingoCard.isMarcado(f, c)) {
                                bingoCard.MarcarNumero(Num);
                            }
                            
                            ActualizarVistaCarton();
                            ActualizarBotonesReclamo();
                            AnadirEstado("Numero marcado: " + Num);
                        } catch (NumberFormatException Ignorar) {
                        }
                    });
                }
                
                BotonesCarton[fila][col] = Boton;
                PanelGrid.add(Boton);
            }
        }
        
        
        Wrapper.add(PanelGrid, BorderLayout.CENTER);
        
        return Wrapper;
    }
    
    private void AnadirCeldaHeader(JPanel Padre, String Texto, Color BG) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(true);
        p.setBackground(BG);
        JLabel a = new JLabel(Texto, SwingConstants.CENTER);
        a.setForeground(Color.WHITE);
        a.setFont(TemasUI.H2.deriveFont(Font.BOLD, 22f));
        a.setBorder(new EmptyBorder(8, 0, 8, 0));
        p.add(a, BorderLayout.CENTER);
        Padre.add(p);
    }
    
    private JPanel CrearPanelInferior() {
        var Carton = new UIKit.Carton();
        Carton.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        
        
        BtnReclamarLinea = UIKit.Primario("LINEA!");
        BtnReclamarLinea.setEnabled(false);
        
        
        BtnReclamarFull = UIKit.Peligro("FULL HOUSE!");
        BtnReclamarFull.setEnabled(false);
        
        
        //Event listeners
        BtnReclamarLinea.addActionListener(e -> ReclamarLinea());
        BtnReclamarFull.addActionListener(e -> ReclamarFull());
        
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        Carton.add(BtnReclamarLinea, gbc);
        gbc.gridx = 1;
        Carton.add(BtnReclamarFull, gbc);
        
        return Carton;
    }
    
    private JPanel CrearPanelDerecho() {
        JPanel col = new JPanel();
        col.setOpaque(false);
        col.setLayout(new GridLayout(2, 1, 0, 16));
        col.setBorder(new EmptyBorder(16, 8, 16, 8));
        
        
        //Panel historial
        var PanelHistorial = new UIKit.Carton();
        PanelHistorial.setLayout(new BorderLayout(8, 8));
        PanelHistorial.add(UIKit.SeccionTitulo("Historial"), BorderLayout.NORTH);
        
        
        AreaHistorial = new JTextArea(12, 22);
        AreaHistorial.setEditable(false);
        AreaHistorial.setFont(TemasUI.MONO);
        AreaHistorial.setLineWrap(true);
        AreaHistorial.setWrapStyleWord(true);
        
        
        PanelHistorial.add(UIKit.ScrollMasiso(AreaHistorial), BorderLayout.CENTER);
        
        
        var CardEstado = new UIKit.Carton();
        CardEstado.setLayout(new BorderLayout(8, 8));
        CardEstado.add(UIKit.SeccionTitulo("Estado"), BorderLayout.NORTH);
        
        
        AreaEstado = new JTextArea(10, 22);
        AreaEstado.setEditable(false);
        AreaEstado.setFont(TemasUI.H3);
        AreaEstado.setText("Esperando conexion al servidor...\n");
        AreaEstado.setLineWrap(true);
        AreaEstado.setWrapStyleWord(true);
        
        
        CardEstado.add(UIKit.ScrollMasiso(AreaEstado), BorderLayout.CENTER);
        
        
        col.add(PanelHistorial);
        col.add(CardEstado);
        
        return col;
    }
    
    private void ActualizarBotonesReclamo() {
        if (!JuegoActivo || bingoCard == null) {
            BtnReclamarLinea.setEnabled(false);
            BtnReclamarFull.setEnabled(false);
            return;
        }
        
        if (ModoActual == null) {
            BtnReclamarLinea.setEnabled(false);
            BtnReclamarFull.setEnabled(false);
            return;
        }
        
        if (Protocolo.RECLAMAR_LINEA.equals(ModoActual)) {
            //Solo habilita LINEA si el carton ya tiene una linea
            BtnReclamarLinea.setEnabled(bingoCard.TieneLinea());
            BtnReclamarFull.setEnabled(false);
        } else if (Protocolo.RECLAMAR_FULL_HOUSE.equals(ModoActual)) {
            //Solo habilita FULL si el carton ya esta completo
            BtnReclamarFull.setEnabled(bingoCard.TieneFullHouse());
            BtnReclamarLinea.setEnabled(false);
        } else {
            //Por si las moscas desactivo los dos
            BtnReclamarLinea.setEnabled(false);
            BtnReclamarFull.setEnabled(false);
        }
    }
    
    /*
        METODOS DE CALLBACK / PINTADO
    */
    
    private void ActualizarVistaCarton() {
        if (bingoCard == null) {
            for (int fila = 0; fila < 5; fila++) {
                for (int col = 0; col < 5; col++) {
                    JButton b = BotonesCarton[fila][col];
                    if (fila == 2 && col == 2) {
                        b.setText("FREE");
                        b.setBackground(COLOR_MARCADA);
                        b.setBorder(BorderFactory.createLineBorder(COLOR_BORDE_MARK, 2));
                        b.setEnabled(false);
                    } else {
                        b.setText("");
                        b.setBackground(COLOR_CELDA);
                        b.setBorder(BorderFactory.createLineBorder(COLOR_BORDE_NORMAL, 1));
                        b.setEnabled(false);
                    }
                }
            }
            
            ActualizarBotonesReclamo();
            return;
        }
        
        for (int fila = 0; fila < 5; fila++) {
            for (int col = 0; col < 5; col++) {
                JButton b = BotonesCarton[fila][col];
                if (fila == 2 && col == 2) {
                    b.setText("FREE");
                    b.setBackground(COLOR_MARCADA);
                    b.setBorder(BorderFactory.createLineBorder(COLOR_BORDE_MARK, 2));
                    b.setEnabled(false);
                    continue;
                }
                int Numero = bingoCard.getNumero(fila, col);
                b.setText(String.valueOf(Numero));
                
                if (bingoCard.isMarcado(fila, col)) {
                    b.setBackground(COLOR_MARCADA);
                    b.setBorder(BorderFactory.createLineBorder(COLOR_BORDE_MARK, 2));
                } else {
                    b.setBackground(COLOR_CELDA);
                    b.setBorder(BorderFactory.createLineBorder(COLOR_BORDE_NORMAL, 1));
                }
                
                if (flasher.isFlashing(fila, col)) {
                    b.setBackground(flasher.getFlashBG());
                    b.setBorder(BorderFactory.createLineBorder(flasher.getFlashBorder(), 3));
                }
                b.setEnabled(JuegoActivo); //Interactivo solamente durante el juego
            }
        }
        ActualizarBotonesReclamo();
    }
    
    
    
    public void MarcarNumero(int Numero) {
        if (bingoCard == null) {
            return;
        }
        
        bingoCard.MarcarNumero(Numero);
        ActualizarVistaCarton();
        AnadirEstado("Numero marcado: " + Numero);
    }
    
    public void ActualizarUltimaPelota(String TextoPelota, int Restantes) {
        LblUltimaPelota.setText("Ultima pelota: " + TextoPelota);
        LblCuentaPelotas.setText("Pelotas restantes: " + Restantes);
    }
    
    public void AnadirAHistorial(String Texto) {
        AreaHistorial.append(Texto + "\n");
        AreaHistorial.setCaretPosition(AreaHistorial.getDocument().getLength());
    }
    
    public void AnadirEstado(String Texto) {
        AreaEstado.append(java.time.LocalTime.now().toString().substring(0, 8) + " - " + Texto + "\n");
        AreaEstado.setCaretPosition(AreaEstado.getDocument().getLength());
    }
    
    public void ReclamarLinea() {
        if (!Protocolo.RECLAMAR_LINEA.equals(ModoActual)) {
            AnadirEstado("El modo actual no permite reclamar LINEA.");
            return;
        }
        if (!JuegoActivo || !bingoCard.TieneLinea() || bingoCard == null) {
            AnadirEstado("Aun no puedes reclamar LINEA");
            return;
        }
        
        AnadirEstado("LINEA RECLAMADA!");
        BtnReclamarLinea.setEnabled(false);
        manejoNetwork.EnviarReclamo(Protocolo.RECLAMAR_LINEA);
    }
    
    public void ReclamarFull() {
        if (!Protocolo.RECLAMAR_FULL_HOUSE.equals(ModoActual)) {
            AnadirEstado("El modo actual no permite reclamar FULL HOUSE.");
            return;
        }
        if (!JuegoActivo || !bingoCard.TieneFullHouse() || bingoCard == null) {
            AnadirEstado("Aun no puedes reclamar FULL HOUSE");
            return;
        }
        AnadirEstado("FULL HOUSE RECLAMADO!");
        BtnReclamarFull.setEnabled(false);
        manejoNetwork.EnviarReclamo(Protocolo.RECLAMAR_FULL_HOUSE);
    }
    
    private String getLetra(int n) {
        if (n >= 1 && n <= 15) {
            return "B";
        }
        if (n <= 30) {
            return "I";
        }
        if (n <= 45) {
            return "N";
        }
        if (n <= 60) {
            return "G";
        }
        if (n <= 75) {
            return "O";
        }
        
        return "?";
    }
    
    /*
        Limpia todas las marcas del carton y deja la UI sin resaltes
    */
    private void LimpiarCartonAlTerminar() {
        if (bingoCard != null) {
            int[] nums = new int[25];
            for (int f = 0; f < 5; f++) {
                for (int c = 0; c < 5; c++) {
                    nums[f * 5 + c] = (f == 2 && c == 2) ? 0 : bingoCard.getNumero(f, c);
                }
            }
            bingoCard = new BingoCard(nums); //Todas las marcas vuelven a false
        }
        
        for (int f = 0; f < 5; f++) {
            for (int c = 0; c < 5; c++) {
                JButton b = BotonesCarton[f][c];
                
                if (f == 2 && c == 2) {
                    b.setText("FREE");
                    b.setBackground(COLOR_MARCADA);
                    b.setBorder(BorderFactory.createLineBorder(COLOR_BORDE_MARK, 2));
                    b.setEnabled(false);
                } else {
                    if (bingoCard != null) {
                        b.setText(String.valueOf(bingoCard.getNumero(f, c)));
                    } else {
                        b.setText("");
                    }
                    b.setBackground(COLOR_CELDA);
                    b.setBorder(BorderFactory.createLineBorder(COLOR_BORDE_NORMAL, 1));
                    b.setEnabled(false);
                }
            }
        }
        
        //Botones de reclamo deshabilitados y etiquetas a estado neutro
        JuegoActivo = false;
        BtnReclamarLinea.setEnabled(false);
        BtnReclamarFull.setEnabled(false);
        LblUltimaPelota.setText("Ultima Pelota: ---");
        LblCuentaPelotas.setText("Esperando nuevo juego...");
        
        //Limpiando el historial (el del bingo)
        AreaHistorial.setText("");
        
        //Actualizar chip
        if (ChipModo != null && ModoActual != null) {
            ChipModo.setText(ModoActual.equals(Protocolo.RECLAMAR_LINEA) ? "LINEA" : "FULL HOUSE");
        }
    }
    
    private void setCartonInteractivo(boolean Habilitado) {
        for (int f = 0; f < 5; f++) {
            for (int c = 0; c < 5; c++) {
                if (f == 2 && c == 2) {
                    continue; //Centro libre
                }
                BotonesCarton[f][c].setEnabled(Habilitado);
            }
        }
    }
    
    private void flashBorder(JButton b, Color color) {
        if (b == null) {
            return;
        }
        
        Border orig = b.getBorder();
        b.setBorder(BorderFactory.createLineBorder(color, 2));
        new javax.swing.Timer(220, e -> b.setBorder(orig)).start();
    }
}
