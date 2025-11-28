package com.IndianiIndumentary.Tienda_Indiani.repository;

import com.IndianiIndumentary.Tienda_Indiani.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {
    // Buscar por nombre parcial (ignorando mayúsculas/minúsculas)
    List<Producto> findByNombreContainingIgnoreCase(String nombre);

    // Buscar precios menores al indicado
    List<Producto> findByPrecioLessThan(Double precio);
}
