package repository;

import exception.DaoException;
import exception.EntityNotFoundException;
import model.Producto;
import org.bson.types.ObjectId;

import java.util.List;
import java.util.Optional;

public interface IProductoDAO {
    ObjectId create(Producto entity) throws DaoException;
    Optional<Producto> findById(ObjectId _id) throws DaoException;
    List<Producto> findAll() throws DaoException;
    boolean update(Producto entity) throws DaoException, EntityNotFoundException;
    boolean deleteById(ObjectId _id) throws DaoException, EntityNotFoundException;
    long deleteAll() throws DaoException;

    Optional<Producto> findByNombre(String nombre) throws DaoException;
    List<Producto> findByCategoria(String categoria) throws DaoException;
}
