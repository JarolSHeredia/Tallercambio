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
import org.jfree.data.category.DefaultCategoryDataset;

import modelos.Temperatura;
import servicios.TemperaturaServicio;

public class TemperaturaControlador {

    // Gráfica de barras con promedio de temperatura por ciudad en el rango
    public static void graficar(JPanel pnlGrafica,
            List<Temperatura> datos,
            LocalDate desde, LocalDate hasta) {

        var datosFiltrados = TemperaturaServicio.filtrarPorRango(datos, desde, hasta);
        var promedios = TemperaturaServicio.getPromediosPorCiudad(datosFiltrados);

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        promedios.forEach((ciudad, promedio) ->
                dataset.addValue(promedio, "Temperatura promedio", ciudad));

        JFreeChart graficador = ChartFactory.createBarChart(
                "Promedio de temperatura por ciudad",
                "Ciudad",
                "Temperatura (°C)",
                dataset);

        ChartPanel pnlGraficador = new ChartPanel(graficador);
        pnlGraficador.setPreferredSize(new Dimension(500, 300));

        pnlGrafica.removeAll();
        pnlGrafica.setLayout(new BorderLayout());
        pnlGrafica.add(pnlGraficador, BorderLayout.CENTER);
        pnlGrafica.revalidate();
    }

    // Muestra ciudad más y menos calurosa para una fecha específica
    public static void getTemperaturasFecha(JPanel pnlResultados,
            List<Temperatura> datos,
            LocalDate fecha) {

        String masCalurosa = TemperaturaServicio.getCiudadMasCalurosa(datos, fecha);
        String menosCalurosa = TemperaturaServicio.getCiudadMenosCalurosa(datos, fecha);

        pnlResultados.setLayout(new GridBagLayout());
        pnlResultados.removeAll();

        var gbc = new GridBagConstraints();
        gbc.gridy = 0;

        gbc.gridx = 0;
        pnlResultados.add(new JLabel("Ciudad más calurosa:"), gbc);
        gbc.gridx = 1;
        pnlResultados.add(new JLabel(masCalurosa), gbc);
        gbc.gridy++;

        gbc.gridx = 0;
        pnlResultados.add(new JLabel("Ciudad menos calurosa:"), gbc);
        gbc.gridx = 1;
        pnlResultados.add(new JLabel(menosCalurosa), gbc);

        pnlResultados.revalidate();
    }
}
