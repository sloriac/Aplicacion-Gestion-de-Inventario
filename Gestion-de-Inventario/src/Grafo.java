import java.util.*;

//Grafo no dirigido y ponderado guardado como lista de adyacencia
public class Grafo {

    // Atributos
    private final Map<String, List<Arista>> listaAdyacencia;

    // Métodos
    // Constructor
    public Grafo() {
        listaAdyacencia = new HashMap<>();
    }

    //Normaliza los nombres de las ubicaciones para que no hayan varias mismas ubicaciones con vertices distintos
    private String normalizar(String nombre) {
        if (nombre == null || nombre.isBlank()) {throw new IllegalArgumentException("No se pueden colocar ubicaciones vacias en el mapa");}
        return nombre.strip().toUpperCase();
    }

    //Agrega un vertice, para el proyecto el nombre de una localizacion en el mapa, retorna verdadero si se inserta, falso si no
    public boolean agregarVertice(String nombre) {
        nombre = normalizar(nombre);
        if (listaAdyacencia.putIfAbsent(nombre, new ArrayList<>()) == null) {return true;}
        else {return false;}
    }

    //Permite agregar una ruta al Map, devuelve true si no esta repetida y si se inserta, false de lo contrario
    public boolean agregarArista(String origen, String nuevoDestino, int pesoArista) {
        origen = normalizar(origen);
        nuevoDestino = normalizar(nuevoDestino);

        if (pesoArista <= 0) {throw new IllegalArgumentException("No se permite una distancia negativa");}
        if (origen.equals(nuevoDestino)) {throw new IllegalArgumentException("El origen y el destino son el mismo");}

        agregarVertice(origen); // El algoritmo se asegura de agregar los vértices si son nuevos
        agregarVertice(nuevoDestino);
        for (Arista arista : listaAdyacencia.get(origen)) {
            if (arista.getDestino().equals(nuevoDestino)) {return false;}
        }
        // El algoritmo agrega la arista a ambos vértices involucrados
        listaAdyacencia.get(origen).add(new Arista(nuevoDestino, pesoArista));
        listaAdyacencia.get(nuevoDestino).add(new Arista(origen, pesoArista));
        return true;
    }

    //Ver si ya existe una ubicacion especifica en el mapa
    public boolean existeVertice(String nombre) {
        return listaAdyacencia.containsKey(normalizar(nombre));
    }

    //Obtiene las conexiones de una ubicacion
    public List<Arista> obtenerVecinos(String nombre) {
        nombre = normalizar(nombre);
        if (!existeVertice(nombre)) {return new ArrayList<>();}
        else {return new ArrayList<>(listaAdyacencia.get(nombre));}
    }

    //Impide atender a un cliente que esta desconectado
    public boolean estanConectados(String origen, String destino) {
        origen = normalizar(origen);
        destino = normalizar(destino);

        if (!existeVertice(origen) || !existeVertice(destino)) {return  false;}

        Queue<String> pendientes = new LinkedList<>(); //Lugares faltantes por visitar
        Set<String> visitados = new HashSet<>(); //Lugares ya anotados
        pendientes.add(origen);
        visitados.add(origen);

        while (!pendientes.isEmpty()) {
            String actual = pendientes.poll();
            if (actual.equals(destino)) {return true;}
            for (Arista arista : obtenerVecinos(actual)) {
                String vecino = arista.getDestino();
                if (!visitados.contains(vecino)) {
                    visitados.add(vecino);
                    pendientes.add(vecino);
                }
            }
        }
        return false;
    }

    //toString
    @Override
    public String toString() {
        if (listaAdyacencia.isEmpty()) {return "El grafo esta vacio";}
        StringBuilder texto = new StringBuilder();
        for (Map.Entry<String, List<Arista>> entry : listaAdyacencia.entrySet()) {
            texto.append(entry.getKey() + " -> ");
            for (Arista arista : entry.getValue()) {
                texto.append("(" + arista.getDestino() + "," + arista.getPeso() + ") ");
            }
            texto.append("\n");
        }
        return texto.toString();
    }

    //Muestra el grafo segun el toString()
    public void mostrarGrafo() {System.out.println(toString());}

    public void algoritmoDijkstra(String inicio,
                                  Map<String, Integer> distancias,
                                  Map<String, String> predecesores) {
        // Se inicializa una cola de prioridad (funcionalidad min-heap) para explorar los vértices
        PriorityQueue<Vertice> colaVertices = new PriorityQueue<>(Comparator.comparingInt(Vertice::getDistancia));

        // Inicialización
        for (String vertice : listaAdyacencia.keySet()) {
            distancias.put(vertice, Integer.MAX_VALUE);  // Inicialmente, todas las distancias son infinitas por defecto
            predecesores.put(vertice, null);
        }

        distancias.put(inicio, 0);  // La distancia al vértice de inicio es 0 por defecto
        colaVertices.add(new Vertice(inicio, 0));

        while (!colaVertices.isEmpty()) {
            Vertice v = colaVertices.poll();
            String verticeActual = v.getNombre();

            // Explorar todos los vecinos
            for (Arista arista : listaAdyacencia.get(verticeActual)) {
                String vecino = arista.getDestino();
                int nuevaDistancia = distancias.get(verticeActual) + arista.getPeso();

                if (nuevaDistancia < distancias.get(vecino)) {
                    distancias.put(vecino, nuevaDistancia);
                    predecesores.put(vecino, verticeActual);
                    colaVertices.add(new Vertice(vecino, nuevaDistancia));
                }
            }
        }
    }

    public List<String> reconstruirCamino(String inicio, String destino, Map<String, String> predecesores) {
        List<String> camino = new ArrayList<>();

        for (String verticeActual = destino; verticeActual != null; verticeActual = predecesores.get(verticeActual)) {
            camino.add(verticeActual);
        }

        Collections.reverse(camino);
        if (camino.getFirst().equals(inicio)) {
            return camino;
        }

        return new ArrayList<>();
    }
}