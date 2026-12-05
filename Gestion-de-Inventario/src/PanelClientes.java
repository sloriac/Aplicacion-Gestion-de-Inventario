import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

//Pestaña de la interfaz grafica para manejar clientes: ver la cola, registrar clientes y atender al siguiente
public class PanelClientes extends JPanel {

    // Atributos
    private Tienda tienda;
    private Runnable alCambiar; //Se ejecuta cuando cambia el mapa o la cola, para que la ventana se actualice
    private DefaultTableModel modeloTabla;
    private JTextArea salida;

    // Constructor
    public PanelClientes(Tienda tienda, Runnable alCambiar) {
        super(new BorderLayout());
        this.tienda = tienda;
        this.alCambiar = alCambiar;

        String[] columnas = {"N°", "ID", "Nombre", "Prioridad", "Ubicacion", "Productos", "Estado"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {return false;}
        };
        JTable tabla = new JTable(modeloTabla);
        JScrollPane scrollTabla = new JScrollPane(tabla);
        scrollTabla.setPreferredSize(new Dimension(700, 200));

        salida = new JTextArea(12, 60);
        salida.setEditable(false);
        salida.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        JButton btnProducto = new JButton("Agregar producto");
        JButton btnCliente = new JButton("Registrar cliente");
        JButton btnAtender = new JButton("Atender siguiente");
        btnProducto.addActionListener(e -> agregarProducto());
        btnCliente.addActionListener(e -> registrarCliente());
        btnAtender.addActionListener(e -> atenderSiguiente());

        JPanel botones = new JPanel();
        botones.add(btnProducto);
        botones.add(btnCliente);
        botones.add(btnAtender);

        add(scrollTabla, BorderLayout.NORTH);
        add(new JScrollPane(salida), BorderLayout.CENTER);
        add(botones, BorderLayout.SOUTH);
        refrescarTabla();
    }

    //Vuelve a llenar la tabla con la cola actual, marca a los clientes que estan desconectados de la tienda
    public void refrescarTabla() {
        modeloTabla.setRowCount(0);
        int numero = 1;
        for (Cliente c : tienda.obtenerClientesEnCola()) {
            boolean conectado = tienda.getGrafo().estanConectados(c.getUbicacion(), tienda.getUbicacion());
            modeloTabla.addRow(new Object[]{numero++, c.getId(), c.getNombreCliente(),
                    c.getPrioridad() + " (" + c.getTipoPrioridad() + ")", c.getUbicacion(),
                    c.getCarrito().getTamano(), conectado ? "Conectado" : "DESCONECTADO"});
        }
    }

    //Pide los datos de un producto y lo agrega al inventario
    private void agregarProducto() {
        try {
            String nombre = pedir("Nombre del producto:");
            if (nombre == null) {return;}
            String textoPrecio = pedir("Precio:");
            if (textoPrecio == null) {return;}
            String categoria = pedir("Categoria:");
            if (categoria == null) {return;}
            String textoCantidad = pedir("Cantidad:");
            if (textoCantidad == null) {return;}

            double precio = Double.parseDouble(textoPrecio);
            int cantidad = Integer.parseInt(textoCantidad);
            if (nombre.isBlank() || precio <= 0 || cantidad <= 0) {
                aviso("El nombre no puede estar vacio y el precio y la cantidad deben ser mayores a cero.");
                return;
            }
            tienda.agregarProducto(new Producto(nombre.strip(), precio, categoria.strip(), null, cantidad, new ArrayList<>()));
            salida.setText("Producto agregado: " + nombre.strip());
        } catch (NumberFormatException ex) {
            aviso("El precio y la cantidad deben ser numeros.");
        }
    }

    //Pide los datos del cliente y su carrito, y lo mete a la cola. Su ubicacion se agrega al mapa automaticamente
    private void registrarCliente() {
        if (tienda.inventarioVacio()) {
            aviso("No hay productos en el inventario. Agregue uno primero.");
            return;
        }
        try {
            String textoId = pedir("ID del cliente:");
            if (textoId == null) {return;}
            String nombre = pedir("Nombre del cliente:");
            if (nombre == null) {return;}
            String textoPrioridad = pedir("Prioridad (1 Basico, 2 Afiliado, 3 Premium):");
            if (textoPrioridad == null) {return;}
            String ubicacion = pedir("Ubicacion del cliente (puede ser una existente o una nueva):");
            if (ubicacion == null) {return;}

            Cliente cliente = new Cliente(Integer.parseInt(textoId), nombre.strip(),
                    Integer.parseInt(textoPrioridad), ubicacion);

            //Llenar el carrito, se repite hasta que el usuario cancele o deje el nombre vacio
            while (true) {
                String producto = pedir("Producto para el carrito (vacio o Cancelar para terminar):");
                if (producto == null || producto.isBlank()) {break;}
                String textoCantidad = pedir("Cantidad de " + producto.strip() + ":");
                if (textoCantidad == null) {break;}
                boolean agregado = capturarSalida(() ->
                {
                    try {
                        if (!tienda.agregarAlCarrito(cliente, producto.strip(), Integer.parseInt(textoCantidad))) {
                            System.out.println("No se pudo agregar, revise el nombre y la cantidad disponible.");
                        }
                    } catch (NumberFormatException ex) {
                        System.out.println("La cantidad debe ser un numero entero.");
                    }
                }).isEmpty();
                if (!agregado) {aviso("No se pudo agregar el producto: revise el nombre y la cantidad disponible.");}
            }

            if (cliente.getCarrito().estaVacia()) {
                salida.setText("El cliente no se registro, ya que no compro nada.");
            } else {
                tienda.registrarCliente(cliente);
                salida.setText("Cliente registrado con exito: " + cliente.getNombreCliente());
            }
        } catch (NumberFormatException ex) {
            aviso("El ID y la prioridad deben ser numeros enteros.");
        } catch (IllegalArgumentException ex) {
            aviso(ex.getMessage());
        }
        refrescarTabla();
        alCambiar.run();
    }

    //Atiende al siguiente cliente conectado. La factura y los avisos que la Tienda imprime se muestran en el cuadro de texto
    private void atenderSiguiente() {
        if (tienda.obtenerClientesEnCola().isEmpty()) {
            salida.setText("La cola esta vacia, no hay clientes por atender.");
            return;
        }
        String texto = capturarSalida(() -> tienda.atenderSiguiente());
        salida.setText(texto);
        salida.setCaretPosition(0);
        refrescarTabla();
        alCambiar.run();
    }

    //Ejecuta una accion que imprime por consola y devuelve lo que imprimio, asi se reutiliza la logica de Tienda sin duplicarla
    private String capturarSalida(Runnable accion) {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
        try {
            accion.run();
        } finally {
            System.setOut(original);
        }
        return buffer.toString(StandardCharsets.UTF_8).strip();
    }

    //Muestra un cuadro para pedir un texto, devuelve null si se cancela
    private String pedir(String mensaje) {
        return JOptionPane.showInputDialog(this, mensaje);
    }

    private void aviso(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Dato invalido", JOptionPane.WARNING_MESSAGE);
    }
}