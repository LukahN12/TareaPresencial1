package Ejercicio1;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;

public class Sumador {


    public Sumador(String ruta) throws IOException {
        String contenido = Files.readString(Paths.get(ruta)).trim();

        long suma = contenido.isEmpty() ? 0 : Arrays.stream(contenido.split("\\s*,\\s*")).mapToLong(Long::parseLong).sum();

        System.out.println(suma);
    }

    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Uso: java Sumador <ruta_fichero>");
            System.exit(1);
        }

        try {
            new Sumador(args[0]);

        } catch (NumberFormatException e) {
            System.err.println("El fichero contiene valores no numéricos.");
            System.exit(1);
        } catch (IOException e) {
            System.err.println("No se pudo leer el fichero: " + e.getMessage());
            System.exit(2);
        }
    }
}
