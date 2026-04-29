package repository;

import com.mongodb.MongoException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import config.MongoClientProvider;
import exception.DaoException;
import exception.EntityNotFoundException;
import model.Producto;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public class ProductoDAO implements IProductoDAO {

    private final MongoCollection<Producto> col;

    public ProductoDAO() {
        this.col = MongoClientProvider.INSTANCE.getCollection("productos", Producto.class);
    }

    @Override
    public ObjectId create(Producto entity) throws DaoException {
        try {
            if (entity.getId() == null) entity.setId(new ObjectId());
            Date now = new Date();
            if (entity.getCreatedAt() == null) entity.setCreatedAt(now);
            entity.setUpdatedAt(now);
            
            col.insertOne(entity);
            return entity.getId();
        } catch (MongoException e) {
            throw new DaoException("Error insertando producto", e);
        }
    }

    @Override
    public Optional<Producto> findById(ObjectId _id) throws DaoException {
        try {
            return Optional.ofNullable(col.find(Filters.eq("_id", _id)).first());
        } catch (MongoException e) {
            throw new DaoException("Error consultando producto por ID", e);
        }
    }

    @Override
    public List<Producto> findAll() throws DaoException {
        try {
            return col.find().into(new ArrayList<>());
        } catch (MongoException e) {
            throw new DaoException("Error consultando todos los productos", e);
        }
    }

    @Override
    public boolean update(Producto entity) throws DaoException, EntityNotFoundException {
        try {
            entity.setUpdatedAt(new Date());
            
            var result = col.updateOne(
                Filters.eq("_id", entity.getId()),
                Updates.combine(
                    Updates.set("nombre", entity.getNombre()),
                    Updates.set("precio", entity.getPrecio()),
                    Updates.set("stock", entity.getStock()),
                    Updates.set("proveedor", entity.getProveedor()),
                    Updates.set("categorias", entity.getCategorias()),
                    Updates.set("updatedAt", entity.getUpdatedAt())
                )
            );
            if (result.getMatchedCount() == 0)
                throw new EntityNotFoundException("Producto no encontrado: " + entity.getId());
            return result.getModifiedCount() > 0;
        } catch (MongoException e) {
            throw new DaoException("Error actualizando producto", e);
        }
    }

    @Override
    public boolean deleteById(ObjectId _id) throws DaoException, EntityNotFoundException {
        try {
            var result = col.deleteOne(Filters.eq("_id", _id));
            if (result.getDeletedCount() == 0)
                throw new EntityNotFoundException("Producto no encontrado: " + _id);
            return true;
        } catch (MongoException e) {
            throw new DaoException("Error eliminando producto", e);
        }
    }

    @Override
    public long deleteAll() throws DaoException {
        try {
            return col.deleteMany(Filters.exists("_id")).getDeletedCount();
        } catch (MongoException e) {
            throw new DaoException("Error eliminando todos los productos", e);
        }
    }

    @Override
    public Optional<Producto> findByNombre(String nombre) throws DaoException {
        try {
            return Optional.ofNullable(col.find(Filters.eq("nombre", nombre)).first());
        } catch (MongoException e) {
            throw new DaoException("Error consultando producto por nombre", e);
        }
    }

    @Override
    public List<Producto> findByCategoria(String categoria) throws DaoException {
        try {
            return col.find(Filters.in("categorias", categoria)).into(new ArrayList<>());
        } catch (MongoException e) {
            throw new DaoException("Error consultando productos por categoría", e);
        }
    }
}
