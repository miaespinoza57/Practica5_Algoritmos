package com.example.practica5;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.MapValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.util.*;

public class TableroGUI {
    private Stage stage;
    private Lector lector = new Lector();
    private TableView<Map<String, String>> tabla;// Tabla del CSV
    private ComboBox<String> comboColumnas;// ComboBox para seleccionar la columna a ordenar.
    private Label lblEstado;
    private final String[] nombresAlgoritmos = {
            "QuickSort",
            "MergeSort",
            "ShellSort",
            "Selección",
            "RadixSort",
            "Arrays.sort",
            "ParallelSort"
    };
    public TableroGUI(Stage stage) {
        this.stage = stage;
    }
    public void mostrar() {

        Label titulo = new Label("Video Games Dataset 1980–2023");
        titulo.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        titulo.setTextFill(Color.web("#78c8ff"));

        Label lblCol = new Label("Columna:");
        lblCol.setTextFill(Color.WHITE);
        lblCol.setFont(Font.font("Segoe UI", 14));

        comboColumnas = new ComboBox<>();
        comboColumnas.setStyle(
                "-fx-background-color: #e0e0e0; " +
                        "-fx-font-weight: bold;"
        );
        comboColumnas.setPrefWidth(160);

        // Botón que inicia el proceso de ordenamiento y comparación.
        Button btnOrdenar = new Button("⚡ Ordenar y Comparar");

        btnOrdenar.setStyle(
                "-fx-background-color: #508cff; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-weight: bold; " +
                        "-fx-font-size: 13; " +
                        "-fx-cursor: hand; " +
                        "-fx-background-radius: 8;"
        );

        btnOrdenar.setOnAction(e -> ordenarYComparar());

        lblEstado = new Label("Listo");
        lblEstado.setTextFill(Color.LIGHTGREEN);
        lblEstado.setFont(Font.font("Segoe UI", 12));

        HBox panelTop = new HBox(
                15,
                titulo,
                lblCol,
                comboColumnas,
                btnOrdenar,
                lblEstado
        );

        panelTop.setAlignment(Pos.CENTER_LEFT);
        panelTop.setPadding(new Insets(15, 20, 15, 20));
        panelTop.setStyle("-fx-background-color: black;");

        // Tabla principal donde se mostrarán los videojuegos.
        tabla = new TableView<>();

        tabla.setStyle(
                "-fx-background-color: #14142d; " +
                        "-fx-text-fill: white;"
        );

        tabla.setColumnResizePolicy(
                TableView.UNCONSTRAINED_RESIZE_POLICY
        );

        HBox contenido = new HBox(10, tabla);

        HBox.setHgrow(tabla, Priority.ALWAYS);

        contenido.setPadding(new Insets(10));
        contenido.setStyle("-fx-background-color: #0f0f23;");

        VBox root = new VBox(panelTop, contenido);

        VBox.setVgrow(contenido, Priority.ALWAYS);

        root.setStyle("-fx-background-color: #0f0f23;");

        Scene scene = new Scene(root, 1350, 700);

        // CSS aplicado directamente desde código.
        String estilosCSS =
                ".table-view .column-header, .table-view .filler {" +
                        "    -fx-background-color: #508cff;" +
                        "}" +

                        ".table-view .column-header .label {" +
                        "    -fx-text-fill: white;" +
                        "    -fx-font-weight: bold;" +
                        "}" +

                        ".combo-box .list-cell {" +
                        "    -fx-text-fill: black;" +
                        "}" +

                        ".combo-box-popup .list-view .list-cell {" +
                        "    -fx-background-color: #f5f5f5;" +
                        "    -fx-text-fill: black;" +
                        "}" +

                        ".combo-box-popup .list-view .list-cell:hover {" +
                        "    -fx-background-color: #e0e0e0;" +
                        "    -fx-text-fill: black;" +
                        "}";

        scene.getStylesheets().add(
                "data:text/css," + estilosCSS.replace(" ", "%20")
        );

        stage.setTitle("🎮 Ordenamiento de Videojuegos");
        stage.setScene(scene);
        stage.show();
        cargarDatos();
    }

    /*
     * Lee el archivo CSV y llena la tabla dinámicamente.
     * También carga las columnas en el ComboBox.
     */
    private void cargarDatos() {

        lblEstado.setText("Cargando datos...");

        String r = getClass()
                .getResource("/data/games.csv")
                .getPath();

        String ruta = java.net.URLDecoder.decode(
                r,
                java.nio.charset.StandardCharsets.UTF_8
        );

        lector.leerCSV(ruta);

        System.out.println(
                "Filas leídas: " + lector.getFilas().size()
        );

        String[] columnas = lector.getColumnas();

        if (columnas == null) {

            lblEstado.setText("Error al leer CSV");
            return;
        }

        tabla.getColumns().clear();
        comboColumnas.getItems().clear();

        /*
         * Genera dinámicamente las columnas de la tabla dependiendo de los encabezados del CSV.
         */
        for (String nombreColumna : columnas) {

            TableColumn<Map<String, String>, String> col =
                    new TableColumn<>(nombreColumna);

            col.setCellValueFactory(
                    new MapValueFactory(nombreColumna)
            );

            // Ajusta automáticamente el ancho según el tipo de columna.
            String lowerName = nombreColumna.toLowerCase();

            if (lowerName.contains("title") ||
                    lowerName.contains("name") ||
                    lowerName.contains("nombre")) {
                col.setPrefWidth(220);

            } else if (lowerName.contains("summary") ||
                    lowerName.contains("overview")) {
                col.setPrefWidth(350);

            } else if (lowerName.equals("num") ||
                    lowerName.equals("id")) {
                col.setPrefWidth(60);

            } else {
                col.setPrefWidth(110);
            }
            tabla.getColumns().add(col);
            comboColumnas.getItems().add(nombreColumna);
        }

        ObservableList<Map<String, String>> datos = FXCollections.observableArrayList();

        /*
         * Convierte cada fila del CSV en un Map para mostrarlo correctamente en la tabla.
         */
        for (String[] fila : lector.getFilas()) {
            Map<String, String> mapa = new HashMap<>();
            for (int i = 0; i < columnas.length; i++) {
                mapa.put(  columnas[i], i < fila.length ? fila[i] : "" );
            }
            datos.add(mapa);
        }
        tabla.setItems(datos);
        if (!comboColumnas.getItems().isEmpty()) {
            comboColumnas.getSelectionModel().selectFirst();
        }
        lblEstado.setText(lector.getFilas().size() + " juegos cargados");
    }

    private double parsearValor(String s) {
        if (s == null || s.isEmpty()) return 0;
        String limpio = s.trim().toUpperCase();
        double multiplicador = 1.0;
        if (limpio.endsWith("K")) {
            multiplicador = 1000.0;
            limpio = limpio.substring(0, limpio.length() - 1);

        } else if (limpio.endsWith("M")) {
            multiplicador = 1000000.0;
            limpio = limpio.substring(0, limpio.length() - 1);
        }
        limpio = limpio.replaceAll("[^\\d.\\-]", "");
        if (limpio.isEmpty()) return 0;
        return Double.parseDouble(limpio) * multiplicador;
    }

    /*
     * Ejecuta todos los algoritmos de ordenamiento,
     * compara sus tiempos y actualiza la tabla ordenada.
     */
    private void ordenarYComparar() {

        int colIdx = comboColumnas.getSelectionModel().getSelectedIndex();
        if (colIdx < 0) return;
        // Obtiene la columna seleccionada eliminando datos vacíos.
        final String[] columna =
                Arrays.stream(lector.getColumna(colIdx)).filter(s -> s != null && !s.isEmpty()).toArray(String[]::new);

        lblEstado.setText("Ordenando...");
        /*
         * Task utilizada para ejecutar los algoritmos
         * en segundo plano y evitar congelar la interfaz.
         */
        Task<long[]> tarea = new Task<>() {

            @Override
            protected long[] call() {
                long[] tiempos = new long[7];
                tiempos[0] = Ordenamientos.quickSort(columna.clone());
                tiempos[1] = Ordenamientos.mergeSort(columna.clone());
                tiempos[2] =Ordenamientos.shellSort(columna.clone());
                tiempos[3] =Ordenamientos.seleccionDirecta(  columna.clone());
                tiempos[4] =Ordenamientos.radixSort(columna.clone());
                tiempos[5] = Ordenamientos.arraysSort(columna.clone());
                tiempos[6] = Ordenamientos.arraysParallelSort(columna.clone());
                return tiempos;
            }
        };

        /*
         * Se ejecuta cuando todos los algoritmos terminan.
         * Ordena visualmente la tabla y muestra la gráfica.
         */
        tarea.setOnSucceeded(e -> {
            long[] tiempos = tarea.getValue();
            List<Map<String, String>> datosActuales = new ArrayList<>(tabla.getItems());
            String columnaNombre = comboColumnas.getValue();
            datosActuales.sort((m1, m2) -> {
                String v1 = m1.getOrDefault(columnaNombre, "");
                String v2 = m2.getOrDefault(columnaNombre, "");
                try {
                    double d1 = parsearValor(v1);
                    double d2 = parsearValor(v2);
                    return Double.compare(d1, d2);
                } catch (NumberFormatException nfe) {
                    return v1.compareToIgnoreCase(v2);
                }});
            tabla.setItems(FXCollections.observableArrayList(datosActuales));
            mostrarResultadosAlert(tiempos);
            lblEstado.setText("Ordenamiento completado");});

        // Se ejecuta si ocurre un error durante el proceso.
        tarea.setOnFailed(e -> lblEstado.setText("Error al ordenar"));
        // Ejecuta la tarea en un hilo separado.
        new Thread(tarea).start();
    }

    /*
     * Muestra una ventana con una gráfica de barras
     * comparando los tiempos de ejecución.
     */
    private void mostrarResultadosAlert(long[] tiempos) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Reporte de Rendimiento");
        alert.setHeaderText("Comparativa de tiempos de ejecución");
        CategoryAxis ejeX = new CategoryAxis();
        NumberAxis ejeY = new NumberAxis();
        ejeX.setLabel("Algoritmo");
        ejeY.setLabel("Tiempo (ns)");
        ejeX.setTickLabelFill(Color.DARKSLATEGRAY);
        ejeY.setTickLabelFill(Color.DARKSLATEGRAY);

        // Gráfica de barras para visualizar los tiempos.
        BarChart<String, Number> graficaAlerta = new BarChart<>(ejeX, ejeY);
        graficaAlerta.setTitle("Tiempos en Nanosegundos");
        graficaAlerta.setLegendVisible(false);
        graficaAlerta.setPrefSize(600, 380);
        graficaAlerta.setAnimated(true);

        XYChart.Series<String, Number> nuevaSerie =
                new XYChart.Series<>();

        for (int i = 0; i < nombresAlgoritmos.length; i++) {
            nuevaSerie.getData().add(new XYChart.Data<>(nombresAlgoritmos[i], tiempos[i]));
        }

        graficaAlerta.getData().add(nuevaSerie);
        VBox contenedorAlerta = new VBox(graficaAlerta);
        contenedorAlerta.setPadding(new Insets(10));
        alert.getDialogPane().setContent(contenedorAlerta);
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        alert.showAndWait();
    }
}