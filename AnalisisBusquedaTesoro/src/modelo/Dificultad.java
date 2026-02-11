package modelo;

public enum Dificultad {
    FACIL(8, 10, "Fácil (8x8, 10 minas)"),
    MEDIO(10, 20, "Medio (10x10, 20 minas)"),
    DIFICIL(12, 35, "Difícil (12x12, 35 minas)");
    
    private final int tamaño;
    private final int minas;
    private final String nombre;
    
    Dificultad(int tamaño, int minas, String nombre) {
        this.tamaño = tamaño;
        this.minas = minas;
        this.nombre = nombre;
    }
    
    public int getTamaño() { return tamaño; }
    public int getMinas() { return minas; }
    public String getNombre() { return nombre; }
    public int getTotalCasillas() { return tamaño * tamaño; }
}