package utils;

import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * Clase de utilidades para manejo de entrada de datos
 */
public class InputUtils {
    
    private static final Scanner scanner = new Scanner(System.in);

    /**
     * Lee un número entero del usuario
     */
    public static int leerEntero(String mensaje) {
        while (true) {
            try {
                System.out.print(mensaje);
                int valor = scanner.nextInt();
                scanner.nextLine(); // Limpiar buffer
                return valor;
            } catch (InputMismatchException e) {
                System.out.println("❌ Error: Debe ingresar un número entero válido");
                scanner.nextLine(); // Limpiar buffer
            }
        }
    }

    /**
     * Lee un número entero con rango
     */
    public static int leerEnteroEnRango(String mensaje, int min, int max) {
        while (true) {
            int valor = leerEntero(mensaje);
            if (valor >= min && valor <= max) {
                return valor;
            }
            System.out.printf("❌ El valor debe estar entre %d y %d%n", min, max);
        }
    }

    /**
     * Lee un número decimal del usuario
     */
    public static double leerDouble(String mensaje) {
        while (true) {
            try {
                System.out.print(mensaje);
                double valor = scanner.nextDouble();
                scanner.nextLine(); // Limpiar buffer
                return valor;
            } catch (InputMismatchException e) {
                System.out.println("❌ Error: Debe ingresar un número válido");
                scanner.nextLine(); // Limpiar buffer
            }
        }
    }

    /**
     * Lee un número decimal positivo
     */
    public static double leerDoublePositivo(String mensaje) {
        while (true) {
            double valor = leerDouble(mensaje);
            if (valor > 0) {
                return valor;
            }
            System.out.println("❌ El valor debe ser positivo");
        }
    }

    /**
     * Lee una cadena de texto del usuario
     */
    public static String leerString(String mensaje) {
        System.out.print(mensaje);
        return scanner.nextLine().trim();
    }

    /**
     * Lee una cadena no vacía
     */
    public static String leerStringNoVacio(String mensaje) {
        while (true) {
            String valor = leerString(mensaje);
            if (!valor.isEmpty()) {
                return valor;
            }
            System.out.println("❌ Este campo no puede estar vacío");
        }
    }

    /**
     * Lee una confirmación (S/N)
     */
    public static boolean leerConfirmacion(String mensaje) {
        while (true) {
            String respuesta = leerString(mensaje + " (S/N): ").toUpperCase();
            if (respuesta.equals("S") || respuesta.equals("SI")) {
                return true;
            } else if (respuesta.equals("N") || respuesta.equals("NO")) {
                return false;
            }
            System.out.println("❌ Respuesta inválida. Use S o N");
        }
    }

    /**
     * Muestra un mensaje y espera a que el usuario presione Enter
     */
    public static void pausar() {
        System.out.print("\n✓ Presione Enter para continuar...");
        scanner.nextLine();
    }

    /**
     * Limpia la consola (simulado)
     */
    public static void limpiarPantalla() {
        for (int i = 0; i < 50; i++) {
            System.out.println();
        }
    }

    /**
     * Muestra un separador visual
     */
    public static void mostrarSeparador() {
        System.out.println("═".repeat(60));
    }

    /**
     * Muestra un título formateado
     */
    public static void mostrarTitulo(String titulo) {
        mostrarSeparador();
        System.out.println("  " + titulo.toUpperCase());
        mostrarSeparador();
    }

    /**
     * Cierra el scanner
     */
    public static void cerrarScanner() {
        scanner.close();
    }
}
