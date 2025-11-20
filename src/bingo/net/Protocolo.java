/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bingo.net;

/**
 *
 * @author Hp
 */

import java.util.Arrays;
import java.util.stream.Collectors;

public class Protocolo {
    
    //Constantes de comandos - Cliente al Servidor
    public static final String UNIRSE = "UNIRSE";
    public static final String RECLAMAR = "RECLAMAR";
    
    //Constantes de comandos - Servidor al Cliente
    public static final String BIENVENIDO = "BIENVENIDO";
    public static final String CARTON = "CARTON";
    public static final String MODO = "MODO";
    public static final String INICIO = "INICIO";
    public static final String NUMERO = "NUMERO";
    public static final String HISTORIAL = "HISTORIAL";
    public static final String GANA = "GANA";
    public static final String FIN = "FIN";
    public static final String ERROR = "ERROR";
    public static final String LISTA_JUGADORES = "LISTA_JUGADORES";
    
    //Tipos de reclamo y respuesta
    public static final String RECLAMAR_LINEA = "LINEA";
    public static final String RECLAMAR_FULL_HOUSE = "FULL_HOUSE";
    public static final String RECLAMAR_RESPUESTA = "RECLAMAR_RESPUESTA";
    
    //Reinicio
    public static final String REINICIO = "REINICIO";
    
    //Separacion
    private static final String SEPARADOR = "|";
    
    
    
    public static String[] ParsearMensaje(String Mensaje) {
        if (Mensaje == null || Mensaje.trim().isEmpty()) {
            return new String[0];
        }
        return Mensaje.trim().split("\\|");
    }
    
    /*
        Mensaje de Unirse
    */
    public static String CrearMensajeUnirse(String NombreJugador) {
        return UNIRSE + SEPARADOR + NombreJugador;
    }
    
    /*
        Mensaje de Bienvenida
    */
    public static String CrearMensajeBienvenido(String IDJugador) {
        return BIENVENIDO + SEPARADOR + IDJugador;
    }
    
    /*
        Mensaje de Carton
    */
    public static String CrearMensajeCarton(int[] NumerosCarton) {
        if (NumerosCarton.length != 25) {
            throw new IllegalArgumentException("El carton debe tener exactamente 25 numeros");
        }
        String Numeros = Arrays.stream(NumerosCarton).mapToObj(String::valueOf).collect(Collectors.joining(","));
        
        return CARTON + SEPARADOR + Numeros;
    }
    
    /*
        Mensaje de indicacion de modo de juego
    */
    public static String CrearMensajeModo(String ModoJuego) {
        return MODO + SEPARADOR + ModoJuego;
    }
    
    /*
        Mensaje de inicio
    */
    public static String CrearMensajeInicio() {
        return INICIO;
    }
    
    /*
        Mensaje de numero con cada pelota sacada
    */
    public static String CrearMensajeNumero(int Numero) {
        return NUMERO + SEPARADOR + Numero;
    }
    
    /*
        Mensaje de historial de pelotas sacada
    */
    public static String CrearMensajeHistorial(int[] Historial) {
        if (Historial.length == 0) {
            return HISTORIAL + SEPARADOR;
        }
        String Numeros = Arrays.stream(Historial).mapToObj(String::valueOf).collect(Collectors.joining(","));
        
        return HISTORIAL + SEPARADOR + Numeros;
    }
    
    /*
        Mensaje para reclamar linea o carton completo
    */
    public static String CrearMensajeReclamar(String IDjugador, String TipoReclamo) {
        return RECLAMAR + SEPARADOR + IDjugador + SEPARADOR + TipoReclamo;
    }
    
    /*
        Mensaje de ganar
    */
    public static String CrearMensajeGanar(String IDJugador, String TipoGanar) {
        return GANA + SEPARADOR + IDJugador + SEPARADOR + TipoGanar;
    }
    
    /*
        Mensaje pa terminar el juego
    */
    public static String CrearMensajeFin() {
        return FIN;
    }
    
    /*
        Mensaje de Error
    */
    public static String CrearMensajeError(String MensajeError) {
        return ERROR + SEPARADOR + MensajeError;
    }
    
    /*
        Mensaje de lista de jugadores conectados
    */
    public static String CrearMensajeListaJugadores(String[] NombresJugadores) {
        if (NombresJugadores.length == 0) {
            return LISTA_JUGADORES + SEPARADOR;
        }
        String Nombres = String.join(",", NombresJugadores);
        
        return LISTA_JUGADORES + SEPARADOR + Nombres;
    }
    
    /*
        Mensaje de respuesta al reclamo
    */
    public static String CrearMensajeReclamarRespuesta(boolean Aceptado) {
        return RECLAMAR_RESPUESTA + SEPARADOR + (Aceptado ? "ACEPTADO" : "RECHAZADO");
    }
    
    /*
        Mensaje de Reinicio
    */
    public static String CrearMensajeReinicio() {
        return REINICIO;
    }
    
    /*
        Parsear los numeros de un carton
    */
    public static int[] ParsearNumerosCarton(String DataCarton) {
        if (DataCarton == null || DataCarton.trim().isEmpty()) {
            return new int[0];
        }
        String[] NumerosString = DataCarton.split(",");
        int[] Numeros = new int[NumerosString.length];
        
        for (int i = 0; i < NumerosString.length; i++) {
            Numeros[i] = Integer.parseInt(NumerosString[i].trim());
        }
        
        return Numeros;
    }
    
    /*
        Parsear el historial de numeros desde del mensaje de historial
    */
    public static int[] ParsearHistorial(String DataHistorial) {
        if (DataHistorial == null || DataHistorial.trim().isEmpty()) {
            return new int[0];
        }
        return ParsearNumerosCarton(DataHistorial); //Tienen ls misma logica de parsear y no m quiero complicar
    }
    
    /*
        Parsear la lista de jugadores desde el mensaje de lista_jugadores
    */
    public static String[] ParsearListaJugadores(String DataJugador) {
        if (DataJugador == null || DataJugador.trim().isEmpty()) {
            return new String[0];
        }
        return DataJugador.split(",");
    }
    
    /*
        Validar si un comando el valido
    */
    public static boolean isComandoValido(String Comando) {
        return Comando != null && (Comando.equals(UNIRSE) || Comando.equals(RECLAMAR) || Comando.equals(BIENVENIDO) || Comando.equals(CARTON) || 
                Comando.equals(MODO) || Comando.equals(INICIO) || Comando.equals(NUMERO) || Comando.equals(HISTORIAL) || Comando.equals(GANA) || 
                Comando.equals(FIN) || Comando.equals(ERROR) || Comando.equals(LISTA_JUGADORES));
    }
    
    /*
        Obtener tiempos para el log
    */
    public static String getTimeStamp() {
        return java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"));
    }
    
    /*
        Generar un ID unico para cada jugador basado en el tiemstamp y en su nombre
    */
    public static String GenerarIDJugador(String NombreJugador) {
        //Crear ID basado en el nombre mas el timestamp + un numero aleatorio
        String Timestamp = String.valueOf(System.currentTimeMillis()).substring(8); //Ultimos 5 digitos
        String NombreLimpio = NombreJugador.replaceAll("[^A-Za-z0-9]", "").toUpperCase();
        
        //Limitar el nombre a 8 caracteres
        if (NombreLimpio.length() > 8) {
            NombreLimpio = NombreLimpio.substring(0, 8);
        }
        
        //Generar numero aleatorio de 2 digitos
        int NumeroAleatorio = (int) (Math.random() * 100);
        
        return NombreJugador + "_" + Timestamp + "_" + String.format("%02d", NumeroAleatorio);
    }
}
