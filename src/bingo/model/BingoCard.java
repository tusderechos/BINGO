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

public final class BingoCard {
    private final int[][] Tablero;
    private final boolean[][] Marcados;
    
    public BingoCard() {
        this.Tablero = new int[5][5];
        this.Marcados = new boolean[5][5];
        GenerarCarton();
        
        //Marcar la casilla central diunsolo ya que esta libre
        Marcados[2][2] = true;
    }
    
    //Constructor que recrea un carton desde un arreglo
    public BingoCard(int[] Valores) {
        this.Tablero = new int[5][5];
        this.Marcados = new boolean[5][5];
        
        int Indice = 0;
        
        for (int fila = 0; fila < 5; fila++) {
            for (int col = 0; col < 5; col++) {
                Tablero[fila][col] = Valores[Indice++];
            }
        }
        
        //Marcar la maldita casilla central
        Marcados[2][2] = true;
    }
    
    private void GenerarCarton() {
        Random random = new Random();
        
        //Generar numeros por columnas segun los rangos de cada letra de bingo
        for (int col = 0; col < 5; col++) {
            Set<Integer> NumerosUsados = new HashSet<>();
            
            int RangoMinimo = col * 15 + 1; //Porque B = 1, I = 16, N = 31, G = 46 y O = 61
            int RangoMaximo = col * 15 + 15; //Porque B = 15, I = 30, N = 45, G = 60 y O = 75
            
            for (int fila = 0; fila < 5; fila++) {
                //Casilla central es gratis
                if (fila == 2 && col == 2) {
                    Tablero[fila][col] = 0;
                    continue;
                }
                
                int Numero;
                
                do {                    
                    Numero = random.nextInt(RangoMaximo - RangoMinimo + 1) + RangoMinimo; //Cambio aqui inseguro, revisar cualquier cosa
                } while (NumerosUsados.contains(Numero));
                
                NumerosUsados.add(Numero);
                Tablero[fila][col] = Numero;
            }
        }
    }
    
    public void MarcarNumero(int Numero) {
        for (int fila = 0; fila < 5; fila++) {
            for (int col = 0; col < 5; col++) {
                if (Tablero[fila][col] == Numero) {
                    Marcados[fila][col] = true;
                    return;
                }
            }
        }
    }
    
    public boolean isMarcado(int fila, int col) {
        return Marcados[fila][col];
    }
    
    public int getNumero(int fila, int col) {
        return Tablero[fila][col];
    }
    
    public boolean TieneLinea() {
        //Verificar filas
        for (int fila = 0; fila < 5; fila++) {
            boolean FilaCompleta = true;
            for (int col = 0; col < 5; col++) {
                if (!Marcados[fila][col]) {
                    FilaCompleta = false;
                    break;
                }
            }
            
            if (FilaCompleta) {
                return true;
            }
        }
        
        //Verificar columnas
        for (int col = 0; col < 5; col++) {
            boolean ColumnaCompleta = true;
            for (int fila = 0; fila < 5; fila++) {
                if (!Marcados[fila][col]) {
                    ColumnaCompleta = false;
                    break;
                }
            }
            
            if (ColumnaCompleta) {
                return true;
            }
        }
        
        //Verificar diagonales
        boolean Diago1 = true;
        boolean Diago2 = true;
        
        for (int i = 0; i < 5; i++) {
            if (!Marcados[i][i]) {
                Diago1 = false;
            }
            if (!Marcados[i][5 - 1 - i]) {
                Diago2 = false;
            }
        }
        
        return Diago1 || Diago2;
    }
    
    public boolean TieneFullHouse() {
        for (int fila = 0; fila < 5; fila++) {
            for (int col = 0; col < 5; col++) {
                if (!Marcados[fila][col]) {
                    return false;
                }
            }
        }
        
        return true;
    }
    
    public int[] toArray() {
        int[] Resultado = new int[25];
        int Indice = 0;
        
        for (int fila = 0; fila < 5; fila++) {
            for (int col = 0; col < 5; col++) {
                Resultado[Indice++] = Tablero[fila][col];
            }
        }
        
        return Resultado;
    }
    
    public void ImprimirCarton() {
        System.out.println("    B     I     N     G     O");
        System.out.println("-----------------------------");
        
        for (int fila = 0; fila < 5; fila++) {
            for (int col = 0; col < 5; col++) {
                if (fila == 2 && col == 2) {
                    System.out.printf("%s ", Marcados[fila][col] ? "[FREE]" : "FREE");
                } else {
                    System.out.printf("%s ", Marcados[fila][col] ? "[" + Tablero[fila][col] + "]" : " " + Tablero[fila][col] + " ");
                }
            }
            System.out.println();
        }
    }
}
