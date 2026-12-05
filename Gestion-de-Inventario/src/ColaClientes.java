//Cola dinamica que se encarga del orden de atencion de los clientes, en base a su prioridad
public class ColaClientes {
    //Clase NodoCola
    private class NodoCola {
        //Atributos
        private Cliente cliente;
        private NodoCola siguiente;
        //Constructor
        public NodoCola(Cliente cliente) {
            this.cliente = cliente;
            this.siguiente = null;
        }
        //Getters
        public Cliente getCliente() {return cliente;}
        public NodoCola getSiguiente() {return siguiente;}
        //Setters
        public void setCliente(Cliente cliente) {this.cliente = cliente;}
        public void setSiguiente(NodoCola siguiente) {this.siguiente = siguiente;}
        //toString
        @Override
        public String toString() {return "\nCliente: " + cliente + "\n";}
    }

    //Atributos
    private NodoCola frente;
    private NodoCola fin;
    private int tamano;
    private Grafo grafo;

    //Constructor
    public ColaClientes(Grafo grafo) {
        if (grafo == null) {
            throw new IllegalArgumentException("El grafo no puede ser null.");
        }
        this.frente = null;
        this.fin = null;
        this.tamano = 0;
        this.grafo = grafo;
    }

    //Getters
    public int getTamano() {return  tamano;}
    //Operaciones
    public boolean estaVacia() {return frente == null;}
    //Consultar el siguiente cliente sin eliminarlo de la cola.
    public Cliente verSiguiente() {
        if (estaVacia()) {
            return null;
        }
        return frente.getCliente();
    }

    //Devuelve los clientes en el orden de atencion, sin modificar la cola (la interfaz grafica lo usa para la tabla)
    public java.util.List<Cliente> obtenerClientes() {
        java.util.List<Cliente> clientes = new java.util.ArrayList<>();
        NodoCola actual = frente;
        while (actual != null) {
            clientes.add(actual.getCliente());
            actual = actual.getSiguiente();
        }
        return clientes;
    }

    //Busca el primer cliente de la cola (respetando la prioridad) cuya ubicacion este conectada con el destino
    //No lo retira de la cola, retorna null si ninguno esta conectado
    public Cliente buscarAtendible(String destino) {
        NodoCola actual = frente;
        while (actual != null) {
            if (grafo.estanConectados(actual.getCliente().getUbicacion(), destino)) {
                return actual.getCliente();
            }
            actual = actual.getSiguiente();
        }
        return null;
    }

    //Retira de la cola a un cliente especifico (no necesariamente el del frente)
    //Retorna true si lo encontro y lo retiro
    public boolean retirar(Cliente cliente) {
        NodoCola anterior = null;
        NodoCola actual = frente;
        while (actual != null && actual.getCliente() != cliente) {
            anterior = actual;
            actual = actual.getSiguiente();
        }
        if (actual == null) {return false;}
        if (anterior == null) {frente = actual.getSiguiente();}
        else {anterior.setSiguiente(actual.getSiguiente());}
        if (actual == fin) {fin = anterior;}
        tamano--;
        return true;
    }

    //Se inserta ordenando por prioridad
    //En caso de empate (misma prioridad) el nuevo a insertar va al final de los de su mismo numero de prioridad
    //En el frente siempre queda el que hay que atender
    public void encolar(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente no puede ser null.");
        }
        //Agregar automaticamente la ubicacion del cliente al grafo.
        grafo.agregarVertice(cliente.getUbicacion());
        NodoCola nuevo = new NodoCola(cliente);

        //Insercion al inicio por prioridad
        if (estaVacia() || cliente.getPrioridad() > frente.getCliente().getPrioridad()) {
            nuevo.setSiguiente(frente);
            frente = nuevo;
            if (fin == null) {fin = nuevo;}
            tamano++;
            return;
        }
        //Insercion en el medio por prioridad
        NodoCola anterior = frente;
        NodoCola actual = frente.getSiguiente();
        while (actual != null && actual.getCliente().getPrioridad() >= cliente.getPrioridad()) {
            anterior = actual;
            actual = actual.getSiguiente();
        }
        //Insercion al final o en medio si no hay prioridad
        if (actual == null) {
            //Si no hay nadie con menor prioridad se coloca al final
            fin.setSiguiente(nuevo);
            fin = nuevo;
        } else {
            //Insercion en el medio
            nuevo.setSiguiente(actual);
            anterior.setSiguiente(nuevo);
        }
        tamano++;
    }
    public Cliente atender() {
        if (estaVacia()) {
            System.out.println("La cola esta vacia, no hay clientes por atender.");
            return null;
        }
        Cliente clienteAtender = frente.getCliente();
        frente = frente.getSiguiente();
        if (frente == null) {fin = frente;}
        tamano--;
        return clienteAtender;
    }
    public void listar() {
        if (estaVacia()) {
            System.out.println("La cola esta vacia, no hay clientes a listar.");
            return;
        }
        System.out.println("\n========== COLA DE CLIENTES ==========");
        System.out.printf("%-4s %6s %-20s %4s %-10s %9s%n",
                "N°", "ID", "Nombre", "Pri.", "Tipo", "Productos");
        System.out.println("-------------------------------------------------------------");
        int ciclo = 1;
        NodoCola actual = frente;
        while (actual != null) {
            Cliente cliente = actual.getCliente();
            System.out.printf("%-4d %6d %-20s %4d %-10s %9d%n",
                    ciclo, cliente.getId(), cliente.getNombreCliente(), cliente.getPrioridad(),
                    cliente.getTipoPrioridad(), cliente.getCarrito().getTamano());
            ciclo++;
            actual = actual.getSiguiente();
        }
    }
}