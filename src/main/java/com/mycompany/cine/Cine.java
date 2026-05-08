/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.cine;

/**
 *
 * @author robertomedrano
 */
import java.util.Random;
import java.util.ArrayList;

public class Cine {

    static int[] asientos = new int[20];
    static Object asientosLock = new Object();
    static ArrayList<Integer> usuariosSinAsiento = new ArrayList<Integer>();
    static Random random = new Random();

    public static void reservarAsiento(int usuarioId) {
        int intentos = 0;

        while (true) {
            intentos++;

            int asientoDeseado = random.nextInt(20);

            synchronized (asientosLock) {

                int asientosLibres = 0;

                for (int i = 0; i < asientos.length; i++) {
                    if (asientos[i] == 0) {
                        asientosLibres++;
                    }
                }

                if (asientosLibres == 0) {
                    System.out.println("Usuario " + usuarioId + " no pudo reservar: todos los asientos están ocupados.");
                    usuariosSinAsiento.add(usuarioId);
                    break;
                }

                if (asientos[asientoDeseado] == 0) {
                    asientos[asientoDeseado] = usuarioId;
                    System.out.println("Usuario " + usuarioId + " reservó el asiento " + (asientoDeseado + 1) + " intento #" + intentos);
                    break;
                } else {
                    System.out.println("Usuario " + usuarioId + " intentó reservar asiento " + (asientoDeseado + 1) + ", pero ya está ocupado.");
                }
            }

            try {
                Thread.sleep(100 + random.nextInt(201));
            } catch (InterruptedException e) {
                System.out.println("Error en el hilo.");
            }
        }
    }

    public static void main(String[] args) {

        ArrayList<Thread> usuarios = new ArrayList<Thread>();
        int numUsuarios = 25;

        for (int i = 0; i < numUsuarios; i++) {
            final int idUsuario = i + 1;

            Thread t = new Thread(new Runnable() {
                public void run() {
                    reservarAsiento(idUsuario);
                }
            });

            usuarios.add(t);
            t.start();
        }

        for (int i = 0; i < usuarios.size(); i++) {
            try {
                usuarios.get(i).join();
            } catch (InterruptedException e) {
                System.out.println("Error al esperar un hilo.");
            }
        }

        System.out.println("\nEstado final de los asientos:");

        for (int i = 0; i < asientos.length; i++) {
            if (asientos[i] != 0) {
                System.out.println("Asiento " + (i + 1) + ": Reservado por usuario " + asientos[i]);
            } else {
                System.out.println("Asiento " + (i + 1) + ": Libre");
            }
        }

        System.out.println("\nTotal de usuarios sin asiento: " + usuariosSinAsiento.size());

        if (usuariosSinAsiento.size() > 0) {
            System.out.print("Usuarios sin asiento: ");

            for (int i = 0; i < usuariosSinAsiento.size(); i++) {
                System.out.print(usuariosSinAsiento.get(i));

                if (i < usuariosSinAsiento.size() - 1) {
                    System.out.print(", ");
                }
            }
        }
    }
}
