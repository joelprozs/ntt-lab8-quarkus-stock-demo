package com.example.stock.resource;

import com.example.stock.dto.StockProductoResponse;
import com.example.stock.entity.Producto;
import com.example.stock.repository.ProductoRepository;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

@Path("/api/productos")
@Produces(MediaType.APPLICATION_JSON)
public class ProductoResource {

    @Inject
    ProductoRepository productoRepository;

    @GET
    public List<Producto> listarProductos() {
        return productoRepository.listAll();
    }

    @GET
    @Path("/{sku}/stock")
    public StockProductoResponse consultarStockPorSku(@PathParam("sku") String sku) {
        Producto producto = productoRepository.buscarPorSku(sku)
                .orElseThrow(() -> new NotFoundException("Producto no encontrado para SKU: " + sku));
        return toResponse(producto);
    }

    @GET
    @Path("/stock-bajo/{umbral}")
    public List<StockProductoResponse> listarStockBajo(@PathParam("umbral") Integer umbral) {
        if (umbral == null || umbral < 0) {
            throw new BadRequestException("El umbral debe ser mayor o igual a 0");
        }
        return productoRepository.listarConStockMenorIgualA(umbral).stream()
                .map(this::toResponse)
                .toList();
    }

    @GET
    @Path("/disponibles")
    public List<StockProductoResponse> listarDisponibles() {
        return productoRepository.listarDisponibles().stream()
                .map(this::toResponse)
                .toList();
    }

    @GET
    @Path("/agotados")
    public List<StockProductoResponse> listarAgotados() {
        return productoRepository.listarAgotados().stream()
                .map(this::toResponse)
                .toList();
    }

    private StockProductoResponse toResponse(Producto producto) {
        return new StockProductoResponse(
                producto.sku,
                producto.nombre,
                producto.stock,
                producto.precio
        );
    }
}