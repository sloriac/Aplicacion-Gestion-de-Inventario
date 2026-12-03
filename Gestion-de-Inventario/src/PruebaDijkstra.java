
import java.util.*;

public class PruebaDijkstra {

    public static void main(String[] args) {

        Grafo grafo = new Grafo();

        // Crear las conexiones del mapa.
        grafo.agregarArista("A", "B", 4);
        grafo.agregarArista("A", "C", 2);
        grafo.agregarArista("C", "B", 1);
        grafo.agregarArista("B", "D", 5);
        grafo.agregarArista("C", "D", 8);

        // Crear una ubicacion desconectada.
        grafo.agregarVertice("X");

        Map<String, Integer> distancias = new HashMap<>();
        Map<String, String> predecesores = new HashMap<>();

        // Ejecutar el algoritmo desde A.
        grafo.algoritmoDijkstra(
                "A", distancias, predecesores
        );

        System.out.println("===== PRUEBAS DE DIJKSTRA =====");

        // Primera prueba: camino mas corto.
        List<String> camino =
                grafo.reconstruirCamino(
                        "A", "D", predecesores
                );

        System.out.println("\nPrueba 1: Camino mas corto");
        System.out.println("Camino: " + String.join(" -> ", camino));
        System.out.println("Distancia total: " + distancias.get("D"));

        // Segunda prueba: ubicacion desconectada.
        List<String> caminoX =
                grafo.reconstruirCamino(
                        "A", "X", predecesores
                );

        System.out.println("\nPrueba 2: Ubicacion desconectada");
        System.out.println(
                caminoX.isEmpty() ?
                        "No existe una ruta hacia X." : caminoX
        );

        // Tercera prueba: origen y destino iguales.
        List<String> mismoLugar =
                grafo.reconstruirCamino(
                        "A", "A", predecesores
                );

        System.out.println("\nPrueba 3: Mismo origen y destino");
        System.out.println(
                "Camino: " + String.join(" -> ", mismoLugar)
        );

        // Comprobar los resultados.
        boolean prueba1 =
                camino.equals(Arrays.asList("A", "C", "B", "D"))
                        && distancias.get("D") == 8;

        boolean prueba2 = caminoX.isEmpty();

        boolean prueba3 =
                mismoLugar.equals(Arrays.asList("A"));

        System.out.println("\n===== RESULTADOS =====");
        System.out.println("Camino mas corto: " +
                (prueba1 ? "CORRECTO" : "INCORRECTO"));

        System.out.println("Ubicacion desconectada: " +
                (prueba2 ? "CORRECTO" : "INCORRECTO"));

        System.out.println("Mismo origen y destino: " +
                (prueba3 ? "CORRECTO" : "INCORRECTO"));

        if (prueba1 && prueba2 && prueba3) {
            System.out.println(
                    "\nTODAS LAS PRUEBAS FUERON EXITOSAS."
            );
        } else {
            System.out.println("\nHAY ERRORES EN LAS PRUEBAS.");
        }
    }
}
