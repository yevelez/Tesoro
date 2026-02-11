package vista;

import controlador.JuegoController;
import modelo.JuegoObserver;
import modelo.Dificultad;
import modelo.Jugador;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class JuegoGUI extends JFrame implements JuegoObserver {
    private JuegoController controller;
    private JPanel panelTablero;
    private JLabel lblMinasRestantes, lblTiempo, lblDificultad, lblEstado;
    private JLabel lblPasosSecuencial, lblPasosBinaria;
    private JLabel lblTiempoSecuencial, lblTiempoBinaria;
    private JLabel lblContrarreloj;
    private JButton btnReiniciar, btnMostrarSolucion, btnVerPuntuaciones, btnManual;
    private JButton btnBuscarSecuencial, btnBuscarBinaria;
    private JComboBox<String> comboDificultad;
    
    private JButton[] casillas;
    private Timer timerAnimacion;
    private boolean animacionEnCurso = false;
    private List<Integer> pasosAnimacion;
    
    private final Color COLOR_FONDO = new Color(240, 245, 250);
    private final Color COLOR_BOTON_PRIMARIO = new Color(52, 152, 219);
    private final Color COLOR_BOTON_SECUNDARIO = new Color(231, 76, 60);
    private final Color COLOR_BOTON_EXITO = new Color(46, 204, 113);
    private final Color COLOR_BOTON_ADVERTENCIA = new Color(241, 196, 15);
    private final Color COLOR_TEXTO_OSCURO = new Color(44, 62, 80);
    private final Color COLOR_CASILLA_NORMAL = new Color(189, 195, 199);
    private final Color COLOR_CASILLA_DESCUBIERTA = new Color(236, 240, 241);
    private final Color COLOR_CASILLA_BANDERA = new Color(231, 76, 60);
    private final Color COLOR_CASILLA_DUDA = new Color(243, 156, 18);
    private final Color COLOR_CASILLA_MINA = new Color(192, 57, 43);
    private final Color COLOR_TESORO_AZUL = new Color(52, 152, 219);
    private final Color COLOR_TESORO_DORADO = new Color(241, 196, 15);
    private final Color COLOR_TESORO_MORADO = new Color(155, 89, 182);
    private final Color COLOR_INDICADOR = new Color(255, 215, 0, 80);
    private final Color COLOR_REVELADA = new Color(230, 126, 34);
    
    public JuegoGUI() {
        controller = new JuegoController();
        controller.agregarObserver(this);
        
        setTitle("Buscaminas - Análisis de Algoritmos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(COLOR_FONDO);
        setLayout(new BorderLayout(10, 10));
        
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        inicializarPanelSuperior();
        inicializarPanelCentral();
        inicializarPanelDerecho();
        inicializarTimerAnimacion();
        
        pedirNombreJugador();
        
        controller.iniciarTimer();
        setVisible(true);
    }
    
    private void pedirNombreJugador() {
        String nombre = JOptionPane.showInputDialog(
            this,
            "Ingresa tu nombre para comenzar:",
            "Bienvenido al Buscaminas",
            JOptionPane.QUESTION_MESSAGE
        );
        
        if (nombre == null || nombre.trim().isEmpty()) {
            nombre = "Jugador";
        }
        
        controller.establecerJugador(nombre);
        
        if (controller.getGestorPuntuaciones().esJugadorExistente(nombre)) {
            Jugador jugador = controller.getJugadorActual();
            if (jugador.getMejorPuntuacion() > 0) {
                JOptionPane.showMessageDialog(
                    this,
                    String.format("¡Bienvenido de nuevo, %s!\n\nTu mejor puntuación:\n%d puntos (%s en %d segundos)",
                        jugador.getNombre(),
                        jugador.getMejorPuntuacion(),
                        jugador.getMejorDificultad().getNombre(),
                        jugador.getMejorTiempo()),
                    "Récord Personal",
                    JOptionPane.INFORMATION_MESSAGE
                );
            }
        }
    }
    
    private void inicializarPanelSuperior() {
        JPanel panelSuperior = new JPanel(new BorderLayout(10, 10));
        panelSuperior.setBackground(COLOR_FONDO);
        panelSuperior.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(189, 195, 199), 1, true),
            new EmptyBorder(10, 15, 10, 15)
        ));
        
        JPanel panelInfo = new JPanel(new GridLayout(2, 3, 15, 10));
        panelInfo.setBackground(COLOR_FONDO);
        
        JPanel panelMinas = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        panelMinas.setBackground(COLOR_FONDO);
        JLabel iconoMinas = new JLabel("MINAS:");
        iconoMinas.setFont(new Font("Segoe UI", Font.BOLD, 14));
        iconoMinas.setForeground(COLOR_TEXTO_OSCURO);
        lblMinasRestantes = new JLabel(String.valueOf(controller.getMinasRestantes()));
        lblMinasRestantes.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblMinasRestantes.setForeground(COLOR_BOTON_SECUNDARIO);
        panelMinas.add(iconoMinas);
        panelMinas.add(lblMinasRestantes);
        
        JPanel panelTiempo = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        panelTiempo.setBackground(COLOR_FONDO);
        JLabel iconoTiempo = new JLabel("TIEMPO:");
        iconoTiempo.setFont(new Font("Segoe UI", Font.BOLD, 14));
        iconoTiempo.setForeground(COLOR_TEXTO_OSCURO);
        lblTiempo = new JLabel("0s");
        lblTiempo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTiempo.setForeground(COLOR_BOTON_PRIMARIO);
        panelTiempo.add(iconoTiempo);
        panelTiempo.add(lblTiempo);
        
        JPanel panelContrarreloj = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        panelContrarreloj.setBackground(COLOR_FONDO);
        JLabel iconoContrarreloj = new JLabel("CONTRARRELOJ:");
        iconoContrarreloj.setFont(new Font("Segoe UI", Font.BOLD, 14));
        iconoContrarreloj.setForeground(COLOR_TEXTO_OSCURO);
        lblContrarreloj = new JLabel("--");
        lblContrarreloj.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblContrarreloj.setForeground(COLOR_BOTON_SECUNDARIO);
        panelContrarreloj.add(iconoContrarreloj);
        panelContrarreloj.add(lblContrarreloj);
        
        JPanel panelDif = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        panelDif.setBackground(COLOR_FONDO);
        JLabel iconoDif = new JLabel("DIFICULTAD:");
        iconoDif.setFont(new Font("Segoe UI", Font.BOLD, 14));
        iconoDif.setForeground(COLOR_TEXTO_OSCURO);
        lblDificultad = new JLabel(controller.getDificultad().getNombre());
        lblDificultad.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblDificultad.setForeground(new Color(155, 89, 182));
        panelDif.add(iconoDif);
        panelDif.add(lblDificultad);
        
        JPanel panelEstado = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        panelEstado.setBackground(COLOR_FONDO);
        JLabel iconoEstado = new JLabel("ESTADO:");
        iconoEstado.setFont(new Font("Segoe UI", Font.BOLD, 14));
        iconoEstado.setForeground(COLOR_TEXTO_OSCURO);
        lblEstado = new JLabel("JUGANDO");
        lblEstado.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblEstado.setForeground(COLOR_BOTON_EXITO);
        panelEstado.add(iconoEstado);
        panelEstado.add(lblEstado);
        
        panelInfo.add(panelMinas);
        panelInfo.add(panelTiempo);
        panelInfo.add(panelContrarreloj);
        panelInfo.add(panelDif);
        panelInfo.add(panelEstado);
        panelInfo.add(new JLabel());
        panelSuperior.add(panelInfo, BorderLayout.NORTH);
        
        JPanel panelControles = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panelControles.setBackground(COLOR_FONDO);
        
        JPanel panelSelector = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        panelSelector.setBackground(COLOR_FONDO);
        JLabel lblSelector = new JLabel("Nivel:");
        lblSelector.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSelector.setForeground(COLOR_TEXTO_OSCURO);
        
        comboDificultad = new JComboBox<>();
        comboDificultad.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        comboDificultad.setBackground(Color.WHITE);
        comboDificultad.setFocusable(false);
        for (Dificultad d : Dificultad.values()) {
            comboDificultad.addItem(d.getNombre());
        }
        comboDificultad.setSelectedItem(controller.getDificultad().getNombre());
        comboDificultad.addActionListener(e -> {
            String seleccion = (String) comboDificultad.getSelectedItem();
            for (Dificultad d : Dificultad.values()) {
                if (d.getNombre().equals(seleccion)) {
                    controller.cambiarDificultad(d);
                    break;
                }
            }
        });
        panelSelector.add(lblSelector);
        panelSelector.add(comboDificultad);
        
        btnReiniciar = crearBoton("Nuevo Juego", COLOR_BOTON_PRIMARIO);
        btnReiniciar.addActionListener(e -> {
            pedirNombreJugador();
            controller.reiniciarJuego();
        });
        
        btnMostrarSolucion = crearBoton("Ver Solución", COLOR_BOTON_ADVERTENCIA);
        btnMostrarSolucion.addActionListener(e -> controller.revelarSolucion());
        
        btnVerPuntuaciones = crearBoton("Puntuaciones", new Color(155, 89, 182));
        btnVerPuntuaciones.addActionListener(e -> mostrarPuntuaciones());
        
        btnManual = crearBoton("Manual", COLOR_BOTON_EXITO);
        btnManual.addActionListener(e -> mostrarManual());
        
        panelControles.add(panelSelector);
        panelControles.add(btnReiniciar);
        panelControles.add(btnMostrarSolucion);
        panelControles.add(btnVerPuntuaciones);
        panelControles.add(btnManual);
        panelSuperior.add(panelControles, BorderLayout.SOUTH);
        
        add(panelSuperior, BorderLayout.NORTH);
    }
    
    private void inicializarPanelCentral() {
        JPanel panelCentral = new JPanel(new BorderLayout(10, 10));
        panelCentral.setBackground(COLOR_FONDO);
        
        JLabel tituloTablero = new JLabel("TABLERO DE BÚSQUEDA", SwingConstants.CENTER);
        tituloTablero.setFont(new Font("Segoe UI", Font.BOLD, 16));
        tituloTablero.setForeground(COLOR_TEXTO_OSCURO);
        panelCentral.add(tituloTablero, BorderLayout.NORTH);
        
        JPanel contenedorTablero = new JPanel(new BorderLayout());
        contenedorTablero.setBackground(Color.WHITE);
        contenedorTablero.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(189, 195, 199), 2, true),
            new EmptyBorder(10, 10, 10, 10)
        ));
        
        panelTablero = new JPanel();
        panelTablero.setBackground(Color.WHITE);
        contenedorTablero.add(panelTablero, BorderLayout.CENTER);
        
        actualizarTablero();
        panelCentral.add(contenedorTablero, BorderLayout.CENTER);
        add(panelCentral, BorderLayout.CENTER);
    }
    
    private void inicializarPanelDerecho() {
        JPanel panelDerecho = new JPanel();
        panelDerecho.setLayout(new BoxLayout(panelDerecho, BoxLayout.Y_AXIS));
        panelDerecho.setBackground(COLOR_FONDO);
        panelDerecho.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        panelDerecho.setPreferredSize(new Dimension(250, 0));
        
        JLabel titulo = new JLabel("ALGORITMOS");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titulo.setForeground(COLOR_TEXTO_OSCURO);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelDerecho.add(titulo);
        panelDerecho.add(Box.createRigidArea(new Dimension(0, 15)));
        
        JPanel panelSecuencial = crearPanelAlgoritmo(
            "BÚSQUEDA SECUENCIAL",
            "O(n)",
            COLOR_BOTON_PRIMARIO
        );
        lblPasosSecuencial = new JLabel("Pasos: -");
        lblPasosSecuencial.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblTiempoSecuencial = new JLabel("Tiempo: -");
        lblTiempoSecuencial.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        
        btnBuscarSecuencial = crearBoton("Buscar", COLOR_BOTON_PRIMARIO);
        btnBuscarSecuencial.addActionListener(e -> controller.ejecutarBusquedaSecuencial());
        
        JPanel infoSecuencial = new JPanel();
        infoSecuencial.setLayout(new BoxLayout(infoSecuencial, BoxLayout.Y_AXIS));
        infoSecuencial.setBackground(Color.WHITE);
        infoSecuencial.add(lblPasosSecuencial);
        infoSecuencial.add(Box.createRigidArea(new Dimension(0, 3)));
        infoSecuencial.add(lblTiempoSecuencial);
        infoSecuencial.add(Box.createRigidArea(new Dimension(0, 8)));
        btnBuscarSecuencial.setAlignmentX(Component.CENTER_ALIGNMENT);
        infoSecuencial.add(btnBuscarSecuencial);
        
        panelSecuencial.add(infoSecuencial, BorderLayout.SOUTH);
        
        JPanel panelBinaria = crearPanelAlgoritmo(
            "BÚSQUEDA BINARIA",
            "O(log n)",
            COLOR_BOTON_EXITO
        );
        lblPasosBinaria = new JLabel("Pasos: -");
        lblPasosBinaria.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblTiempoBinaria = new JLabel("Tiempo: -");
        lblTiempoBinaria.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        
        btnBuscarBinaria = crearBoton("Buscar", COLOR_BOTON_EXITO);
        btnBuscarBinaria.addActionListener(e -> controller.ejecutarBusquedaBinaria());
        
        JPanel infoBinaria = new JPanel();
        infoBinaria.setLayout(new BoxLayout(infoBinaria, BoxLayout.Y_AXIS));
        infoBinaria.setBackground(Color.WHITE);
        infoBinaria.add(lblPasosBinaria);
        infoBinaria.add(Box.createRigidArea(new Dimension(0, 3)));
        infoBinaria.add(lblTiempoBinaria);
        infoBinaria.add(Box.createRigidArea(new Dimension(0, 8)));
        btnBuscarBinaria.setAlignmentX(Component.CENTER_ALIGNMENT);
        infoBinaria.add(btnBuscarBinaria);
        
        panelBinaria.add(infoBinaria, BorderLayout.SOUTH);
        
        panelDerecho.add(panelSecuencial);
        panelDerecho.add(Box.createRigidArea(new Dimension(0, 15)));
        panelDerecho.add(panelBinaria);
        
        add(panelDerecho, BorderLayout.EAST);
    }
    
    private JPanel crearPanelAlgoritmo(String titulo, String complejidad, Color color) {
        JPanel panel = new JPanel(new BorderLayout(5, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(color, 2, true),
            new EmptyBorder(10, 10, 10, 10)
        ));
        panel.setMaximumSize(new Dimension(250, 200));
        
        JLabel lblTitulo = new JLabel(titulo, SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTitulo.setForeground(color);
        
        JLabel lblDesc = new JLabel(complejidad, SwingConstants.CENTER);
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblDesc.setForeground(COLOR_TEXTO_OSCURO);
        
        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.setBackground(Color.WHITE);
        panelSuperior.add(lblTitulo, BorderLayout.NORTH);
        panelSuperior.add(lblDesc, BorderLayout.CENTER);
        
        panel.add(panelSuperior, BorderLayout.NORTH);
        return panel;
    }
    
    private JButton crearBoton(String texto, Color color) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        boton.setBackground(color);
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setPreferredSize(new Dimension(140, 35));
        
        boton.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                boton.setBackground(color.darker());
            }
            public void mouseExited(MouseEvent evt) {
                boton.setBackground(color);
            }
        });
        
        return boton;
    }
    
    private void mostrarManual() {
        String manual = "<html><body style='width: 450px; font-family: Segoe UI;'>" +
            "<h2 style='text-align: center; color: #2C3E50;'>MANUAL DE TESOROS</h2>" +
            "<hr>" +
            "<h3 style='color: #3498DB;'>Tesoro Azul (T)</h3>" +
            "<p><b>Efecto:</b> Activa el modo contrarreloj</p>" +
            "<ul>" +
            "<li>Fácil: 30 segundos</li>" +
            "<li>Medio: 45 segundos</li>" +
            "<li>Difícil: 60 segundos</li>" +
            "</ul>" +
            "<p><i>Debes ganar antes de que se agote el tiempo.</i></p>" +
            "<hr>" +
            "<h3 style='color: #F1C40F;'>Tesoro Dorado (T)</h3>" +
            "<p><b>Efecto:</b> Bonificación de puntos y tiempo</p>" +
            "<ul>" +
            "<li>+500 puntos a tu puntuación</li>" +
            "<li>Si hay contrarreloj activo: +15 segundos extra</li>" +
            "</ul>" +
            "<hr>" +
            "<h3 style='color: #9B59B6;'>Tesoro Morado (T)</h3>" +
            "<p><b>Efecto:</b> Revela 3 casillas especiales</p>" +
            "<ul>" +
            "<li>2 casillas con minas (marcadas en naranja)</li>" +
            "<li>1 casilla segura (también marcada en naranja)</li>" +
            "</ul>" +
            "<p><i>¡Cuidado! No sabrás cuál es cuál hasta que las descubras.</i></p>" +
            "<hr>" +
            "<h3 style='color: #E67E22;'>Indicadores</h3>" +
            "<p>Las casillas con fondo dorado indican que en esa <b>fila o columna</b> " +
            "hay un tesoro, pero no sabrás cuál de los 3 es.</p>" +
            "<hr>" +
            "<h3 style='color: #E74C3C;'>Controles</h3>" +
            "<ul>" +
            "<li><b>Clic izquierdo:</b> Descubrir casilla</li>" +
            "<li><b>Clic derecho:</b> Marcar (F → ? → nada)</li>" +
            "</ul>" +
            "</body></html>";
        
        JOptionPane.showMessageDialog(
            this,
            manual,
            "Manual del Juego",
            JOptionPane.INFORMATION_MESSAGE
        );
    }
    
    private void mostrarPuntuaciones() {
        List<Jugador> topJugadores = controller.getGestorPuntuaciones().obtenerTopJugadores();
        
        StringBuilder sb = new StringBuilder();
        sb.append("<html><body style='width: 350px; font-family: Segoe UI;'>");
        sb.append("<h2 style='text-align: center; color: #2C3E50;'>TABLA DE PUNTUACIONES</h2>");
        sb.append("<hr>");
        
        if (topJugadores.isEmpty()) {
            sb.append("<p style='text-align: center;'>No hay puntuaciones registradas</p>");
        } else {
            sb.append("<table style='width: 100%; border-collapse: collapse;'>");
            sb.append("<tr style='background-color: #ECF0F1; font-weight: bold;'>");
            sb.append("<th style='padding: 8px; text-align: left;'>Puesto</th>");
            sb.append("<th style='padding: 8px; text-align: left;'>Jugador</th>");
            sb.append("<th style='padding: 8px; text-align: center;'>Puntos</th>");
            sb.append("<th style='padding: 8px; text-align: center;'>Tiempo</th>");
            sb.append("</tr>");
            
            int puesto = 1;
            for (Jugador jugador : topJugadores) {
                if (jugador.getMejorPuntuacion() > 0) {
                    String colorFila = (puesto % 2 == 0) ? "#FFFFFF" : "#F8F9FA";
                    sb.append("<tr style='background-color: ").append(colorFila).append(";'>");
                    sb.append("<td style='padding: 8px;'>").append(puesto).append("</td>");
                    sb.append("<td style='padding: 8px;'>").append(jugador.getNombre()).append("</td>");
                    sb.append("<td style='padding: 8px; text-align: center;'>").append(jugador.getMejorPuntuacion()).append("</td>");
                    sb.append("<td style='padding: 8px; text-align: center;'>").append(jugador.getMejorTiempo()).append("s</td>");
                    sb.append("</tr>");
                    puesto++;
                }
            }
            sb.append("</table>");
        }
        
        sb.append("</body></html>");
        
        JOptionPane.showMessageDialog(
            this,
            sb.toString(),
            "Puntuaciones",
            JOptionPane.INFORMATION_MESSAGE
        );
    }
    
    private void inicializarTimerAnimacion() {
        timerAnimacion = new Timer(500, e -> {});
    }
    
    private void detenerAnimacion() {
        if (timerAnimacion != null && timerAnimacion.isRunning()) {
            timerAnimacion.stop();
        }
        animacionEnCurso = false;
        actualizarTablero();
    }
    
    @Override
    public void onJuegoActualizado() {
        SwingUtilities.invokeLater(() -> {
            actualizarTablero();
        });
    }
    
    @Override
    public void onJuegoTerminado(boolean victoria) {
        SwingUtilities.invokeLater(() -> {
            controller.detenerTimer();
            actualizarTablero();
            
            if (victoria) {
                int puntuacion = controller.calcularPuntuacionActual();
                Jugador jugador = controller.getJugadorActual();
                
                String mensaje = String.format(
                    "¡Felicidades, %s! Has ganado el juego\n\n" +
                    "Puntuación: %d puntos\n" +
                    "Dificultad: %s\n" +
                    "Tiempo: %d segundos\n\n" +
                    "Tu mejor puntuación: %d puntos",
                    jugador.getNombre(),
                    puntuacion,
                    controller.getDificultad().getNombre(),
                    controller.getTiempoTranscurrido(),
                    jugador.getMejorPuntuacion()
                );
                
                JOptionPane.showMessageDialog(this, mensaje, "¡Victoria!", JOptionPane.INFORMATION_MESSAGE);
            } else {
                boolean tiempoAgotado = controller.getBuscaminas().isModoContrarreloj() &&
                                       controller.getBuscaminas().getTiempoRestanteContrarreloj() == 0;
                String mensaje = tiempoAgotado ?
                    "¡Se acabó el tiempo! Has perdido\nIntenta de nuevo" :
                    "¡Boom! Has perdido\nIntenta de nuevo";
                JOptionPane.showMessageDialog(this, mensaje, "Game Over", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
    
    @Override
    public void onMinasRestantesCambiadas(int minasRestantes) {
        SwingUtilities.invokeLater(() -> {
            lblMinasRestantes.setText(String.valueOf(minasRestantes));
        });
    }
    
    @Override
    public void onTiempoActualizado(int segundos) {
        SwingUtilities.invokeLater(() -> {
            lblTiempo.setText(segundos + "s");
        });
    }
    
    @Override
    public void onEstadoCambiado(String estado, String colorHex) {
        SwingUtilities.invokeLater(() -> {
            lblEstado.setText(estado);
            lblEstado.setForeground(Color.decode(colorHex));
        });
    }
    
    @Override
    public void onDificultadCambiada(String nombre) {
        SwingUtilities.invokeLater(() -> {
            lblDificultad.setText(nombre);
            actualizarTablero();
        });
    }
    
    @Override
    public void onAlgoritmoEjecutado(String tipo, int pasos, long tiempoMs, boolean encontrado, int posicion) {
        SwingUtilities.invokeLater(() -> {
            if (tipo.equals("SECUENCIAL")) {
                lblPasosSecuencial.setText("Pasos: " + pasos);
                lblTiempoSecuencial.setText("Tiempo: " + tiempoMs + " ms");
            } else if (tipo.equals("BINARIA")) {
                lblPasosBinaria.setText("Pasos: " + pasos);
                lblTiempoBinaria.setText("Tiempo: " + tiempoMs + " ms");
            }
            
            String mensaje = encontrado ?
                "<html><div style='text-align: center;'>" +
                "<b>Algoritmo " + tipo + "</b><br><br>" +
                "Tesoro encontrado en posición: " + posicion + "<br>" +
                "Pasos requeridos: " + pasos + "<br>" +
                "Tiempo: " + tiempoMs + " ms</div></html>" :
                "<html><div style='text-align: center;'>" +
                "<b>Algoritmo " + tipo + "</b><br><br>" +
                "No encontró el tesoro<br>" +
                "Pasos realizados: " + pasos + "</div></html>";
            String titulo = "Resultado del Algoritmo";
            int tipoMensaje = encontrado ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE;
            JOptionPane.showMessageDialog(this, mensaje, titulo, tipoMensaje);
        });
    }
    
    @Override
    public void onAnimacionIniciada(List<Integer> pasos) {
        SwingUtilities.invokeLater(() -> {
            if (pasos != null && !pasos.isEmpty()) {
                pasosAnimacion = pasos;
                animacionEnCurso = true;
                timerAnimacion.start();
            }
        });
    }
    
    @Override
    public void onAnimacionDetenida() {
        SwingUtilities.invokeLater(() -> {
            detenerAnimacion();
        });
    }
    
    @Override
    public void onError(String mensaje) {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(this, mensaje, "Notificación", JOptionPane.INFORMATION_MESSAGE);
        });
    }
    
    @Override
    public void onPasoAnimacion(int paso) {
        SwingUtilities.invokeLater(() -> {
            if (casillas != null && paso > 0 && paso <= casillas.length) {
                JButton casilla = casillas[paso - 1];
                if (casilla != null) {
                    casilla.setBackground(new Color(52, 152, 219));
                    
                    Timer timer = new Timer(500, e -> {
                        actualizarTablero();
                        ((Timer)e.getSource()).stop();
                    });
                    timer.setRepeats(false);
                    timer.start();
                }
            }
        });
    }
    
    @Override
    public void onModoContrarrelojActivado() {
        SwingUtilities.invokeLater(() -> {
            lblContrarreloj.setForeground(COLOR_BOTON_SECUNDARIO);
        });
    }
    
    @Override
    public void onTiempoContrarrelojActualizado(int segundosRestantes) {
        SwingUtilities.invokeLater(() -> {
            lblContrarreloj.setText(segundosRestantes + "s");
            if (segundosRestantes <= 10) {
                lblContrarreloj.setForeground(Color.RED);
            } else {
                lblContrarreloj.setForeground(COLOR_BOTON_SECUNDARIO);
            }
        });
    }
    
    @Override
    public void onAnalisisMejoradoDisponible(modelo.AnalizadorAlgoritmos.ResultadoAnalisis resultadoSecuencial,
                                             modelo.AnalizadorAlgoritmos.ResultadoAnalisis resultadoBinaria) {
        SwingUtilities.invokeLater(() -> {
            modelo.AnalizadorAlgoritmos.ComparacionResultados comparacion =
                    new modelo.AnalizadorAlgoritmos.ComparacionResultados(resultadoSecuencial, resultadoBinaria);
            DialogoAnalisisAlgoritmos dialogo = new DialogoAnalisisAlgoritmos(this, comparacion);
            dialogo.setVisible(true);
        });
    }
    
    private void actualizarTablero() {
        if (panelTablero == null) return;
        
        panelTablero.removeAll();
        int tamaño = controller.getTamaño();
        
        int tamañoBoton = Math.min(50, 500 / Math.max(tamaño, 1));
        
        panelTablero.setLayout(new GridLayout(tamaño, tamaño, 2, 2));
        casillas = new JButton[tamaño * tamaño];
        
        for (int i = 0; i < tamaño * tamaño; i++) {
            final int posicion = i + 1;
            casillas[i] = new JButton();
            casillas[i].setFont(new Font("Segoe UI", Font.BOLD, tamañoBoton > 30 ? 14 : 10));
            casillas[i].setFocusPainted(false);
            casillas[i].setCursor(new Cursor(Cursor.HAND_CURSOR));
            
            int estado = controller.getEstadoCasilla(posicion);
            actualizarCasilla(casillas[i], estado, posicion);
            
            panelTablero.add(casillas[i]);
        }
        
        panelTablero.revalidate();
        panelTablero.repaint();
    }
    
    private void actualizarCasilla(JButton casilla, int estado, int posicion) {
        for (java.awt.event.ActionListener al : casilla.getActionListeners()) {
            casilla.removeActionListener(al);
        }
        
        for (java.awt.event.MouseListener ml : casilla.getMouseListeners()) {
            casilla.removeMouseListener(ml);
        }
        
        casilla.setBorder(BorderFactory.createLineBorder(new Color(149, 165, 166), 1));
        casilla.setEnabled(true);
        
        // Verificar si es una casilla revelada por el tesoro morado
        boolean esRevelada = controller.getBuscaminas().getMinasReveladas().contains(posicion);
        
        casilla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (animacionEnCurso) return;
                
                if (SwingUtilities.isLeftMouseButton(e)) {
                    if (estado == 0) {
                        controller.descubrirCasilla(posicion);
                    } else if (estado == -3 || estado == -4) {
                        controller.marcarCasilla(posicion);
                    }
                } else if (SwingUtilities.isRightMouseButton(e)) {
                    if (estado == 0 || estado == -3 || estado == -4) {
                        controller.marcarCasilla(posicion);
                    }
                }
            }
        });
        
        switch (estado) {
            case -1:
                casilla.setText("X");
                casilla.setBackground(COLOR_CASILLA_MINA);
                casilla.setForeground(Color.WHITE);
                casilla.setEnabled(false);
                break;
            case -2:
                casilla.setText("T");
                casilla.setBackground(COLOR_TESORO_AZUL);
                casilla.setForeground(Color.WHITE);
                casilla.setEnabled(false);
                break;
            case -6:
                casilla.setText("T");
                casilla.setBackground(COLOR_TESORO_DORADO);
                casilla.setForeground(Color.WHITE);
                casilla.setEnabled(false);
                break;
            case -7:
                casilla.setText("T");
                casilla.setBackground(COLOR_TESORO_MORADO);
                casilla.setForeground(Color.WHITE);
                casilla.setEnabled(false);
                break;
            case -3:
                casilla.setText("F");
                casilla.setBackground(esRevelada ? COLOR_REVELADA : COLOR_CASILLA_BANDERA);
                casilla.setForeground(Color.WHITE);
                break;
            case -4:
                casilla.setText("?");
                casilla.setBackground(esRevelada ? COLOR_REVELADA : COLOR_CASILLA_DUDA);
                casilla.setForeground(Color.WHITE);
                break;
            case -5:
                casilla.setText("");
                casilla.setBackground(COLOR_CASILLA_DESCUBIERTA);
                casilla.setEnabled(false);
                break;
            case 0:
                casilla.setText("");
                // Aplicar indicador si tiene tesoro en fila/columna
                if (controller.getBuscaminas().tieneIndicadorTesoro(posicion)) {
                    casilla.setBackground(COLOR_INDICADOR);
                } else if (esRevelada) {
                    casilla.setBackground(COLOR_REVELADA);
                } else {
                    casilla.setBackground(COLOR_CASILLA_NORMAL);
                }
                break;
            default:
                casilla.setText(String.valueOf(estado));
                casilla.setBackground(COLOR_CASILLA_DESCUBIERTA);
                Color[] coloresNumeros = {
                    COLOR_TEXTO_OSCURO,
                    new Color(41, 128, 185),
                    new Color(39, 174, 96),
                    new Color(231, 76, 60),
                    new Color(142, 68, 173),
                    new Color(230, 126, 34),
                    new Color(26, 188, 156),
                    new Color(149, 165, 166),
                    new Color(52, 73, 94)
                };
                if (estado > 0 && estado < coloresNumeros.length) {
                    casilla.setForeground(coloresNumeros[estado]);
                } else {
                    casilla.setForeground(Color.BLACK);
                }
                casilla.setEnabled(false);
                break;
        }
    }
}