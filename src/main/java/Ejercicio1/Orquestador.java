package Ejercicio1;

import org.iesalandalus.programacion.utilidades.Entrada;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

public class Orquestador {

    private static final String JAVA =
            Paths.get(System.getProperty("java.home"), "bin", "java").toString();
    private static final String CLASSPATH = System.getProperty("java.class.path");

    static void main(String[] args) {

        try {
            System.out.print("Cantidad de numeros a generar: ");
            int cantidad = Entrada.entero();
            System.out.print("Valor mas pequenno: ");
            int minimo = Entrada.entero();
            System.out.print("Cantidad de valores del primer fichero temporal: ");
            int cantidadParte1 = Entrada.entero();
            System.out.print("Cantidad de valores del segundo fichero temporal: ");
            int cantidadParte2 = Entrada.entero();
            String ruta = "src/main/java/Recursos";

            if (cantidadParte1 < 0 || cantidadParte2 < 0 || cantidadParte1 + cantidadParte2 != cantidad) {
                System.err.println("Las cantidades de los ficheros temporales deben sumar " + cantidad + ".");
                System.exit(1);
            }

            String rutaNumeros = Paths.get(ruta, "numeros.txt").toString();

            if (!lanzarProcesoGenerador(cantidad, minimo, rutaNumeros)) {
                System.err.println("El proceso generador no terminó con éxito.");
                System.exit(2);
            }

            Path[] partes = dividirFichero(rutaNumeros, cantidadParte1, cantidadParte2);

            Process sumador1 = lanzaProcesoSumador(partes[0].toString());
            Process sumador2 = lanzaProcesoSumador(partes[1].toString());

            System.out.println("--- Lanzando Sumadores ---");
            long suma1 = leerResultado(sumador1);
            long suma2 = leerResultado(sumador2);

            System.out.println("----- RESULTADOS --------");
            System.out.println("Valor sumador 1: " + suma1);
            System.out.println("Valor sumador 2: " + suma2);
            System.out.println("TOTAL FINAL:  " + (suma1 + suma2));
            System.out.println("-------------------------");

        } catch (NumberFormatException e) {
            System.err.println("La cantidad y el mínimo deben ser números enteros.");
            System.exit(1);
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(2);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("El orquestador fue interrumpido.");
            System.exit(3);
        }
    }

    static boolean lanzarProcesoGenerador(int cantidad, int minimo, String ruta) {
        try {
            System.out.println("--- Inicio: Lanzando Generador ---");
            ProcessBuilder pb = new ProcessBuilder(
                    JAVA,
                    "-cp",
                    CLASSPATH,
                    "Ejercicio1.Generador",
                    String.valueOf(cantidad),
                    String.valueOf(minimo),
                    ruta
            );

            pb.inheritIO();

            System.out.println("-- Generador: Fichero numeros.txt creado con éxito ---");

            return pb.start().waitFor() == 0;

        } catch (IOException e) {
            System.err.println("No se pudo lanzar el generador: " + e.getMessage());
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    static Process lanzaProcesoSumador(String ruta) throws IOException {
        ProcessBuilder pb = new ProcessBuilder(
                JAVA,
                "-cp",
                CLASSPATH,
                "Ejercicio1.Sumador",
                ruta
        );

        pb.redirectError(ProcessBuilder.Redirect.INHERIT);

        return pb.start();
    }

    static void escribirFichero(File fichero, String[] datos, int inicio, int fin)
            throws IOException {

        if (inicio < 0 || fin >= datos.length) {
            throw new IllegalArgumentException(
                    "Rango fuera del array: " + inicio + ".." + fin
                            + " (tamaño " + datos.length + ")");
        }

        String contenido = inicio > fin
                ? ""
                : String.join(",", Arrays.copyOfRange(datos, inicio, fin + 1));

        Files.writeString(fichero.toPath(), contenido);
    }


    static Path[] dividirFichero(String ruta, int cantidadParte1, int cantidadParte2) throws IOException {
        System.out.println("--- Generador finalizado. Diviendo ficheros ---");

        Path numeros = Paths.get(ruta);

        String contenido = Files.readString(numeros).trim();

        String[] datos = contenido.isEmpty()
                ? new String[0]
                : contenido.split("\\s*,\\s*");

        if (cantidadParte1 < 0 || cantidadParte2 < 0
                || cantidadParte1 + cantidadParte2 != datos.length) {

            throw new IOException(
                    "Las cantidades (" + cantidadParte1 + " + " + cantidadParte2
                            + ") no coinciden con los " + datos.length
                            + " números de " + ruta);
        }

        Path parte1 = numeros.resolveSibling("parte1.txt");
        Path parte2 = numeros.resolveSibling("parte2.txt");

        escribirFichero(parte1.toFile(), datos, 0, cantidadParte1 - 1);

        escribirFichero(parte2.toFile(), datos, cantidadParte1, datos.length - 1);

        return new Path[]{parte1, parte2};
    }

    private static long leerResultado(Process proceso) throws IOException, InterruptedException {
        try (BufferedReader lector = new BufferedReader(
                new InputStreamReader(proceso.getInputStream()))) {

            String linea = lector.readLine();
            int codigo = proceso.waitFor();

            if (codigo != 0 || linea == null) {
                throw new IOException("El proceso sumador terminó con código " + codigo);
            }

            try {
                long resultado = Long.parseLong(linea.trim());

                return resultado;

            } catch (NumberFormatException e) {
                throw new IOException("Resultado no válido recibido del sumador: " + linea);
            }
        }
    }
}
