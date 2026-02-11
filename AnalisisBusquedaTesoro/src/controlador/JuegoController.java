package controlador;

import modelo.*;

import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.util.ArrayList;
import java.util.List;

public class JuegoController {
    private Buscaminas buscaminas;
    private BusquedaSecuencial busquedaSecuencial;
    private BusquedaBinaria busquedaBinaria;
    private List<JuegoObserver> observers;
    private int tiempoTranscurrido;
    private Timer timerJuego;
    private Timer timerAnimacion;
    private List<Integer> pasosAnimacion;
    private int pasoActualAnimacion;
    private boolean busquedaEnCurso;
    private boolean animacionEnCurso;
    private GestorPuntuaciones gestorPuntuaciones;
    private Jugador jugadorActual;
    private boolean busquedaUsada;
    
    private AnalizadorAlgoritmos.ResultadoAnalisis resultadoSecuencialGuardado;
    private AnalizadorAlgoritmos.ResultadoAnalisis resultadoBinariaGuardado;
    private static final int REPETICIONES_ANALISIS = 100;
    
    private boolean tesoroContrarrelojPrevio;
    private boolean tesoroBonificacionPrevio;
    private boolean tesoroReveladorPrevio;
    
    public JuegoController() {
        this.buscaminas = new Buscaminas(Dificultad.FACIL);
        this.observers = new ArrayList<>();
        this.tiempoTranscurrido = 0;
        this.pasosAnimacion = new ArrayList<>();
        this.pasoActualAnimacion = 0;
        this.busquedaEnCurso = false;
        this.animacionEnCurso = false;
        this.gestorPuntuaciones = new GestorPuntuaciones();
        this.jugadorActual = null;
        this.busquedaUsada = false;
        this.resultadoSecuencialGuardado = null;
        this.resultadoBinariaGuardado = null;
        this.tesoroContrarrelojPrevio = false;
        this.tesoroBonificacionPrevio = false;
        this.tesoroReveladorPrevio = false;
        
        inicializarAlgoritmos();
        inicializarTimerJuego();
        inicializarTimerAnimacion();
    }
    
    private void inicializarAlgoritmos() {
        this.busquedaSecuencial = new BusquedaSecuencial(buscaminas.getTablero());
        this.busquedaBinaria = new BusquedaBinaria(buscaminas.getTablero());
    }
    
    private void inicializarTimerJuego() {
        timerJuego = new Timer(1000, e -> {
            incrementarTiempo();
            
            if (buscaminas.isModoContrarreloj()) {
                buscaminas.decrementarTiempoContrarreloj();
                notificarTiempoContrarrelojActualizado();
                
                if (buscaminas.getTiempoRestanteContrarreloj() == 0) {
                    timerJuego.stop();
                    notificarEstadoCambiado("TIEMPO AGOTADO", "#E74C3C");
                    
                    if (jugadorActual != null) {
                        int casillasDescubiertas = buscaminas.contarCasillasDescubiertas();
                        int totalCasillas = buscaminas.getTamaño() * buscaminas.getTamaño() - buscaminas.getNumMinas();
                        
                        gestorPuntuaciones.registrarPartida(
                            jugadorActual.getNombre(),
                            buscaminas.getDificultad(),
                            tiempoTranscurrido,
                            false,
                            casillasDescubiertas,
                            totalCasillas
                        );
                    }
                    
                    // Notificar al final para que el diálogo sea lo último
                    notificarJuegoTerminado(false);
                }
            }
        });
    }
    
    private void inicializarTimerAnimacion() {
        timerAnimacion = new Timer(300, e -> {
            if (pasoActualAnimacion < pasosAnimacion.size()) {
                int valor = pasosAnimacion.get(pasoActualAnimacion);
                notificarPasoAnimacion(valor);
                pasoActualAnimacion++;
            } else {
                detenerAnimacion();
            }
        });
    }
    
    private void notificarPasoAnimacion(int paso) {
        for (JuegoObserver observer : observers) {
            observer.onPasoAnimacion(paso);
        }
    }
    
    public void agregarObserver(JuegoObserver observer) {
        observers.add(observer);
    }
    
    public void eliminarObserver(JuegoObserver observer) {
        observers.remove(observer);
    }
    
    private void notificarJuegoActualizado() {
        for (JuegoObserver observer : observers) {
            observer.onJuegoActualizado();
        }
    }
    
    private void notificarJuegoTerminado(boolean victoria) {
        for (JuegoObserver observer : observers) {
            observer.onJuegoTerminado(victoria);
        }
    }
    
    private void notificarMinasRestantesCambiadas() {
        for (JuegoObserver observer : observers) {
            observer.onMinasRestantesCambiadas(buscaminas.getMinasRestantes());
        }
    }
    
    private void notificarTiempoActualizado() {
        for (JuegoObserver observer : observers) {
            observer.onTiempoActualizado(tiempoTranscurrido);
        }
    }
    
    private void notificarEstadoCambiado(String estado, String color) {
        for (JuegoObserver observer : observers) {
            observer.onEstadoCambiado(estado, color);
        }
    }
    
    private void notificarDificultadCambiada() {
        for (JuegoObserver observer : observers) {
            observer.onDificultadCambiada(buscaminas.getDificultad().getNombre());
        }
    }
    
    private void notificarAlgoritmoEjecutado(String tipo, int pasos, long tiempoMs, boolean encontrado, int posicion) {
        for (JuegoObserver observer : observers) {
            observer.onAlgoritmoEjecutado(tipo, pasos, tiempoMs, encontrado, posicion);
        }
    }
    
    private void notificarAnimacionIniciada(List<Integer> pasos) {
        for (JuegoObserver observer : observers) {
            observer.onAnimacionIniciada(pasos);
        }
    }
    
    private void notificarAnimacionDetenida() {
        for (JuegoObserver observer : observers) {
            observer.onAnimacionDetenida();
        }
    }
    
    private void notificarError(String mensaje) {
        for (JuegoObserver observer : observers) {
            observer.onError(mensaje);
        }
    }
    
    private void notificarModoContrarrelojActivado() {
        for (JuegoObserver observer : observers) {
            observer.onModoContrarrelojActivado();
        }
    }
    
    private void notificarTiempoContrarrelojActualizado() {
        for (JuegoObserver observer : observers) {
            observer.onTiempoContrarrelojActualizado(buscaminas.getTiempoRestanteContrarreloj());
        }
    }
    
    private void notificarAnalisisMejorado() {
        if (resultadoSecuencialGuardado != null && resultadoBinariaGuardado != null) {
            for (JuegoObserver observer : observers) {
                observer.onAnalisisMejoradoDisponible(resultadoSecuencialGuardado, resultadoBinariaGuardado);
            }
        }
    }
    
    private void verificarTesorosEncontrados() {
        if (buscaminas.isTesoroContrarrelojEncontrado() && !tesoroContrarrelojPrevio) {
            tesoroContrarrelojPrevio = true;
            final int tiempoRestante = buscaminas.getTiempoRestanteContrarreloj();
            SwingUtilities.invokeLater(() -> {
                notificarModoContrarrelojActivado();
                notificarError("¡Tesoro Azul encontrado! Modo Contrarreloj activado - " +
                              tiempoRestante + " segundos");
            });
        }
        
        if (buscaminas.isTesoroBonificacionEncontrado() && !tesoroBonificacionPrevio) {
            tesoroBonificacionPrevio = true;
            final boolean enContrarreloj = buscaminas.isModoContrarreloj();
            SwingUtilities.invokeLater(() -> {
                String mensaje = "¡Tesoro Dorado encontrado! +500 puntos";
                if (enContrarreloj) {
                    mensaje += " y +15 segundos";
                }
                notificarError(mensaje);
            });
        }
        
        if (buscaminas.isTesoroReveladorEncontrado() && !tesoroReveladorPrevio) {
            tesoroReveladorPrevio = true;
            SwingUtilities.invokeLater(() ->
                notificarError("¡Tesoro Morado encontrado! 3 casillas reveladas (2 minas + 1 segura)")
            );
        }
    }
    
    public boolean descubrirCasilla(int posicion) {
        if (busquedaEnCurso || animacionEnCurso) {
            notificarError("No puedes jugar durante una búsqueda en curso");
            return false;
        }
        
        if (buscaminas.isJuegoTerminado()) {
            notificarError("El juego ha terminado. Inicia uno nuevo.");
            return false;
        }
        
        boolean resultado = buscaminas.descubrirCasilla(posicion);
        
        verificarTesorosEncontrados();
        
        notificarJuegoActualizado();
        notificarMinasRestantesCambiadas();
        
        if (!resultado && buscaminas.isJuegoTerminado()) {
            notificarEstadoCambiado("PERDIDO", "#E74C3C");
            notificarJuegoTerminado(false);
            
            if (jugadorActual != null && !busquedaUsada) {
                int casillasDescubiertas = buscaminas.contarCasillasDescubiertas();
                int totalCasillas = buscaminas.getTamaño() * buscaminas.getTamaño() - buscaminas.getNumMinas();
                
                gestorPuntuaciones.registrarPartida(
                    jugadorActual.getNombre(),
                    buscaminas.getDificultad(),
                    tiempoTranscurrido,
                    false,
                    casillasDescubiertas,
                    totalCasillas
                );
            }
        } else if (verificarVictoria()) {
            if (jugadorActual != null && !busquedaUsada) {
                int casillasDescubiertas = buscaminas.contarCasillasDescubiertas();
                int totalCasillas = buscaminas.getTamaño() * buscaminas.getTamaño() - buscaminas.getNumMinas();
                
                gestorPuntuaciones.registrarPartida(
                    jugadorActual.getNombre(),
                    buscaminas.getDificultad(),
                    tiempoTranscurrido,
                    true,
                    casillasDescubiertas,
                    totalCasillas
                );
            }
            notificarEstadoCambiado("VICTORIA", "#2ECC71");
            notificarJuegoTerminado(true);
        }
        
        return resultado;
    }
    
    public void marcarCasilla(int posicion) {
        if (busquedaEnCurso || animacionEnCurso) {
            notificarError("No puedes jugar durante una búsqueda en curso");
            return;
        }
        
        if (buscaminas.isJuegoTerminado()) {
            notificarError("El juego ha terminado.");
            return;
        }
        
        buscaminas.cicloMarcacion(posicion);
        notificarJuegoActualizado();
        notificarMinasRestantesCambiadas();
        
        if (verificarVictoria()) {
            if (jugadorActual != null && !busquedaUsada) {
                int casillasDescubiertas = buscaminas.contarCasillasDescubiertas();
                int totalCasillas = buscaminas.getTamaño() * buscaminas.getTamaño() - buscaminas.getNumMinas();
                
                gestorPuntuaciones.registrarPartida(
                    jugadorActual.getNombre(),
                    buscaminas.getDificultad(),
                    tiempoTranscurrido,
                    true,
                    casillasDescubiertas,
                    totalCasillas
                );
            }
            notificarEstadoCambiado("VICTORIA", "#2ECC71");
            notificarJuegoTerminado(true);
        }
    }
    
    public void reiniciarJuego() {
        detenerBusqueda();
        detenerAnimacion();
        
        buscaminas.reiniciar();
        tiempoTranscurrido = 0;
        busquedaUsada = false;
        tesoroContrarrelojPrevio = false;
        tesoroBonificacionPrevio = false;
        tesoroReveladorPrevio = false;
        resultadoSecuencialGuardado = null;
        resultadoBinariaGuardado = null;
        inicializarAlgoritmos();
        
        notificarJuegoActualizado();
        notificarMinasRestantesCambiadas();
        notificarTiempoActualizado();
        notificarEstadoCambiado("JUGANDO", "#2ECC71");
    }
    
    public void cambiarDificultad(Dificultad dificultad) {
        detenerBusqueda();
        detenerAnimacion();
        
        buscaminas.cambiarDificultad(dificultad);
        tiempoTranscurrido = 0;
        busquedaUsada = false;
        tesoroContrarrelojPrevio = false;
        tesoroBonificacionPrevio = false;
        tesoroReveladorPrevio = false;
        resultadoSecuencialGuardado = null;
        resultadoBinariaGuardado = null;
        inicializarAlgoritmos();
        
        notificarJuegoActualizado();
        notificarMinasRestantesCambiadas();
        notificarTiempoActualizado();
        notificarEstadoCambiado("JUGANDO", "#2ECC71");
        notificarDificultadCambiada();
    }
    
    public boolean verificarVictoria() {
        return buscaminas.verificarVictoria();
    }
    
    public void revelarSolucion() {
        detenerBusqueda();
        detenerAnimacion();
        
        buscaminas.revelarTodasLasMinas();
        notificarJuegoActualizado();
        notificarEstadoCambiado("SOLUCIÓN", "#F1C40F");
    }
    
    public void incrementarTiempo() {
        if (!buscaminas.isJuegoTerminado()) {
            tiempoTranscurrido++;
            notificarTiempoActualizado();
        }
    }
    
    public void ejecutarBusquedaSecuencial() {
        if (busquedaEnCurso || animacionEnCurso) {
            notificarError("Ya hay una búsqueda en curso");
            return;
        }
        
        if (buscaminas.isJuegoTerminado()) {
            notificarError("El juego ha terminado. Inicia uno nuevo.");
            return;
        }
        
        busquedaUsada = true;
        busquedaEnCurso = true;
        notificarEstadoCambiado("BÚSQUEDA SECUENCIAL", "#3498DB");
        
        new Thread(() -> {
            try {
                BusquedaSecuencial.ResultadoBusquedaMejorada resultado =
                        busquedaSecuencial.buscarConAnalisis(REPETICIONES_ANALISIS);
                
                busquedaEnCurso = false;
                
                resultadoSecuencialGuardado = new AnalizadorAlgoritmos.ResultadoAnalisis(
                    "SECUENCIAL",
                    resultado.getIteraciones(),
                    resultado.getTiempoPromedioNs(),
                    resultado.isEncontrado(),
                    resultado.getPosicion(),
                    buscaminas.getTablero().getTamaño()
                );
                
                SwingUtilities.invokeLater(() -> {
                    notificarAlgoritmoEjecutado("SECUENCIAL", resultado.getIteraciones(),
                            resultado.getTiempoPromedioNs() / 1_000_000,
                            resultado.isEncontrado(), resultado.getPosicion());
                    
                    if (resultadoBinariaGuardado != null) {
                        notificarAnalisisMejorado();
                    }
                    
                    if (resultado.isEncontrado() && !buscaminas.isJuegoTerminado()) {
                        iniciarAnimacion(resultado.getPasos());
                    } else {
                        notificarEstadoCambiado("JUGANDO", "#2ECC71");
                    }
                });
                
            } catch (Exception e) {
                busquedaEnCurso = false;
                SwingUtilities.invokeLater(() -> {
                    notificarError("Error en búsqueda secuencial: " + e.getMessage());
                    notificarEstadoCambiado("JUGANDO", "#2ECC71");
                });
            }
        }).start();
    }
    
    public void ejecutarBusquedaBinaria() {
        if (busquedaEnCurso || animacionEnCurso) {
            notificarError("Ya hay una búsqueda en curso");
            return;
        }
        
        if (buscaminas.isJuegoTerminado()) {
            notificarError("El juego ha terminado. Inicia uno nuevo.");
            return;
        }
        
        busquedaUsada = true;
        busquedaEnCurso = true;
        notificarEstadoCambiado("BÚSQUEDA BINARIA", "#2ECC71");
        
        new Thread(() -> {
            try {
                BusquedaBinaria.ResultadoBusquedaMejorada resultado =
                        busquedaBinaria.buscarConAnalisis(REPETICIONES_ANALISIS);
                
                busquedaEnCurso = false;
                
                resultadoBinariaGuardado = new AnalizadorAlgoritmos.ResultadoAnalisis(
                    "BINARIA",
                    resultado.getIteraciones(),
                    resultado.getTiempoPromedioNs(),
                    resultado.isEncontrado(),
                    resultado.getPosicion(),
                    buscaminas.getTablero().getTamaño()
                );
                
                SwingUtilities.invokeLater(() -> {
                    notificarAlgoritmoEjecutado("BINARIA", resultado.getIteraciones(),
                            resultado.getTiempoPromedioNs() / 1_000_000,
                            resultado.isEncontrado(), resultado.getPosicion());
                    
                    if (resultadoSecuencialGuardado != null) {
                        notificarAnalisisMejorado();
                    }
                    
                    if (resultado.isEncontrado() && !buscaminas.isJuegoTerminado()) {
                        iniciarAnimacion(resultado.getPasos());
                    } else {
                        notificarEstadoCambiado("JUGANDO", "#2ECC71");
                    }
                });
                
            } catch (Exception e) {
                busquedaEnCurso = false;
                SwingUtilities.invokeLater(() -> {
                    notificarError("Error en búsqueda binaria: " + e.getMessage());
                    notificarEstadoCambiado("JUGANDO", "#2ECC71");
                });
            }
        }).start();
    }
    
    private void iniciarAnimacion(List<Integer> pasos) {
        if (pasos == null || pasos.isEmpty()) return;
        
        animacionEnCurso = true;
        pasosAnimacion = new ArrayList<>(pasos);
        pasoActualAnimacion = 0;
        timerAnimacion.start();
        notificarAnimacionIniciada(pasos);
    }
    
    public void detenerAnimacion() {
        if (timerAnimacion.isRunning()) {
            timerAnimacion.stop();
        }
        animacionEnCurso = false;
        pasosAnimacion.clear();
        pasoActualAnimacion = 0;
        notificarAnimacionDetenida();
        notificarJuegoActualizado();
        notificarEstadoCambiado("JUGANDO", "#2ECC71");
    }
    
    private void detenerBusqueda() {
        busquedaEnCurso = false;
    }
    
    public void establecerJugador(String nombreJugador) {
        this.jugadorActual = gestorPuntuaciones.obtenerOCrearJugador(nombreJugador);
    }
    
    public Jugador getJugadorActual() {
        return jugadorActual;
    }
    
    public GestorPuntuaciones getGestorPuntuaciones() {
        return gestorPuntuaciones;
    }
    
    public int calcularPuntuacionActual() {
        int casillasDescubiertas = buscaminas.contarCasillasDescubiertas();
        int totalCasillas = buscaminas.getTamaño() * buscaminas.getTamaño() - buscaminas.getNumMinas();
        
        int puntuacionBase = gestorPuntuaciones.calcularPuntuacion(
            buscaminas.getDificultad(), 
            tiempoTranscurrido,
            !buscaminas.isJuegoTerminado() || verificarVictoria(),
            casillasDescubiertas,
            totalCasillas
        );
        
        return puntuacionBase + buscaminas.getBonificacionPuntos();
    }
    
    public Buscaminas getBuscaminas() { return buscaminas; }
    public Dificultad getDificultad() { return buscaminas.getDificultad(); }
    public int getTamaño() { return buscaminas.getTamaño(); }
    public int getMinasRestantes() { return buscaminas.getMinasRestantes(); }
    public boolean isJuegoTerminado() { return buscaminas.isJuegoTerminado(); }
    public int getTesoroPosicion() { return buscaminas.getTesoroPosicion(); }
    public int getEstadoCasilla(int posicion) { return buscaminas.getEstadoCasilla(posicion); }
    public int getTiempoTranscurrido() { return tiempoTranscurrido; }
    public int getTotalCasillas() { return buscaminas.getTamaño() * buscaminas.getTamaño(); }
    public boolean isBusquedaEnCurso() { return busquedaEnCurso || animacionEnCurso; }
    
    public void iniciarTimer() {
        timerJuego.start();
    }
    
    public void detenerTimer() {
        timerJuego.stop();
    }
}