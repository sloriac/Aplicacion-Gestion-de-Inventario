import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;

//Pestana de la interfaz grafica para manejar el inventario: ver los productos, agregar, modificar, eliminar y agregar imagenes
public class PanelInventario extends JPanel {

    // Atributos
    private Tienda tienda;
    private DefaultTableModel modeloTabla;
    private JTable tabla;
    private JTextField campoFiltro;
    private JLabel estado;
    private List<Producto> mostrados = new ArrayList<>(); //Productos de las filas de la tabla, en el mismo orden

    // Constructor
    public PanelInventario(Tienda tienda) {
        super(new BorderLayout());
        this.tienda = tienda;

        String[] columnas = {"Nombre", "Precio", "Categoria", "Vencimiento", "Cantidad", "Imagenes"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {return false;}
        };
        tabla = new JTable(modeloTabla);

        campoFiltro = new JTextField(20);
        campoFiltro.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {refrescarTabla();}
            public void removeUpdate(DocumentEvent e) {refrescarTabla();}
            public void changedUpdate(DocumentEvent e) {refrescarTabla();}
        });
        JPanel norte = new JPanel();
        norte.add(new JLabel("Buscar por nombre o categoria:"));
        norte.add(campoFiltro);

        JButton btnAgregar = new JButton("Agregar producto");
        JButton btnModificar = new JButton("Modificar seleccionado");
        JButton btnEliminar = new JButton("Eliminar seleccionado");
        JButton btnImagen = new JButton("Agregar imagen");
        btnAgregar.addActionListener(e -> agregarProducto());
        btnModificar.addActionListener(e -> modificarProducto());
        btnEliminar.addActionListener(e -> eliminarProducto());
        btnImagen.addActionListener(e -> agregarImagen());

        JPanel botones = new JPanel();
        botones.add(btnAgregar);
        botones.add(btnModificar);
        botones.add(btnEliminar);
        botones.add(btnImagen);

        estado = new JLabel(" ");
        JPanel sur = new JPanel(new BorderLayout());
        sur.add(botones, BorderLayout.CENTER);
        sur.add(estado, BorderLayout.SOUTH);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setPreferredSize(new Dimension(700, 350));
        add(norte, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(sur, BorderLayout.SOUTH);
        refrescarTabla();
    }

    //Vuelve a llenar la tabla con el inventario en orden alfabetico, aplicando el filtro de busqueda si hay uno
    public void refrescarTabla() {
        String filtro = campoFiltro.getText().strip().toLowerCase();
        modeloTabla.setRowCount(0);
        mostrados.clear();
        for (Producto p : tienda.obtenerProductos()) {
            if (!filtro.isEmpty() && !p.getNombre().toLowerCase().contains(filtro)
                    && !p.getCategoria().toLowerCase().contains(filtro)) {
                continue;
            }
            mostrados.add(p);
            modeloTabla.addRow(new Object[]{p.getNombre(), String.format("%.2f", p.getPrecio()), p.getCategoria(),
                    p.getFechaVencimiento() == null ? "N/A" : p.getFechaVencimiento(),
                    p.getCantidad(), p.getListaImagenes().size()});
        }
        estado.setText(mostrados.size() + " producto(s) mostrado(s).");
    }

    //Pide los datos de un producto y lo agrega al inventario, no permite nombres repetidos
    private void agregarProducto() {
        try {
            String nombre = pedir("Nombre del producto:", "");
            if (nombre == null) {return;}
            if (nombre.isBlank()) {aviso("El nombre no puede estar vacio."); return;}
            if (existe(nombre.strip())) {aviso("El producto ya esta en el inventario."); return;}
            String textoPrecio = pedir("Precio:", "");
            if (textoPrecio == null) {return;}
            String categoria = pedir("Categoria:", "");
            if (categoria == null) {return;}
            String vencimiento = pedir("Fecha de vencimiento (vacio o N/A si no aplica):", "");
            if (vencimiento == null) {return;}
            String textoCantidad = pedir("Cantidad:", "");
            if (textoCantidad == null) {return;}

            double precio = Double.parseDouble(textoPrecio.strip());
            int cantidad = Integer.parseInt(textoCantidad.strip());
            if (precio <= 0 || cantidad <= 0 || categoria.isBlank()) {
                aviso("La categoria no puede estar vacia y el precio y la cantidad deben ser mayores a cero.");
                return;
            }
            tienda.agregarProducto(new Producto(nombre.strip(), precio, categoria.strip(),
                    normalizarFecha(vencimiento), cantidad, new ArrayList<>()));
            estado.setText("Producto agregado: " + nombre.strip());
        } catch (NumberFormatException ex) {
            aviso("El precio y la cantidad deben ser numeros.");
        }
        refrescarTabla();
    }

    //Modifica el producto seleccionado, el nombre no se cambia porque es la clave del arbol
    private void modificarProducto() {
        Producto p = seleccionado();
        if (p == null) {return;}
        try {
            String textoPrecio = pedir("Nuevo precio:", String.valueOf(p.getPrecio()));
            if (textoPrecio == null) {return;}
            String categoria = pedir("Nueva categoria:", p.getCategoria());
            if (categoria == null) {return;}
            String vencimiento = pedir("Nueva fecha de vencimiento (vacio o N/A si no aplica):",
                    p.getFechaVencimiento() == null ? "" : p.getFechaVencimiento());
            if (vencimiento == null) {return;}
            String textoCantidad = pedir("Nueva cantidad:", String.valueOf(p.getCantidad()));
            if (textoCantidad == null) {return;}

            double precio = Double.parseDouble(textoPrecio.strip());
            int cantidad = Integer.parseInt(textoCantidad.strip());
            if (precio <= 0 || cantidad < 0 || categoria.isBlank()) {
                aviso("La categoria no puede estar vacia, el precio debe ser mayor a cero y la cantidad no puede ser negativa.");
                return;
            }
            tienda.modificarProducto(p.getNombre(), precio, categoria.strip(), normalizarFecha(vencimiento), cantidad);
            estado.setText("Producto modificado: " + p.getNombre());
        } catch (NumberFormatException ex) {
            aviso("El precio y la cantidad deben ser numeros.");
        }
        refrescarTabla();
    }

    //Elimina el producto seleccionado, previa confirmacion
    private void eliminarProducto() {
        Producto p = seleccionado();
        if (p == null) {return;}
        int opcion = JOptionPane.showConfirmDialog(this, "Eliminar \"" + p.getNombre() + "\" del inventario?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (opcion != JOptionPane.YES_OPTION) {return;}
        tienda.eliminarProducto(p.getNombre());
        estado.setText("Producto eliminado: " + p.getNombre());
        refrescarTabla();
    }

    //Agrega la ruta de una imagen al producto seleccionado
    private void agregarImagen() {
        Producto p = seleccionado();
        if (p == null) {return;}
        String ruta = pedir("Ruta de la imagen:", "");
        if (ruta == null || ruta.isBlank()) {return;}
        tienda.agregarImagenProducto(p.getNombre(), ruta.strip());
        estado.setText("Imagen agregada a " + p.getNombre());
        refrescarTabla();
    }

    //Devuelve el producto de la fila elegida, o null (con aviso) si no hay ninguna
    private Producto seleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0 || fila >= mostrados.size()) {
            aviso("Seleccione un producto de la tabla primero.");
            return null;
        }
        return mostrados.get(fila);
    }

    //Revisa si ya hay un producto con ese nombre sin depender de los mensajes de consola del arbol
    private boolean existe(String nombre) {
        for (Producto p : tienda.obtenerProductos()) {
            if (p.getNombre().equalsIgnoreCase(nombre)) {return true;}
        }
        return false;
    }

    //Vacio o N/A significa que el producto no tiene fecha de vencimiento
    private String normalizarFecha(String texto) {
        String t = texto.strip();
        return (t.isEmpty() || t.equalsIgnoreCase("N/A")) ? null : t;
    }

    private String pedir(String mensaje, String inicial) {
        return (String) JOptionPane.showInputDialog(this, mensaje, "Inventario", JOptionPane.QUESTION_MESSAGE, null, null, inicial);
    }

    private void aviso(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Dato invalido", JOptionPane.WARNING_MESSAGE);
    }
}