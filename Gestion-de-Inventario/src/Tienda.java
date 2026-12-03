import java.util.HashMap;
import java.util.List;
import java.util.Map;

//Clase que almacena y conecta las estructuras codificadas para el correcto funcionamiento del flujo de la tienda
public class Tienda {
    //Atributos
    private ArbolProductos inventario;
    private ColaClientes cola;
    private Grafo grafo;
    private String ubicacion;
    //Constructor
    public Tienda(String ubicacion) {
        this.inventario = new ArbolProductos();
        this.grafo = new Grafo();
        grafo.agregarVertice(ubicacion);
        this.ubicacion = ubicacion;
        this.cola = new ColaClientes(grafo);
    }
    //Getters
    public Grafo getGrafo() {return grafo;}
    public String getUbicacion() {return ubicacion;}
    //Setter
    public void setUbicacion(String ubicacion) {
        grafo.agregarVertice(ubicacion);
        this.ubicacion = ubicacion;
    }

    //Operaciones
    public void agregarProducto(Producto producto) {
        inventario.insertar(producto);
    }
    public boolean agregarAlCarrito(Cliente cliente, String nombreProducto, int cantidad) {
        Producto producto = inventario.buscar(nombreProducto);
        if (producto == null ) {
            return false;
        }
        if (cantidad <= 0) {
            System.out.println("La cantidad debe ser mayor que cero.");
            return false;
        } else if (cantidad > producto.getCantidad()) {
            System.out.println("La cantidad seleccionada es mayor a la que se encuentra en el inventario.");
            return false;
        }
        Producto copia = new Producto(producto.getNombre(), producto.getPrecio(), producto.getCategoria(), producto.getFechaVencimiento(), cantidad, null);
        cliente.agregarAlCarrito(copia);
        producto.setCantidad(producto.getCantidad()-cantidad);

        return true;
    }
    public void registrarCliente(Cliente cliente) {
        cola.encolar(cliente);
    }
    
    public Cliente atenderSiguiente() {
        //Consultar el siguiente cliente sin retirarlo de la cola.
        Cliente siguiente = cola.verSiguiente();

        if (siguiente == null) {
            return null;
        }
        //Verificar que la ubicacion del cliente este conectada con la tienda.
        if (!grafo.estanConectados(siguiente.getUbicacion(), ubicacion)) {
            System.out.println("\nNo se puede atender al cliente.");
            System.out.println("La ubicacion del cliente esta desconectada de la tienda.");
            System.out.println("Cliente: " + siguiente.getNombreCliente());
            System.out.println("Ubicacion: " + siguiente.getUbicacion());
            return null;
        }
        //Crear los mapas para almacenar las distancias y los predecesores.
        Map<String, Integer> distancias = new HashMap<>();
        Map<String, String> predecesores = new HashMap<>();
        //Ejecutar Dijkstra desde la ubicacion del cliente.
        grafo.algoritmoDijkstra(
            siguiente.getUbicacion(),
            distancias,
            predecesores
        );
        //Reconstruir el camino mas corto hasta la tienda.
        List<String> camino = grafo.reconstruirCamino(
            siguiente.getUbicacion(),
            ubicacion,
            predecesores
        );
        //Obtener la distancia total.
        int distancia = distancias.get(ubicacion.strip().toUpperCase());

        //Verificar que exista un camino valido.
        if (camino.isEmpty() || distancia == Integer.MAX_VALUE) {
            System.out.println("\nNo existe una ruta valida hacia la tienda.");
            return null;
        }
        //Retirar al cliente de la cola solamente cuando puede ser atendido.
        Cliente clienteAtender = cola.atender();

        //Imprimir la factura con los datos de la ruta.
        imprimirFactura(clienteAtender, camino, distancia);

        return clienteAtender;
        }

    //Lista la cola de clientes a atender
    public void listarCola() {
        cola.listar();
    }
    //Lista el inventario de toda la tienda
    public void listarInventario() {inventario.enOrden();}
    //Dice si no hay productos
    public boolean inventarioVacio() {
        if (inventario.estaVacio()) {
            System.out.println("El inventario esta vacio.");
            return true;
        }
        return false;
    }
    //Dice si no hay clientes
    public boolean colaVacia() {
        if (cola.estaVacia()) {
            System.out.println("La cola esta vacia, no hay clientes por atender.");
            return true;
        }
        return false;
    }
    //Elimina un producto, verifica que no este vacio, si existe lo elimina
    public Producto eliminarProducto(String nombre) {
        if (inventario.estaVacio()) {
            System.out.println("El inventario esta vacio.");
            return null;
        }
        Producto productoEliminar = inventario.eliminar(nombre);
        return productoEliminar;
    }

    //Permite agregar una ubicacion al mapa/grafo
    public boolean agregarUbicacion(String nombre) {return grafo.agregarVertice(nombre);}

    //Permite agregar una ruta entre 2 vertices/ubicaciones
    public boolean agregarRuta(String origen, String destino, int distancia) {return grafo.agregarArista(origen, destino, distancia);}

    //Muestra el mapa de ubicaciones
    public void mostrarMapa() {grafo.mostrarGrafo();}

    //toString()
    @Override
    public String toString() {return "\nUbicacion de la tienda: " + ubicacion + "\nClientes en cola: " + cola.getTamano() + "\nMapa de ubicaciones: \n" + grafo.toString() + "\n";}

    private void imprimirFactura(
        Cliente cliente,
        List<String> camino,
        int distancia) {

    System.out.println("\n========== FACTURA DE LA COMPRA ==========");
    System.out.println("----------- DATOS DEL CLIENTE -----------");
    System.out.println("ID: " + cliente.getId());
    System.out.println("Nombre: " + cliente.getNombreCliente());
    System.out.println("Prioridad: " + cliente.getPrioridad() +
            " Tipo de Prioridad: " + cliente.getTipoPrioridad());

    cliente.getCarrito().imprimirReporte("DETALLE DE LA COMPRA");

    System.out.println("\n----------- DATOS DE ENTREGA -----------");
    System.out.println("Ubicacion del cliente: " + cliente.getUbicacion());
    System.out.println("Ubicacion de la tienda: " + ubicacion);
    System.out.println("Camino mas corto: " + String.join(" -> ", camino));
    System.out.println("Distancia total: " + distancia);
}

    //Permite agregar una imagen a un producto
    public boolean agregarImagenProducto(String nombre, String rutaImagen) {
        Producto producto = inventario.buscar(nombre);
        if (producto != null) {
            producto.agregarImagen(rutaImagen);
            return true;
        } else {
            return false;
        }
    }

    //Permite modificar los atributos de un producto existente, el nombre no se modifica porque es la clave que permite buscarlo
    public boolean modificarProducto(String nombre, double precio, String categoria, String fechaVencimiento, int cantidad) {
        Producto producto = inventario.buscar(nombre);
        if (producto == null) {
            return false;
        } else {
            producto.setPrecio(precio);
            producto.setCategoria(categoria);
            producto.setFechaVencimiento(fechaVencimiento);
            producto.setCantidad(cantidad);
            return true;
        }

    }
}
