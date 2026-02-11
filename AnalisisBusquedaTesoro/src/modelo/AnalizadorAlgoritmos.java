package modelo;

public class AnalizadorAlgoritmos {
    
    public static class ResultadoAnalisis {
        private String tipoAlgoritmo;
        private int iteraciones;
        private long tiempoNanosegundos;
        private boolean encontrado;
        private int posicionEncontrada;
        private int tamanoDatos;
        private String complejidadTeorica;
        private double eficienciaRelativa;
        
        public ResultadoAnalisis(String tipoAlgoritmo, int iteraciones, long tiempoNs, 
                                boolean encontrado, int posicion, int tamanoDatos) {
            this.tipoAlgoritmo = tipoAlgoritmo;
            this.iteraciones = iteraciones;
            this.tiempoNanosegundos = tiempoNs;
            this.encontrado = encontrado;
            this.posicionEncontrada = posicion;
            this.tamanoDatos = tamanoDatos;
            
            if (tipoAlgoritmo.equals("SECUENCIAL")) {
                this.complejidadTeorica = "O(n)";
            } else {
                this.complejidadTeorica = "O(log n)";
            }
        }
        
        public String getTipoAlgoritmo() { return tipoAlgoritmo; }
        public int getIteraciones() { return iteraciones; }
        public long getTiempoNanosegundos() { return tiempoNanosegundos; }
        public double getTiempoMicrosegundos() { return tiempoNanosegundos / 1000.0; }
        public boolean isEncontrado() { return encontrado; }
        public int getPosicionEncontrada() { return posicionEncontrada; }
        public int getTamanoDatos() { return tamanoDatos; }
        public String getComplejidadTeorica() { return complejidadTeorica; }
        
        public void setEficienciaRelativa(double eficiencia) {
            this.eficienciaRelativa = eficiencia;
        }
        
        public double getEficienciaRelativa() { return eficienciaRelativa; }
        
        public int getIteracionesTeoricasMaximas() {
            if (tipoAlgoritmo.equals("SECUENCIAL")) {
                return tamanoDatos;
            } else {
                return (int) Math.ceil(Math.log(tamanoDatos) / Math.log(2));
            }
        }
        
        public double getPorcentajeIteracionesUsadas() {
            int maxIteraciones = getIteracionesTeoricasMaximas();
            return (iteraciones * 100.0) / maxIteraciones;
        }
        
        public String getAnalisisComplejidad() {
            StringBuilder sb = new StringBuilder();
            sb.append("Complejidad: ").append(complejidadTeorica).append("\n");
            sb.append("Datos procesados: ").append(tamanoDatos).append(" elementos\n");
            sb.append("Iteraciones realizadas: ").append(iteraciones).append("/").append(getIteracionesTeoricasMaximas());
            sb.append(" (").append(String.format("%.1f%%", getPorcentajeIteracionesUsadas())).append(")\n");
            
            if (tipoAlgoritmo.equals("SECUENCIAL")) {
                sb.append("\nPeor caso: n iteraciones (").append(tamanoDatos).append(" elementos)");
                sb.append("\nMejor caso: 1 iteracion (elemento al inicio)");
                sb.append("\nCaso promedio: n/2 iteraciones (").append(tamanoDatos/2).append(" elementos)");
            } else {
                int maxIter = getIteracionesTeoricasMaximas();
                sb.append("\nPeor caso: log₂(n) iteraciones (").append(maxIter).append(" comparaciones)");
                sb.append("\nMejor caso: 1 iteracion (elemento en el medio)");
                sb.append("\nCaso promedio: log₂(n) iteraciones (").append(maxIter).append(" comparaciones)");
            }
            
            return sb.toString();
        }
    }
    
    public static class ComparacionResultados {
        private ResultadoAnalisis resultadoSecuencial;
        private ResultadoAnalisis resultadoBinaria;
        
        public ComparacionResultados(ResultadoAnalisis secuencial, ResultadoAnalisis binaria) {
            this.resultadoSecuencial = secuencial;
            this.resultadoBinaria = binaria;
            
            // Calcular eficiencias relativas
            if (secuencial != null && binaria != null) {
                long tiempoMin = Math.min(secuencial.getTiempoNanosegundos(), binaria.getTiempoNanosegundos());
                
                if (tiempoMin > 0) {
                    secuencial.setEficienciaRelativa((double) tiempoMin / secuencial.getTiempoNanosegundos() * 100);
                    binaria.setEficienciaRelativa((double) tiempoMin / binaria.getTiempoNanosegundos() * 100);
                }
            }
        }
        
        public ResultadoAnalisis getResultadoSecuencial() { return resultadoSecuencial; }
        public ResultadoAnalisis getResultadoBinaria() { return resultadoBinaria; }
        
        public String getAlgoritmoMasRapido() {
            if (resultadoSecuencial == null) return "BINARIA";
            if (resultadoBinaria == null) return "SECUENCIAL";
            
            return resultadoSecuencial.getTiempoNanosegundos() < resultadoBinaria.getTiempoNanosegundos() 
                ? "SECUENCIAL" : "BINARIA";
        }
        
        public double getFactorDiferencia() {
            if (resultadoSecuencial == null || resultadoBinaria == null) return 1.0;
            
            long tiempoSec = resultadoSecuencial.getTiempoNanosegundos();
            long tiempoBin = resultadoBinaria.getTiempoNanosegundos();
            
            if (tiempoSec == 0 || tiempoBin == 0) return 1.0;
            
            return tiempoSec > tiempoBin 
                ? (double) tiempoSec / tiempoBin 
                : (double) tiempoBin / tiempoSec;
        }
        
        public int getDiferenciaIteraciones() {
            if (resultadoSecuencial == null || resultadoBinaria == null) return 0;
            return Math.abs(resultadoSecuencial.getIteraciones() - resultadoBinaria.getIteraciones());
        }
        
        public String getComparacionDetallada() {
            if (resultadoSecuencial == null || resultadoBinaria == null) {
                return "No hay suficientes datos para comparar";
            }
            
            StringBuilder sb = new StringBuilder();
            sb.append("=== COMPARACION DE ALGORITMOS ===\n\n");
            
            sb.append("ITERACIONES:\n");
            sb.append("  Secuencial: ").append(resultadoSecuencial.getIteraciones()).append(" pasos\n");
            sb.append("  Binaria: ").append(resultadoBinaria.getIteraciones()).append(" pasos\n");
            sb.append("  Diferencia: ").append(getDiferenciaIteraciones()).append(" pasos\n");
            sb.append("  Reduccion: ").append(String.format("%.1f%%", 
                (1.0 - (double)resultadoBinaria.getIteraciones()/resultadoSecuencial.getIteraciones()) * 100));
            sb.append("\n\n");
            
            sb.append("TIEMPO DE EJECUCION:\n");
            sb.append("  Secuencial: ").append(String.format("%.2f µs", resultadoSecuencial.getTiempoMicrosegundos()));
            sb.append(" (").append(resultadoSecuencial.getTiempoNanosegundos()).append(" ns)\n");
            sb.append("  Binaria: ").append(String.format("%.2f µs", resultadoBinaria.getTiempoMicrosegundos()));
            sb.append(" (").append(resultadoBinaria.getTiempoNanosegundos()).append(" ns)\n");
            
            String masRapido = getAlgoritmoMasRapido();
            double factor = getFactorDiferencia();
            sb.append("  Mas rapido: ").append(masRapido);
            if (factor > 1.1) {
                sb.append(" (").append(String.format("%.2fx", factor)).append(" veces)");
            }
            sb.append("\n\n");
            
            sb.append("COMPLEJIDAD TEORICA:\n");
            sb.append("  Secuencial: ").append(resultadoSecuencial.getComplejidadTeorica());
            sb.append(" - Lineal\n");
            sb.append("  Binaria: ").append(resultadoBinaria.getComplejidadTeorica());
            sb.append(" - Logaritmica\n\n");
            
            sb.append("EFICIENCIA:\n");
            int tamanoDatos = resultadoSecuencial.getTamanoDatos();
            sb.append("  Con ").append(tamanoDatos).append(" elementos:\n");
            sb.append("    Secuencial usa: ").append(String.format("%.1f%%", 
                resultadoSecuencial.getPorcentajeIteracionesUsadas())).append(" del maximo teorico\n");
            sb.append("    Binaria usa: ").append(String.format("%.1f%%", 
                resultadoBinaria.getPorcentajeIteracionesUsadas())).append(" del maximo teorico\n");
            
            return sb.toString();
        }
    }
    
    /**
     * Ejecuta multiples veces un algoritmo para obtener una medicion mas precisa
     */
    public static long medirTiempoPromedio(Runnable algoritmo, int repeticiones) {
        // Calentar la JVM (warm-up)
        for (int i = 0; i < 5; i++) {
            algoritmo.run();
        }
        
        long tiempoTotal = 0;
        for (int i = 0; i < repeticiones; i++) {
            long inicio = System.nanoTime();
            algoritmo.run();
            long fin = System.nanoTime();
            tiempoTotal += (fin - inicio);
        }
        
        return tiempoTotal / repeticiones;
    }
}