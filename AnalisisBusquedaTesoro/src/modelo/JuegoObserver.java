package modelo;

import java.util.List;

public interface JuegoObserver {
    void onJuegoActualizado();
    void onJuegoTerminado(boolean victoria);
    void onMinasRestantesCambiadas(int minasRestantes);
    void onTiempoActualizado(int segundos);
    void onEstadoCambiado(String estado, String color);
    void onDificultadCambiada(String nombre);
    void onAlgoritmoEjecutado(String tipo, int pasos, long tiempoMs, boolean encontrado, int posicion);
    void onAnimacionIniciada(List<Integer> pasos);
    void onAnimacionDetenida();  
    void onError(String mensaje);
    void onPasoAnimacion(int paso);
    void onModoContrarrelojActivado();
    void onTiempoContrarrelojActualizado(int segundosRestantes);
    void onAnalisisMejoradoDisponible(AnalizadorAlgoritmos.ResultadoAnalisis resultadoSecuencial,
                                     AnalizadorAlgoritmos.ResultadoAnalisis resultadoBinaria);
}