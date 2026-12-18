package cl.duoc.kiosko.controller;

import cl.duoc.kiosko.dao.PersistenciaException;
import cl.duoc.kiosko.model.Bebida;
import cl.duoc.kiosko.model.Golosina;
import cl.duoc.kiosko.model.Lacteo;
import cl.duoc.kiosko.model.Producto;
import cl.duoc.kiosko.model.Proveedor;
import cl.duoc.kiosko.repository.KioskoRepository;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.time.DateTimeException;
import java.time.LocalDate;

// Controlador del formulario para ingresar o actualizar un producto
public class ProductoFormController {

    @FXML private Label lblTitulo;
    @FXML private Label lblMensaje;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtMarca;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCosto;
    @FXML private TextField txtStock;
    @FXML private ComboBox<String> cbEstado;
    @FXML private TextField txtRutProveedor;
    @FXML private TextField txtNombreProveedor;
    @FXML private TextField txtTelefonoProveedor;
    @FXML private TextField txtVolumen;
    @FXML private ComboBox<String> cbEnvase;
    @FXML private TextField txtPeso;
    @FXML private ComboBox<String> cbCategoria;
    @FXML private ComboBox<String> cbSubtipo;
    @FXML private TextField txtVencimiento;

    private KioskoRepository repositorio;
    private Producto productoEditado;   // es null cuando el producto es nuevo
    private boolean guardado = false;

    @FXML
    private void initialize() {
        // opciones de los ComboBox
        cbTipo.getItems().addAll("Bebida", "Golosina", "Lacteo");
        cbEstado.getItems().addAll(Producto.ESTADOS);
        cbEnvase.getItems().addAll(Bebida.ENVASES);
        cbCategoria.getItems().addAll(Golosina.CATEGORIAS);
        cbSubtipo.getItems().addAll(Lacteo.SUBTIPOS);
        onTipoCambiado();
    }

    // lo llama el MainController para pasarle los datos al formulario
    public void cargar(KioskoRepository repositorio, Producto producto) {
        this.repositorio = repositorio;
        this.productoEditado = producto;

        if (producto == null) {
            // producto nuevo: parte en Pedido y con stock 0
            cbEstado.setValue(Producto.PEDIDO);
            cbEstado.setDisable(true);
            txtStock.setText("0");
            txtStock.setDisable(true);
        } else {
            mostrarDatos(producto);
        }
    }

    public boolean isGuardado() {
        return guardado;
    }

    // RF6: cuando se elige un tipo, solo se activan sus campos (onAction del ComboBox)
    @FXML
    private void onTipoCambiado() {
        String tipo = cbTipo.getValue();
        boolean esBebida = "Bebida".equals(tipo);
        boolean esGolosina = "Golosina".equals(tipo);
        boolean esLacteo = "Lacteo".equals(tipo);

        txtVolumen.setDisable(!esBebida);
        cbEnvase.setDisable(!esBebida);
        txtPeso.setDisable(!esGolosina);
        cbCategoria.setDisable(!esGolosina);
        cbSubtipo.setDisable(!esLacteo);
        txtVencimiento.setDisable(!esGolosina && !esLacteo);
    }

    @FXML
    private void onGuardar() {
        try {
            Producto producto = crearProducto();
            producto.revisarEstado();
            if (productoEditado == null) {
                repositorio.registrarProducto(producto);
            } else {
                repositorio.actualizarProducto(producto);
            }
            guardado = true;
            cerrar();
        } catch (NumberFormatException e) {
            lblMensaje.setText("Costo, stock, volumen y peso deben ser numeros enteros.");
        } catch (IllegalArgumentException e) {
            lblMensaje.setText(e.getMessage());
        } catch (PersistenciaException e) {
            lblMensaje.setText(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    // crea el objeto con lo que se escribio. Si un dato esta mal, el modelo lanza el error.
    private Producto crearProducto() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de producto.");
        }
        String codigo = txtCodigo.getText();
        String nombre = txtNombre.getText();
        String marca = txtMarca.getText();
        int costo = Integer.parseInt(txtCosto.getText().trim());
        int stock = Integer.parseInt(txtStock.getText().trim());
        String estado = cbEstado.getValue();
        Proveedor proveedor = new Proveedor(txtRutProveedor.getText(), txtNombreProveedor.getText(),
                txtTelefonoProveedor.getText());

        if (tipo.equals("Bebida")) {
            int volumen = Integer.parseInt(txtVolumen.getText().trim());
            return new Bebida(codigo, nombre, marca, costo, stock, estado, proveedor, volumen, cbEnvase.getValue());
        }

        // golosina y lacteo tienen fecha de vencimiento
        LocalDate fecha = leerFecha(txtVencimiento.getText());
        if (productoEditado == null && fecha != null && fecha.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de vencimiento no puede ser anterior a hoy.");
        }
        if (tipo.equals("Golosina")) {
            int peso = Integer.parseInt(txtPeso.getText().trim());
            return new Golosina(codigo, nombre, marca, costo, stock, estado, proveedor, peso,
                    cbCategoria.getValue(), fecha);
        }
        return new Lacteo(codigo, nombre, marca, costo, stock, estado, proveedor, cbSubtipo.getValue(), fecha);
    }

    // muestra los datos del producto que se va a editar
    private void mostrarDatos(Producto producto) {
        lblTitulo.setText("Actualizar producto");
        txtCodigo.setText(producto.getCodigo());
        txtCodigo.setDisable(true);   // el codigo no se puede cambiar
        cbTipo.setValue(producto.getTipo());
        cbTipo.setDisable(true);      // el tipo tampoco
        txtNombre.setText(producto.getNombre());
        txtMarca.setText(producto.getMarca());
        txtCosto.setText("" + producto.getCosto());
        txtStock.setText("" + producto.getStock());
        cbEstado.setValue(producto.getEstado());
        txtRutProveedor.setText(producto.getProveedor().getRut());
        txtNombreProveedor.setText(producto.getProveedor().getNombre());
        txtTelefonoProveedor.setText(producto.getProveedor().getTelefono());

        if (producto instanceof Bebida) {
            Bebida bebida = (Bebida) producto;
            txtVolumen.setText("" + bebida.getVolumen());
            cbEnvase.setValue(bebida.getEnvase());
        } else if (producto instanceof Golosina) {
            Golosina golosina = (Golosina) producto;
            txtPeso.setText("" + golosina.getPeso());
            cbCategoria.setValue(golosina.getCategoria());
            txtVencimiento.setText(fechaATexto(golosina.getFechaVencimiento()));
        } else if (producto instanceof Lacteo) {
            Lacteo lacteo = (Lacteo) producto;
            cbSubtipo.setValue(lacteo.getSubtipo());
            txtVencimiento.setText(fechaATexto(lacteo.getFechaVencimiento()));
        }
        onTipoCambiado();
    }

    // convierte el texto "31-12-2026" en una fecha (dia-mes-anio)
    private LocalDate leerFecha(String texto) {
        String[] partes = texto.trim().split("-");
        if (partes.length != 3) {
            throw new IllegalArgumentException("La fecha debe ser dd-mm-aaaa, ej: 31-12-2026.");
        }
        try {
            int dia = Integer.parseInt(partes[0]);
            int mes = Integer.parseInt(partes[1]);
            int anio = Integer.parseInt(partes[2]);
            return LocalDate.of(anio, mes, dia);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("La fecha debe tener solo numeros, ej: 31-12-2026.");
        } catch (DateTimeException e) {
            throw new IllegalArgumentException("Esa fecha no existe, revisa el dia y el mes.");
        }
    }

    // convierte una fecha en texto dia-mes-anio para mostrarla en el formulario
    private String fechaATexto(LocalDate fecha) {
        return fecha.getDayOfMonth() + "-" + fecha.getMonthValue() + "-" + fecha.getYear();
    }

    private void cerrar() {
        Stage ventana = (Stage) txtCodigo.getScene().getWindow();
        ventana.close();
    }
}
