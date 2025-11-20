/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package bingo.model;

/**
 *
 * @author Hp
 */
public enum GameMode {
    LINE("Linea"), FULL_HOUSE("Full House");
    
    private final String DisplayName;
    
    GameMode(String DisplayName) {
        this.DisplayName = DisplayName;
    }
    
    public String getDisplayName() {
        return DisplayName;
    }
}
