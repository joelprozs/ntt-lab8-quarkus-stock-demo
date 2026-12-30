package com.example.stock;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.lessThanOrEqualTo;
import static org.hamcrest.Matchers.notNullValue;

@QuarkusTest
class ProductoResourceTest {

    @Test
    void deberiaResponderListadoProductos() {
        given()
          .when().get("/api/productos")
          .then()
             .statusCode(200)
             .body("$", notNullValue())
             .body("$", hasSize(greaterThan(0)));
    }

    @Test
    void deberiaConsultarStockPorSku() {
        given()
          .when().get("/api/productos/SKU-001/stock")
          .then()
             .statusCode(200)
             .body("sku", equalTo("SKU-001"))
             .body("nombre", equalTo("Laptop Lenovo ThinkPad"))
             .body("stock", equalTo(15))
             .body("precio", notNullValue());
    }

    @Test
    void deberiaResponder404CuandoElSkuNoExiste() {
        given()
          .when().get("/api/productos/SKU-INEXISTENTE/stock")
          .then()
             .statusCode(404);
    }

    @Test
    void deberiaListarProductosConStockMenorOIgualAlUmbral() {
        given()
          .when().get("/api/productos/stock-bajo/10")
          .then()
             .statusCode(200)
             .body("sku", hasItems("SKU-005", "SKU-004"))
             .body("stock", everyItem(lessThanOrEqualTo(10)));
    }

    @Test
    void deberiaRechazarUnUmbralNegativo() {
        given()
          .when().get("/api/productos/stock-bajo/-1")
          .then()
             .statusCode(400);
    }

    @Test
    void deberiaListarProductosDisponibles() {
        given()
          .when().get("/api/productos/disponibles")
          .then()
             .statusCode(200)
             .body("$", hasSize(greaterThan(0)))
             .body("stock", everyItem(greaterThan(0)));
    }

    @Test
    void deberiaListarProductosAgotados() {
        given()
          .when().get("/api/productos/agotados")
          .then()
             .statusCode(200)
             .body("stock", everyItem(equalTo(0)));
    }
}
