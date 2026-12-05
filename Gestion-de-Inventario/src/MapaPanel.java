import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

//Panel que dibuja el grafo de ubicaciones: vertices como circulos, aristas como lineas con su distancia
//El camino mas corto (si hay uno) se resalta en rojo
public class MapaPanel extends JPanel {

    // Atributos
    private Grafo grafo;
    private String ubicacionTienda;
    private List<String> camino;

    private static final int RADIO = 24;

    // Constructor
    public MapaPanel(Grafo grafo, String ubicacionTienda) {
        this.grafo = grafo;
        this.ubicacionTienda = ubicacionTienda;
        this.camino = new ArrayList<>();
        setBackground(Color.WHITE);
    }

    // Getters
    public Grafo getGrafo() {return grafo;}
    public String getUbicacionTienda() {return ubicacionTienda;}
    public List<String> getCamino() {return camino;}

    // Setters
    public void setGrafo(Grafo grafo) {this.grafo = grafo; repaint();}
    public void setUbicacionTienda(String ubicacionTienda) {this.ubicacionTienda = ubicacionTienda; repaint();}

    //Cambia el camino resaltado y vuelve a dibujar, una lista vacia quita el resaltado
    public void setCamino(List<String> camino) {
        this.camino = (camino == null) ? new ArrayList<>() : camino;
        repaint();
    }

    //Indica si la arista entre a y b es parte del camino resaltado
    private boolean enCamino(String a, String b) {
        for (int i = 0; i < camino.size() - 1; i++) {
            String x = camino.get(i);
            String y = camino.get(i + 1);
            if ((x.equals(a) && y.equals(b)) || (x.equals(b) && y.equals(a))) {return true;}
        }
        return false;
    }

    //Reparte los vertices en un circulo para que no se encimen
    private Map<String, int[]> calcularPosiciones(List<String> vertices) {
        Map<String, int[]> posiciones = new HashMap<>();
        int cx = getWidth() / 2;
        int cy = getHeight() / 2;
        int radio = Math.max(40, Math.min(cx, cy) - RADIO - 50);
        for (int i = 0; i < vertices.size(); i++) {
            double angulo = 2 * Math.PI * i / vertices.size() - Math.PI / 2;
            posiciones.put(vertices.get(i), new int[]{
                    (int) (cx + radio * Math.cos(angulo)),
                    (int) (cy + radio * Math.sin(angulo))});
        }
        return posiciones;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        List<String> vertices = grafo.obtenerVertices();
        Map<String, int[]> pos = calcularPosiciones(vertices);
        String tienda = ubicacionTienda.strip().toUpperCase();
        FontMetrics fm = g2.getFontMetrics();

        //Aristas (cada una se dibuja una sola vez, el grafo guarda las dos direcciones)
        for (String origen : vertices) {
            for (Arista arista : grafo.obtenerVecinos(origen)) {
                String destino = arista.getDestino();
                if (origen.compareTo(destino) > 0) {continue;}
                int[] p1 = pos.get(origen);
                int[] p2 = pos.get(destino);
                boolean resaltada = enCamino(origen, destino);
                g2.setColor(resaltada ? Color.RED : Color.GRAY);
                g2.setStroke(new BasicStroke(resaltada ? 4f : 1.5f));
                g2.drawLine(p1[0], p1[1], p2[0], p2[1]);

                //Distancia en el punto medio de la arista
                String peso = String.valueOf(arista.getPeso());
                int mx = (p1[0] + p2[0]) / 2;
                int my = (p1[1] + p2[1]) / 2;
                g2.setColor(Color.WHITE);
                g2.fillRect(mx - fm.stringWidth(peso) / 2 - 2, my - fm.getAscent() / 2 - 2,
                        fm.stringWidth(peso) + 4, fm.getHeight());
                g2.setColor(resaltada ? Color.RED : Color.DARK_GRAY);
                g2.drawString(peso, mx - fm.stringWidth(peso) / 2, my + fm.getAscent() / 2 - 1);
            }
        }

        //Vertices
        g2.setStroke(new BasicStroke(2f));
        for (String nombre : vertices) {
            int[] p = pos.get(nombre);
            Color relleno = nombre.equals(tienda) ? new Color(255, 200, 80)
                    : camino.contains(nombre) ? new Color(255, 160, 160)
                    : new Color(170, 205, 245);
            g2.setColor(relleno);
            g2.fillOval(p[0] - RADIO, p[1] - RADIO, RADIO * 2, RADIO * 2);
            g2.setColor(Color.DARK_GRAY);
            g2.drawOval(p[0] - RADIO, p[1] - RADIO, RADIO * 2, RADIO * 2);
            g2.setColor(Color.BLACK);
            g2.drawString(nombre, p[0] - fm.stringWidth(nombre) / 2, p[1] + RADIO + fm.getAscent() + 2);
        }
    }
}
