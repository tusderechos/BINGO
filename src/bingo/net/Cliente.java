/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bingo.net;

/**
 *
 * @author Hp
 */

import java.io.*;
import java.net.Socket;
import java.net.SocketException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Cliente {
    
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private boolean Conectado;
    private final ExecutorService ProcesadorMensaje;
    
    //Estado del cliente
    private String IDJugador;
    private String NombreJugador;
    private int[] CartonActual;
    private boolean[] NumerosMarcados;
    private String ModoJuegoActual;
    private boolean JuegoEmpezado;
    
    //Callback para integracion con la ventana del Cliente
    private ClientCallback clientCallback;
    
    /*
        Interfaz para comunicacion con la ventana del Cliente
    */
    public interface ClientCallback {
        void onConexionEstablecida();
        void onConexionPerdida();
        void onBienvenidaRecibida(String IDJugador);
        void onCartonRecibido(int[] NumerosCarton);
        void onModoJuegoElegido(String ModoJuego);
        void onJuegoEmpezado();
        void onNumeroSacado(int Numero);
        void onHistorialRecibido(int[] Historial);
        void onListaJugadoresActualizada(String[] NombresJugadores);
        void onGanarAnunciado(String IDJugador, String TipoGanado);
        void onJuegoTerminado();
        void onJuegoReiniciado();
        void onErrorRecibido(String MensajeError);
        void onReclamoRespuesta(boolean Aceptado);
    }
    
    /*
        Constructor
    */
    public Cliente() {
        this.Conectado = false;
        this.ProcesadorMensaje = Executors.newSingleThreadExecutor();
        this.NumerosMarcados = new boolean[25];
        this.JuegoEmpezado = false;
    }
    
    /*
        Conecta al servidor BINGO
    */
    public boolean Conectado(String Host, int Puerto, String NombreJugador, ClientCallback Callback) {
        this.NombreJugador = NombreJugador;
        this.clientCallback = Callback;
        
        try {
            socket = new Socket(Host, Puerto);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
            Conectado = true;
            
            System.out.println("[" + Protocolo.getTimeStamp() + "] Conectado al servidor " + Host + ":" + Puerto);
            
            //Iniciar hilo para recibir mensajes
            ProcesadorMensaje.submit(this::messageLoop);
            
            //Enviar mensaje UNIRSE
            String MensajeUnirse = Protocolo.CrearMensajeUnirse(NombreJugador);
            MandarMensaje(MensajeUnirse);
            
            if (clientCallback != null) {
                clientCallback.onConexionEstablecida();
            }
            
            return true;
        } catch (IOException e) {
            System.err.println("[" + Protocolo.getTimeStamp() + "] Error conectandose al servidor: " + e.getMessage());
            
            if (clientCallback != null) {
                clientCallback.onConexionPerdida();
            }
            
            return false;
        }
    }
    
    /*
        Bucle principal apra recibir mensajes del servidor
    */
    private void messageLoop() {
        String Mensaje;
        
        try {
            while (Conectado && (Mensaje = in.readLine()) != null) {
                try {
                    System.out.println("[" + Protocolo.getTimeStamp() + "] Recibido del servidor: " + Mensaje);
                    ProcesarMensaje(Mensaje);
                } catch (Exception e) {
                    System.err.println("[" + Protocolo.getTimeStamp() + "] Error procesando mensaje: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        } catch (SocketException e) {
            if (Conectado) {
                System.err.println("[" + Protocolo.getTimeStamp() + "] Conexion perdida con el servidor: " + e.getMessage());
            }
        } catch (IOException e) {
            if (Conectado) {
                System.err.println("[ " + Protocolo.getTimeStamp() + "] Error leyendo del servidor: " + e.getMessage());
            }
        } finally {
            if (Conectado) {
                Desconectar();
                if (clientCallback != null) {
                    clientCallback.onConexionPerdida();
                }
            }
        }
    }
    
    /*
        Procesa un mensaje recibido del servidor
    */
    private void ProcesarMensaje(String Mensaje) {
        String[] Partes = Protocolo.ParsearMensaje(Mensaje);
        
        if (Partes.length == 0) {
            System.err.println("[" + Protocolo.getTimeStamp() + "] Mensaje vacio");
            return;
        }
        
        String Comando = Partes[0].trim();
        
        switch (Comando) {
            case Protocolo.BIENVENIDO:
                ManejarMensajeBienvenida(Partes);
                break;
            case Protocolo.CARTON:
                ManejarMensajeCarton(Partes);
                break;
            case Protocolo.ERROR:
                ManejarMensajeError(Partes);
                break;
            case Protocolo.FIN:
                ManejarMensajeFin();
                break;
            case Protocolo.GANA:
                ManejarMensajeGanar(Partes);
                break;
            case Protocolo.HISTORIAL:
                ManejarMensajeHistorial(Partes);
                break;
            case Protocolo.INICIO:
                ManejarMensajeInicio();
                break;
            case Protocolo.LISTA_JUGADORES:
                ManejarMensajeListaJugadores(Partes);
                break;
            case Protocolo.MODO:
                ManejarMensajeModo(Partes);
                break;
            case Protocolo.NUMERO:
                ManejarMensajeNumero(Partes);
                break;
            case Protocolo.RECLAMAR_RESPUESTA:
                ManejarMensajeReclamarRespuesta(Partes);
                break;
            case Protocolo.REINICIO:
                ManejarMensajeReinicio();
                break;
            default:
                System.err.println("[" + Protocolo.getTimeStamp() + "] Comando desconocido del servidor: " + Comando);
                break;
        }
    }
    
    /*
        Maneja el mensaje de Bienvenida
    */
    private void ManejarMensajeBienvenida(String[] Partes) {
        if (Partes.length < 2) {
            System.err.println("[" + Protocolo.getTimeStamp() + "] Mensaje de Bienvenida malformado");
            return;
        }
        
        this.IDJugador = Partes[1];
        System.out.println("[" + Protocolo.getTimeStamp() + "] Bienvenido al juego! ID: " + IDJugador);
        
        if (clientCallback != null) {
            clientCallback.onBienvenidaRecibida(IDJugador);
        }
    }
    
    /*
        Maneja el mensaje de Carton con el carton asignado
    */
    private void ManejarMensajeCarton(String[] Partes) {
        if (Partes.length < 2) {
            System.err.println("[" + Protocolo.getTimeStamp() + "] Mensaje Carton malformado");
            return;
        }
        
        try {
            this.CartonActual = Protocolo.ParsearNumerosCarton(Partes[1]);
            this.NumerosMarcados = new boolean[25]; //Resetear las marcas
            
            if (CartonActual.length != 25) {
                System.err.println("[" + Protocolo.getTimeStamp() + "] Carton invalido - debe tener 25 numeros");
                return;
            }
            
            System.out.println("[" + Protocolo.getTimeStamp() + "] Carton recibido: " + java.util.Arrays.toString(CartonActual));
            
            if (clientCallback != null) {
                clientCallback.onCartonRecibido(CartonActual);
            }
        } catch (NumberFormatException e) {
            System.err.println("[" + Protocolo.getTimeStamp() + "] Error parseando numeros del carton: " + e.getMessage());
        }
    }
    
    /*
        Maneja el mensaje de Modo
    */
    private void ManejarMensajeModo(String[] Partes) {
        if (Partes.length < 2) {
            System.err.println("[" + Protocolo.getTimeStamp() + "] Mensaje de Modo malformado");
            return;
        }
        
        this.ModoJuegoActual = Partes[1];
        System.out.println("[" + Protocolo.getTimeStamp() + "] Modo de juego: " + ModoJuegoActual);
        
        if (clientCallback != null) {
            clientCallback.onModoJuegoElegido(ModoJuegoActual);
        }
    }
    
    /*
        Maneja el mensaje de Inicio
    */
    private void ManejarMensajeInicio() {
        this.JuegoEmpezado = true;
        
        System.out.println("[" + Protocolo.getTimeStamp() + "] Juego iniciado");
        
        if (clientCallback != null) {
            clientCallback.onJuegoEmpezado();
        }
    }
    
    /*
        Maneja el mensaje de Numero con una nueva pelota sacada
    */
    private void ManejarMensajeNumero(String[] Partes) {
        if (Partes.length < 2) {
            System.err.println("[" + Protocolo.getTimeStamp() + "] Mensaje Numero malformado");
            return;
        }
        
        try {
            int Numero = Integer.parseInt(Partes[1]);
            System.out.println("[" + Protocolo.getTimeStamp() + "] Numero sacado: " + Numero);
            
            //Marcar automaticamente si tenemos ese numero
            MarcarNumeroSiPresente(Numero);
            
            if (clientCallback != null) {
                clientCallback.onNumeroSacado(Numero);
            }
        } catch (NumberFormatException e) {
            System.err.println("[" + Protocolo.getTimeStamp() + "] Error parseando numero: " + e.getMessage());
        }
    }
    
    /*
        Maneja el mensaje Historial
    */
    private void ManejarMensajeHistorial(String[] Partes) {
        if (Partes.length < 2 || Partes[1].trim().isEmpty()) {
            System.out.println("[" + Protocolo.getTimeStamp() + "] Historial vacio recibido");
            return;
        }
        
        try {
            int[] Historial = Protocolo.ParsearHistorial(Partes[1]);
            System.out.println("[" + Protocolo.getTimeStamp() + "] Historial recibido: " + java.util.Arrays.toString(Historial));
            
            //Marcar todos los numeros del historial
            for (int Numero : Historial) {
                MarcarNumeroSiPresente(Numero);
            }
            
            if (clientCallback != null) {
                clientCallback.onHistorialRecibido(Historial);
            }
                
        } catch (NumberFormatException e) {
            System.err.println("[" + Protocolo.getTimeStamp() + "] Error parseando historial: " + e.getMessage());
        }
    }
    
    /*
        Maneja el mensaje de Lista de Jugadores
    */
    public void ManejarMensajeListaJugadores(String[] Partes) {
        String[] NombresJugadores;
        
        if (Partes.length < 2 || Partes[1].trim().isEmpty()) {
            NombresJugadores = new String[0];
        } else {
            NombresJugadores = Protocolo.ParsearListaJugadores(Partes[1]);
        }
        
        System.out.println("[" + Protocolo.getTimeStamp() + "] Jugadores conectados: " + java.util.Arrays.toString(NombresJugadores));
        
        if (clientCallback != null) {
            clientCallback.onListaJugadoresActualizada(NombresJugadores);
        }
    }
    
    /*
        Maneja el mensaje de Ganar
    */
    public void ManejarMensajeGanar(String[] Partes) {
        if (Partes.length < 3) {
            System.err.println("[" + Protocolo.getTimeStamp() + "] Mensaje Ganar malformado");
            return;
        }
        
        String IDJugadorGanador = Partes[1];
        String TipoGanar = Partes[2];
        
        System.out.println("[" + Protocolo.getTimeStamp() + "] Ganador: " + IDJugadorGanador + " - " + TipoGanar);
        
        if (clientCallback != null) {
            clientCallback.onGanarAnunciado(IDJugadorGanador, TipoGanar);
        }
    }
    
    /*
        Maneja el mensaje de Fin de juego
    */
    public void ManejarMensajeFin() {
        this.JuegoEmpezado = false;
        System.out.println("[" + Protocolo.getTimeStamp() + "] Juego terminado");
        
        if (clientCallback != null) {
            clientCallback.onJuegoTerminado();
        }
    }
    
    /*
        Maneja el mensaje de Error
    */
    public void ManejarMensajeError(String[] Partes) {
        String MensajeError = Partes.length > 1 ? Partes[1] : "Error desconocido";
        System.err.println("[" + Protocolo.getTimeStamp() + "] Error del servidor: " + MensajeError);
        
        if (clientCallback != null) {
            clientCallback.onErrorRecibido(MensajeError);
        }
    }
    
    /*
        Maneja el mensaje de la Respuesta del Reclamo
    */
    public void ManejarMensajeReclamarRespuesta(String[] Partes) {
        boolean Aceptado = Partes.length > 1 && "ACEPTADO".equalsIgnoreCase(Partes[1]);
        if (clientCallback != null) {
            clientCallback.onReclamoRespuesta(Aceptado);
        }
    }
    
    /*
        Maneja el mensaje de Reinicio
    */
    public void ManejarMensajeReinicio() {
        this.JuegoEmpezado = false;
        
        if (this.NumerosMarcados == null || this.NumerosMarcados.length != 25) {
            this.NumerosMarcados = new boolean[25];
        } else {
            java.util.Arrays.fill(this.NumerosMarcados, false);
        }
        
        this.CartonActual = null;
        
        if (clientCallback != null) {
            clientCallback.onJuegoReiniciado();
        }
    }
    
    /*
        Marca un numero en el carton solamente si esta presente
    */
    public void MarcarNumeroSiPresente(int Numero) {
        if (CartonActual == null) {
            return;
        }
        
        for (int i = 0; i < CartonActual.length; i++) {
            if (CartonActual[i] == Numero || (i == 12 && Numero == 0)) { //Centro libre
                NumerosMarcados[i] = true;
                System.out.println("[" + Protocolo.getTimeStamp() + "] Numero " + Numero + "marcado en posicion " + i);
                break;
            }
        }
    }
    
    /*
        Envia un reclamo al servido para verificar si el carton gano en linea o en full house
    */
    public boolean MandarReclamo(String TipoReclamo) {
        if (!Conectado || IDJugador == null) {
            System.err.println("[" + Protocolo.getTimeStamp() + "] Reclamo invalido - No esta conectado o no tiene un ID");
            return false;
        }
        
        if (!JuegoEmpezado) {
            System.err.println("[" + Protocolo.getTimeStamp() + "] Reclamo invalido - El juego no ha empezado");
            return false;
        }
        
        String MensajeReclamo = Protocolo.CrearMensajeReclamar(IDJugador, TipoReclamo);
        MandarMensaje(MensajeReclamo);
        
        System.out.println("[" + Protocolo.getTimeStamp() + "] Reclamo enviado: " + TipoReclamo);
        
        return true;
    }
    
    /*
        Envia un mensaje al servidor
    */
    private void MandarMensaje(String Mensaje) {
        if (out != null && Conectado) {
            out.println(Mensaje);
            System.out.println("[" + Protocolo.getTimeStamp() + "] Enviado al servidor: " + Mensaje);
        }
    }
    
    /*
        Desconecta del servidor
    */
    public void Desconectar() {
        if (!Conectado) {
            return;
        }
        
        Conectado = false;
        
        try {
            if (in != null) {
                in.close();
            }
            if (out != null) {
                out.close();
            }
            if (socket != null) {
                socket.close();
            }
            
        } catch (IOException e) {
            System.err.println("[" + Protocolo.getTimeStamp() + "] Error cerrando conexion:" + e.getMessage());
        }
        
        if (ProcesadorMensaje != null) {
            ProcesadorMensaje.shutdown();
        }
        
        System.out.println("[" + Protocolo.getTimeStamp() + "] Desconectado del servidor");
    }
    
    /*
        Getters
    */
    public boolean isConectado() {
        return Conectado;
    }
    
    public String getIDJugador() {
        return IDJugador;
    }
    
    public String getNombreJugador() {
        return NombreJugador;
    }
    
    public int[] getCartonActual() {
        return CartonActual != null ? CartonActual.clone() : null;
    }
    
    public boolean[] getNumerosMarcados() {
        return NumerosMarcados.clone();
    }
    
    public String getModoJuegoActual() {
        return ModoJuegoActual;
    }
    
    public boolean isJuegoEmpezado() {
        return JuegoEmpezado;
    }
    
    /*
        Verifica si el jugador peude reclamar una linea
    */
    public boolean PuedeReclamarLinea() {
        if (CartonActual == null || NumerosMarcados == null) {
            return false;
        }
        
        //Verificar filas
        for (int fila = 0; fila < 5; fila++) {
            boolean TieneLinea = true;
            for (int col = 0; col < 5; col++) {
                int Indice = fila * 5 + col;
                if (Indice == 12) {
                    continue; //El centro
                }
                
                if (!NumerosMarcados[Indice]) {
                    TieneLinea = false;
                    break;
                }
            }
            
            if (TieneLinea) {
                return true;
            }
        }
        
        //Verificar columnas
        for (int col = 0; col < 5; col++) {
            boolean TieneLinea = true;
            for (int fila = 0; fila < 5; fila++) {
                int Indice = fila * 5 + col;
                
                if (Indice == 12) {
                   continue; //Centro 
                }
                
                if (!NumerosMarcados[Indice]) {
                    TieneLinea = false;
                    break;
                }
            }
            
            if (TieneLinea) {
                return true;
            }
        }
        
        //Verificar diagonales
        boolean Diago1 = true; //Diagonal principal
        boolean Diago2 = true; //Diagonal secundaria
        
        for (int i = 0; i < 5; i++) {
            if (i == 2) {
                continue; //Centro
            }
            
            if (!NumerosMarcados[i * 6]) {
                Diago1 = false;
            }
            if (!NumerosMarcados[i * 4 + 4]) {
                Diago2 = false;
            }
        }
        
        return Diago1 || Diago2;
    }
    
    /*
        Verifica si el jugador puede reclamar el carton completo
    */
    public boolean PuedeReclamarFull() {
        if (CartonActual == null || NumerosMarcados == null) {
            return false;
        }
        
        for (int i = 0; i < 25; i++) {
            if (i == 12) {
                continue;
            }
            
            if (!NumerosMarcados[i]) {
                return false;
            }
        }
        
        return true;
    }
}