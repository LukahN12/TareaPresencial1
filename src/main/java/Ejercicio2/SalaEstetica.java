package Ejercicio2;

import org.iesalandalus.programacion.utilidades.Entrada;

import java.util.Scanner;



import java.util.LinkedList;
import java.util.Queue;

public class SalaEstetica {

    private final int numSillas;
    private final int numClientes;

    private final Queue<Cliente> salaEspera = new LinkedList<>();

    private boolean dueñaDormida = true;
    private boolean clienteEnAtencion = false;

    private int clientesAtendidos = 0;
    private int clientesLlegados = 0;

    // Representa a cada cliente
    private static class Cliente {
        int id;
        boolean atendido = false;

        Cliente(int id) {
            this.id = id;
        }
    }

    public SalaEstetica() {

        int cantidadSillas;
        int cantidadClientes;

        do {
            System.out.print("Cuantas sillas hay en el establecimiento: ");
            cantidadSillas = Entrada.entero();
        } while (cantidadSillas <= 0);

        do {
            System.out.print("Cuantos clientes llegaran en esta simulacion: ");
            cantidadClientes = Entrada.entero();
        } while (cantidadClientes <= 0);

        this.numSillas = cantidadSillas;
        this.numClientes = cantidadClientes;
    }

    // Método ejecutado por los clientes
    public void llegaCliente(int id) {

        synchronized (this) {

            clientesLlegados++;

            System.out.println("Cliente " + id + " llega a la sala.");

            // Comprobar si la dueña está dormida
            if (dueñaDormida) {
                dueñaDormida = false;
                System.out.println("Cliente " + id + " despierta a la dueña.");
                notifyAll();
            }

            // Comprobar si hay sillas libres
            if (salaEspera.size() >= numSillas) {

                System.out.println("Cliente " + id
                        + " no encuentra silla la sala llena y SE VA enfadado");

                notifyAll();
                return;
            }

            Cliente cliente = new Cliente(id);

            salaEspera.add(cliente);

            System.out.println("Cliente " + id
                    + " se sienta en la sala de espera. (Sillas libres: "
                    + (numSillas - salaEspera.size()) + ")");

            notifyAll();

            // El cliente espera hasta que la dueña termine de atenderlo
            while (!cliente.atendido) {

                try {
                    wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }

            System.out.println("Cliente " + id + " abandona la sala.");

        }
    }

    // Método ejecutado por la dueña
    public void trabaja() {

        while (true) {

            Cliente cliente;

            synchronized (this) {

                // Si no hay clientes, la dueña se duerme
                while (salaEspera.isEmpty()
                        && clientesLlegados < numClientes) {

                    dueñaDormida = true;

                    System.out.println("La dueña se queda dormida...");

                    try {
                        wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }

                // Comprobar si todos los clientes han llegado
                // y no quedan clientes pendientes
                if (salaEspera.isEmpty()
                        && clientesLlegados >= numClientes) {
                    break;
                }

                // Seleccionar al siguiente cliente
                cliente = salaEspera.poll();

                clienteEnAtencion = true;

                System.out.println("Duenna: Atendiendo al cliente... (Tardare 10 segundos)");

            }

            try {
                Thread.sleep(10000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }

            synchronized (this) {

                clienteEnAtencion = false;

                clientesAtendidos++;

                cliente.atendido = true;

                System.out.println("Duenna: Cliente " + cliente.id
                        + " finalizado. Adios!");

                notifyAll();
            }
        }
    }

    public static void main(String[] args) {

        SalaEstetica sala = new SalaEstetica();

        Thread dueña = new Thread(() -> sala.trabaja());

        dueña.start();

        Thread[] clientes = new Thread[sala.numClientes];

        for (int i = 0; i < sala.numClientes; i++) {

            final int id = i + 1;

            clientes[i] = new Thread(() -> {

                try {
                    // Simular llegadas próximas entre sí
                    Thread.sleep((long) (Math.random() * 1000));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }

                sala.llegaCliente(id);
            });

            clientes[i].start();
        }

        // Esperar a que terminen todos los clientes
        for (Thread cliente : clientes) {
            try {
                cliente.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }

        try {
            dueña.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}


