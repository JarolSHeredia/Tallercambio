package controladores;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.time.LocalDate;
import java.util.List;

import javax.swing.JLabel;
import javax.swing.JPanel;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.time.Day;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;

import modelos.CambioMoneda;
import servicios.CambioMonedaServicio;

public class CambioMonedaControlador {

    public static void graficar(JPanel pnlGrafica,
            List<CambioMoneda> cambios,
            String moneda, LocalDate desde, LocalDate hasta) {

        var datosFiltrados = CambioMonedaServicio.filtrar(cambios, moneda, desde, hasta);
        var datosGrafica = CambioMonedaServicio.getDatosGrafica(datosFiltrados);

        TimeSeries serie = new TimeSeries(moneda);
        datosGrafica.forEach((fecha, valor) -> {
            var fechaSerie = new Day(fecha.getDayOfMonth(), fecha.getMonthValue(), fecha.getYear());
            serie.add(fechaSerie, valor);
        });

        TimeSeriesCollection series = new TimeSeriesCollection();
        series.addSeries(serie);

        JFreeChart graficador = ChartFactory.createTimeSeriesChart(
                "Gráfica de cambio en USD de " + moneda + " vs Fecha",
                "Fecha",
                "Cambio en USD",
                series);

        ChartPanel pnlGraficador = new ChartPanel(graficador);
        pnlGraficador.setPreferredSize(new Dimension(500, 300));

        pnlGrafica.removeAll();
        pnlGrafica.setLayout(new BorderLayout());
        pnlGrafica.add(pnlGraficador, BorderLayout.CENTER);
        pnlGrafica.revalidate();

    }

    public static void getEstadisticas(JPanel pnlEstadisticas,
            List<CambioMoneda> cambios,
            String moneda, LocalDate desde, LocalDate hasta) {

        var datosFiltrados = CambioMonedaServicio.filtrar(cambios, moneda, desde, hasta);
        var valores = CambioMonedaServicio.getValores(datosFiltrados);
        var estadisticas = CambioMonedaServicio.getEstadisticas(valores);

        pnlEstadisticas.setLayout(new GridBagLayout());
        pnlEstadisticas.removeAll();

        var gbc = new GridBagConstraints();
        gbc.gridy = 0;
        estadisticas.forEach((clave, valor) -> {
            gbc.gridx = 0;
            pnlEstadisticas.add(new JLabel(clave), gbc);
            gbc.gridx = 1;
            pnlEstadisticas.add(new JLabel(String.format("%.2f", valor)), gbc);
            gbc.gridy++;
        });
        pnlEstadisticas.revalidate();
    }
}
