package com.devsu.banking.service;

import com.devsu.banking.dto.ClienteDTO;
import com.devsu.banking.entity.Cliente;
import com.devsu.banking.exception.BusinessException;
import com.devsu.banking.exception.ResourceNotFoundException;
import com.devsu.banking.repository.ClienteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private ClienteService clienteService;

    private ClienteDTO clienteDTO;
    private Cliente cliente;

    @BeforeEach
    void setUp() {
        // Preparar datos de prueba
        clienteDTO = new ClienteDTO();
        clienteDTO.setNombre("Jose Lema");
        clienteDTO.setGenero("Masculino");
        clienteDTO.setEdad(30);
        clienteDTO.setIdentificacion("1234567890");
        clienteDTO.setDireccion("Otavalo sn y principal");
        clienteDTO.setTelefono("098254785");
        clienteDTO.setContrasena("1234");
        clienteDTO.setEstado(true);

        cliente = new Cliente();
        cliente.setClienteId(1L);
        cliente.setNombre("Jose Lema");
        cliente.setGenero("Masculino");
        cliente.setEdad(30);
        cliente.setIdentificacion("1234567890");
        cliente.setDireccion("Otavalo sn y principal");
        cliente.setTelefono("098254785");
        cliente.setContrasena("1234");
        cliente.setEstado(true);
    }

    @Test
    @DisplayName("Test 1: Crear cliente exitosamente")
    void cuandoCrearCliente_entoncesRetornarClienteCreado() {
        // Given - Dado
        when(clienteRepository.existsByIdentificacion(anyString())).thenReturn(false);
        when(clienteRepository.save(any(Cliente.class))).thenReturn(cliente);

        // When - Cuando
        ClienteDTO resultado = clienteService.crear(clienteDTO);

        // Then - Entonces
        assertNotNull(resultado);
        assertEquals("Jose Lema", resultado.getNombre());
        assertEquals("1234567890", resultado.getIdentificacion());
        verify(clienteRepository, times(1)).existsByIdentificacion(anyString());
        verify(clienteRepository, times(1)).save(any(Cliente.class));
    }

    @Test
    @DisplayName("Test 2: Error al crear cliente con identificación duplicada")
    void cuandoCrearClienteConIdentificacionDuplicada_entoncesLanzarBusinessException() {
        // Given - Dado
        when(clienteRepository.existsByIdentificacion(anyString())).thenReturn(true);

        // When & Then - Cuando y Entonces
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> clienteService.crear(clienteDTO)
        );

        assertTrue(exception.getMessage().contains("Ya existe un cliente"));
        verify(clienteRepository, times(1)).existsByIdentificacion(anyString());
        verify(clienteRepository, never()).save(any(Cliente.class));
    }

    @Test
    @DisplayName("Test 3: Obtener cliente por ID exitosamente")
    void cuandoObtenerClientePorId_entoncesRetornarCliente() {
        // Given
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));

        // When
        ClienteDTO resultado = clienteService.obtenerPorId(1L);

        // Then
        assertNotNull(resultado);
        assertEquals(1L, resultado.getClienteId());
        assertEquals("Jose Lema", resultado.getNombre());
        verify(clienteRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Test 4: Error al obtener cliente inexistente")
    void cuandoObtenerClienteInexistente_entoncesLanzarResourceNotFoundException() {
        // Given
        when(clienteRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(
            ResourceNotFoundException.class,
            () -> clienteService.obtenerPorId(999L)
        );

        assertTrue(exception.getMessage().contains("Cliente no encontrado"));
        verify(clienteRepository, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Test 5: Obtener todos los clientes")
    void cuandoObtenerTodosLosClientes_entoncesRetornarLista() {
        // Given
        Cliente cliente2 = new Cliente();
        cliente2.setClienteId(2L);
        cliente2.setNombre("Marianela Montalvo");
        cliente2.setIdentificacion("0987654321");
        cliente2.setEstado(true);

        when(clienteRepository.findAll()).thenReturn(Arrays.asList(cliente, cliente2));

        // When
        List<ClienteDTO> resultado = clienteService.obtenerTodos();

        // Then
        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        verify(clienteRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Test 6: Actualizar cliente exitosamente")
    void cuandoActualizarCliente_entoncesRetornarClienteActualizado() {
        // Given
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(clienteRepository.save(any(Cliente.class))).thenReturn(cliente);

        clienteDTO.setNombre("Jose Lema Actualizado");

        // When
        ClienteDTO resultado = clienteService.actualizar(1L, clienteDTO);

        // Then
        assertNotNull(resultado);
        verify(clienteRepository, times(1)).findById(1L);
        verify(clienteRepository, times(1)).save(any(Cliente.class));
    }

    @Test
    @DisplayName("Test 7: Eliminar cliente exitosamente")
    void cuandoEliminarCliente_entoncesNoLanzarExcepcion() {
        // Given
        when(clienteRepository.existsById(1L)).thenReturn(true);
        doNothing().when(clienteRepository).deleteById(1L);

        // When
        assertDoesNotThrow(() -> clienteService.eliminar(1L));

        // Then
        verify(clienteRepository, times(1)).existsById(1L);
        verify(clienteRepository, times(1)).deleteById(1L);
    }
}