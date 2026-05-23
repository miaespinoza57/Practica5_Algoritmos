package com.example.practica5;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class Ordenamientos {

    // Cache utilizada para guardar conversiones numéricas ya realizadas
    // y evitar parsear los mismos valores repetidamente.
    private static final Map<String, Double> cacheParseo = new HashMap<>();

    // Generador de números aleatorios usado en QuickSort.
    private static final Random random = new Random();

    /*
     * Compara dos cadenas.
     * Si ambas representan números, las compara numéricamente.
     * En caso contrario, realiza comparación alfabética ignorando mayúsculas.
     */
    private static int comparar(String a, String b) {

        if (a == null) a = "";
        if (b == null) b = "";

        if (a.equals(b)) return 0;

        double da = obtenerValorNumerico(a);
        double db = obtenerValorNumerico(b);

        boolean aEsNum = (da != 0 || esPotencialmenteNumerico(a));
        boolean bEsNum = (db != 0 || esPotencialmenteNumerico(b));

        if (aEsNum && bEsNum) {
            return Double.compare(da, db);
        }

        return a.compareToIgnoreCase(b);
    }

    /*
     * Obtiene el valor numérico de una cadena utilizando cache
     * para mejorar el rendimiento en comparaciones repetidas.
     */
    private static double obtenerValorNumerico(String s) {

        if (s == null || s.isEmpty()) return 0;

        synchronized (cacheParseo) {
            return cacheParseo.computeIfAbsent(s, Ordenamientos::parsearValor);
        }
    }

    /*
     * Verifica si una cadena podría representar un número.
     * Soporta formatos como 10K o 5.2M.
     */
    private static boolean esPotencialmenteNumerico(String s) {

        if (s == null || s.isEmpty()) return false;

        String limpio = s.trim().toUpperCase();

        if (limpio.endsWith("K") || limpio.endsWith("M")) {
            limpio = limpio.substring(0, limpio.length() - 1);
        }

        limpio = limpio.replaceAll("[^\\d.\\-]", "");

        return !limpio.isEmpty() && limpio.matches("-?\\d+(\\.\\d+)?");
    }

    /*
     * Convierte una cadena a valor numérico.
     * También interpreta sufijos K y M.
     */
    private static double parsearValor(String s) {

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

        try {

            return Double.parseDouble(limpio) * multiplicador;

        } catch (NumberFormatException e) {

            return 0;
        }
    }
    /*
     * Ejecuta QuickSort y devuelve el tiempo de ejecución en nanosegundos.
     */
    public static long quickSort(String[] arr) {

        long inicio = System.nanoTime();

        quickSortHelper(arr, 0, arr.length - 1);

        return System.nanoTime() - inicio;
    }

    /*
     * Metodo recursivo de QuickSort que divide el arreglo
     * usando un pivote.
     */
    private static void quickSortHelper(String[] arr, int low, int high) {

        if (low < high) {

            int pi = partition(arr, low, high);

            quickSortHelper(arr, low, pi - 1);
            quickSortHelper(arr, pi + 1, high);
        }
    }

    /*
     * Reorganiza el arreglo alrededor de un pivote aleatorio
     * para reducir probabilidades de peores casos.
     */
    private static int partition(String[] arr, int low, int high) {

        int randomIndex = low + random.nextInt(high - low + 1);

        String tempPivot = arr[randomIndex];
        arr[randomIndex] = arr[high];
        arr[high] = tempPivot;

        String pivot = arr[high];

        int i = low - 1;

        for (int j = low; j < high; j++) {

            if (comparar(arr[j], pivot) <= 0) {

                i++;

                String temp = arr[i];
                arr[i] = arr[j];
                arr[j] = temp;
            }
        }

        String temp = arr[i + 1];
        arr[i + 1] = arr[high];
        arr[high] = temp;

        return i + 1;
    }

    /*
     * Ejecuta MergeSort y devuelve el tiempo de ejecución.
     */
    public static long mergeSort(String[] arr) {

        long inicio = System.nanoTime();

        mergeSortHelper(arr, 0, arr.length - 1);

        return System.nanoTime() - inicio;
    }

    /*
     * Divide recursivamente el arreglo en mitades
     * hasta ordenarlas y combinarlas.
     */
    private static void mergeSortHelper(String[] arr, int l, int r) {

        if (l < r) {

            int m = (l + r) / 2;

            mergeSortHelper(arr, l, m);
            mergeSortHelper(arr, m + 1, r);

            merge(arr, l, m, r);
        }
    }

    /*
     * Une dos subarreglos previamente ordenados
     * en un solo bloque ordenado.
     */
    private static void merge(String[] arr, int l, int m, int r) {

        String[] L = Arrays.copyOfRange(arr, l, m + 1);
        String[] R = Arrays.copyOfRange(arr, m + 1, r + 1);

        int i = 0;
        int j = 0;
        int k = l;

        while (i < L.length && j < R.length) {

            if (comparar(L[i], R[j]) <= 0) {
                arr[k++] = L[i++];
            } else {
                arr[k++] = R[j++];
            }
        }

        while (i < L.length) {
            arr[k++] = L[i++];
        }

        while (j < R.length) {
            arr[k++] = R[j++];
        }
    }
    /*
     * Ordena utilizando ShellSort, comparando elementos
     * separados por distintos saltos (gaps).
     */
    public static long shellSort(String[] arr) {

        long inicio = System.nanoTime();

        int n = arr.length;

        for (int gap = n / 2; gap > 0; gap /= 2) {

            for (int i = gap; i < n; i++) {

                String temp = arr[i];

                int j = i;

                while (j >= gap && comparar(arr[j - gap], temp) > 0) {

                    arr[j] = arr[j - gap];

                    j -= gap;
                }

                arr[j] = temp;
            }
        }

        return System.nanoTime() - inicio;
    }

    /*
     * Busca el elemento mínimo en cada iteración
     * y lo coloca en su posición correcta.
     */
    public static long seleccionDirecta(String[] arr) {

        long inicio = System.nanoTime();

        int n = arr.length;

        for (int i = 0; i < n - 1; i++) {

            int minIdx = i;

            for (int j = i + 1; j < n; j++) {

                if (comparar(arr[j], arr[minIdx]) < 0) {
                    minIdx = j;
                }
            }

            if (minIdx != i) {

                String temp = arr[minIdx];
                arr[minIdx] = arr[i];
                arr[i] = temp;
            }
        }

        return System.nanoTime() - inicio;
    }

    /*
     * Detecta automáticamente si los datos son numéricos
     * o cadenas para usar la versión adecuada de RadixSort.
     */
    public static long radixSort(String[] arr) {

        long inicio = System.nanoTime();

        if (arr.length <= 1) {
            return System.nanoTime() - inicio;
        }

        int muestraNumerica = 0;

        for (int i = 0; i < Math.min(arr.length, 100); i++) {

            String s = arr[i];

            if (s != null && !s.isEmpty()) {

                String test = s.trim().toUpperCase();

                if (test.matches(".*[KM]$") ||
                        test.matches("-?\\d+(\\.\\d+)?")) {

                    muestraNumerica++;
                }
            }
        }

        if (muestraNumerica > 50) {
            radixSortNumerico(arr);
        } else {
            radixSortCadenas(arr);
        }

        return System.nanoTime() - inicio;
    }

    /*
     * Implementación de RadixSort para datos numéricos.
     * Ordena utilizando dígitos individuales.
     */
    private static void radixSortNumerico(String[] arr) {

        int n = arr.length;

        long[] valores = new long[n];

        long min = Long.MAX_VALUE;

        for (int i = 0; i < n; i++) {

            double val = obtenerValorNumerico(arr[i]);

            valores[i] = Math.round(val * 100);

            if (valores[i] < min) {
                min = valores[i];
            }
        }

        if (min < 0) {

            for (int i = 0; i < n; i++) {
                valores[i] -= min;
            }
        }

        long max = 0;

        for (long v : valores) {

            if (v > max) {
                max = v;
            }
        }

        String[] outputStr = new String[n];
        long[] outputLong = new long[n];

        for (long exp = 1; max / exp > 0; exp *= 10) {

            int[] count = new int[10];

            for (int i = 0; i < n; i++) {

                int digito = (int) ((valores[i] / exp) % 10);

                count[digito]++;
            }

            for (int i = 1; i < 10; i++) {
                count[i] += count[i - 1];
            }

            for (int i = n - 1; i >= 0; i--) {

                int digito = (int) ((valores[i] / exp) % 10);

                int pos = count[digito] - 1;

                outputLong[pos] = valores[i];
                outputStr[pos] = arr[i];

                count[digito]--;
            }

            System.arraycopy(outputLong, 0, valores, 0, n);
            System.arraycopy(outputStr, 0, arr, 0, n);
        }
    }

    /*
     * Implementación de RadixSort para cadenas.
     * Ordena carácter por carácter desde el final.
     */
    private static void radixSortCadenas(String[] arr) {

        int n = arr.length;

        String[] norm = new String[n];

        int maxLen = 0;

        for (int i = 0; i < n; i++) {

            String s = (arr[i] == null) ? "" : arr[i];

            if (s.length() > 50) {
                s = s.substring(0, 50);
            }

            norm[i] = s.toUpperCase();

            if (norm[i].length() > maxLen) {
                maxLen = norm[i].length();
            }
        }

        String[] auxNorm = new String[n];
        String[] auxOrig = new String[n];

        for (int pos = maxLen - 1; pos >= 0; pos--) {

            int[] count = new int[256];

            for (String s : norm) {

                char c = (pos < s.length()) ? s.charAt(pos) : 0;

                count[c & 0xFF]++;
            }

            for (int i = 1; i < 256; i++) {
                count[i] += count[i - 1];
            }

            for (int i = n - 1; i >= 0; i--) {

                char c = (pos < norm[i].length()) ? norm[i].charAt(pos) : 0;

                int idx = count[c & 0xFF] - 1;

                auxNorm[idx] = norm[i];
                auxOrig[idx] = arr[i];

                count[c & 0xFF]--;
            }

            System.arraycopy(auxNorm, 0, norm, 0, n);
            System.arraycopy(auxOrig, 0, arr, 0, n);
        }
    }

    /*
     * Usa el metodo sort() de Java para ordenar el arreglo.
     */
    public static long arraysSort(String[] arr) {

        long inicio = System.nanoTime();

        Arrays.sort(arr, Ordenamientos::comparar);

        return System.nanoTime() - inicio;
    }

    /*
     * Ordena utilizando múltiples hilos para mejorar rendimiento
     * en arreglos grandes.
     */
    public static long arraysParallelSort(String[] arr) {

        long inicio = System.nanoTime();

        Arrays.parallelSort(arr, Ordenamientos::comparar);

        return System.nanoTime() - inicio;
    }
}