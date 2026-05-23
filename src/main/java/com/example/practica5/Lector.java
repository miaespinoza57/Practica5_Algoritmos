package com.example.practica5;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Lector {

    // Lista donde se almacenarán todas las filas del archivo CSV.
    // Cada fila se guarda como un arreglo de cadenas.
    private List<String[]> filas = new ArrayList<>();

    // Arreglo que almacena los nombres de las columnas del CSV.
    private String[] columnas;

    public void leerCSV(String ruta) {
        // Limpia cualquier información previa almacenada.
        filas.clear();
        try (
                // Crea un lector de archivos usando codificación UTF-8
                // para evitar problemas con caracteres especiales.
                Reader reader = new InputStreamReader(
                        new FileInputStream(ruta),
                        StandardCharsets.UTF_8
                )
        ) {
            // Configura el formato del archivo CSV.
            CSVParser csvParser = CSVFormat.DEFAULT
                    .builder()
                    .setHeader()// Indica que la primera fila contiene encabezados.
                    .setSkipHeaderRecord(true)// Evita que la fila de encabezados se procese como dato.
                    .setAllowMissingColumnNames(true)// Permite columnas sin nombre.
                    .setIgnoreSurroundingSpaces(true)// Elimina espacios innecesarios alrededor de los datos.
                    .setEscape('\\')
                    .build()
                    .parse(reader);
            Map<String, Integer> headerMap = csvParser.getHeaderMap();// Obtiene un mapa con los nombres de columnas y sus índices.
            columnas = new String[headerMap.size()]; // Crea el arreglo de columnas con el tamaño correspondiente.
            for (Map.Entry<String, Integer> entry : headerMap.entrySet()) {// Recorre cada encabezado para colocarlo en su posición correcta.
                int idx = entry.getValue();
                if (idx >= 0 && idx < columnas.length) {
                    columnas[idx] = entry.getKey();
                }
            }
            for (CSVRecord record : csvParser) {    // Recorre cada registro del archivo CSV.

                String[] fila = new String[columnas.length];// Crea un arreglo para almacenar la fila actual.
                for (int i = 0; i < columnas.length; i++) { // Recorre cada columna de la fila.

                    try {
                        fila[i] = (i < record.size()) ? record.get(i).trim() : "";

                    } catch (Exception e) {
                        fila[i] = "";
                    }
                }
                filas.add(fila);
            }
            System.out.println("CSV cargado: " + filas.size() + " filas.");

        } catch (Exception e) {
            System.err.println("Error al leer CSV: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Devuelve el arreglo con los nombres de las columnas.
    public String[] getColumnas() {
        return columnas;
    }

    // Devuelve la lista completa de filas del CSV.
    public List<String[]> getFilas() {
        return filas;
    }

    // Devuelve una columna específica usando su índice.
    public String[] getColumna(int indice) {

        // Crea un arreglo para almacenar los datos de la columna.
        String[] col = new String[filas.size()];

        // Recorre todas las filas almacenadas.
        for (int i = 0; i < filas.size(); i++) {
            // Obtiene la fila actual.
            String[] fila = filas.get(i);

            // Verifica que el índice exista y el valor no sea nulo.
            // Si no existe, almacena una cadena vacía.
            col[i] = (indice < fila.length && fila[indice] != null) ? fila[indice] : "";
        }
        return col;
    }
}