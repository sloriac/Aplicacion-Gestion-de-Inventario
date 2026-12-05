import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

//Ventana grafica del mapa de ubicaciones, es un extra: el programa por consola sigue siendo Main
public class MainGUI extends JFrame {

    // Atributos
    private Tienda tienda;
    private MapaPanel mapa;
    private JComboBox<String> comboUbicaciones;
    private JLabel resultado;
    private PanelClientes panelClientes;
    private PanelInventario panelInventario;

    // Constructor
    public MainGUI(Tienda tienda) {
        super("Mapa de ubicaciones - Gestion de Inventario");
        this.tienda = tienda;
        this.mapa = new MapaPanel(tienda.getGrafo(), tienda.getUbicacion());
        this.comboUbicaciones = new JComboBox<>();
        this.resultado = new JLabel("Seleccione una ubicacion para ver su camino mas corto a la tienda.");

        JButton btnCamino = new JButton("Ver camino a la tienda");
        JButton btnUbicacion = new JButton("Agregar ubicacion");
        JButton btnRuta = new JButton("Agregar ruta");

        btnCamino.addActionListener(e -> mostrarCamino());
        btnUbicacion.addActionListener(e -> agregarUbicacion());
        btnRuta.addActionListener(e -> agregarRuta());

        JPanel controles = new JPanel();
        controles.add(comboUbicaciones);
        controles.add(btnCamino);
        controles.add(btnUbicacion);
        controles.add(btnRuta);

        JPanel sur = new JPanel(new BorderLayout());
        sur.add(controles, BorderLayout.CENTER);
        sur.add(resultado, BorderLayout.SOUTH);

        JPanel pestanaMapa = new JPanel(new BorderLayout());
        pestanaMapa.add(mapa, BorderLayout.CENTER);
        pestanaMapa.add(sur, BorderLayout.SOUTH);

        //Cuando un cliente se registra o se atiende, el mapa puede tener ubicaciones nuevas
        panelClientes = new PanelClientes(tienda, () -> {
            refrescarUbicaciones();
            mapa.setCamino(null);
            mapa.repaint();
        });

        panelInventario = new PanelInventario(tienda);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Mapa", pestanaMapa);
        pestanas.addTab("Inventario", panelInventario);
        pestanas.addTab("Clientes", panelClientes);
        //Al cambiar de pestana se actualiza lo que pudo cambiar en la otra
        pestanas.addChangeListener(e -> {
            refrescarUbicaciones();
            panelClientes.refrescarTabla();
            panelInventario.refrescarTabla();
        });
        add(pestanas, BorderLayout.CENTER);

        refrescarUbicaciones();
        setPreferredSize(new Dimension(800, 600));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    //Vuelve a llenar la lista desplegable con las ubicaciones actuales del mapa
    private void refrescarUbicaciones() {
        comboUbicaciones.removeAllItems();
        for (String ubicacion : tienda.getGrafo().obtenerVertices()) {
            comboUbicaciones.addItem(ubicacion);
        }
    }

    //Calcula con Dijkstra el camino de la ubicacion elegida a la tienda y lo resalta en el mapa
    private void mostrarCamino() {
        String origen = (String) comboUbicaciones.getSelectedItem();
        if (origen == null) {return;}
        Grafo grafo = tienda.getGrafo();
        String destino = tienda.getUbicacion();

        if (!grafo.estanConectados(origen, destino)) {
            mapa.setCamino(null);
            resultado.setText("La ubicacion " + origen + " esta desconectada de la tienda, no se puede atender.");
            return;
        }
        Map<String, Integer> distancias = new HashMap<>();
        Map<String, String> predecesores = new HashMap<>();
        grafo.algoritmoDijkstra(origen, distancias, predecesores);
        List<String> camino = grafo.reconstruirCamino(origen, destino, predecesores);
        mapa.setCamino(camino);
        resultado.setText("Camino mas corto: " + String.join(" -> ", camino)
                + "   |   Distancia total: " + distancias.get(destino.strip().toUpperCase()) + " km");
    }

    //Pide el nombre de una ubicacion y la agrega al mapa
    private void agregarUbicacion() {
        String nombre = JOptionPane.showInputDialog(this, "Nombre de la ubicacion:");
        if (nombre == null) {return;}
        try {
            if (tienda.agregarUbicacion(nombre)) {
                resultado.setText("Ubicacion agregada. Conectela con una ruta para poder atender clientes ahi.");
            } else {
                resultado.setText("Esa ubicacion ya existe en el mapa.");
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Dato invalido", JOptionPane.WARNING_MESSAGE);
        }
        mapa.setCamino(null);
        refrescarUbicaciones();
    }

    //Pide origen, destino y distancia y agrega la ruta al mapa
    private void agregarRuta() {
        String origen = JOptionPane.showInputDialog(this, "Ubicacion de origen:");
        if (origen == null) {return;}
        String destino = JOptionPane.showInputDialog(this, "Ubicacion de destino:");
        if (destino == null) {return;}
        String texto = JOptionPane.showInputDialog(this, "Distancia en km:");
        if (texto == null) {return;}
        try {
            int distancia = Integer.parseInt(texto.strip());
            if (tienda.agregarRuta(origen, destino, distancia)) {
                resultado.setText("Ruta agregada correctamente.");
            } else {
                resultado.setText("Ya existe una ruta entre esas ubicaciones.");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "La distancia debe ser un numero entero.", "Dato invalido", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Dato invalido", JOptionPane.WARNING_MESSAGE);
        }
        mapa.setCamino(null);
        refrescarUbicaciones();
    }

    //Punto de entrada de la version grafica, usa la misma tienda y el mismo mapa inicial que Main
    public static void main(String[] args) {
        Main.cargarMapaInicial();
        SwingUtilities.invokeLater(() -> new MainGUI(Main.tienda).setVisible(true));
    }
}