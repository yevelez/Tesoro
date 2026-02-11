package modelo;

import java.util.ArrayList;
import java.util.List;

public class BusquedaSecuencial {
    private Tablero tablero;
    private List<Integer> pasos;
    private int iteraciones;
    
    public BusquedaSecuencial(Tablero tablero) {
        this.tablero = tablero;
        this.pasos = new ArrayList<>();
        this.iteraciones = 0;
    }
    
    public ResultadoBusqueda buscar() {
        pasos.clear();
        iteraciones = 0;
        int[] posiciones = tablero.getPosiciones();
        
        boolean encontrado = false;
        int posicionEncontrada = -1;
        
        for (int i = 0; i < posiciones.length && !encontrado; i++) {
            iteraciones++;
            pasos.add(posiciones[i]);
            
            if (tablero.contieneTesoro(posiciones[i])) {
                encontrado = true;
                posicionEncontrada = posiciones[i];
            }
        }
        
        return new ResultadoBusqueda(encontrado, posicionEncontrada, iteraciones, pasos);
    }
    
    /**
     * Ejecuta la búsqueda múltiples veces para obtener un tiempo promedio más preciso
     */
    public ResultadoBusquedaMejorada buscarConAnalisis(int repeticiones) {
        // Primera ejecución para obtener los pasos y resultados
        ResultadoBusqueda resultadoInicial = buscar();
        
        // Calentar la JVM
        for (int i = 0; i < 3; i++) {
            buscar();
        }
        
        // Medir tiempo con múltiples ejecuciones
        long tiempoTotal = 0;
        for (int i = 0; i < repeticiones; i++) {
            long inicio = System.nanoTime();
            buscar();
            long fin = System.nanoTime();
            tiempoTotal += (fin - inicio);
        }
        long tiempoPromedio = tiempoTotal / repeticiones;
        
        return new ResultadoBusquedaMejorada(
            resultadoInicial.isEncontrado(),
            resultadoInicial.getPosicion(),
            resultadoInicial.getIteraciones(),
            resultadoInicial.getPasos(),
            tiempoPromedio,
            repeticiones
        );
    }
    
    public static class ResultadoBusqueda {
        private boolean encontrado;
        private int posicion;
        private int iteraciones;
        private List<Integer> pasos;
        
        public ResultadoBusqueda(boolean encontrado, int posicion, int iteraciones, List<Integer> pasos) {
            this.encontrado = encontrado;
            this.posicion = posicion;
            this.iteraciones = iteraciones;
            this.pasos = new ArrayList<>(pasos);
        }
        
        public boolean isEncontrado() { return encontrado; }
        public int getPosicion() { return posicion; }
        public int getIteraciones() { return iteraciones; }
        public List<Integer> getPasos() { return pasos; }
    }
    
    public static class ResultadoBusquedaMejorada extends ResultadoBusqueda {
        private long tiempoPromedioNs;
        private int numRepeticiones;
        
        public ResultadoBusquedaMejorada(boolean encontrado, int posicion, int iteraciones, 
                                        List<Integer> pasos, long tiempoPromedioNs, int numRepeticiones) {
            super(encontrado, posicion, iteraciones, pasos);
            this.tiempoPromedioNs = tiempoPromedioNs;
            this.numRepeticiones = numRepeticiones;
        }
        
        public long getTiempoPromedioNs() { return tiempoPromedioNs; }
        public double getTiempoPromedioMicros() { return tiempoPromedioNs / 1000.0; }
        public int getNumRepeticiones() { return numRepeticiones; }
    }
}