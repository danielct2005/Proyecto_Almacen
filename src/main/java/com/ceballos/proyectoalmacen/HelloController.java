package com.ceballos.proyectoalmacen;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class HelloController {

    @FXML
    private TextField txtCodigoBarras;

    @FXML
    private Label lblTotal;

    @FXML
    private Button btnPagar;

    @FXML
    private TableView<Producto> tablaProductos;

    @FXML
    private TableColumn<Producto, String> colNombre;

    @FXML
    private TableColumn<Producto, Integer> colPrecio;

    // 1. Declaramos las dos columnas nuevas que hiciste en Scene Builder
    @FXML
    private TableColumn<Producto, Integer> colCantidad;

    @FXML
    private TableColumn<Producto, Integer> colSubtotal;

    // --- ELEMENTOS DE LA PESTAÑA INVENTARIO ---
    @FXML
    private TextField txtNuevoCodigo;

    @FXML
    private TextField txtNuevoNombre;

    @FXML
    private TextField txtNuevoPrecio;

    @FXML
    public void initialize() {
        ConexionDB.inicializarBaseDeDatos();

        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));

        // 2. Conectamos las columnas nuevas con la clase Producto
        colCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
    }

    @FXML
    void procesarPago(ActionEvent event) {
        String input = txtCodigoBarras.getText().trim();

        if (input.isEmpty()) {
            return;
        }

        int cantidadAAgregar = 1; // Por defecto siempre es 1
        String codigoBuscar = input;

        // 1. ¡La magia del multiplicador! (Ejemplo: "5*456")
        if (input.contains("*")) {
            // Separamos el texto usando el asterisco
            // (En Java usamos "\\*" porque el asterisco solo es un carácter reservado)
            String[] partes = input.split("\\*");
            try {
                cantidadAAgregar = Integer.parseInt(partes[0]); // El número antes del *
                codigoBuscar = partes[1]; // El código después del *
            } catch (Exception e) {
                System.out.println("Error: Formato inválido. Usa Cantidad*Codigo (ej: 5*456)");
                txtCodigoBarras.clear();
                return; // Cortamos la ejecución aquí si escribieron mal
            }
        }

        // 2. Buscamos el producto usando el código limpio
        Producto productoEncontrado = ConexionDB.buscarProductoPorCodigo(codigoBuscar);

        if (productoEncontrado != null) {
            boolean existe = false;

            // 3. Revisamos la tabla
            for (Producto p : tablaProductos.getItems()) {
                if (p.getNombre().equals(productoEncontrado.getNombre())) {
                    // Si ya existe, le sumamos la cantidad que pedimos (1 o la que pusimos antes del *)
                    p.setCantidad(p.getCantidad() + cantidadAAgregar);
                    existe = true;
                    break;
                }
            }

            if (!existe) {
                // Si es nuevo, le seteamos la cantidad antes de agregarlo
                productoEncontrado.setCantidad(cantidadAAgregar);
                tablaProductos.getItems().add(productoEncontrado);
            }

            // 4. Actualizamos tabla y total
            tablaProductos.refresh();

            int total = 0;
            for (Producto p : tablaProductos.getItems()) {
                total += p.getSubtotal();
            }

            lblTotal.setText("$ " + total);
        } else {
            System.out.println("El producto con código " + codigoBuscar + " no existe.");
        }

        txtCodigoBarras.clear();
    }
    @FXML
    void finalizarVenta(ActionEvent event) {
        // 1. Si el cajero aprieta el botón por error y la tabla está vacía, no hacemos nada
        if (tablaProductos.getItems().isEmpty()) {
            System.out.println("La caja está vacía. Escanea productos primero.");
            return;
        }

        // 2. Simulamos la impresión de la boleta térmica en la consola
        System.out.println("========== BOLETA DE VENTA ==========");
        int totalBoleta = 0;

        for (Producto p : tablaProductos.getItems()) {
            System.out.println(p.getCantidad() + "x " + p.getNombre() + " .... $" + p.getSubtotal());
            totalBoleta += p.getSubtotal();
        }

        System.out.println("-------------------------------------");
        System.out.println("TOTAL PAGADO: $" + totalBoleta);
        System.out.println("=====================================\n"); // El \n deja un espacio en blanco al final

        // 3. ¡Magia! Limpiamos todo para el siguiente cliente
        tablaProductos.getItems().clear(); // Borra las filas de la tabla
        lblTotal.setText("$ 0");           // Reinicia el texto gigante
        txtCodigoBarras.clear();           // Limpia el buscador
        txtCodigoBarras.requestFocus();    // Devuelve el cursor al buscador automáticamente
    }
    @FXML
    void guardarNuevoProducto(ActionEvent event) {
        // 1. Obtenemos el texto que escribiste en los tres campos
        String codigo = txtNuevoCodigo.getText().trim();
        String nombre = txtNuevoNombre.getText().trim();
        String precioTexto = txtNuevoPrecio.getText().trim();

        // 2. Validamos que no hayas dejado nada en blanco
        if (codigo.isEmpty() || nombre.isEmpty() || precioTexto.isEmpty()) {
            System.out.println("Por favor, llena todos los campos.");
            return;
        }

        try {
            // Convertimos el texto del precio a un número entero
            int precio = Integer.parseInt(precioTexto);

            // 3. Mandamos los datos a la base de datos
            boolean exito = ConexionDB.agregarProducto(codigo, nombre, precio);

            if (exito) {
                System.out.println("¡Producto '" + nombre + "' guardado con éxito!");

                // Limpiamos los campos para poder ingresar otro producto
                txtNuevoCodigo.clear();
                txtNuevoNombre.clear();
                txtNuevoPrecio.clear();
            } else {
                System.out.println("No se pudo guardar. Quizás el código ya existe.");
            }

        } catch (NumberFormatException e) {
            // Si en el precio escribieron letras en vez de números, el programa no colapsa, solo avisa
            System.out.println("Error: El precio debe ser un número válido.");
        }
    }
}