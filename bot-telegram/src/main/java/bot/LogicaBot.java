package bot;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Locale;

public class LogicaBot {

    private final ClienteApi api = new ClienteApi();

    public String responder(String mensaje) {
        String[] partes = mensaje.trim().split("\\s+");
        String comando = partes[0].toLowerCase(Locale.ROOT);

        try {
            switch (comando) {
                case "/start":
                case "ayuda":
                    return "¡Bienvenido a la tienda!\n"
                            + "Comandos disponibles:\n"
                            + "listar\n"
                            + "buscar ID\n"
                            + "categorias\n"
                            + "agregar nombre | precio | stock | idCategoría";

                case "listar":
                    return listarProductos();

                case "buscar":
                    if (partes.length < 2) {
                        return "Indica el ID. Ejemplo: buscar 1";
                    }
                    return buscarProducto(partes[1]);

                case "categorias":
                    return listarCategorias();

                case "agregar":
                    return agregarProducto(mensaje);

                default:
                    return "No reconozco ese comando. Escribe ayuda.";
            }
        } catch (IOException e) {
            return "No pude comunicarme con la API. Inténtalo de nuevo en un momento.";
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "La solicitud se interrumpió. Inténtalo de nuevo.";
        } catch (NumberFormatException e) {
            return "El ID debe ser un número. Ejemplo: buscar 1";
        }
    }

    private String listarProductos() throws IOException, InterruptedException {
        String json = api.get("/products");
        JSONArray productos = new JSONArray(json);

        if (productos.isEmpty()) {
            return "No hay productos registrados.";
        }

        StringBuilder respuesta = new StringBuilder("Productos:\n");
        for (int i = 0; i < productos.length(); i++) {
            JSONObject p = productos.getJSONObject(i);
            respuesta.append("\nID ").append(p.getLong("id"))
                    .append(" — ").append(p.getString("name"))
                    .append("\nPrecio: ").append(precio(p, "price"));

            if (p.has("finalPrice")) {
                respuesta.append(" | Con descuento: ")
                        .append(precio(p, "finalPrice"));
            }
            respuesta.append("\n");
        }
        return respuesta.toString();
    }

    private String buscarProducto(String idTexto)
            throws IOException, InterruptedException {
        long id = Long.parseLong(idTexto);
        String json = api.get("/products/" + id);

        if (json == null) {
            return "No encontré un producto con el ID " + id + ".";
        }

        JSONObject p = new JSONObject(json);
        StringBuilder respuesta = new StringBuilder()
                .append("Producto: ").append(p.getString("name"))
                .append("\nID: ").append(p.getLong("id"))
                .append("\nPrecio: ").append(precio(p, "price"))
                .append("\nStock: ").append(p.getInt("stock"))
                .append("\nCategoría: ").append(p.getString("categoryName"));

        if (p.has("finalPrice")) {
            respuesta.append("\nPrecio con descuento: ")
                    .append(precio(p, "finalPrice"));
        }
        return respuesta.toString();
    }

    private String listarCategorias() throws IOException, InterruptedException {
        String json = api.get("/categories");
        JSONArray categorias = new JSONArray(json);

        if (categorias.isEmpty()) {
            return "No hay categorías registradas.";
        }

        StringBuilder respuesta = new StringBuilder("Categorías:\n");
        for (int i = 0; i < categorias.length(); i++) {
            JSONObject categoria = categorias.getJSONObject(i);
            respuesta.append("\nID ")
                    .append(categoria.getLong("id"))
                    .append(" — ")
                    .append(categoria.getString("name"));
        }
        return respuesta.toString();
    }

    private String precio(JSONObject producto, String campo) {
        return String.format(Locale.US, "$%.2f", producto.getDouble(campo));
    }
    private String agregarProducto(String mensaje)
            throws IOException, InterruptedException {

        int espacio = mensaje.trim().indexOf(' ');
        if (espacio < 0) {
            return "Formato: agregar nombre | precio | stock | idCategoría";
        }

        String[] datos = mensaje.trim()
                .substring(espacio + 1)
                .split("\\|", -1);

        if (datos.length != 4) {
            return "Formato: agregar nombre | precio | stock | idCategoría";
        }

        String nombre = datos[0].trim();
        if (nombre.isEmpty()) {
            return "El nombre del producto no puede estar vacío.";
        }

        double precio = Double.parseDouble(datos[1].trim());
        int stock = Integer.parseInt(datos[2].trim());
        long categoryId = Long.parseLong(datos[3].trim());

        if (precio <= 0 || stock < 0 || categoryId <= 0) {
            return "Precio y categoría deben ser mayores que 0; el stock no puede ser negativo.";
        }

        JSONObject producto = new JSONObject()
                .put("name", nombre)
                .put("price", precio)
                .put("stock", stock)
                .put("categoryId", categoryId);

        int estado = api.post("/products", producto.toString());

        if (estado == 201) {
            return "Producto agregado correctamente: " + nombre;
        } else if (estado == 400) {
            return "La API rechazó los datos. Revisa el nombre, precio, stock y categoría.";
        } else if (estado == 401) {
            return "No se autorizó la solicitud. Revisa credenciales.txt y las variables API_USER/API_PASSWORD en Render.";
        } else if (estado == 404) {
            return "No existe la categoría indicada.";
        }

        return "La API respondió con el estado " + estado + ".";
    }
}