package modelo;

import java.util.Random;

public class Tablero {
    private int[] posiciones;
    private int posicionTesoro;
    private int tamaño;
    
    public Tablero(int n) {
        this.tamaño = n;
        this.posiciones = new int[n];
        inicializarTablero();
    }
    
    private void inicializarTablero() {
        // Llenar el tablero con números ordenados (1 a n)
        for (int i = 0; i < tamaño; i++) {
            posiciones[i] = i + 1;
        }
        
        // Colocar el tesoro en una posición aleatoria
        Random rand = new Random();
        posicionTesoro = rand.nextInt(tamaño) + 1; // +1 para que sea entre 1 y n
    }
    
    public int[] getPosiciones() {
        return posiciones;
    }
    
    public int getPosicionTesoro() {
        return posicionTesoro;
    }
    
    public int getTamaño() {
        return tamaño;
    }
    
    public boolean contieneTesoro(int posicion) {
        return posicion == posicionTesoro;
    }
    
    public void reiniciar(int nuevoTamaño) {
        this.tamaño = nuevoTamaño;
        this.posiciones = new int[nuevoTamaño];
        inicializarTablero();
    }
    
    public void setTesoroEspecial(int posicion) {
        this.posicionTesoro = posicion;
    }
    
    @Override
    public String toString() {
        return "Tablero de tamaño " + tamaño + 
               ", Tesoro en posición: " + posicionTesoro;
    }
}