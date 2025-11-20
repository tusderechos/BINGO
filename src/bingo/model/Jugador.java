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

public class Jugador {
    private final String ID;
    private final String Nombre;
    private BingoCard Carton;
    private boolean GanarLinea;
    private boolean GanarFull;
    
    public Jugador(String Nombre) {
        this.ID = UUID.randomUUID().toString().substring(0, 8);
        this.Nombre = Nombre;
        this.Carton = null;
        this.GanarLinea = false;
        this.GanarFull = false;
    }
    
    public String getID() {
        return ID;
    }
    
    public String getNombre() {
        return Nombre;
    }
    
    public BingoCard getCarton() {
        return Carton;
    }
    
    public void setCarton(BingoCard Carton) {
        this.Carton = Carton;
    }
    
    public boolean GanarLinea() {
        return GanarLinea;
    }
    
    public void setGanarLinea(boolean Ganar) {
        this.GanarLinea = Ganar;
    }
    
    public boolean GanarFull() {
        return GanarFull;
    }
    
    public void setGanarFull(boolean Ganar) {
        this.GanarFull = Ganar;
    }
    
    
    @Override
    public String toString() {
        return Nombre + " (" + ID + ") ";
    }
}
 