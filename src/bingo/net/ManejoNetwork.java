/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bingo.net;

/**
 *
 * @author Hp
 */

import java.io.IOException;

public class ManejoNetwork {
    public Server server;
    private Cliente cliente;
    private boolean esHost;
    
    //Referencias para un callback
    private Object VentanaHost;
    private Object VentanaCliente;
    
    public ManejoNetwork() {
        this.esHost = false;
    }
    
    /*
        Inicia como servidor
    */
    public boolean IniciarComoHost(int Puerto, Server.ServerCallBack Callback) {
        this.esHost = true;
        
        try {
            server = new Server();
            server.StartServer(Puerto, Callback);
            return true;
        } catch (IOException e) {
            System.err.println("[" + Protocolo.getTimeStamp() + "] Error iniciando servidor: " + e.getMessage());
            return false;
        }
    }
    
    /*
        Configura el modo de juego
    */
    public void ConfigurarModoJuego(String Modo) {
        if (server != null) {
            server.setModoJuego(Modo);
        }
    }
    
    /*
        Inicia el juego
    */
    public void EmpezarJuego() {
        if (server != null) {
            server.EmpezarJuego();
        }
    }
    
    /*
        Saca una pelota del bolillero
    */
    public int SacarPelota() {
        if (server != null) {
            return server.SacarPelota();
        }
        return -1;
    }
    
    /*
        Termina el juego actual
    */
    public void TerminarJuego() {
        if (server != null) {
            server.TerminarJuego();
        }
    }
    
    /*
        Reinicia el juego
    */
    public void ReiniciarJuego() {
        if (server != null) {
            server.ReiniciarJuego();
        }
    }
    
    /*
        Para el servidor
    */
    public void PararServidor() {
        if (server != null) {
            server.PararServidor();
            server = null;
        }
        esHost = false;
    }
    
    /*
        Metodos de Cliente
    */
    
    /*
        Conecta como cliente
    */
    public boolean ConectarComoCliente(String Host, int Puerto, String NombreJugador, Cliente.ClientCallback Callback) {
        this.esHost = false;
        
        cliente = new Cliente();
        return cliente.Conectado(Host, Puerto, NombreJugador, Callback);
    }
    
    /*
        Envia reclamos al servidor
    */
    public boolean EnviarReclamo(String TipoReclamo) {
        if (cliente != null) {
            return cliente.MandarReclamo(TipoReclamo);
        }
        return false;
    }
    
    /*
        Desconecta del servidor
    */
    public void Desconectar() {
        if (cliente != null) {
            cliente.Desconectar();
            cliente = null;
        }
        esHost = false;
    }
    
    /*
        Getters pal Estado
    */
    
    public boolean esHost() {
        return esHost;
    }
    
    public boolean EstaConectado() {
        if (esHost && server != null) {
            return server.isCorriendo();
        } else if (cliente != null) {
            return cliente.isConectado();
        }
        
        return false;
    }
    
    public boolean isJuegoEmpezado() {
        if (esHost && server != null) {
            return server.isJuegoEmpezado();
        } else if (cliente != null) {
            return cliente.isJuegoEmpezado();
        }
        
        return false;
    }
    
    /*
        Getters pal servidor
    */
    
    public String getIDJugador() {
        return cliente != null ? cliente.getIDJugador() : null;
    }
    
    public String getNombreJugador() {
        return cliente != null ? cliente.getNombreJugador() : null;
    }
    
    public int[] getCartonActual() {
        return cliente != null ? cliente.getCartonActual() : null;
    }
    
    public boolean[] getNumerosMarcados() {
        return cliente != null ? cliente.getNumerosMarcados() : null;
    }
    
    public boolean PuedeReclamarLinea() {
        return cliente != null && cliente.PuedeReclamarLinea();
    }
    
    public boolean PuedeReclamarFull() {
        return cliente != null && cliente.PuedeReclamarFull();
    }
    
    /*
        Metodos de limpieza
    */
    
    public void Limpiar() {
        if (esHost && server != null) {
            PararServidor();
        } else if (cliente != null) {
            Desconectar();
        }
    }
}
