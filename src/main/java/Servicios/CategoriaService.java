/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Servicios;

import Dao.CategoriaDao;
import Model.Categoria;

import java.util.List;
import java.util.Objects;

/**
 *
 * @author mario
 */
public class CategoriaService {

    private final CategoriaDao categoriaDao;

    public CategoriaService(CategoriaDao categoriaDao) {
        this.categoriaDao = Objects.requireNonNull(categoriaDao);
    }

    public boolean registrarCategoria(Categoria categoria) {

        validarCategoria(categoria);

        return categoriaDao.insertar(categoria);
    }

    public Categoria buscarCategoria(int idCategoria) {

        validarId(idCategoria);

        return categoriaDao.buscarPorId(idCategoria);
    }

    public List<Categoria> listarCategorias() {

        return categoriaDao.listar();
    }

    public boolean actualizarCategoria(Categoria categoria) {

        validarCategoria(categoria);
        validarId(categoria.getIdCategoria());

        return categoriaDao.actualizar(categoria);
    }

    public boolean eliminarCategoria(int idCategoria) {

        validarId(idCategoria);

        return categoriaDao.eliminar(idCategoria);
    }

    private void validarCategoria(Categoria categoria) {

        if (categoria == null) {

            throw new IllegalArgumentException(
                    "Categoria no valida.");
        }

        if (categoria.getNombre() == null
                || categoria.getNombre().isBlank()) {

            throw new IllegalArgumentException(
                    "El nombre de la categoria es obligatorio.");
        }

        categoria.setNombre(
                categoria.getNombre().trim());

        if (categoria.getDescripcion() != null) {

            categoria.setDescripcion(
                    categoria.getDescripcion().trim());
        }
    }

    private void validarId(int idCategoria) {

        if (idCategoria <= 0) {

            throw new IllegalArgumentException(
                    "ID de categoria no valido.");
        }
    }
}
