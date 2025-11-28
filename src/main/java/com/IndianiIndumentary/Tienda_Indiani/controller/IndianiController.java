package com.IndianiIndumentary.Tienda_Indiani.controller;

import com.IndianiIndumentary.Tienda_Indiani.model.ItemPedido;
import com.IndianiIndumentary.Tienda_Indiani.model.Producto;
import com.IndianiIndumentary.Tienda_Indiani.model.RespuestaBusqueda;
import com.IndianiIndumentary.Tienda_Indiani.service.IndianiService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/indiani")
public class IndianiController {

    private final IndianiService service;

    public IndianiController(IndianiService service) {
        this.service = service;
    }

    // 1. Crear producto
    @PostMapping("/productos")
    public ResponseEntity<Producto> crear(@RequestBody Producto producto) {
        return ResponseEntity.ok(service.crearProducto(producto));
    }

    // 2. Listar productos
    @GetMapping("/productos")
    public ResponseEntity<List<Producto>> listar() {
        return ResponseEntity.ok(service.listarTodos());
    }

    // 3. Buscar productos (ID, Nombre o Precio) y dividir listas
    // Ejemplos URL:
    // /api/indiani/buscar?id=1
    // /api/indiani/buscar?nombre=remera
    // /api/indiani/buscar?precioMax=20000
    @GetMapping("/buscar")
    public ResponseEntity<RespuestaBusqueda> buscar(
            @RequestParam(required = false) Long id,
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) Double precioMax) {

        return ResponseEntity.ok(service.buscarProductos(id, nombre, precioMax));
    }

    // 4. Actualizar producto
    @PutMapping("/productos/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody Producto producto) {
        Producto actualizado = service.actualizarProducto(id, producto);
        if (actualizado != null) {
            return ResponseEntity.ok(Map.of(
                    "mensaje", "Producto actualizado correctamente",
                    "producto", actualizado
            ));
        }
        return ResponseEntity.status(404).body("Producto no encontrado");
    }

    // 5. Eliminar producto
    @DeleteMapping("/productos/{id}")
    public ResponseEntity<String> eliminar(@PathVariable Long id) {
        boolean eliminado = service.eliminarProducto(id);
        if (eliminado) {
            return ResponseEntity.ok("Producto eliminado correctamente");
        }
        return ResponseEntity.status(404).body("No se encontró el producto para eliminar");
    }

    // 6. Pedido
    @PostMapping("/pedido")
    public ResponseEntity<Map<String, Object>> crearPedido(@RequestBody List<ItemPedido> items) {
        return ResponseEntity.ok(service.procesarPedido(items));
    }

    // Métodos estándar HTTP adicionales
    @RequestMapping(value = "/productos", method = RequestMethod.HEAD)
    public ResponseEntity<?> headProductos() {
        return ResponseEntity.ok().build();
    }

    @RequestMapping(value = "/productos", method = RequestMethod.OPTIONS)
    public ResponseEntity<?> optionsProductos() {
        return ResponseEntity.ok()
                .allow(org.springframework.http.HttpMethod.GET,
                        org.springframework.http.HttpMethod.POST,
                        org.springframework.http.HttpMethod.PUT,
                        org.springframework.http.HttpMethod.DELETE,
                        org.springframework.http.HttpMethod.OPTIONS,
                        org.springframework.http.HttpMethod.HEAD)
                .build();
    }
}
