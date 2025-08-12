package org.example;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class AlgoritmosClase {
    public static void main(String[] args) {


    }

    public static boolean determinarNumeroPrimo1(int numero) {
        long inicio = System.nanoTime(); // Inicia medición del tiempo

        int resultado = 0;
        for (int i = 2; i < numero; i++) {
            if (numero % i == 0) {
                resultado = 1;
            }
        }

        long fin = System.nanoTime(); // Termina medición del tiempo
        long tiempoEjecucion = fin - inicio;
        System.out.println("Tiempo de ejecución del algoritmo 1: " + tiempoEjecucion + " nanosegundos");

        if (resultado == 0) {
            return true;
        } else {
            return false;
        }
    }

    public boolean determinarNumeroPrimo2(int numero) {
        long inicio = System.nanoTime(); // INICIO de la medición

        boolean centi = true;
        int i;
        for (i = 2; i <= numero / 2 && centi == true; i++) {
            if (numero % i == 0) {
                centi = false;
            }
        }

        long fin = System.nanoTime(); // FIN de la medición
        long tiempoEjecucion = fin - inicio;
        System.out.println("Tiempo de ejecución del algoritmo 2 " + tiempoEjecucion + " nanosegundos");

        return centi;
    }

    public boolean determinarNumeroPrimo3(int numero) {
        long inicio = System.nanoTime(); // INICIO de la medición

        int i; // Declarada afuera para que sea accesible después del for
        for (i = 2; i <= numero / 2; i++) {
            if (numero % i == 0) {
                break;
            }
        }

        long fin = System.nanoTime(); // FIN de la medición
        long tiempoEjecucion = fin - inicio;
        System.out.println("Tiempo de ejecución del algoritmo 3 " + tiempoEjecucion + " nanosegundos");

        if (numero / 2 < i) {
            return true;
        } else {
            return false;
        }
    }

    public boolean determinarNumeroPrimo4(int numero) {
        long inicio = System.nanoTime(); // INICIO de la medición

        for (int i = 2; i <= (int) Math.sqrt(numero); i++) {
            if (numero % i == 0) {
                long fin = System.nanoTime(); // FIN en caso de retorno anticipado
                long tiempoEjecucion = fin - inicio;
                System.out.println("Tiempo de ejecución del algoritmo 4 " + tiempoEjecucion + " nanosegundos");

                return false;
            }
        }

        long fin = System.nanoTime(); // FIN si no encontró divisores
        long tiempoEjecucion = fin - inicio;
        System.out.println("Tiempo de ejecución del algoritmo 4 " + tiempoEjecucion + " nanosegundos");

        return true;
    }

    public boolean determinarNumeroPrimo5(int numero) {
        long inicio = System.nanoTime(); // INICIO de la medición

        if (numero < 2) {
            long fin = System.nanoTime();
            long tiempoEjecucion = fin - inicio;
            System.out.println("Tiempo de ejecución del algoritmo 5: " + tiempoEjecucion + " nanosegundos");
            return false;
        }

        for (int i = 2; i * i <= numero; i++) {
            if (numero % i == 0) {
                long fin = System.nanoTime();
                long tiempoEjecucion = fin - inicio;
                System.out.println("Tiempo de ejecución del algoritmo 5: " + tiempoEjecucion + " nanosegundos");
                return false;
            }
        }

        long fin = System.nanoTime(); // FIN si pasa todas las pruebas
        long tiempoEjecucion = fin - inicio;
        System.out.println("Tiempo de ejecución del algoritmo 5: " + tiempoEjecucion + " nanosegundos");

        return true;
    }










}