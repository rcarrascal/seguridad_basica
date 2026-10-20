package com.ejemplo.rest.service;

import com.ejemplo.rest.dto.ProductRequest;
import com.ejemplo.rest.entity.Product;
import com.ejemplo.rest.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void findAll_debeRetornarListaDeProductos() {
        Product p1 = buildProduct(1L, "Laptop", new BigDecimal("1500.00"), 10);
        Product p2 = buildProduct(2L, "Mouse", new BigDecimal("25.00"), 100);
        when(productRepository.findAll()).thenReturn(List.of(p1, p2));

        List<Product> resultado = productService.findAll();

        assertThat(resultado).hasSize(2);
        assertThat(resultado.get(0).getName()).isEqualTo("Laptop");
    }

    @Test
    void findById_conIdExistente_debeRetornarProducto() {
        Product producto = buildProduct(1L, "Laptop", new BigDecimal("1500.00"), 10);
        when(productRepository.findById(1L)).thenReturn(Optional.of(producto));

        Product resultado = productService.findById(1L);

        assertThat(resultado.getName()).isEqualTo("Laptop");
        assertThat(resultado.getPrice()).isEqualByComparingTo("1500.00");
    }

    @Test
    void findById_conIdInexistente_debeLanzarExcepcion() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.findById(99L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("99");
    }

    @Test
    void save_debeGuardarYRetornarProducto() {
        ProductRequest request = new ProductRequest("Teclado", new BigDecimal("80.00"), 50);
        Product guardado = buildProduct(1L, "Teclado", new BigDecimal("80.00"), 50);
        when(productRepository.save(any(Product.class))).thenReturn(guardado);

        Product resultado = productService.save(request);

        assertThat(resultado.getId()).isEqualTo(1L);
        assertThat(resultado.getName()).isEqualTo("Teclado");
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void update_conIdExistente_debeActualizarProducto() {
        Product existente = buildProduct(1L, "Viejo", new BigDecimal("10.00"), 5);
        ProductRequest request = new ProductRequest("Nuevo", new BigDecimal("20.00"), 15);
        Product actualizado = buildProduct(1L, "Nuevo", new BigDecimal("20.00"), 15);

        when(productRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(productRepository.save(any(Product.class))).thenReturn(actualizado);

        Product resultado = productService.update(1L, request);

        assertThat(resultado.getName()).isEqualTo("Nuevo");
        assertThat(resultado.getStock()).isEqualTo(15);
    }

    @Test
    void delete_debeInvocarDeleteById() {
        productService.delete(1L);

        verify(productRepository, times(1)).deleteById(1L);
    }

    private Product buildProduct(Long id, String name, BigDecimal price, int stock) {
        Product p = new Product();
        p.setId(id);
        p.setName(name);
        p.setPrice(price);
        p.setStock(stock);
        return p;
    }
}
