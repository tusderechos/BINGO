/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bingo.model;

/**
 *
 * @author Hp
 */

import java.util.*;

public class Bolillero {
    private final List<Integer> PelotasDisponibles;
    private final List<Integer> PelotasMostradas;
    private final Random random;
    
    public Bolillero() {
        this.PelotasDisponibles = new ArrayList<>();
        this.PelotasMostradas = new ArrayList<>();
        this.random = new Random();
        
        //Inicializar con numero del 1 al 75
        for (int i = 1; i <= 75; i++) {
            PelotasDisponibles.add(i);
        }
    }
    
    public Integer MostrarPelota() {
        if (PelotasDisponibles.isEmpty()) {
            return null; //Porque no hay mas pelotas
        }
        
        int Indice = random.nextInt(PelotasDisponibles.size());
        Integer Pelota = PelotasDisponibles.remove(Indice);
        PelotasMostradas.add(Pelota);
        
        return Pelota;
    }
    
    public boolean TieneMasPelotas() {
        return !PelotasDisponibles.isEmpty();
    }
    
    public List<Integer> getPelotasMostradas() {
        return new ArrayList<>(PelotasMostradas);
    }
    
    public int getMostradasPelotas() {
        return PelotasMostradas.size();
    }
    
    public int getCuentaPelotasRestantes() {
        return PelotasDisponibles.size();
    }
    
    public String getUltimaPelotaConLetra() {
        if (PelotasMostradas.isEmpty()) {
            return "";
        }
        
        int Pelota = PelotasMostradas.get(PelotasMostradas.size() - 1);
        String Letra;
        
        if (Pelota <= 15) {
            Letra = "B";
        } else if (Pelota <= 30) {
            Letra = "I";
        } else if (Pelota <= 45) {
            Letra = "N";
        } else if (Pelota <= 60) {
            Letra = "G";
        } else if (Pelota <= 75) {
            Letra = "O";
        } else {
            Letra = "X";
        }
        
        return Letra + " - " + Pelota;
    }
    
    public void Resetear() {
        PelotasDisponibles.clear();
        PelotasMostradas.clear();
        
        for (int i = 1; i <= 75; i++) {
            PelotasDisponibles.add(i);
        }
    }
}
