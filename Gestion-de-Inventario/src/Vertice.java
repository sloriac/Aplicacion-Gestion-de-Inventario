//Nodo del grafo, para el proyecto es un lugar junto con su distancia acumulada, Djikstra lo usa en la cola de prioridad
public class Vertice {

    // Atributos
    private String nombre;
    private int distancia;

    // Métodos
    // Constructor
    public Vertice(String nombre, int distancia) {
        this.nombre = nombre;
        this.distancia = distancia;
    }

    // Getters
    public String getNombre() {
        return nombre;
    }

    public int getDistancia() {
        return distancia;
    }

    //Setters

    public void setDistancia(int distancia) {this.distancia = distancia;}
    public void setNombre(String nombre) {this.nombre = nombre;}

    //toString
    @Override
    public String toString() {return "\nNombre del lugar: " + nombre + "\nDistancia: " + distancia + "\n";}
}