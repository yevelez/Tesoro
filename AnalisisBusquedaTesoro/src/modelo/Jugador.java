package modelo;

public class Jugador {
    private String nombre;
    private int mejorPuntuacion;
    private Dificultad mejorDificultad;
    private int mejorTiempo;
    private boolean victoria;
    
    public Jugador(String nombre) {
        this.nombre = nombre;
        this.mejorPuntuacion = 0;
        this.mejorDificultad = null;
        this.mejorTiempo = Integer.MAX_VALUE;
        this.victoria = false;
    }
    
    public void actualizarPuntuacion(int puntuacion, Dificultad dificultad, int tiempo, boolean victoria) {
        if (puntuacion > this.mejorPuntuacion) {
            this.mejorPuntuacion = puntuacion;
            this.mejorDificultad = dificultad;
            this.mejorTiempo = tiempo;
            this.victoria = victoria;
        }
    }
    
    public String getNombre() {
        return nombre;
    }
    
    public int getMejorPuntuacion() {
        return mejorPuntuacion;
    }
    
    public Dificultad getMejorDificultad() {
        return mejorDificultad;
    }
    
    public int getMejorTiempo() {
        return mejorTiempo;
    }
    
    public boolean isVictoria() {
        return victoria;
    }
    
    @Override
    public String toString() {
        if (mejorDificultad == null) {
            return nombre + " - Sin puntuacion";
        }
        String resultado = victoria ? "Victoria" : "Derrota";
        return String.format("%s - Mejor: %d pts (%s, %ds, %s)", 
            nombre, mejorPuntuacion, mejorDificultad.getNombre(), mejorTiempo, resultado);
    }
}