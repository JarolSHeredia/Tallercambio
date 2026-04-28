import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JToolBar;
import javax.swing.SpinnerDateModel;
import javax.swing.WindowConstants;

import controladores.TemperaturaControlador;
import modelos.Temperatura;
import servicios.TemperaturaServicio;

public class FrmTemperaturas extends JFrame {

    private JSpinner spnDesde, spnHasta, spnFechaEspecifica;
    private JTabbedPane tpTemperaturas;
    private JPanel pnlGrafica;
    private JPanel pnlResultados;

    private List<Temperatura> datos;

    public FrmTemperaturas() {

        setTitle("Temperaturas por Ciudad");
        setSize(700, 450);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        JToolBar tb = new JToolBar();

        JButton btnGraficar = new JButton();
        btnGraficar.setIcon(new ImageIcon(getClass().getResource("/iconos/Grafica.png")));
        btnGraficar.setToolTipText("Gráfica de promedios por ciudad");
        btnGraficar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                btnGraficarClick();
            }
        });
        tb.add(btnGraficar);

        JButton btnConsultar = new JButton();
        btnConsultar.setIcon(new ImageIcon(getClass().getResource("/iconos/Datos.png")));
        btnConsultar.setToolTipText("Ciudad más y menos calurosa en una fecha");
        btnConsultar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                btnConsultarClick();
            }
        });
        tb.add(btnConsultar);

        JPanel pnlPrincipal = new JPanel();
        pnlPrincipal.setLayout(new BoxLayout(pnlPrincipal, BoxLayout.Y_AXIS));

        JPanel pnlRango = new JPanel();
        pnlRango.setPreferredSize(new Dimension(pnlRango.getWidth(), 50));
        pnlRango.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        pnlRango.setLayout(null);

        JLabel lblDesde = new JLabel("Desde:");
        lblDesde.setBounds(10, 10, 50, 25);
        pnlRango.add(lblDesde);

        // Fecha inicial por defecto: 1 enero 2024
        Calendar cal = Calendar.getInstance();
        cal.set(2024, Calendar.JANUARY, 1);
        Date fechaInicio = cal.getTime();
        cal.set(2024, Calendar.JANUARY, 3);
        Date fechaFin = cal.getTime();

        spnDesde = new JSpinner(new SpinnerDateModel(fechaInicio, null, null, Calendar.DAY_OF_MONTH));
        JSpinner.DateEditor editorDesde = new JSpinner.DateEditor(spnDesde, "dd/MM/yyyy");
        spnDesde.setEditor(editorDesde);
        spnDesde.setBounds(65, 10, 110, 25);
        pnlRango.add(spnDesde);

        JLabel lblHasta = new JLabel("Hasta:");
        lblHasta.setBounds(185, 10, 50, 25);
        pnlRango.add(lblHasta);

        spnHasta = new JSpinner(new SpinnerDateModel(fechaFin, null, null, Calendar.DAY_OF_MONTH));
        JSpinner.DateEditor editorHasta = new JSpinner.DateEditor(spnHasta, "dd/MM/yyyy");
        spnHasta.setEditor(editorHasta);
        spnHasta.setBounds(240, 10, 110, 25);
        pnlRango.add(spnHasta);

        JLabel lblFecha = new JLabel("Fecha específica:");
        lblFecha.setBounds(360, 10, 110, 25);
        pnlRango.add(lblFecha);

        spnFechaEspecifica = new JSpinner(new SpinnerDateModel(fechaInicio, null, null, Calendar.DAY_OF_MONTH));
        JSpinner.DateEditor editorFecha = new JSpinner.DateEditor(spnFechaEspecifica, "dd/MM/yyyy");
        spnFechaEspecifica.setEditor(editorFecha);
        spnFechaEspecifica.setBounds(475, 10, 110, 25);
        pnlRango.add(spnFechaEspecifica);

        pnlGrafica = new JPanel();
        JScrollPane spGrafica = new JScrollPane(pnlGrafica);

        pnlResultados = new JPanel();

        tpTemperaturas = new JTabbedPane();
        tpTemperaturas.addTab("Gráfica", spGrafica);
        tpTemperaturas.addTab("Más / Menos calurosa", pnlResultados);

        pnlPrincipal.add(pnlRango);
        pnlPrincipal.add(tpTemperaturas);

        getContentPane().add(tb, BorderLayout.NORTH);
        getContentPane().add(pnlPrincipal, BorderLayout.CENTER);

        cargarDatos();
    }

    private void cargarDatos() {
        String rutaDatos = System.getProperty("user.dir") + "/src/datos/Temperaturas.csv";
        datos = TemperaturaServicio.getDatos(rutaDatos);
    }

    private LocalDate spinnerToLocalDate(JSpinner spinner) {
        Date date = (Date) spinner.getValue();
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private void btnGraficarClick() {
        LocalDate desde = spinnerToLocalDate(spnDesde);
        LocalDate hasta = spinnerToLocalDate(spnHasta);
        TemperaturaControlador.graficar(pnlGrafica, datos, desde, hasta);
        tpTemperaturas.setSelectedIndex(0);
    }

    private void btnConsultarClick() {
        LocalDate fecha = spinnerToLocalDate(spnFechaEspecifica);
        TemperaturaControlador.getTemperaturasFecha(pnlResultados, datos, fecha);
        tpTemperaturas.setSelectedIndex(1);
    }
}
