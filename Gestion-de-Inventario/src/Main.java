import java.util.ArrayList;
import java.util.Scanner;

//Rutina main que contiene el menu y permite la ejecucion del programa

public class Main {

    static Scanner scanner = new Scanner(System.in);
    static Tienda tienda = new Tienda("San Jose");

    public static void main(String[] args) {
        cargarMapaInicial(); //Carga las ubicaciones y rutas con las que arranca el programa
        menu(); //Punto de entrada del programa, llamada al menu que permite acceder al resto de opciones
    }

    //Metodo que hace que el programa no se caiga si se digitan letras en vez de numeros
    public static int leerEntero(String mensaje, int min, int max) {
        while (true) {
            System.out.print(mensaje);
            String entrada = scanner.nextLine().trim();
            int numeroI;
            try {
                numeroI = Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                System.out.println("Debe ingresar un numero entero.");
                continue;
            }
            if (numeroI < min || numeroI > max) {
                System.out.println("El entero debe estar entre " + min + " y " + max + "\n");
            } else {
                return numeroI;
            }
        }
    }

    //Lee numeros doubles y no se cae si se ingresan letras
    public static double leerDouble(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = scanner.nextLine().trim();
            double numeroD;
            try {
                numeroD = Double.parseDouble(entrada);
            } catch (NumberFormatException e) {
                System.out.println("Debe ingresar un numero.");
                continue;
            }
            if (numeroD <= 0) {
                System.out.println("El numero debe ser mayor a cero. \n");
            } else {
                return numeroD;
            }
        }
    }

    //Lee un texto y lo vuelve a pedir mientras venga vacio
    public static String leerTexto(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = scanner.nextLine().strip();
            if (!entrada.isEmpty()) {
                return entrada;
            }
            System.out.println("Este dato no puede quedar vacio.");
        }
    }

    //Carga el mapa basico, las distancias estan en kilometros
    public static void cargarMapaInicial() {
        String central = tienda.getUbicacion();
        tienda.agregarRuta(central, "Heredia", 10);
        tienda.agregarRuta(central, "Alajuela", 20);
        tienda.agregarRuta("Heredia", "Alajuela", 8);
        tienda.agregarRuta(central, "Curridabat", 6);
        tienda.agregarRuta("Curridabat", "Cartago", 14);
        tienda.agregarRuta(central, "Cartago", 22);
        tienda.agregarRuta("Cartago", "Paraiso", 8);
        tienda.agregarRuta(central, "Escazu", 7);
        tienda.agregarRuta("Escazu", "Alajuela", 18);
    }

    // MENÚ PRINCIPAL
    public static void menu() {

        int opcion;

        do {
            System.out.println();
            System.out.println("");
            System.out.println("   **** SISTEMA DE GESTIÓN DE INVENTARIO **** ");
            System.out.println("");
            System.out.println("   ----- INVENTARIO -----");
            System.out.println("1. Agregar producto al inventario");
            System.out.println("2. Modificar producto");
            System.out.println("3. Agregar imagen a producto");
            System.out.println("4. Eliminar producto");
            System.out.println("5. Ver inventario");
            System.out.println("   ----- CLIENTES -----");
            System.out.println("6. Registrar cliente");
            System.out.println("7. Atender al siguiente cliente");
            System.out.println("8. Ver cola de clientes");
            System.out.println("   ----- MAPA DE ENTREGAS -----");
            System.out.println("9. Agregar ubicacion");
            System.out.println("10. Agregar ruta entre ubicaciones");
            System.out.println("11. Ver mapa");
            System.out.println("");
            System.out.println("12. Salir del programa");
            System.out.println("");

            opcion = leerEntero("Seleccione una opcion: ", 1, 12);

            switch (opcion) {

                case 1:
                    insertarProducto();
                    break;

                case 2:
                    modificarProducto();
                    break;

                case 3:
                    agregarImagen();
                    break;

                case 4:
                    eliminarProducto();
                    break;

                case 5:
                    tienda.listarInventario();
                    break;

                case 6:
                    registrarCliente();
                    break;

                case 7:
                    atenderCliente();
                    break;

                case 8:
                    tienda.listarCola();
                    break;

                case 9:
                    insertarUbicacion();
                    break;

                case 10:
                    insertarRuta();
                    break;

                case 11:
                    verMapa();
                    break;

                case 12:
                    System.out.println();
                    System.out.println("Programa finalizado.");
                    break;

                default:
                    System.out.println();
                    System.out.println("Opción inválida. Intente nuevamente.");
            }

        } while (opcion != 12);

        scanner.close();
    }

    // AGREGAR UBICACION
    public static void insertarUbicacion() {

        System.out.println();
        System.out.println("**** AGREGAR UBICACION ****");

        String nombre = leerTexto("Nombre de la ubicacion: ");

        if (tienda.agregarUbicacion(nombre)) {
            System.out.println("Ubicacion agregada. Use la opcion 10 para conectarla con una ruta.");
        } else {
            System.out.println("Esa ubicacion ya existe en el mapa.");
        }
    }

    // AGREGAR RUTA
    public static void insertarRuta() {

        System.out.println();
        System.out.println("**** AGREGAR RUTA ****");
        verMapa();
        System.out.println("Si escribe una ubicacion nueva, se agrega al mapa automaticamente.");

        String origen = leerTexto("Ubicacion de origen: ");
        String destino = leerTexto("Ubicacion de destino: ");

        //Los nombres no distinguen mayusculas, igual que en el grafo
        if (origen.equalsIgnoreCase(destino)) {
            System.out.println("El origen y el destino no pueden ser iguales.");
            return;
        }

        int distancia = leerEntero("Distancia en km: ", 1, 10000);

        if (tienda.agregarRuta(origen, destino, distancia)) {
            System.out.println("Ruta agregada correctamente.");
        } else {
            System.out.println("Ya existe una ruta entre esas ubicaciones.");
        }
    }

    // VER MAPA
    public static void verMapa() {
        System.out.println();
        System.out.println("**** MAPA DE ENTREGAS (distancias en km) ****");
        System.out.println("Ubicacion de la tienda: " + tienda.getUbicacion());
        tienda.mostrarMapa();
    }

    // INSERTAR PRODUCTO
    public static void insertarProducto() {

        System.out.println();
        System.out.println("**** REGISTRO DE PRODUCTO ****");

        System.out.print("Nombre: ");
        String nombre = scanner.nextLine();

        double precio = leerDouble("Precio: ");

        System.out.print("Categoría: ");
        String categoria = scanner.nextLine();

        System.out.print("Fecha de vencimiento (escriba N/A si no aplica): ");
        String fechaVencimiento = scanner.nextLine();

        if (fechaVencimiento.equalsIgnoreCase("N/A")) {
            fechaVencimiento = null;
        }

        //Maximo generico
        int cantidad = leerEntero("Cantidad: ", 1, 10000);

        ArrayList<String> listaImagenes = new ArrayList<>();

        System.out.print("¿Desea agregar una imagen? (s/n): ");
        String respuesta = scanner.nextLine();

        if (respuesta.equalsIgnoreCase("s")) {
            System.out.print("Ruta de la imagen: ");
            String rutaImagen = scanner.nextLine();
            listaImagenes.add(rutaImagen);
        }

        Producto producto = new Producto(
                nombre,
                precio,
                categoria,
                fechaVencimiento,
                cantidad,
                listaImagenes
        );

        tienda.agregarProducto(producto);
    }

    //Metodo que permite registrar un cliente
    public static void registrarCliente() {
        if (tienda.inventarioVacio()) {
            return;
        }
        //Pedir datos del cliente
        int idCliente = leerEntero("Ingrese el ID del cliente: ", 1, 100000); //Rango generico
        System.out.print("Ingrese el nombre del cliente: ");
        String nombreCliente = scanner.nextLine();
        int prioridadCliente = leerEntero("Digite la prioridad del cliente (1 Basico, 2 Afiliado, 3 Premium): ", 1, 3);
        verMapa(); //Muestra las ubicaciones existentes para que se escriban igual
        String ubicacionCliente = leerTexto("Ingrese la ubicacion del cliente: ");

        //Crear el cliente con los datos pedidos
        Cliente cliente = new Cliente(
                idCliente,
                nombreCliente,
                prioridadCliente,
                ubicacionCliente
        );

        //Llenar el carrito del cliente
        String respuesta;
        do { //Muestra el inventario por primera vez para el cliente vea que y cuanto queda
            tienda.listarInventario();
            System.out.print("Digite el nombre del producto a agregar al carrito: ");
            String nombreProducto = scanner.nextLine();
            int cantidadProducto = leerEntero("Digite la cantidad que desea agregar al carrito: ", 1, 10000);
            //Agregar al carrito
            if (tienda.agregarAlCarrito(cliente, nombreProducto, cantidadProducto)) {
                System.out.println("Producto agregado al carrito.");
            }
            //Consultar si desea agregar otro producto
            System.out.print("Desea agregar otro producto? (s/n): ");
            respuesta = scanner.nextLine().strip();
        } while (respuesta.equalsIgnoreCase("s"));
        if (cliente.getCarrito().estaVacia()) {
            System.out.println("El cliente no se registro, ya que no compro nada.");
        } else {
            tienda.registrarCliente(cliente);
            System.out.println("Cliente registrado con exito");
        }
    }

    //Atender al cliente con factura y ver la cola
    public static void atenderCliente() {
        if (tienda.colaVacia()) {return;}
        else {tienda.atenderSiguiente();}
    }

    // MODIFICAR PRODUCTO
    public static void modificarProducto() {

        System.out.println();
        System.out.println("**** MODIFICAR PRODUCTO ****");
        if (tienda.inventarioVacio()) {return;}

        System.out.print("Nombre del producto que desea modificar: ");
        String nombreActual = scanner.nextLine();

        double nuevoPrecio = leerDouble("Nuevo precio: ");

        System.out.print("Nueva categoría: ");
        String nuevaCategoria = scanner.nextLine();

        System.out.print("Nueva fecha de vencimiento (N/A si no aplica): ");
        String nuevaFechaVencimiento = scanner.nextLine();

        if (nuevaFechaVencimiento.equalsIgnoreCase("N/A")) {
            nuevaFechaVencimiento = null;
        }

        int nuevaCantidad = leerEntero("Nueva cantidad: ", 0, 100000);

        boolean modificado = tienda.modificarProducto(
                nombreActual,
                nuevoPrecio,
                nuevaCategoria,
                nuevaFechaVencimiento,
                nuevaCantidad
        );

        if (modificado) {
            System.out.println();
            System.out.println("Producto modificado correctamente.");
        }
    }

    // AGREGAR IMAGEN
    public static void agregarImagen() {

        System.out.println();
        System.out.println("**** AGREGAR IMAGEN ****");
        if (tienda.inventarioVacio()) {
            return;
        }

        System.out.print("Nombre del producto: ");
        String nombre = scanner.nextLine();

        System.out.print("Ruta de la imagen: ");
        String rutaImagen = scanner.nextLine();

        boolean agregada = tienda.agregarImagenProducto(
                nombre,
                rutaImagen
        );

        if (agregada) {
            System.out.println();
            System.out.println("Imagen agregada correctamente.");
        }
    }

    // ELIMINAR PRODUCTO
    public static void eliminarProducto() {

        System.out.println();
        System.out.println("**** ELIMINAR PRODUCTO ****");
        if (tienda.inventarioVacio()) {return;}

        System.out.print("Nombre del producto que desea eliminar: ");
        String nombre = scanner.nextLine();

        Producto eliminado = tienda.eliminarProducto(nombre);

        if (eliminado != null) {
            System.out.println();
            System.out.println("Producto eliminado correctamente.");
            System.out.println("Producto eliminado: " + eliminado.getNombre());
        }
    }
}