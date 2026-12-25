package com.gridweaver.service;

import com.gridweaver.entity.Customer;
import com.gridweaver.exception.ResourceNotFoundException;
import com.gridweaver.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceImplTest {
    @Mock CustomerRepository repository;
    @InjectMocks CustomerServiceImpl service;

    @Test
    void getCustomerByIdReturnsCustomer() {
        Customer customer = new Customer(5L, "Grid Customer", "grid@example.com", "+911234567890");
        when(repository.findById(5L)).thenReturn(Optional.of(customer));
        assertSame(customer, service.getCustomerById(5L));
    }

    @Test
    void getCustomerByIdThrowsWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.getCustomerById(99L));
    }

    @Test
    void updateCustomerChangesExistingRecord() {
        Customer existing = new Customer(5L, "Old", "old@example.com", "1234567890");
        Customer update = new Customer(null, "New", "new@example.com", "9876543210");
        when(repository.findById(5L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);
        Customer result = service.updateCustomer(5L, update);
        assertEquals("New", result.getCustomerName());
        assertEquals("new@example.com", result.getEmail());
    }

    @Test
    void deleteMissingCustomerThrowsInsteadOfSilentlySucceeding() {
        when(repository.findById(3L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.deleteCustomer(3L));
        verify(repository, never()).delete(any(Customer.class));
    }
}
