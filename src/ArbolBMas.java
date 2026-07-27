import java.util.ArrayList;

/**
 * Implementación simplificada de un árbol B+ con claves enteras y datos de texto.
 */
public class ArbolBMas {

    // Atributos
    private final int orden;
    private NodoArbolBMas raiz;

    // Métodos
    // Constructor
    public ArbolBMas(int orden) {
        if (orden < 3) {
            throw new IllegalArgumentException("El orden del árbol debe ser al menos 3.");
        }
        this.orden = orden;
        raiz = new NodoArbolBMas(true);
    }

    // Inserción de una llave en el árbol B+
    public void insertar(int clave) {
        insertar(clave, "Dato asociado a " + clave);
    }

    /** Inserta una clave y el dato asociado, manteniendo las claves ordenadas. */
    public void insertar(int clave, String dato) {
        if (buscar(clave)) {
            throw new IllegalArgumentException("La clave " + clave + " ya existe.");
        }
        if (dato == null || dato.isBlank()) {
            dato = "Dato asociado a " + clave;
        }

        // Se inserta primero de forma recursiva.
        insertarRecursivo(this.raiz, clave, dato);

        // Se verifica si la raíz se desbordó
        if(this.raiz.getClaves().size() == orden) {
            NodoArbolBMas nuevaRaiz = new NodoArbolBMas(false);
            nuevaRaiz.getHijos().add(this.raiz);
            dividirHijo(nuevaRaiz, 0);
            this.raiz = nuevaRaiz;
        }
    }

    // Inserción recursiva de una llave
    // Permite que los nodos se desborden temporalmente y los divide al regresar de la recursión
    private void insertarRecursivo(NodoArbolBMas nodo, int llave, String dato) {
        int i = nodo.getClaves().size() - 1;

        if(nodo.esHoja()) {
            while(i >= 0 && llave < nodo.getClaves().get(i)) {
                i--;
            }
            nodo.getClaves().add(i + 1, llave);
            nodo.getDatos().add(i + 1, dato);
        } else {
            while(i >= 0 && llave < nodo.getClaves().get(i)) {
                i--;
            }
            i++;
            NodoArbolBMas hijo = nodo.getHijos().get(i);

            // Llamada recursiva para insertar la llave primero en el hijo correspondiente
            insertarRecursivo(hijo, llave, dato);

            // Evaluación de desbordamiento al retornar de la recursividad
            if(hijo.getClaves().size() == orden) {
                dividirHijo(nodo, i);
            }
        }
    }

    // Dividir un nodo que está lleno
    private void dividirHijo(NodoArbolBMas padre, int indice) {
        NodoArbolBMas nodoLleno = padre.getHijos().get(indice);
        NodoArbolBMas nuevoNodo = new NodoArbolBMas(nodoLleno.esHoja());
        int mitad = orden / 2;

        if (nodoLleno.esHoja()) {
            // Las claves y sus datos se reparten entre las dos hojas.
            nuevoNodo.setClaves(new ArrayList<>(nodoLleno.getClaves().subList(mitad, nodoLleno.getClaves().size())));
            nodoLleno.setClaves(new ArrayList<>(nodoLleno.getClaves().subList(0, mitad)));

            // El padre recibe como separador una copia de la primera clave de la nueva hoja.
            nuevoNodo.getDatos().addAll(nodoLleno.getDatos().subList(mitad, nodoLleno.getDatos().size()));
            nodoLleno.setDatos(new ArrayList<>(nodoLleno.getDatos().subList(0, mitad)));
            int llaveMedia = nuevoNodo.getClaves().get(0);
            padre.getClaves().add(indice, llaveMedia);
            padre.getHijos().add(indice + 1, nuevoNodo);
            nuevoNodo.setSiguiente(nodoLleno.getSiguiente());
            nodoLleno.setSiguiente(nuevoNodo);
        }
        else {
            // En nodos internos, la llave media sube y se elimina del hijo
            int claveMedia = nodoLleno.getClaves().get(mitad);
            nuevoNodo.setClaves(new ArrayList<>(nodoLleno.getClaves().subList(mitad + 1, nodoLleno.getClaves().size())));
            nodoLleno.setClaves(new ArrayList<>(nodoLleno.getClaves().subList(0, mitad)));

            // Mover los hijos del nodo dividido
            nuevoNodo.setHijos(new ArrayList<>(nodoLleno.getHijos().subList(mitad + 1, nodoLleno.getHijos().size())));
            nodoLleno.setHijos(new ArrayList<>(nodoLleno.getHijos().subList(0, mitad + 1)));

            padre.getClaves().add(indice, claveMedia);
            padre.getHijos().add(indice + 1, nuevoNodo);
        }
    }

    // Impresión del árbol como parte de la interfaz pública del árbol
    public void imprimirArbol() {
        imprimirNodo(raiz, "", true);
    }

    // Impresión recursiva privada de los nodos a partir de uno inicial
    private void imprimirNodo(NodoArbolBMas nodo, String indentacion, boolean esUltimo) {
        System.out.println(indentacion + "+- " + (nodo.esHoja() ? "Hoja > " : "Interno > ") + nodo.getClaves());
        indentacion += esUltimo ? "   " : "|  ";
        for(int i = 0; i < nodo.getHijos().size(); i++) {
            imprimirNodo(nodo.getHijos().get(i), indentacion, i == (nodo.getHijos().size() - 1));
        }
    }

    // Búsqueda de un nodo como parte de la interfaz pública del árbol
    public boolean buscar(int llave) {
        return buscarNodo(raiz, llave);
    }

    // Búsqueda recursiva privada de un nodo a partir de uno inicial
    private boolean buscarNodo(NodoArbolBMas nodo, int llave) {
        int i = 0;
        while(i < nodo.getClaves().size() && llave >= nodo.getClaves().get(i)) {
            i++;
        }
        if(nodo.esHoja()) {
            return i > 0 && nodo.getClaves().get(i - 1) == llave;
        }
        return buscarNodo(nodo.getHijos().get(i), llave);
    }

    // Eliminación
    /** Elimina una clave y rebalancea hojas y nodos internos cuando es necesario. */
    public boolean eliminar(int clave) {
        if (!eliminarRecursivo(raiz, clave)) {
            return false;
        }
        if (!raiz.esHoja() && raiz.getHijos().size() == 1) {
            raiz = raiz.getHijos().get(0);
        }
        if (!raiz.esHoja()) {
            actualizarSeparadores(raiz);
        }
        return true;
    }

    private boolean eliminarRecursivo(NodoArbolBMas nodo, int clave) {
        if (nodo.esHoja()) {
            int indice = nodo.getClaves().indexOf(clave);
            if (indice < 0) return false;
            nodo.getClaves().remove(indice);
            nodo.getDatos().remove(indice);
            return true;
        }

        int hijoIndice = indiceHijo(nodo, clave);
        NodoArbolBMas hijo = nodo.getHijos().get(hijoIndice);
        if (!eliminarRecursivo(hijo, clave)) return false;

        int minimo = hijo.esHoja() ? minimoClavesHoja() : minimoHijosInterno();
        int cantidad = hijo.esHoja() ? hijo.getClaves().size() : hijo.getHijos().size();
        if (cantidad < minimo) rebalancearHijo(nodo, hijoIndice);
        actualizarSeparadores(nodo);
        return true;
    }

    private int indiceHijo(NodoArbolBMas padre, int clave) {
        int indice = 0;
        while (indice < padre.getClaves().size() && clave >= padre.getClaves().get(indice)) indice++;
        return indice;
    }

    private int minimoClavesHoja() {
        return orden / 2;
    }

    private int minimoHijosInterno() {
        return (orden + 1) / 2;
    }

    // Intenta pedir prestado a un hermano; si no es posible, fusiona los nodos.
    private void rebalancearHijo(NodoArbolBMas padre, int indice) {
        NodoArbolBMas hijo = padre.getHijos().get(indice);
        NodoArbolBMas izquierdo = indice > 0 ? padre.getHijos().get(indice - 1) : null;
        NodoArbolBMas derecho = indice + 1 < padre.getHijos().size() ? padre.getHijos().get(indice + 1) : null;
        int minimo = hijo.esHoja() ? minimoClavesHoja() : minimoHijosInterno();

        if (izquierdo != null && cantidad(izquierdo) > minimo) {
            if (hijo.esHoja()) {
                int ultima = izquierdo.getClaves().size() - 1;
                hijo.getClaves().add(0, izquierdo.getClaves().remove(ultima));
                hijo.getDatos().add(0, izquierdo.getDatos().remove(ultima));
            } else {
                hijo.getHijos().add(0, izquierdo.getHijos().remove(izquierdo.getHijos().size() - 1));
            }
            return;
        }
        if (derecho != null && cantidad(derecho) > minimo) {
            if (hijo.esHoja()) {
                hijo.getClaves().add(derecho.getClaves().remove(0));
                hijo.getDatos().add(derecho.getDatos().remove(0));
            } else {
                hijo.getHijos().add(derecho.getHijos().remove(0));
            }
            return;
        }
        if (izquierdo != null) fusionar(padre, indice - 1);
        else if (derecho != null) fusionar(padre, indice);
    }

    private int cantidad(NodoArbolBMas nodo) {
        return nodo.esHoja() ? nodo.getClaves().size() : nodo.getHijos().size();
    }

    // Une dos hermanos y elimina del padre la referencia sobrante.
    private void fusionar(NodoArbolBMas padre, int indiceIzquierdo) {
        NodoArbolBMas izquierdo = padre.getHijos().get(indiceIzquierdo);
        NodoArbolBMas derecho = padre.getHijos().get(indiceIzquierdo + 1);
        if (izquierdo.esHoja()) {
            izquierdo.getClaves().addAll(derecho.getClaves());
            izquierdo.getDatos().addAll(derecho.getDatos());
            izquierdo.setSiguiente(derecho.getSiguiente());
        } else {
            izquierdo.getHijos().addAll(derecho.getHijos());
        }
        padre.getHijos().remove(indiceIzquierdo + 1);
        actualizarSeparadores(padre);
    }

    private void actualizarSeparadores(NodoArbolBMas nodo) {
        if (nodo.esHoja()) return;
        for (NodoArbolBMas hijo : nodo.getHijos()) actualizarSeparadores(hijo);
        nodo.getClaves().clear();
        for (int i = 1; i < nodo.getHijos().size(); i++) {
            nodo.getClaves().add(primeraClave(nodo.getHijos().get(i)));
        }
    }

    private int primeraClave(NodoArbolBMas nodo) {
        while (!nodo.esHoja()) nodo = nodo.getHijos().get(0);
        return nodo.getClaves().get(0);
    }

    // Recorrido por rango (Debe mostrar los datos correspondientes al rango recuperado.)
    public void recorrerRango(int claveInicial, int n) {
        if (n <= 0) {
            System.out.println("La cantidad de elementos debe ser positiva.");
            return;
        }
        NodoArbolBMas hoja = buscarHoja(claveInicial);
        int indice = 0;
        while (indice < hoja.getClaves().size() && hoja.getClaves().get(indice) < claveInicial) indice++;
        int encontrados = 0;
        while (hoja != null && encontrados < n) {
            while (indice < hoja.getClaves().size() && encontrados < n) {
                System.out.println(hoja.getClaves().get(indice) + " -> " + hoja.getDatos().get(indice));
                indice++;
                encontrados++;
            }
            hoja = hoja.getSiguiente();
            indice = 0;
        }
        if (encontrados == 0) System.out.println("No se encontraron elementos desde la clave indicada.");
    }

    public void recorrerRango(int n) {
        recorrerRango(Integer.MIN_VALUE, n);
    }

    private NodoArbolBMas buscarHoja(int clave) {
        NodoArbolBMas nodo = raiz;
        while (!nodo.esHoja()) nodo = nodo.getHijos().get(indiceHijo(nodo, clave));
        return nodo;
    }
}
