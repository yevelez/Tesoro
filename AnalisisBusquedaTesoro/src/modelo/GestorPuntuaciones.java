package modelo;

import java.util.HashMap;
import java.util.Map;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.Comparator;

public class GestorPuntuaciones {
    private Map<String, Jugador> jugadores;
    private static final String ARCHIVO_PUNTUACIONES = "puntuaciones.txt";
    
    public GestorPuntuaciones() {
        this.jugadores = new HashMap<>();
        cargarPuntuaciones();
    }
    
    public Jugador obtenerOCrearJugador(String nombre) {
        nombre = nombre.trim();
        if (nombre.isEmpty()) {
            nombre = "Jugador";
        }
        
        String nombreKey = nombre.toLowerCase();
        
        if (!jugadores.containsKey(nombreKey)) {
            jugadores.put(nombreKey, new Jugador(nombre));
        }
        
        return jugadores.get(nombreKey);
    }
    
    /**
     * Calcula la puntuación base del juego sin bonificaciones de tesoros
     * - Victoria: Puntuación base - tiempo usado (más rápido = más puntos)
     * - Derrota: Casillas descubiertas * factor (progreso = puntos bajos)
     * 
     * IMPORTANTE: Esta puntuación NO incluye bonificaciones de tesoros.
     * Las bonificaciones (+500 del tesoro dorado) se agregan en JuegoController
     */
    public int calcularPuntuacion(Dificultad dificultad, int tiempo, boolean victoria, 
                                   int casillasDescubiertas, int totalCasillas) {
        int puntuacionBase = 0;
        switch (dificultad) {
            case FACIL:
                puntuacionBase = 1000;
                break;
            case MEDIO:
                puntuacionBase = 2000;
                break;
            case DIFICIL:
                puntuacionBase = 3000;
                break;
        }
        
        if (victoria) {
            // Victoria: puntuación base menos el tiempo (más rápido = más puntos)
            int puntuacion = puntuacionBase - tiempo;
            return Math.max(puntuacion, 100);
        } else {
            // Derrota: puntos por progreso (casillas descubiertas)
            // 30% del máximo posible según progreso
            double porcentajeCompletado = (double) casillasDescubiertas / totalCasillas;
            int puntuacion = (int) (puntuacionBase * porcentajeCompletado * 0.3);
            return Math.max(puntuacion, 10);
        }
    }
    
    /**
     * Registra una partida completa (victoria o derrota)
     * Calcula la puntuación base y la guarda
     */
    public void registrarPartida(String nombreJugador, Dificultad dificultad, int tiempo, 
                                 boolean victoria, int casillasDescubiertas, int totalCasillas) {
        Jugador jugador = obtenerOCrearJugador(nombreJugador);
        int puntuacion = calcularPuntuacion(dificultad, tiempo, victoria, casillasDescubiertas, totalCasillas);
        jugador.actualizarPuntuacion(puntuacion, dificultad, tiempo, victoria);
        guardarPuntuaciones();
    }
    
    /**
     * Registra una partida con puntuación ya calculada
     * Útil cuando la puntuación incluye bonificaciones de tesoros
     */
    public void registrarPartidaConPuntuacion(String nombreJugador, int puntuacion, 
                                              Dificultad dificultad, int tiempo, boolean victoria) {
        Jugador jugador = obtenerOCrearJugador(nombreJugador);
        jugador.actualizarPuntuacion(puntuacion, dificultad, tiempo, victoria);
        guardarPuntuaciones();
    }
    
    public boolean esJugadorExistente(String nombre) {
        return jugadores.containsKey(nombre.trim().toLowerCase());
    }
    
    public Jugador obtenerJugador(String nombre) {
        return jugadores.get(nombre.trim().toLowerCase());
    }
    
    public List<Jugador> obtenerTopJugadores() {
        List<Jugador> lista = new ArrayList<>(jugadores.values());
        Collections.sort(lista, new Comparator<Jugador>() {
            @Override
            public int compare(Jugador j1, Jugador j2) {
                return Integer.compare(j2.getMejorPuntuacion(), j1.getMejorPuntuacion());
            }
        });
        return lista;
    }
    
    /**
     * Obtiene estadísticas del jugador
     */
    public String obtenerEstadisticas(String nombreJugador) {
        Jugador jugador = obtenerJugador(nombreJugador);
        if (jugador == null || jugador.getMejorPuntuacion() == 0) {
            return "Sin estadísticas disponibles";
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("=== ESTADÍSTICAS DE ").append(jugador.getNombre().toUpperCase()).append(" ===\n\n");
        sb.append("Mejor Puntuación: ").append(jugador.getMejorPuntuacion()).append(" puntos\n");
        sb.append("Dificultad: ").append(jugador.getMejorDificultad().getNombre()).append("\n");
        sb.append("Tiempo: ").append(jugador.getMejorTiempo()).append(" segundos\n");
        sb.append("Resultado: ").append(jugador.isVictoria() ? "VICTORIA" : "DERROTA").append("\n");
        
        return sb.toString();
    }
    
    private void guardarPuntuaciones() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ARCHIVO_PUNTUACIONES))) {
            for (Jugador jugador : jugadores.values()) {
                if (jugador.getMejorPuntuacion() > 0) {
                    writer.write(String.format("%s|%d|%s|%d|%b%n",
                        jugador.getNombre(),
                        jugador.getMejorPuntuacion(),
                        jugador.getMejorDificultad().name(),
                        jugador.getMejorTiempo(),
                        jugador.isVictoria()));
                }
            }
        } catch (IOException e) {
            System.err.println("Error al guardar puntuaciones: " + e.getMessage());
        }
    }
    
    private void cargarPuntuaciones() {
        File archivo = new File(ARCHIVO_PUNTUACIONES);
        if (!archivo.exists()) {
            return;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(ARCHIVO_PUNTUACIONES))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                String[] partes = linea.split("\\|");
                if (partes.length >= 4) {
                    String nombre = partes[0];
                    int puntuacion = Integer.parseInt(partes[1]);
                    Dificultad dificultad = Dificultad.valueOf(partes[2]);
                    int tiempo = Integer.parseInt(partes[3]);
                    boolean victoria = partes.length >= 5 ? Boolean.parseBoolean(partes[4]) : true;
                    
                    Jugador jugador = obtenerOCrearJugador(nombre);
                    jugador.actualizarPuntuacion(puntuacion, dificultad, tiempo, victoria);
                }
            }
        } catch (IOException e) {
            System.err.println("Error al cargar puntuaciones: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.err.println("Error al parsear datos: " + e.getMessage());
        }
    }
    
    /**
     * Limpia todas las puntuaciones (útil para testing o reset)
     */
    public void limpiarPuntuaciones() {
        jugadores.clear();
        File archivo = new File(ARCHIVO_PUNTUACIONES);
        if (archivo.exists()) {
            archivo.delete();
        }
    }
    
    /**
     * Obtiene el número total de jugadores registrados
     */
    public int getTotalJugadores() {
        return jugadores.size();
    }
    
    /**
     * Obtiene la puntuación más alta registrada
     */
    public int getPuntuacionMaxima() {
        int maxPuntuacion = 0;
        for (Jugador jugador : jugadores.values()) {
            if (jugador.getMejorPuntuacion() > maxPuntuacion) {
                maxPuntuacion = jugador.getMejorPuntuacion();
            }
        }
        return maxPuntuacion;
    }
    
    /**
     * Exporta las puntuaciones a un formato legible
     */
    public String exportarRanking() {
        List<Jugador> ranking = obtenerTopJugadores();
        StringBuilder sb = new StringBuilder();
        sb.append("=== RANKING DE PUNTUACIONES ===\n\n");
        
        int posicion = 1;
        for (Jugador jugador : ranking) {
            if (jugador.getMejorPuntuacion() > 0) {
                sb.append(String.format("%d. %s - %d puntos (%s, %ds)%n",
                    posicion,
                    jugador.getNombre(),
                    jugador.getMejorPuntuacion(),
                    jugador.getMejorDificultad().getNombre(),
                    jugador.getMejorTiempo()));
                posicion++;
            }
        }
        
        if (posicion == 1) {
            sb.append("No hay puntuaciones registradas\n");
        }
        
        return sb.toString();
    }
}