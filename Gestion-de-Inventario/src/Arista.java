//Conecta 2 vertices, origen con destino, y tiene su distancia (peso)
public class Arista {

    // Atributos
    private String destino;
    private int peso;

    // Métodos
    // Constructor
    public Arista(String destino, int peso) {
        this.destino = destino;
        this.peso = peso;
    }

    // Getters
    public String getDestino() {
        return destino;
    }

    public int getPeso() {
        return peso;
    }

    //Setters

    public void setDestino(String destino) {
        this.destino = destino;
    }

    public void setPeso(int peso) {
        this.peso = peso;
    }

    //toString
    @Override
    public String toString() {return "\nDestino: " + destino + "\nPeso: " + peso + "\n";}
}