package pe.dracor.sgsao.util;

import java.util.ArrayList;
import java.util.List;

/** Tabla generica de un reporte; se muestra en pantalla y se exporta a PDF o Excel. */
public class ReporteTabla {

    private final String titulo;                                // titulo del reporte
    private final String subtitulo;                             // filtros o fecha de emision
    private final List<String> cabeceras;                       // nombres de las columnas
    private final List<List<String>> filas = new ArrayList<>(); // datos, una lista por fila

    // Crea la tabla vacia con su titulo y columnas
    public ReporteTabla(String titulo, String subtitulo, List<String> cabeceras) {
        this.titulo = titulo;
        this.subtitulo = subtitulo;
        this.cabeceras = cabeceras;
    }

    // Agrega una fila de datos (mismo orden que las cabeceras) (RF-19, RF-20)
    public void agregar(List<String> fila) {
        filas.add(fila);
    }

    // ----- Getters usados por las vistas y los exportadores -----

    public String getTitulo() {
        return titulo;
    }

    public String getSubtitulo() {
        return subtitulo;
    }

    public List<String> getCabeceras() {
        return cabeceras;
    }

    public List<List<String>> getFilas() {
        return filas;
    }
}
