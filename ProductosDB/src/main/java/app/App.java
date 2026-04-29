package app;

import config.MongoClientProvider;
import exception.DaoException;
import repository.IProductoDAO;
import repository.ProductoDAO;
import model.Producto;
import model.Proveedor;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class App {
    public static void main(String[] args) {
        System.out.println(" Iniciando Pruebas Manuales (MongoDB CRUD) ");
        
        try {
            MongoClientProvider.INSTANCE.init();
            System.out.println("Conexión a MongoDB inicializada con éxito.");

            IProductoDAO productoDAO = new ProductoDAO();
            
            System.out.println("Limpiando colección...");
            productoDAO.deleteAll();

            System.out.println(" CREAR Producto");
            Proveedor proveedor = new Proveedor("Tech Supply S.A.", "contacto@techsupply.com", "Argentina");
            Producto nuevoProducto = new Producto();
            nuevoProducto.setNombre("Laptop Gamer RTX");
            nuevoProducto.setPrecio(1500.50);
            nuevoProducto.setStock(20);
            nuevoProducto.setProveedor(proveedor);
            nuevoProducto.setCategorias(Arrays.asList("Electrónica", "Computación", "Gaming"));
            
            productoDAO.create(nuevoProducto);
            System.out.println("Producto creado con éxito: " + nuevoProducto);

            System.out.println(" LEER por ID");
            Optional<Producto> productoLeidoOpt = productoDAO.findById(nuevoProducto.getId());
            if (productoLeidoOpt.isPresent()) {
                Producto productoLeido = productoLeidoOpt.get();
                System.out.println("Producto encontrado: " + productoLeido);

                System.out.println(" ACTUALIZAR Producto");
                productoLeido.setPrecio(1400.00);
                productoLeido.setStock(15);
                productoLeido.getCategorias().add("Oferta");
                
                boolean actualizado = productoDAO.update(productoLeido);
                System.out.println("¿Se actualizó? " + actualizado);
                
                Producto productoActualizado = productoDAO.findById(productoLeido.getId()).orElse(null);
                System.out.println("Producto actualizado reflejado: " + productoActualizado);

                System.out.println("LISTAR TODOS");
                List<Producto> todosLosProductos = productoDAO.findAll();
                for (Producto p : todosLosProductos) {
                    System.out.println(" -> " + p);
                }
                
                System.out.println("Búsqueda Específica: Buscar por categoría 'Gaming'");
                List<Producto> categoriaGaming = productoDAO.findByCategoria("Gaming");
                System.out.println("Encontrados: " + categoriaGaming.size());

                System.out.println("ELIMINAR por ID");
                boolean eliminado = productoDAO.deleteById(productoLeido.getId());
                System.out.println("¿Producto eliminado con éxito? " + eliminado);
                
                System.out.println("Verificando eliminación (Lista de productos):");
                System.out.println("Cantidad actual: " + productoDAO.findAll().size());
            }

        } catch (DaoException e) {
            System.err.println("ERROR DAO: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("ERROR INESPERADO: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
