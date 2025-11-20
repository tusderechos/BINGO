/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bingo.net;

/**
 *
 * @author Hp
 */

import bingo.model.Jugador;
import bingo.net.Server;
import java.io.*;
import java.net.Socket;
import java.net.SocketException;

public class ManejoCliente extends Thread {
    private final Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private final Server server;
    private Jugador jugador;
    private String IDJugador;
    private boolean Conectado;
    private Server.CartonServidor cartonServidor;
    
    public ManejoCliente(Socket socket, Server server) {
        this.socket = socket;
        this.server = server;
        this.Conectado = false;
        
        try {
            this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            this.out = new PrintWriter(socket.getOutputStream(), true);
            this.Conectado = true;
            
            System.out.println("[" + Protocolo.getTimeStamp() + "] Nuevo cliente conectado desde: " + socket.getRemoteSocketAddress());
        } catch (Exception e) {
            System.err.println("[" + Protocolo.getTimeStamp() + "] Error al configurar streams del cliente: " + e.getMessage());
            Desconectar();
        }
    }
    
    /*
        Bucle principal del hilo - procesar mensajes del cliente
    */
    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
            Conectado = true;
            
            System.out.println("[" + Protocolo.getTimeStamp() + "] Cliente conectado desde: " + socket.getRemoteSocketAddress() + " - ID: " + IDJugador);
            
            //Bucle principal de lectura de mensajes
            String Mensaje;
            while (Conectado && (Mensaje = in.readLine()) != null) {
                System.out.println("[" + Protocolo.getTimeStamp() + "] Mensaje recibido de " + getNombreJugador() + ": " + Mensaje);
                ProcesarMensaje(Mensaje);
            }
        } catch (SocketException e) {
            if (Conectado) {
                System.out.println("[" + Protocolo.getTimeStamp() + "] Cliente " + getNombreJugador() + " desconectado: " + e.getMessage());
            }
        } catch (IOException e) {
            if (Conectado) {
                System.err.println("[" + Protocolo.getTimeStamp() + "] Error de E/S con cliente " + getNombreJugador() + ": " + e.getMessage());
            }
        } finally {
            Desconectar();
        }
    }
    
    /*
        Procesa un mensaje recibido del ciente
    */
    private void ProcesarMensaje(String Mensaje) {
        String[] Partes = Protocolo.ParsearMensaje(Mensaje);
        
        if (Partes.length == 0) {
            MandarMensaje(Protocolo.CrearMensajeError("Mensaje vacio"));
            return;
        }
        
        String Comando = Partes[0].trim();
        
        switch(Comando) {
            case Protocolo.UNIRSE:
                ManejarMensajeUnirse(Partes);
                break;
            case Protocolo.RECLAMAR:
                ManejarMensajeReclamar(Partes);
                break;
            default:
                System.err.println("[" + Protocolo.getTimeStamp() + "] Comando desconocido de " + getNombreJugador() + ": " + Comando);
                MandarMensaje(Protocolo.CrearMensajeError("Comando desconocido: " + Comando));
                break;
        }
    }
    
    /*
        Maneja el mensaje Unirse del Cliente
    */
    public void ManejarMensajeUnirse(String[] Partes) {
        if (Partes.length < 2) {
            MandarMensaje(Protocolo.CrearMensajeError("Formato UNIRSE incorrecto. Uso: UNIRSE|NombreJugador"));
            return;
        }
        
        if (jugador != null) {
            MandarMensaje(Protocolo.CrearMensajeError("Ya estas registrado como " + jugador.getNombre()));
            return;
        }
        
        String NombreJugador = Partes[1].trim();
        
        if (NombreJugador.isEmpty()) {
            MandarMensaje(Protocolo.CrearMensajeError("El nombre del jugador no puede estar vacio"));
            return;
        }
        
        //Validar que el nombre no este en uso
        if (server.isNombreJugadorUsado(NombreJugador)) {
            MandarMensaje(Protocolo.CrearMensajeError("El nombre '" + NombreJugador + "' ya esta en uso"));
            return;
        }
        
        //Validar limite de jugadores
        if (server.getCuentaJugadores() >= Server.JUGADORES_MAXIMOS) {
            MandarMensaje(Protocolo.CrearMensajeError("Servidor lleno. Maximo " + Server.JUGADORES_MAXIMOS + " jugadores"));
            return;
        }
        
        //Crear jugador y el ID
        this.IDJugador = Protocolo.GenerarIDJugador(NombreJugador);
        this.jugador = new Jugador(NombreJugador);
        
        if (server.AnadirCliente(this)) {
            //Enviar confirmacion de bienvenida
            MandarMensaje(Protocolo.CrearMensajeBienvenido(IDJugador));
            
            //Generar y enviar un carton unico
            int[] NumerosCarton = server.GenerarCartonUnico();
            Server.CartonServidor cs = new Server.CartonServidor(NumerosCarton);
            
            //Enviar historial si el juego ya comenzo
            int[] Historial = server.getHistorialNumeros();
            for (int n : Historial) {
                cs.Marcar(n);
            }
            
            //Guardar el carton del lado del servidor para este cliente
            this.setCartonServidor(cs);
            
            //Enviar al cliente su carton y modo actual
            MandarMensaje(Protocolo.CrearMensajeCarton(NumerosCarton));
            MandarMensaje(Protocolo.CrearMensajeModo(server.getModoJuegoActual()));
            
            //Si el juego ya esta empezado, se le indica que ya esta en curso
            if (server.isJuegoEmpezado()) {
                MandarMensaje(Protocolo.CrearMensajeInicio());
            }
            
            //Enviar historial
            if (Historial.length > 0) {
                MandarMensaje(Protocolo.CrearMensajeHistorial(Historial));
            }
            
            //Notificar a todos los clientes sobre la lista actualizada :D
            server.TransmitirListaJugadores();
            
            System.out.println("[" + Protocolo.getTimeStamp() + "] Jugador " + NombreJugador + " se unio al juego (ID: " + IDJugador + ")");
        } else {
            MandarMensaje(Protocolo.CrearMensajeError("No se pudo unir al juego"));
        }
    }
    
    /*
        Manejar los mensajes de RECLAMAR del cliente
    */
    private void ManejarMensajeReclamar(String[] Partes) {
        if (Partes.length < 3) {
            MandarMensaje(Protocolo.CrearMensajeError("Formato RECLAMAR incorrecto. Uso: RECLAMAR|IDJugador|LINEA|FULL"));
            return;
        }
        
        if (jugador == null) {
            MandarMensaje(Protocolo.CrearMensajeError("Debes unirte al juego primero"));
            return;
        }
        
        String ReclamarIDJugador = Partes[1].trim();
        String TipoReclamar = Partes[2].trim();
        
        //Validar que sea el jugado correcto
        if (!IDJugador.equals(ReclamarIDJugador)) {
            MandarMensaje(Protocolo.CrearMensajeError("ID de jugador incorrecto"));
            return;
        }
        
        server.ValidarReclamo(IDJugador, TipoReclamar, this);
    }
    
    /*
        Envia un mensaje al cliente
    */
    public void MandarMensaje(String Mensaje) {
        if (out != null && Conectado) {
            out.println(Mensaje);
            System.out.println("[" + Protocolo.getTimeStamp() + "] Enviado a " + getNombreJugador() + ": " + Mensaje);
        }
    }
    
    /*
        Desconecta y limpira recursos del cliente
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
            System.err.println("[" + Protocolo.getTimeStamp() + "] Error al cerrar conexion: " + e.getMessage());
        }
        
        //Notificar al servidor que el cliente se desconecto (quien se desconecta hoy en dia)
        if (server != null) {
            server.RemoverCliente(this);
        }
        
        System.out.println("[" + Protocolo.getTimeStamp() + "] Cliente " + getNombreJugador() + " desconectado");
    }
    
    /*
        Verificar que el cliente este conectado
    */
    public boolean isConectado() {
        return Conectado && !socket.isClosed();
    }
    
    public Jugador getJugador() {
        return jugador;
    }
    
    public String getIDJugador() {
        return IDJugador;
    }
    
    public String getNombreJugador() {
        return (jugador != null) ? jugador.getNombre() : "Anonimo";
    }
    
    public Socket getSocket() {
        return socket;
    }
    
    /*
        Finaliza la conexion de manera forzada
    */
    public void ForzarDesconectar() {
        Conectado = false;
        interrupt();
        Desconectar();
    }
    
    public void setCartonServidor(Server.CartonServidor cs) {
        this.cartonServidor = cs;
    }
    
    public Server.CartonServidor getCartonServidor() {
        return cartonServidor;
    }
}
 