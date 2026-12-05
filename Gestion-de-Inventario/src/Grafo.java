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

    //Obtiene todas las ubicaciones del mapa, la interfaz grafica lo usa para dibujarlas
    public List<String> obtenerVertices() {
        List<String> vertices = new ArrayList<>(listaAdyacencia.keySet());
        Collections.sort(vertices);
        return vertices;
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

        inicio = normalizar(inicio);

        if (!listaAdyacencia.containsKey(inicio)) {
            throw new IllegalArgumentException(
                    "La ubicacion de origen no existe en el mapa."
            );
        }

        if (distancias == null || predecesores == null) {
            throw new IllegalArgumentException(
                    "Los mapas no pueden ser nulos."
            );
        }

        // Inicializar los mapas de resultados.
        distancias.clear();
        predecesores.clear();

        for (String vertice : listaAdyacencia.keySet()) {
            distancias.put(vertice, Integer.MAX_VALUE);
            predecesores.put(vertice, null);
        }

        // La distancia del origen hacia si mismo es cero.
        distancias.put(inicio, 0);

        // Cola de prioridad para procesar primero la menor distancia.
        PriorityQueue<Vertice> colaVertices =
                new PriorityQueue<>(
                        Comparator.comparingInt(Vertice::getDistancia)
                );

        colaVertices.add(new Vertice(inicio, 0));

        while (!colaVertices.isEmpty()) {

            Vertice actual = colaVertices.poll();

            String verticeActual = actual.getNombre();
            int distanciaActual = actual.getDistancia();

            // Ignorar datos antiguos de la cola.
            if (distanciaActual != distancias.get(verticeActual)) {
                continue;
            }

            // Revisar las conexiones de la ubicacion actual.
            for (Arista arista : listaAdyacencia.get(verticeActual)) {

                String vecino = arista.getDestino();
                int peso = arista.getPeso();

                long posibleDistancia =
                        (long) distanciaActual + peso;

                if (posibleDistancia > Integer.MAX_VALUE) {
                    continue;
                }

                int nuevaDistancia = (int) posibleDistancia;

                // Actualizar si encontramos un camino mas corto.
                if (nuevaDistancia < distancias.get(vecino)) {

                    distancias.put(vecino, nuevaDistancia);
                    predecesores.put(vecino, verticeActual);

                    colaVertices.add(
                            new Vertice(vecino, nuevaDistancia)
                    );
                }
            }
        }
    }



    public List<String> reconstruirCamino(
            String inicio,
            String destino,
            Map<String, String> predecesores) {

        inicio = normalizar(inicio);
        destino = normalizar(destino);

        List<String> camino = new ArrayList<>();

        // Verificar que las ubicaciones existan.
        if (!listaAdyacencia.containsKey(inicio)
                || !listaAdyacencia.containsKey(destino)
                || predecesores == null
                || !predecesores.containsKey(destino)) {

            return camino;
        }

        String actual = destino;

        // Reconstruir el camino desde el destino hasta el origen.
        for (int i = 0;
             actual != null && i <= listaAdyacencia.size();
             i++) {

            camino.add(actual);

            // Si llegamos al origen, el camino esta completo.
            if (actual.equals(inicio)) {
                Collections.reverse(camino);
                return camino;
            }

            actual = predecesores.get(actual);
        }

        // No se encontro una ruta valida.
        return new ArrayList<>();
    }

}