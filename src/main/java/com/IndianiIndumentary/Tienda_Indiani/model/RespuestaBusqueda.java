package com.IndianiIndumentary.Tienda_Indiani.model;

import java.util.List;

public class RespuestaBusqueda {
    private String mensaje;
    private List<Producto> conStock;
    private List<Producto> sinStock;

    public RespuestaBusqueda(String mensaje, List<Producto> conStock, List<Producto> sinStock) {
        this.mensaje = mensaje;
        this.conStock = conStock;
        this.sinStock = sinStock;
    }

    // Getters y Setters (necesarios para que Spring genere el JSON)

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public List<Producto> getConStock() {
        return conStock;
    }

    public List<Producto> getSinStock() {
        return sinStock;
    }
}
