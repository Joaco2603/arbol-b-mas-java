import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== Árbol B+ ===");

        // Se solicita el orden antes de crear el árbol.
        int orden = leerEntero(scanner, "Ingrese el orden del árbol (mínimo 3): ");
        while (orden < 3) {
            System.out.println("El orden debe ser al menos 3.");
            orden = leerEntero(scanner, "Ingrese el orden del árbol: ");
        }

        ArbolBMas arbol = new ArbolBMas(orden);
        boolean continuar = true;

        // El menú se repite hasta que el usuario seleccione la opción de salir.
        while (continuar) {
            mostrarMenu();
            int opcion = leerEntero(scanner, "Seleccione una opción: ");
            try {
                switch (opcion) {
                    case 1 -> {
                        int clave = leerEntero(scanner, "Clave: ");
                        System.out.print("Dato asociado (opcional): ");
                        String dato = scanner.nextLine().trim();
                        if (dato.isEmpty()) dato = "Dato asociado a " + clave;
                        arbol.insertar(clave, dato);
                        System.out.println("Elemento insertado correctamente.");
                    }
                    case 2 -> {
                        int clave = leerEntero(scanner, "Clave a eliminar: ");
                        System.out.println(arbol.eliminar(clave)
                                ? "Elemento eliminado correctamente."
                                : "La clave no existe.");
                    }
                    case 3 -> {
                        int clave = leerEntero(scanner, "Clave a buscar: ");
                        System.out.println(arbol.buscar(clave) ? "La clave existe." : "La clave no existe.");
                    }
                    case 4 -> {
                        int inicio = leerEntero(scanner, "Clave inicial: ");
                        int cantidad = leerEntero(scanner, "Cantidad de elementos: ");
                        arbol.recorrerRango(inicio, cantidad);
                    }
                    case 5 -> arbol.imprimirArbol();
                    case 0 -> continuar = false;
                    default -> System.out.println("Opción inválida.");
                }
            } catch (IllegalArgumentException ex) {
                System.out.println("No se pudo completar la operación: " + ex.getMessage());
            }
        }
        scanner.close();
        System.out.println("Programa finalizado.");
    }

    private static void mostrarMenu() {
        System.out.println("\n1. Insertar elemento");
        System.out.println("2. Eliminar elemento");
        System.out.println("3. Buscar clave");
        System.out.println("4. Recorrer rango");
        System.out.println("5. Imprimir árbol");
        System.out.println("0. Salir");
    }

    private static int leerEntero(Scanner scanner, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = scanner.nextLine().trim();
            try {
                return Integer.parseInt(entrada);
            } catch (NumberFormatException ex) {
                // Evita que una entrada no numérica cierre el programa.
                System.out.println("Ingrese un número entero válido.");
            }
        }
    }
}
