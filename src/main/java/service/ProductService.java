package service;

import exceptions.DataAccessException;
import exceptions.ProductNotFoundException;
import model.Product;

import java.util.List;

public interface ProductService {
    List<Product> getAllProducts() throws DataAccessException;
    Product getProductById(int id) throws DataAccessException, ProductNotFoundException;
}
