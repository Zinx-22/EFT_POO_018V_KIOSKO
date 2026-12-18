package cl.duoc.kiosko.controller;

import cl.duoc.kiosko.App;
import cl.duoc.kiosko.dao.PersistenciaException;
import cl.duoc.kiosko.model.Producto;
import cl.duoc.kiosko.repository.KioskoRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

// Controlador de la ventana principal
public class MainController {

    private KioskoRepository repositorio = new KioskoRepository();

    // lista con todos los productos de la base de datos
    private ObservableList<Producto> productos = FXCollections.observableArrayList();

    @FXML private Label lblTotal;
    @FXML private Label lblMensaje;
    @FXML private TextField txtBuscar;
    @FXML private TextField txtCantidad;

    @FXML private TableView<Producto> tabla;
    @FXML private TableColumn<Producto, String> colCodigo;
    @FXML private TableColumn<Producto, String> colNombre;
    @FXML private TableColumn<Producto, String> colTipo;
    @FXML private TableColumn<Producto, String> colProveedor;
    @FXML private TableColumn<Producto, String> colEstado;
    @FXML private TableColumn<Producto, Integer> colStock;
    @FXML private TableColumn<Producto, String> colPrecio;

    // se ejecuta solo al abrir la ventana
    @FXML
    private void initialize() {
        // cada columna muestra un getter del producto (ej: "codigo" llama a getCodigo())
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colProveedor.setCellValueFactory(new PropertyValueFactory<>("nombreProveedor"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precioTexto"));

        cargarTabla();
    }

    // lee los productos de la base de datos y los muestra en la tabla
    private void cargarTabla() {
        try {
            List<Producto> lista = repositorio.listarProductos();
            productos.clear();
            productos.addAll(lista);
            buscar();
        } catch (PersistenciaException e) {
            productos.clear();
            tabla.setItems(productos);
            lblMensaje.setText("Error al leer la base de datos: " + e.getMessage());
        }
    }

    // busqueda en tiempo real: se llama cada vez que se escribe una letra (onKeyReleased)
    @FXML
    private void buscar() {
        String texto = txtBuscar.getText().trim().toLowerCase();
        ObservableList<Producto> encontrados = FXCollections.observableArrayList();
        for (Producto p : productos) {
            boolean coincide = p.getCodigo().toLowerCase().contains(texto)
                    || p.getProveedor().getNombre().toLowerCase().contains(texto)
                    || p.getProveedor().getRut().toLowerCase().contains(texto);
            if (coincide) {
                encontrados.add(p);
            }
        }
        tabla.setItems(encontrados);
    }

    @FXML
    private void onIngresar() {
        abrirFormulario(null);
    }

    @FXML
    private void onActualizar() {
        Producto seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblMensaje.setText("Selecciona un producto de la tabla para actualizar.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onEliminar() {
        Producto seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblMensaje.setText("Selecciona un producto de la tabla para eliminar.");
            return;
        }
        // pide confirmacion antes de borrar
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Eliminar producto");
        alerta.setHeaderText(null);
        alerta.setContentText("¿Seguro que quieres eliminar " + seleccionado.getCodigo() + "?");
        ButtonType respuesta = alerta.showAndWait().orElse(ButtonType.CANCEL);
        if (respuesta != ButtonType.OK) {
            return;
        }
        try {
            repositorio.eliminarProducto(seleccionado.getCodigo());
            cargarTabla();
            lblMensaje.setText("Producto " + seleccionado.getCodigo() + " eliminado.");
        } catch (PersistenciaException e) {
            lblMensaje.setText(e.getMessage());
        }
    }

    @FXML
    private void onCobrar() {
        Producto seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblMensaje.setText("Selecciona el producto que vas a cobrar.");
            return;
        }
        try {
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());
            int total = repositorio.cobrar(seleccionado, cantidad);
            lblTotal.setText("$" + total);
            txtCantidad.clear();
            cargarTabla();
            lblMensaje.setText("Venta de " + cantidad + " x " + seleccionado.getNombre() + " por $" + total + ".");
        } catch (NumberFormatException e) {
            lblMensaje.setText("La cantidad debe ser un numero entero.");
        } catch (IllegalArgumentException e) {
            lblMensaje.setText(e.getMessage());
        } catch (PersistenciaException e) {
            lblMensaje.setText(e.getMessage());
            cargarTabla();
        }
    }

    // abre la ventana del formulario. Si producto es null, es un producto nuevo.
    private void abrirFormulario(Producto producto) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/producto-form.fxml"));
            Parent raiz = loader.load();

            // le pasamos los datos al controlador del formulario
            ProductoFormController controlador = loader.getController();
            controlador.cargar(repositorio, producto);

            Scene escena = new Scene(raiz);
            escena.getStylesheets().add(App.class.getResource("view/estilos.css").toExternalForm());
            Stage ventana = new Stage();
            if (producto == null) {
                ventana.setTitle("Ingresar producto");
            } else {
                ventana.setTitle("Actualizar producto");
            }
            ventana.setScene(escena);
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.showAndWait();

            // cuando se cierra el formulario, si se guardo algo se recarga la tabla
            if (controlador.isGuardado()) {
                cargarTabla();
                lblMensaje.setText("Cambios guardados.");
            }
        } catch (IOException e) {
            lblMensaje.setText("No se pudo abrir el formulario.");
        }
    }
}
