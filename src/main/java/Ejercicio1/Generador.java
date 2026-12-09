package Ejercicio1;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.NoSuchElementException;
import java.util.Random;
import java.util.stream.Collectors;

public class Generador {

    private static final int RANGO = 100;

    public Generador(int cantidad, int minimo, String ruta) throws IOException {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que 0.");
        }

        Path fichero = Paths.get(ruta);

        String contenido = new Random()
                .ints(cantidad, minimo, minimo + RANGO)
                .boxed()
                .map(String::valueOf)
                .collect(Collectors.joining(","));

        if (fichero.getParent() != null) {
            Files.createDirectories(fichero.getParent());
        }
        Files.writeString(fichero, contenido);
    }

    public static void main(String[] args) {
        if (args.length != 3) {
            System.err.println("Uso: java Generador <cantidad> <minimo> <ruta_relativa_txt>");
            System.exit(1);
        }

        try {
            new Generador(Integer.parseInt(args[0]), Integer.parseInt(args[1]), args[2]);

        } catch (NumberFormatException e) {
            System.err.println("La cantidad y el mínimo deben ser números enteros.");
            System.exit(1);
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            System.exit(1);
        } catch (IOException e) {
            System.err.println("Error al escribir el fichero: " + e.getMessage());
            System.exit(2);
        }
    }
}
