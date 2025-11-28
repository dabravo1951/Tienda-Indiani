package com.IndianiIndumentary.Tienda_Indiani.service;

import com.IndianiIndumentary.Tienda_Indiani.model.ItemPedido;
import com.IndianiIndumentary.Tienda_Indiani.model.Producto;
import com.IndianiIndumentary.Tienda_Indiani.model.RespuestaBusqueda;
import com.IndianiIndumentary.Tienda_Indiani.repository.ProductoRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class IndianiService {

    private final ProductoRepository repository;

    public IndianiService(ProductoRepository repository) {
        this.repository = repository;
    }

    // 1. Crear producto (Usa el formateador)
    public Producto crearProducto(Producto producto) {
        producto.setNombre(formatearNombre(producto.getNombre()));
        return repository.save(producto);
    }

    // 2. Listar todos
    public List<Producto> listarTodos() {
        return repository.findAll();
    }

    // 3. Buscar productos (Logica centralizada) y separar listas
    public RespuestaBusqueda buscarProductos(Long id, String nombre, Double precioMax) {
        List<Producto> resultados = new ArrayList<>();

        if (id != null) {
            Producto p = buscarEntidadReutilizable(id); // Reutilizamos método
            if (p != null) resultados.add(p);
        } else if (nombre != null) {
            // Formateamos el criterio de búsqueda también
            resultados = repository.findByNombreContainingIgnoreCase(nombre);
        } else if (precioMax != null) {
            resultados = repository.findByPrecioLessThan(precioMax);
        } else {
            resultados = repository.findAll();
        }

        if (resultados.isEmpty()) {
            return new RespuestaBusqueda(
                    "No se encontraron productos bajo los criterios de búsqueda", // El mensaje pedido
                    new ArrayList<>(), // Lista vacía
                    new ArrayList<>()  // Lista vacía
            );
        }

        // Separar en dos listas (Con stock vs Sin stock)
        List<Producto> conStock = resultados.stream().filter(p -> p.getStock() > 0).collect(Collectors.toList());
        List<Producto> sinStock = resultados.stream().filter(p -> p.getStock() <= 0).collect(Collectors.toList());

        return new RespuestaBusqueda("Búsqueda exitosa", conStock, sinStock);
    }

    // 4. Actualizar (Usa formateador y método reutilizable)
    public Producto actualizarProducto(Long id, Producto nuevosDatos) {
        Producto actual = buscarEntidadReutilizable(id);

        if (actual != null) {
            if (nuevosDatos.getNombre() != null)
                actual.setNombre(formatearNombre(nuevosDatos.getNombre()));
            if (nuevosDatos.getCategoria() != null)
                actual.setCategoria(nuevosDatos.getCategoria());
            if (nuevosDatos.getDescripcion() != null)
                actual.setDescripcion(nuevosDatos.getDescripcion());
            if (nuevosDatos.getPrecio() != null)
                actual.setPrecio(nuevosDatos.getPrecio());
            if (nuevosDatos.getStock() != null)
                actual.setStock(nuevosDatos.getStock());

            return repository.save(actual);
        }
        return null;
    }

    // 5. Eliminar (Usa método reutilizable)
    public boolean eliminarProducto(Long id) {
        Producto p = buscarEntidadReutilizable(id);
        if (p != null) {
            repository.delete(p);
            return true;
        }
        return false;
    }

    // 6. Pedido: Calcular total
    public Map<String, Object> procesarPedido(List<ItemPedido> items) {
        double totalPrecio = 0;
        int cantidadPrendas = 0;
        List<String> detalles = new ArrayList<>();

        for (ItemPedido item : items) {
            Producto p = buscarEntidadReutilizable(item.getProductoId());
            if (p != null && p.getStock() >= item.getCantidad()) {
                totalPrecio += p.getPrecio() * item.getCantidad();
                cantidadPrendas += item.getCantidad();

                // Actualizamos stock (opcional, pero realista)
                p.setStock(p.getStock() - item.getCantidad());
                repository.save(p);

                detalles.add(item.getCantidad() + "x " + p.getNombre() + " (Agregado)");
            } else {
                detalles.add("ID " + item.getProductoId() + " (Sin Stock suficiente)");
            }
        }

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("total_a_pagar", totalPrecio);
        respuesta.put("cantidad_prendas", cantidadPrendas);
        respuesta.put("detalle", detalles);
        return respuesta;
    }

    // --- MÉTODOS REUTILIZABLES ---

    // Método de búsqueda interno (Punto 3, 4, 5)
    private Producto buscarEntidadReutilizable(Long id) {
        return repository.findById(id).orElse(null);
    }

    // Método formateador de nombres
    private String formatearNombre(String texto) {
        if (texto == null || texto.isEmpty()) return texto;
        String[] palabras = texto.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();

        for (String palabra : palabras) {
            if (!palabra.isEmpty()) {
                sb.append(Character.toUpperCase(palabra.charAt(0)))
                        .append(palabra.substring(1).toLowerCase()) // El resto en minúscula para limpiar
                        .append(" ");
            }
        }
        return sb.toString().trim();
    }
}
