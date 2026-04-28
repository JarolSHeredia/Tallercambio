package servicios;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import modelos.Temperatura;

public class TemperaturaServicio {

    public static List<Temperatura> getDatos(String nombreArchivo) {
        DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("d/M/yyyy");

        try {
            var lineas = Files.lines(Paths.get(nombreArchivo));

            return lineas.skip(1)
                    .map(linea -> linea.split(","))
                    .map(textos -> new Temperatura(textos[0],
                            LocalDate.parse(textos[1], formatoFecha),
                            Double.parseDouble(textos[2])))
                    .collect(Collectors.toList());

        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public static List<String> getCiudades(List<Temperatura> datos) {
        return datos.stream()
                .map(Temperatura::getCiudad)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    public static List<Temperatura> filtrarPorRango(List<Temperatura> datos,
            LocalDate desde, LocalDate hasta) {
        return datos.stream()
                .filter(t -> !t.getFecha().isBefore(desde) && !t.getFecha().isAfter(hasta))
                .collect(Collectors.toList());
    }

    // Promedio de temperatura por ciudad (para la gráfica de barras)
    public static Map<String, Double> getPromediosPorCiudad(List<Temperatura> datos) {
        return datos.stream()
                .collect(Collectors.groupingBy(
                        Temperatura::getCiudad,
                        Collectors.averagingDouble(Temperatura::getTemperatura)));
    }

    // Ciudad más calurosa en una fecha específica
    public static String getCiudadMasCalurosa(List<Temperatura> datos, LocalDate fecha) {
        return datos.stream()
                .filter(t -> t.getFecha().equals(fecha))
                .max(java.util.Comparator.comparingDouble(Temperatura::getTemperatura))
                .map(Temperatura::getCiudad)
                .orElse("Sin datos");
    }

    // Ciudad menos calurosa en una fecha específica
    public static String getCiudadMenosCalurosa(List<Temperatura> datos, LocalDate fecha) {
        return datos.stream()
                .filter(t -> t.getFecha().equals(fecha))
                .min(java.util.Comparator.comparingDouble(Temperatura::getTemperatura))
                .map(Temperatura::getCiudad)
                .orElse("Sin datos");
    }
}
