package vista;

import modelo.AnalizadorAlgoritmos;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class DialogoAnalisisAlgoritmos extends JDialog {
    
    private final Color COLOR_FONDO = new Color(240, 245, 250);
    private final Color COLOR_SECUENCIAL = new Color(52, 152, 219);
    private final Color COLOR_BINARIA = new Color(46, 204, 113);
    private final Color COLOR_TEXTO = new Color(44, 62, 80);
    private final Color COLOR_GANADOR = new Color(241, 196, 15);
    
    public DialogoAnalisisAlgoritmos(Frame parent, AnalizadorAlgoritmos.ComparacionResultados comparacion) {
        super(parent, "Análisis Comparativo de Algoritmos", true);
        
        setSize(700, 600);
        setLocationRelativeTo(parent);
        setResizable(false);
        getContentPane().setBackground(COLOR_FONDO);
        setLayout(new BorderLayout(10, 10));
        
        // Panel principal con padding
        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBackground(COLOR_FONDO);
        panelPrincipal.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        // Título
        JLabel lblTitulo = new JLabel("Análisis Comparativo de Algoritmos de Búsqueda");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitulo.setForeground(COLOR_TEXTO);
        lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);
        lblTitulo.setBorder(new EmptyBorder(0, 0, 15, 0));
        panelPrincipal.add(lblTitulo, BorderLayout.NORTH);
        
        // Panel central con tabs
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        // Tab 1: Comparación general
        tabbedPane.addTab("Comparación", crearPanelComparacion(comparacion));
        
        // Tab 2: Detalles Secuencial
        if (comparacion.getResultadoSecuencial() != null) {
            tabbedPane.addTab("Búsqueda Secuencial", 
                crearPanelDetalles(comparacion.getResultadoSecuencial(), COLOR_SECUENCIAL));
        }
        
        // Tab 3: Detalles Binaria
        if (comparacion.getResultadoBinaria() != null) {
            tabbedPane.addTab("Búsqueda Binaria", 
                crearPanelDetalles(comparacion.getResultadoBinaria(), COLOR_BINARIA));
        }
        
        panelPrincipal.add(tabbedPane, BorderLayout.CENTER);
        
        // Botón cerrar
        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnCerrar.setBackground(new Color(52, 152, 219));
        btnCerrar.setForeground(Color.WHITE);
        btnCerrar.setFocusPainted(false);
        btnCerrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCerrar.addActionListener(e -> dispose());
        
        JPanel panelBoton = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelBoton.setBackground(COLOR_FONDO);
        panelBoton.add(btnCerrar);
        panelPrincipal.add(panelBoton, BorderLayout.SOUTH);
        
        add(panelPrincipal);
    }
    
    private JPanel crearPanelComparacion(AnalizadorAlgoritmos.ComparacionResultados comparacion) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(COLOR_FONDO);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        // Resumen ejecutivo
        JPanel panelResumen = new JPanel(new GridLayout(1, 2, 10, 0));
        panelResumen.setBackground(COLOR_FONDO);
        
        // Tarjeta Secuencial
        if (comparacion.getResultadoSecuencial() != null) {
            panelResumen.add(crearTarjetaResumen(
                "Búsqueda Secuencial",
                comparacion.getResultadoSecuencial(),
                COLOR_SECUENCIAL,
                comparacion.getAlgoritmoMasRapido().equals("SECUENCIAL")
            ));
        }
        
        // Tarjeta Binaria
        if (comparacion.getResultadoBinaria() != null) {
            panelResumen.add(crearTarjetaResumen(
                "Búsqueda Binaria",
                comparacion.getResultadoBinaria(),
                COLOR_BINARIA,
                comparacion.getAlgoritmoMasRapido().equals("BINARIA")
            ));
        }
        
        panel.add(panelResumen, BorderLayout.NORTH);
        
        // Comparación detallada
        JTextArea txtComparacion = new JTextArea(comparacion.getComparacionDetallada());
        txtComparacion.setFont(new Font("Consolas", Font.PLAIN, 12));
        txtComparacion.setEditable(false);
        txtComparacion.setBackground(Color.WHITE);
        txtComparacion.setBorder(new CompoundBorder(
            new LineBorder(new Color(189, 195, 199), 1, true),
            new EmptyBorder(10, 10, 10, 10)
        ));
        
        JScrollPane scroll = new JScrollPane(txtComparacion);
        scroll.setBorder(BorderFactory.createTitledBorder(
            new LineBorder(new Color(189, 195, 199), 1, true),
            "Análisis Detallado",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 12),
            COLOR_TEXTO
        ));
        
        panel.add(scroll, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel crearTarjetaResumen(String nombre, AnalizadorAlgoritmos.ResultadoAnalisis resultado, 
                                       Color color, boolean ganador) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new CompoundBorder(
            new LineBorder(ganador ? COLOR_GANADOR : color, ganador ? 3 : 2, true),
            new EmptyBorder(10, 10, 10, 10)
        ));
        
        // Título
        JLabel lblNombre = new JLabel(nombre);
        lblNombre.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblNombre.setForeground(color);
        lblNombre.setHorizontalAlignment(SwingConstants.CENTER);
        
        if (ganador) {
            lblNombre.setText("<html>" + nombre + " <span style='color: #F1C40F;'>★</span></html>");
        }
        
        // Datos
        JPanel panelDatos = new JPanel(new GridLayout(4, 1, 5, 5));
        panelDatos.setBackground(Color.WHITE);
        
        panelDatos.add(crearEtiquetaDato("Iteraciones:", resultado.getIteraciones() + " pasos"));
        panelDatos.add(crearEtiquetaDato("Tiempo:", 
            String.format("%.2f µs", resultado.getTiempoMicrosegundos())));
        panelDatos.add(crearEtiquetaDato("Complejidad:", resultado.getComplejidadTeorica()));
        panelDatos.add(crearEtiquetaDato("Eficiencia:", 
            String.format("%.1f%%", resultado.getPorcentajeIteracionesUsadas())));
        
        panel.add(lblNombre, BorderLayout.NORTH);
        panel.add(panelDatos, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel crearEtiquetaDato(String etiqueta, String valor) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        panel.setBackground(Color.WHITE);
        
        JLabel lblEtiqueta = new JLabel(etiqueta);
        lblEtiqueta.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblEtiqueta.setForeground(new Color(127, 140, 141));
        
        JLabel lblValor = new JLabel(valor);
        lblValor.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblValor.setForeground(COLOR_TEXTO);
        
        panel.add(lblEtiqueta);
        panel.add(lblValor);
        
        return panel;
    }
    
    private JPanel crearPanelDetalles(AnalizadorAlgoritmos.ResultadoAnalisis resultado, Color color) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(COLOR_FONDO);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        // Panel de estadísticas
        JPanel panelStats = new JPanel(new GridLayout(3, 2, 10, 10));
        panelStats.setBackground(COLOR_FONDO);
        
        panelStats.add(crearPanelStat("Iteraciones", resultado.getIteraciones() + " / " + 
            resultado.getIteracionesTeoricasMaximas(), color));
        panelStats.add(crearPanelStat("Tiempo Ejecución", 
            String.format("%.2f µs", resultado.getTiempoMicrosegundos()), color));
        panelStats.add(crearPanelStat("Nanosegundos", 
            resultado.getTiempoNanosegundos() + " ns", color));
        panelStats.add(crearPanelStat("Complejidad", resultado.getComplejidadTeorica(), color));
        panelStats.add(crearPanelStat("Elementos", resultado.getTamanoDatos() + " datos", color));
        panelStats.add(crearPanelStat("Uso Eficiente", 
            String.format("%.1f%%", resultado.getPorcentajeIteracionesUsadas()), color));
        
        panel.add(panelStats, BorderLayout.NORTH);
        
        // Análisis de complejidad
        JTextArea txtAnalisis = new JTextArea(resultado.getAnalisisComplejidad());
        txtAnalisis.setFont(new Font("Consolas", Font.PLAIN, 12));
        txtAnalisis.setEditable(false);
        txtAnalisis.setBackground(Color.WHITE);
        txtAnalisis.setBorder(new EmptyBorder(10, 10, 10, 10));
        txtAnalisis.setLineWrap(true);
        txtAnalisis.setWrapStyleWord(true);
        
        JScrollPane scroll = new JScrollPane(txtAnalisis);
        scroll.setBorder(BorderFactory.createTitledBorder(
            new LineBorder(color, 1, true),
            "Análisis de Complejidad",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 12),
            COLOR_TEXTO
        ));
        
        panel.add(scroll, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel crearPanelStat(String titulo, String valor, Color color) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new CompoundBorder(
            new LineBorder(color, 1, true),
            new EmptyBorder(10, 10, 10, 10)
        ));
        
        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblTitulo.setForeground(new Color(127, 140, 141));
        
        JLabel lblValor = new JLabel(valor);
        lblValor.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblValor.setForeground(color);
        
        panel.add(lblTitulo, BorderLayout.NORTH);
        panel.add(lblValor, BorderLayout.CENTER);
        
        return panel;
    }
}