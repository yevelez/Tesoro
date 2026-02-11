package modelo;

import java.util.Random;
import java.util.ArrayList;
import java.util.List;

public class Buscaminas {
    private Dificultad dificultad;
    private int tamaño;
    private int numMinas;
    private int[] posicionesMinas;
    private boolean[] casillasDescubiertas;
    private boolean[] casillasConBandera;
    private boolean[] casillasMarcadas;
    private int minasRestantes;
    private boolean juegoTerminado;
    private boolean primerClic;
    private Tablero tablero;
    private boolean modoContrarreloj;
    private int tiempoRestanteContrarreloj;
    
    // Nuevos tesoros
    private int tesoroContrarreloj;     // Tesoro azul - activa contrarreloj
    private int tesoroBonificacion;     // Tesoro dorado - +puntos y +tiempo
    private int tesoroRevelador;        // Tesoro morado - revela minas
    private boolean tesoroContrarrelojEncontrado;
    private boolean tesoroBonificacionEncontrado;
    private boolean tesoroReveladorEncontrado;
    private List<Integer> minasReveladas;
    
    // Indicadores de fila/columna
    private boolean[] filaConTesoro;
    private boolean[] columnaConTesoro;
    
    public Buscaminas(Dificultad dificultad) {
        this.dificultad = dificultad;
        this.tamaño = dificultad.getTamaño();
        this.numMinas = dificultad.getMinas();
        this.tablero = new Tablero(dificultad.getTotalCasillas());
        this.minasReveladas = new ArrayList<>();
        this.filaConTesoro = new boolean[tamaño];
        this.columnaConTesoro = new boolean[tamaño];
        reiniciar();
    }
    
    public void reiniciar() {
        posicionesMinas = new int[numMinas];
        casillasDescubiertas = new boolean[tamaño * tamaño];
        casillasConBandera = new boolean[tamaño * tamaño];
        casillasMarcadas = new boolean[tamaño * tamaño];
        minasRestantes = numMinas;
        juegoTerminado = false;
        primerClic = true;
        modoContrarreloj = false;
        tesoroContrarrelojEncontrado = false;
        tesoroBonificacionEncontrado = false;
        tesoroReveladorEncontrado = false;
        minasReveladas.clear();
        filaConTesoro = new boolean[tamaño];
        columnaConTesoro = new boolean[tamaño];
        
        // Tiempo según dificultad
        switch (dificultad) {
            case FACIL:
                tiempoRestanteContrarreloj = 30;
                break;
            case MEDIO:
                tiempoRestanteContrarreloj = 45;
                break;
            case DIFICIL:
                tiempoRestanteContrarreloj = 60;
                break;
        }
        
        tablero = new Tablero(tamaño * tamaño);
    }
    
    public void cambiarDificultad(Dificultad nuevaDificultad) {
        this.dificultad = nuevaDificultad;
        this.tamaño = nuevaDificultad.getTamaño();
        this.numMinas = nuevaDificultad.getMinas();
        this.filaConTesoro = new boolean[tamaño];
        this.columnaConTesoro = new boolean[tamaño];
        reiniciar();
    }
    
    public void generarMinas(int primeraCasillaSegura) {
        Random rand = new Random();
        
        // Generar posiciones únicas para las minas
        for (int i = 0; i < numMinas; i++) {
            int pos;
            boolean repetida;
            do {
                repetida = false;
                pos = rand.nextInt(tamaño * tamaño) + 1;
                
                if (pos == primeraCasillaSegura) {
                    repetida = true;
                    continue;
                }
                
                for (int j = 0; j < i; j++) {
                    if (posicionesMinas[j] == pos) {
                        repetida = true;
                        break;
                    }
                }
            } while (repetida);
            posicionesMinas[i] = pos;
        }
        
        // Generar los 3 tesoros en posiciones únicas
        List<Integer> posicionesOcupadas = new ArrayList<>();
        posicionesOcupadas.add(primeraCasillaSegura);
        for (int mina : posicionesMinas) {
            posicionesOcupadas.add(mina);
        }
        
        // Tesoro 1: Contrarreloj (azul)
        do {
            tesoroContrarreloj = rand.nextInt(tamaño * tamaño) + 1;
        } while (posicionesOcupadas.contains(tesoroContrarreloj));
        posicionesOcupadas.add(tesoroContrarreloj);
        tablero.setTesoroEspecial(tesoroContrarreloj);
        
        // Tesoro 2: Bonificación (dorado)
        do {
            tesoroBonificacion = rand.nextInt(tamaño * tamaño) + 1;
        } while (posicionesOcupadas.contains(tesoroBonificacion));
        posicionesOcupadas.add(tesoroBonificacion);
        
        // Tesoro 3: Revelador (morado)
        do {
            tesoroRevelador = rand.nextInt(tamaño * tamaño) + 1;
        } while (posicionesOcupadas.contains(tesoroRevelador));
        
        // Marcar filas y columnas con tesoros
        marcarIndicadoresTesoros();
        
        primerClic = false;
    }
    
    private void marcarIndicadoresTesoros() {
        // Marcar fila y columna del tesoro contrarreloj
        int fila1 = (tesoroContrarreloj - 1) / tamaño;
        int col1 = (tesoroContrarreloj - 1) % tamaño;
        filaConTesoro[fila1] = true;
        columnaConTesoro[col1] = true;
        
        // Marcar fila y columna del tesoro bonificación
        int fila2 = (tesoroBonificacion - 1) / tamaño;
        int col2 = (tesoroBonificacion - 1) % tamaño;
        filaConTesoro[fila2] = true;
        columnaConTesoro[col2] = true;
        
        // Marcar fila y columna del tesoro revelador
        int fila3 = (tesoroRevelador - 1) / tamaño;
        int col3 = (tesoroRevelador - 1) % tamaño;
        filaConTesoro[fila3] = true;
        columnaConTesoro[col3] = true;
    }
    
    public boolean descubrirCasilla(int posicion) {
        if (juegoTerminado || casillasDescubiertas[posicion - 1] || 
            casillasConBandera[posicion - 1] || casillasMarcadas[posicion - 1]) {
            return false;
        }
        
        if (primerClic) {
            generarMinas(posicion);
        }
        
        casillasDescubiertas[posicion - 1] = true;
        
        if (esMina(posicion)) {
            juegoTerminado = true;
            return false;
        }
        
        // Verificar si encontró algún tesoro
        verificarTesoros(posicion);
        
        if (contarMinasCercanas(posicion) == 0) {
            descubrirCeldasVacias(posicion);
        }
        
        return true;
    }
    
    private void verificarTesoros(int posicion) {
        if (posicion == tesoroContrarreloj && !tesoroContrarrelojEncontrado) {
            tesoroContrarrelojEncontrado = true;
            activarModoContrarreloj();
        } else if (posicion == tesoroBonificacion && !tesoroBonificacionEncontrado) {
            tesoroBonificacionEncontrado = true;
            // Si ya está en contrarreloj, agregar tiempo
            if (modoContrarreloj) {
                tiempoRestanteContrarreloj += 15;
            }
        } else if (posicion == tesoroRevelador && !tesoroReveladorEncontrado) {
            tesoroReveladorEncontrado = true;
            revelarMinasAleatorias();
        }
    }
    
    private void activarModoContrarreloj() {
        if (!modoContrarreloj) {
            modoContrarreloj = true;
            switch (dificultad) {
                case FACIL:
                    tiempoRestanteContrarreloj = 30;
                    break;
                case MEDIO:
                    tiempoRestanteContrarreloj = 45;
                    break;
                case DIFICIL:
                    tiempoRestanteContrarreloj = 60;
                    break;
            }
        }
    }
    
    private void revelarMinasAleatorias() {
        Random rand = new Random();
        List<Integer> minasNoDescubiertas = new ArrayList<>();
        
        // Encontrar minas no descubiertas
        for (int mina : posicionesMinas) {
            if (!casillasDescubiertas[mina - 1]) {
                minasNoDescubiertas.add(mina);
            }
        }
        
        // Encontrar casillas normales no descubiertas
        List<Integer> casillasNormales = new ArrayList<>();
        for (int i = 1; i <= tamaño * tamaño; i++) {
            if (!casillasDescubiertas[i - 1] && !esMina(i) && 
                i != tesoroContrarreloj && i != tesoroBonificacion && i != tesoroRevelador) {
                casillasNormales.add(i);
            }
        }
        
        // Seleccionar 2 minas y 1 casilla normal
        minasReveladas.clear();
        
        if (minasNoDescubiertas.size() >= 2) {
            // Agregar 2 minas
            for (int i = 0; i < 2 && !minasNoDescubiertas.isEmpty(); i++) {
                int index = rand.nextInt(minasNoDescubiertas.size());
                minasReveladas.add(minasNoDescubiertas.get(index));
                minasNoDescubiertas.remove(index);
            }
        }
        
        // Agregar 1 casilla normal
        if (!casillasNormales.isEmpty()) {
            int index = rand.nextInt(casillasNormales.size());
            minasReveladas.add(casillasNormales.get(index));
        }
    }
    
    private void descubrirCeldasVacias(int posicion) {
        int fila = (posicion - 1) / tamaño;
        int columna = (posicion - 1) % tamaño;
        
        for (int i = Math.max(0, fila - 1); i <= Math.min(tamaño - 1, fila + 1); i++) {
            for (int j = Math.max(0, columna - 1); j <= Math.min(tamaño - 1, columna + 1); j++) {
                int posVecina = i * tamaño + j + 1;
                int index = posVecina - 1;
                
                if (!casillasDescubiertas[index] && !casillasConBandera[index] && !casillasMarcadas[index]) {
                    casillasDescubiertas[index] = true;
                    verificarTesoros(posVecina);
                    
                    if (contarMinasCercanas(posVecina) == 0 && !esMina(posVecina)) {
                        descubrirCeldasVacias(posVecina);
                    }
                }
            }
        }
    }
    
    public void decrementarTiempoContrarreloj() {
        if (modoContrarreloj && tiempoRestanteContrarreloj > 0) {
            tiempoRestanteContrarreloj--;
            
            if (tiempoRestanteContrarreloj == 0) {
                juegoTerminado = true;
            }
        }
    }
    
    public void cicloMarcacion(int posicion) {
        int index = posicion - 1;
        
        if (casillasConBandera[index]) {
            casillasConBandera[index] = false;
            casillasMarcadas[index] = true;
            minasRestantes++;
        } else if (casillasMarcadas[index]) {
            casillasMarcadas[index] = false;
        } else {
            casillasConBandera[index] = true;
            minasRestantes--;
        }
    }
    
    public boolean verificarVictoria() {
        if (juegoTerminado) return false;
        
        for (int i = 0; i < tamaño * tamaño; i++) {
            int posicion = i + 1;
            
            if (esMina(posicion)) {
                if (!casillasConBandera[i]) {
                    return false;
                }
            } else {
                if (!casillasDescubiertas[i]) {
                    return false;
                }
            }
        }
        
        juegoTerminado = true;
        return true;
    }
    
    public void revelarTodasLasMinas() {
        if (primerClic) {
            Random rand = new Random();
            int posicionSegura = rand.nextInt(tamaño * tamaño) + 1;
            generarMinas(posicionSegura);
        }
        
        for (int i = 0; i < tamaño * tamaño; i++) {
            casillasDescubiertas[i] = true;
        }
        juegoTerminado = true;
    }
    
    public boolean esMina(int posicion) {
        for (int mina : posicionesMinas) {
            if (mina == posicion) return true;
        }
        return false;
    }
    
    public int contarMinasCercanas(int posicion) {
        int count = 0;
        int fila = (posicion - 1) / tamaño;
        int columna = (posicion - 1) % tamaño;
        
        for (int i = Math.max(0, fila - 1); i <= Math.min(tamaño - 1, fila + 1); i++) {
            for (int j = Math.max(0, columna - 1); j <= Math.min(tamaño - 1, columna + 1); j++) {
                if (i == fila && j == columna) continue;
                int posVecina = i * tamaño + j + 1;
                if (esMina(posVecina)) {
                    count++;
                }
            }
        }
        return count;
    }
    
    public int contarCasillasDescubiertas() {
        int count = 0;
        for (int i = 0; i < tamaño * tamaño; i++) {
            if (casillasDescubiertas[i] && !esMina(i + 1)) {
                count++;
            }
        }
        return count;
    }
    
    public boolean tieneIndicadorTesoro(int posicion) {
        int fila = (posicion - 1) / tamaño;
        int columna = (posicion - 1) % tamaño;
        return filaConTesoro[fila] || columnaConTesoro[columna];
    }
    
    public int getBonificacionPuntos() {
        return tesoroBonificacionEncontrado ? 500 : 0;
    }
    
    // Getters
    public Dificultad getDificultad() { return dificultad; }
    public int getTamaño() { return tamaño; }
    public int getNumMinas() { return numMinas; }
    public int getMinasRestantes() { return minasRestantes; }
    public boolean isJuegoTerminado() { return juegoTerminado; }
    public boolean isPrimerClic() { return primerClic; }
    public boolean[] getCasillasDescubiertas() { return casillasDescubiertas; }
    public boolean[] getCasillasConBandera() { return casillasConBandera; }
    public boolean[] getCasillasMarcadas() { return casillasMarcadas; }
    public Tablero getTablero() { return tablero; }
    public int getTesoroPosicion() { return tablero.getPosicionTesoro(); }
    public boolean isModoContrarreloj() { return modoContrarreloj; }
    public int getTiempoRestanteContrarreloj() { return tiempoRestanteContrarreloj; }
    public boolean isTesoroContrarrelojEncontrado() { return tesoroContrarrelojEncontrado; }
    public boolean isTesoroBonificacionEncontrado() { return tesoroBonificacionEncontrado; }
    public boolean isTesoroReveladorEncontrado() { return tesoroReveladorEncontrado; }
    public List<Integer> getMinasReveladas() { return minasReveladas; }
    
    public int getEstadoCasilla(int posicion) {
        int index = posicion - 1;
        if (casillasDescubiertas[index]) {
            if (esMina(posicion)) return -1;
            if (posicion == tesoroContrarreloj) return -2; // Tesoro azul (contrarreloj)
            if (posicion == tesoroBonificacion) return -6; // Tesoro dorado (bonificación)
            if (posicion == tesoroRevelador) return -7; // Tesoro morado (revelador)
            int minasCercanas = contarMinasCercanas(posicion);
            if (minasCercanas == 0) return -5;
            return minasCercanas;
        } else if (casillasConBandera[index]) {
            return -3;
        } else if (casillasMarcadas[index]) {
            return -4;
        } else {
            return 0;
        }
    }
}