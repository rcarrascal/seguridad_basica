package com.ejemplo.rest.service;

import com.ejemplo.rest.dto.CustomerRequest;
import com.ejemplo.rest.entity.Customer;
import com.ejemplo.rest.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    @Test
    void findAll_debeRetornarListaDeClientes() {
        Customer c1 = buildCustomer(1L, "Ana García", "ana@mail.com", "3001234567");
        Customer c2 = buildCustomer(2L, "Luis Pérez", "luis@mail.com", "3109876543");
        when(customerRepository.findAll()).thenReturn(List.of(c1, c2));

        List<Customer> resultado = customerService.findAll();

        assertThat(resultado).hasSize(2);
        assertThat(resultado.get(0).getEmail()).isEqualTo("ana@mail.com");
    }

    @Test
    void findById_conIdExistente_debeRetornarCliente() {
        Customer cliente = buildCustomer(1L, "Ana García", "ana@mail.com", "3001234567");
        when(customerRepository.findById(1L)).thenReturn(Optional.of(cliente));

        Customer resultado = customerService.findById(1L);

        assertThat(resultado.getName()).isEqualTo("Ana García");
    }

    @Test
    void findById_conIdInexistente_debeLanzarExcepcion() {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.findById(99L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("99");
    }

    @Test
    void save_debeGuardarYRetornarCliente() {
        CustomerRequest request = new CustomerRequest("Carlos Ruiz", "carlos@mail.com", "3201112233");
        Customer guardado = buildCustomer(1L, "Carlos Ruiz", "carlos@mail.com", "3201112233");
        when(customerRepository.save(any(Customer.class))).thenReturn(guardado);

        Customer resultado = customerService.save(request);

        assertThat(resultado.getId()).isEqualTo(1L);
        assertThat(resultado.getEmail()).isEqualTo("carlos@mail.com");
        verify(customerRepository, times(1)).save(any(Customer.class));
    }

    @Test
    void update_conIdExistente_debeActualizarCliente() {
        Customer existente = buildCustomer(1L, "Viejo Nombre", "viejo@mail.com", "000");
        CustomerRequest request = new CustomerRequest("Nuevo Nombre", "nuevo@mail.com", "111");
        Customer actualizado = buildCustomer(1L, "Nuevo Nombre", "nuevo@mail.com", "111");

        when(customerRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(customerRepository.save(any(Customer.class))).thenReturn(actualizado);

        Customer resultado = customerService.update(1L, request);

        assertThat(resultado.getName()).isEqualTo("Nuevo Nombre");
        assertThat(resultado.getEmail()).isEqualTo("nuevo@mail.com");
    }

    @Test
    void delete_debeInvocarDeleteById() {
        customerService.delete(1L);

        verify(customerRepository, times(1)).deleteById(1L);
    }

    private Customer buildCustomer(Long id, String name, String email, String phone) {
        Customer c = new Customer();
        c.setId(id);
        c.setName(name);
        c.setEmail(email);
        c.setPhone(phone);
        return c;
    }
}
