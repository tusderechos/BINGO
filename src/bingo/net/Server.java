/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bingo.net;

/**
 *
 * @author Hp
 */

import bingo.model.Bolillero;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public class Server {
    
    public static class CartonServidor {
        private final int[] Numeros;
        private final boolean[] Marcados;
        
        public CartonServidor(int[] Nums) {
            this.Numeros = Nums.clone();
            this.Marcados = new boolean[25];
            
            this.Marcados[12] = true;
        }
        
        public void Marcar(int n) {
            if (n <= 0) {
                return;
            }
            
            for (int i = 0; i < 25; i++) {
                if (i == 12) {
                    continue;
                }
                if (Numeros[i] == n) {
                    Marcados[i] = true;
                    return;
                }
            }
        }
        
        public boolean TieneLinea() {
            //Filas
            for (int f = 0; f < 5; f++) {
                boolean ok = true;
                for (int c = 0; c < 5; c++) {
                    int idx = f * 5 + c;
                    
                    if (idx == 12) {
                        continue;
                    }
                    
                    if (!Marcados[idx]) {
                        ok = false;
                        break;
                    }
                }
                
                if (ok) {
                   return true;
                }
            }
            
            //Columnas
            for (int c = 0; c < 5; c++) {
                boolean ok = true;
                for (int f = 0; f < 5; f++) {
                    int idx = f * 5 + c;
                    
                    if (idx == 12) {
                        continue;
                    }
                    
                    if (!Marcados[idx]) {
                        ok = false;
                        break;
                    }
                }
                
                if (ok) {
                    return true;
                }
            }
            
            //Diagonales
            boolean d1 = true;
            boolean d2 = true;
            for (int i = 0; i < 5; i++) {
                int idx1 = i * 6;
                int idx2 = i * 4 + 4;
                
                if (idx1 != 12 && !Marcados[idx1]) {
                    d1 = false;
                }
                
                if (idx2 != 12 && !Marcados[idx2]) {
                    d2 = false;
                }
            }
            
            return d1 || d2;
        }
        
        public boolean TieneFull() {
            for (int i = 0; i < 25; i++) {
                if (i == 12) {
                    continue;
                }
                
                if (!Marcados[i]) {
                    return false;
                }
            }
            
            return true;
        }
    }
    
    public static final int JUGADORES_MAXIMOS = 16;
    public static final int PUERTO_DEFAULT = 12345;
    
    private ServerSocket serverSocket;
    private boolean Corriendo;
    private final ExecutorService ThreadPool;
    
    //Colecctiones para clientes conectados
    private final List<ManejoCliente> Clientes;
    private final Map<String, ManejoCliente> ClientesPorID;
    private final Set<String> NombresJugadores;
    
    //Estado del juego
    private Bolillero bolillero;
    private String ModoJuegoActual;
    private boolean JuegoEmpezado;
    private final List<Integer> HistorialNumeros;
    private final List<int[]> CartonesUsados; //Para evitar cartones repetidos
    
    //Para integracion con la UI
    private ServerCallBack serverCallBack;
    
    //Variable atomica para el empate
    private final AtomicBoolean HayGanador = new AtomicBoolean(false);
    
    /*
        Interfaz para comunicacion con la ventana del Host
    */
    public interface ServerCallBack {
        void onJugadorConectado(String NombreJugador);
        void onJugadorIdo(String NombreJugador);
        void onJuegoGanado(String NombreJugador, String TipoGanado);
        void onReclamoRecibido(String NombreJugador, String TipoGanado, boolean Valido);
    }
    
    /*
        Constructor del server
    */
    public Server() {
        this.Clientes = new ArrayList<>();
        this.ClientesPorID = new HashMap<>();
        this.NombresJugadores = new HashSet<>();
        this.ThreadPool = Executors.newCachedThreadPool();
        this.bolillero = new Bolillero();
        this.ModoJuegoActual = Protocolo.RECLAMAR_LINEA;
        this.JuegoEmpezado = false;
        this.HistorialNumeros = new ArrayList<>();
        this.CartonesUsados = new ArrayList<>();
        this.Corriendo = false;
    }
    
   /*
        Iniciar el servdor en el puerto especificado
   */
    public void StartServer(int Puerto, ServerCallBack CallBack) throws IOException {
        this.serverCallBack = CallBack;
        this.serverSocket = new ServerSocket(Puerto);
        this.Corriendo = true;
        
        System.out.println("[" + Protocolo.getTimeStamp() + "] Servidor BINGO iniciando en puerto " + Puerto);
        System.out.println("[" + Protocolo.getTimeStamp() + "] Esperando jugadores... (Maximo: " + JUGADORES_MAXIMOS + ")");
        
        ThreadPool.submit(this::AceptarClientes);
    }
    
    /*
        Pa anunciar el ganador
    */
    public void AnunciarGanador(String IDJugador, String TipoGanado) {
        String Mensaje = Protocolo.CrearMensajeGanar(IDJugador, TipoGanado);
        TransmitirMensaje(Mensaje);
        System.out.println("Ganador anunciado: " + IDJugador + " con " + TipoGanado);
        
        TerminarJuego(); //ATENCION: NO SE SI DEJAR ESTO O NO ASI QUE PORFAVOR VEANME EN EL FUTURO POR SI CUALQUIER COSA
    }
    
    /*
        Bucle principal para aceptar a nuevos clientes
    */
    private void AceptarClientes() {
        while (Corriendo && !serverSocket.isClosed()) {
            try {
                Socket ClientSocket = serverSocket.accept();
                
                //Verifiacr limite de jugadores (Thread-safe)
                synchronized (Clientes) {
                    if (Clientes.size() >= JUGADORES_MAXIMOS) {
                        //Servidor lleno - rechazar conexion
                        System.out.println("[" + Protocolo.getTimeStamp() + "] Servidor lleno. Rechazando cliente: " + ClientSocket.getRemoteSocketAddress());
                        ClientSocket.close();
                        continue;
                    }
                }
                
                //Manejador para el nuevo cliente
                ManejoCliente manejoCliente = new ManejoCliente(ClientSocket, this);
                ThreadPool.submit(manejoCliente);
                
            } catch (SocketException e) {
                if (Corriendo) {
                    System.err.println("[" + Protocolo.getTimeStamp() + "] Error en ServerSocket: " + e.getMessage());
                }
                break;
            } catch (IOException e) {
                if (Corriendo) {
                    System.err.println("[" + Protocolo.getTimeStamp() + "] Error aceptando cliente: " + e.getMessage());
                }
            }
        }
    }
    
    /*
        Anadir un cliente a la lista de conectados
    */
    public boolean AnadirCliente(ManejoCliente Cliente) {
        synchronized (Clientes) {
            if (Clientes.size() >= JUGADORES_MAXIMOS) {
                return false;
            }
            
            String IDJugador = Cliente.getIDJugador();
            String NombreJugador = Cliente.getNombreJugador();
            
            //Verificar que el nombre no este en uso
            synchronized(NombresJugadores) {
                if (NombresJugadores.contains(NombreJugador)) {
                    return false;
                }
                
                //Agregar atodas las colecciones de forma atomica
                Clientes.add(Cliente);

                synchronized(ClientesPorID) {
                    ClientesPorID.put(IDJugador, Cliente);
                }
                NombresJugadores.add(NombreJugador);
            }
            
            if (serverCallBack != null) {
                serverCallBack.onJugadorConectado(NombreJugador);
            }
            
            return true;
        }
    }
    
    /*
        Remover un cliente de la lista de conectados
    */
    public void RemoverCliente(ManejoCliente Cliente) {
        if (Cliente == null) {
            return;
        }
        
        synchronized (Clientes) {
            Clientes.remove(Cliente);
            
            String IDJugador = Cliente.getIDJugador();
            String NombreJugador = Cliente.getNombreJugador();
        
            if (IDJugador != null) {
                synchronized (ClientesPorID) {
                    ClientesPorID.remove(IDJugador);
                }
            }
            
            if (NombreJugador != null && !NombreJugador.contains("Anonimo")) {
                synchronized (NombresJugadores) {
                    NombresJugadores.remove(NombreJugador);
                }
                
                if (serverCallBack != null) {
                    serverCallBack.onJugadorIdo(NombreJugador);
                }
            }
        }
        
        //Actualizar la lista de jugadores para todos los clientes
        TransmitirListaJugadores();
    }
    
    /*
        Congifurar el modo de juego y transmitirselo a los clientes
    */
    public void setModoJuego(String ModoJuego) {
        this.ModoJuegoActual = ModoJuego;
        TransmitirMensaje(Protocolo.CrearMensajeModo(ModoJuego));
        System.out.println("[" + Protocolo.getTimeStamp() + "] El modo de juego ha cambiado a " + ModoJuego);
    }
    
    /*
        Iniciar el juego y notificar a todos los clientes
    */
    public void EmpezarJuego() {
        this.JuegoEmpezado = true;
        HayGanador.set(false);
        TransmitirMensaje(Protocolo.CrearMensajeInicio());
        System.out.println("[" + Protocolo.getTimeStamp() + "] El juego ha empezado! El modo de juego es: " + ModoJuegoActual);
    }
    
    /*
        Saca una nueva pelota del bolillero y se la anuncia a los clientes
    */
    public int SacarPelota() {
        if (!JuegoEmpezado) {
            System.err.println("[" + Protocolo.getTimeStamp() + "] Error: El juego no ha comenzado");
            return -1;
        }
        
        if (!bolillero.TieneMasPelotas()) {
            System.out.println("[" + Protocolo.getTimeStamp() + "] No hay mas pelotas en el bolillero");
            return -1;
        }
        
        int Numero = bolillero.MostrarPelota();
        
        //Sincronizar el acceso al historial
        synchronized(HistorialNumeros) {
            HistorialNumeros.add(Numero);
        }
        
        //Marcar en todos los cartones del servidor
        synchronized (Clientes) {
            for (ManejoCliente mc : Clientes) {
                Server.CartonServidor cs = mc.getCartonServidor();
                if (cs != null) {
                    cs.Marcar(Numero);
                }
            }
        }
        
        TransmitirNumero(Numero);
        System.out.println("[" + Protocolo.getTimeStamp() + "] Pelota sacada: " + Numero);
        
        return Numero;
    }
    
    /*
        Anuncia un numero a todos los clientes conectados
    */
    public void TransmitirNumero(int Numero) {
        String Mensaje = Protocolo.CrearMensajeNumero(Numero);
        TransmitirMensaje(Mensaje);
    }
    
    /*
        Enviar un mensaje a los clientes conectados
    */
    public void TransmitirMensaje(String Mensaje) {
        System.out.println("[" + Protocolo.getTimeStamp() + "] Transmision: " + Mensaje);
        
        //Crear copia thread-safe para evitar problemas feos
        List<ManejoCliente> CopiaClientes;
        synchronized (Clientes) {
            CopiaClientes = new ArrayList<>(Clientes);
        }
        
        for (ManejoCliente Cliente : CopiaClientes) {
            if (Cliente.isConectado()) {
                Cliente.MandarMensaje(Mensaje);
            } else {
                RemoverCliente(Cliente);
            }
        }
    }
    
    /*
        Transmitir la lsita actualizada de jugadores s todos los clientes
    */
    public void TransmitirListaJugadores() {
        List<String> NombresJugadoresActivos = new ArrayList<>();
        
        synchronized (Clientes) {
            for (ManejoCliente Cliente : Clientes) {
                if (Cliente.isConectado() && Cliente.getNombreJugador() != null) {
                    NombresJugadoresActivos.add(Cliente.getNombreJugador());
                }
            }
        }
        
        String[] ArregloNombres = NombresJugadoresActivos.toArray(new String[0]);
        String Mensaje = Protocolo.CrearMensajeListaJugadores(ArregloNombres);
        TransmitirMensaje(Mensaje);
    }
    
    /*
        Validar un reclamo de linea o carton completo
    */
    public boolean ValidarReclamo(String IDJugador, String TipoReclamo, ManejoCliente Reclamador) {        
        if (!JuegoEmpezado) {
            Reclamador.MandarMensaje(Protocolo.CrearMensajeError("El juego no ha empezado"));
            return false;
        }
        
        if (Protocolo.RECLAMAR_LINEA.equals(TipoReclamo) && !Protocolo.RECLAMAR_LINEA.equals(ModoJuegoActual)) {
            Reclamador.MandarMensaje(Protocolo.CrearMensajeError("El modo actual no permite reclamar LINEA"));
            return false;
        }
        if (Protocolo.RECLAMAR_FULL_HOUSE.equals(TipoReclamo) && !Protocolo.RECLAMAR_FULL_HOUSE.equals(ModoJuegoActual)) {
            Reclamador.MandarMensaje(Protocolo.CrearMensajeError("El modo actual no permite reclamar FULL HOUSE"));
            return false;
        }
        
        //Busqueda lineal del reclamador por ID
        ManejoCliente Real = BuscarClientePorIDLineal(IDJugador);
        
        if (Real == null) {
            Reclamador.MandarMensaje(Protocolo.CrearMensajeError("ID de jugador no valido"));
            return false;
        }
        
        Server.CartonServidor cs = Real.getCartonServidor();
        
        if (cs == null) {
            Reclamador.MandarMensaje(Protocolo.CrearMensajeError("No hay carton asociado"));
            return false;
        }
        
        boolean Valido = false;
        if (Protocolo.RECLAMAR_LINEA.equals(TipoReclamo)) {
            Valido = cs.TieneLinea();
        } else if (Protocolo.RECLAMAR_FULL_HOUSE.equals(TipoReclamo)) {
            Valido = cs.TieneFull();
        } else {
            Reclamador.MandarMensaje(Protocolo.CrearMensajeError("Tipo de reclamo invalido: " + TipoReclamo));
            return false;
        }
        
        if (serverCallBack != null) {
            serverCallBack.onReclamoRecibido(Real.getNombreJugador(), TipoReclamo, Valido);
        }
        
        if (!Valido) {
            Reclamador.MandarMensaje(Protocolo.CrearMensajeError("Reclamo invalido"));
            return false;
        }
        
        if (!HayGanador.compareAndSet(false, true)) {
            Reclamador.MandarMensaje(Protocolo.CrearMensajeError("Ya existe un ganador"));
            return false;
        }
        
        TransmitirMensaje(Protocolo.CrearMensajeGanar(IDJugador, TipoReclamo));
        
        if (serverCallBack != null) {
            serverCallBack.onJuegoGanado(Real.getNombreJugador(), TipoReclamo);
        }
        
        TerminarJuego();
        
        return true;
    }
    
    /*
        Termina el juego actual
    */
    public void TerminarJuego() {
        TransmitirMensaje(Protocolo.CrearMensajeFin());
        JuegoEmpezado = false;
        System.out.println("[" + Protocolo.getTimeStamp() + "] El juego ha terminado");
    }
    
    /*
        Reinicia el juego para una nueva partida
    */
    public void ReiniciarJuego() {
        bolillero = new Bolillero();
        
        synchronized (HistorialNumeros) {
            HistorialNumeros.clear();
        }
        
        synchronized (CartonesUsados) {
            CartonesUsados.clear();
        }
        
        JuegoEmpezado = false;
        HayGanador.set(false);
        
        //Avisar a todo el mundo que el juego de esta reiniciando
        TransmitirMensaje(Protocolo.CrearMensajeReinicio());
        
        //Enviar un nuevo carton unico a cada clioente conectado
        List<ManejoCliente> Copia;
        synchronized (Clientes) {
            Copia = new ArrayList<>(Clientes);
        }
        for (ManejoCliente c : Copia) {
            if (!c.isConectado()) {
                continue;
            }
            
            int[] Numeros = GenerarCartonUnico();
            c.MandarMensaje(Protocolo.CrearMensajeCarton(Numeros));
            
            //Reenviar el modo actual
            c.MandarMensaje(Protocolo.CrearMensajeModo(ModoJuegoActual));
        }
        
        System.out.println("[" + Protocolo.getTimeStamp() + "] Reiniciando el juego");
    }
    
    /*
        Genera un carton unico de 25 numeros
    */
    public int[] GenerarCartonUnico() {
        int[] Carton;
        int Intentos = 0;
        final int IntentosMaximos = 1000;
        
        synchronized (CartonesUsados) {
            do {                
                Carton = GenerarCartonRandom();
                Intentos++;
                
                if (Intentos > IntentosMaximos) {
                    System.err.println("[" + Protocolo.getTimeStamp() + "] Advertencia: Maximo de intentos alcanzados para generar un carton unico");
                    break;
                }
            } while (isCartonDuplicado(Carton));
            
            //Agregar a la lista de cartones usados
            CartonesUsados.add(Carton.clone());
        }
        
        return Carton;
    }
    
    /*
        Genera un carton aleatorio siguiendo las reglas del bingo
    */
    private int[] GenerarCartonRandom() {
        int[] Carton = new int[25];
        Random random = new Random();
        
        //Columna B (1 - 15)
        Set<Integer> UsadoEnColumna = new HashSet<>();
        for (int i = 0; i < 5; i++) {
            int Num;
            do {                
                Num = random.nextInt(15) + 1;
            } while (UsadoEnColumna.contains(Num));
            UsadoEnColumna.add(Num);
            Carton[i * 5] = Num;
        }
        
        //Columna I (16 - 30)
        UsadoEnColumna.clear();
        for (int i = 0; i < 5; i++) {
            int Num;
            do {                
                Num = random.nextInt(15) + 16;
            } while (UsadoEnColumna.contains(Num));
            UsadoEnColumna.add(Num);
            Carton[i * 5 + 1] = Num;
        }
        
        //Columna N (31 - 45) - aqui es donde sale la posicion central gratis
        UsadoEnColumna.clear();
        for (int i = 0; i < 5; i++) {
            
            if (i == 2) {
                Carton[i * 5 + 2] = 0; //Centro libre
                continue;
            }
            
            int Num;
            do {                
                Num = random.nextInt(15) + 31;
            } while (UsadoEnColumna.contains(Num));
            UsadoEnColumna.add(Num);
            Carton[i * 5 + 2] = Num;
        }
        
        //Columna G (46 - 60)
        UsadoEnColumna.clear();
        for (int i = 0; i < 5; i++) {
            int Num;
            do {                
                Num = random.nextInt(15) + 46;
            } while (UsadoEnColumna.contains(Num));
            UsadoEnColumna.add(Num);
            Carton[i * 5 + 3] = Num;
        }
        
        //Columna O (61 - 75)
        UsadoEnColumna.clear();
        for (int i = 0; i < 5; i++) {
            int Num;
            do {                
                Num = random.nextInt(15) + 61;
            } while (UsadoEnColumna.contains(Num));
            UsadoEnColumna.add(Num);
            Carton[i * 5 + 4] = Num;
        }
        
        return Carton;
    }
    
    /*
        Verificar si un carton ya fue generado anteriormente
    */
    private boolean isCartonDuplicado(int[] Carton) {
        //Este metodo se llama dentro de un bloque synchonized
        for (int[] cartonesUsados : CartonesUsados) {
            if (Arrays.equals(Carton, cartonesUsados)) {
                return true;
            }
        }
        
        return false;
    }
    
    /*
        Detiene el servidor y cierra todas las conexiones
    */
    public void PararServidor() {
        Corriendo = false;
        
        System.out.println("[" + Protocolo.getTimeStamp() + "] Deteniendo servidor...");
        
        //Notificar fin de juego a todos los clientes
        TransmitirMensaje(Protocolo.CrearMensajeFin());
        
        //Cerrar todas las conexiones de clientes
        List<ManejoCliente> CopiaClientes;
        synchronized (Clientes) {
            CopiaClientes = new ArrayList<>(Clientes);
            Clientes.clear();
        }
        
        for (ManejoCliente Cliente : CopiaClientes) {
            Cliente.ForzarDesconectar();
        }
        
        //Limpiar todas las colecciones
        synchronized (ClientesPorID) {
            ClientesPorID.clear();
        }
        synchronized (NombresJugadores) {
            NombresJugadores.clear();
        }
        
        //Cerrar el socket
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            System.err.println("[" + Protocolo.getTimeStamp() + "] Error cerrando ServerSocket: " + e.getMessage());
        }
        
        //Apagar el thread pool
        ThreadPool.shutdown();
        
        System.out.println("[" + Protocolo.getTimeStamp() + "] Servidor detenido");
    }
    
    /*
        GETTERS
    */
    
    /*
        Numero actual de jugadores conectados
    */
    public int getCuentaJugadores() {
        synchronized (Clientes) {
            return Clientes.size();
        }
    }
    
    /*
        Verificar si el nombre del jugador ya esta en uso
    */
    public boolean isNombreJugadorUsado(String NombreJugador) {
        synchronized (Clientes) {
           for (ManejoCliente mc : Clientes) {
               if (NombreJugador.equals(mc.getNombreJugador())) {
                   return true;
               }
           }
        }
        
        return false;
    }
    
    /*
        Modo de juego actual
    */
    public String getModoJuegoActual() {
        return ModoJuegoActual;
    }
    
    /*
        Verificar si el juego ha comenzado
    */
    public boolean isJuegoEmpezado() {
        return JuegoEmpezado;
    }
    
    /*
        Verificar si el servidor esta en ejecucion
    */
    public boolean isCorriendo() {
        return Corriendo;
    }
    
    /*
        Historial de numeros sacados
    */
    public int[] getHistorialNumeros() {
        synchronized (HistorialNumeros) {
            return HistorialNumeros.stream().mapToInt(i -> i).toArray();
        }
    }
    
    /*
        Lista de nombres de jugadores conectados
    */
    public String[] getNombresJugadoresConectados() {
        synchronized (Clientes) {
            return Clientes.stream().filter(Cliente -> Cliente.isConectado() && Cliente.getJugador() != null).map(ManejoCliente::getNombreJugador).toArray(String[]::new);
        }
    }
    
    /*
        Numeros de peltoas restantes en el bombo
    */
    public int getPelotasRestantes() {
        return bolillero.getCuentaPelotasRestantes();
    }
    
    /*
        Obtiene un cleinte por su ID de jugador
    */
    public ManejoCliente getClientePorIDJugador(String IDJugador) {
        synchronized (ClientesPorID) {
            return ClientesPorID.get(IDJugador);
        }
    }
    
    private ManejoCliente BuscarClientePorIDLineal(String ID) {
        synchronized (Clientes) {
            for (ManejoCliente mc : Clientes) {
                if (ID != null && ID.equals(mc.getIDJugador())) {
                    return mc;
                }
            }
        }
        
        return null;
    }
    
    /*
        Callback setter para la integracion con las ventanas de UI
    */
    public void setServerCallBack(ServerCallBack CallBack) {
        this.serverCallBack = CallBack;
    }
}
