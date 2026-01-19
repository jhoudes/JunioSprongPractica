package com.devsu.banking.controller;

import com.devsu.banking.dto.ClienteDTO;
import com.devsu.banking.service.ClienteService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ClienteController.class)
class ClienteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ClienteService clienteService;

    private ClienteDTO clienteDTO;

    @BeforeEach
    void setUp() {
        clienteDTO = new ClienteDTO();
        clienteDTO.setClienteId(1L);
        clienteDTO.setNombre("Jose Lema");
        clienteDTO.setGenero("Masculino");
        clienteDTO.setEdad(30);
        clienteDTO.setIdentificacion("1234567890");
        clienteDTO.setDireccion("Otavalo sn y principal");
        clienteDTO.setTelefono("098254785");
        clienteDTO.setContrasena("1234");
        clienteDTO.setEstado(true);
    }

    @Test
    @DisplayName("Test 1: GET /clientes - Obtener todos los clientes")
    void cuandoObtenerTodosLosClientes_entoncesRetornarStatus200() throws Exception {
        // Given
        when(clienteService.obtenerTodos()).thenReturn(Arrays.asList(clienteDTO));

        // When & Then
        mockMvc.perform(get("/clientes"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].nombre").value("Jose Lema"))
                .andExpect(jsonPath("$[0].identificacion").value("1234567890"));
    }

    @Test
    @DisplayName("Test 2: POST /clientes - Crear cliente exitosamente")
    void cuandoCrearCliente_entoncesRetornarStatus201() throws Exception {
        // Given
        when(clienteService.crear(any(ClienteDTO.class))).thenReturn(clienteDTO);

        // When & Then
        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(clienteDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Jose Lema"))
                .andExpect(jsonPath("$.identificacion").value("1234567890"));
    }

    @Test
    @DisplayName("Test 3: GET /clientes/{id} - Obtener cliente por ID")
    void cuandoObtenerClientePorId_entoncesRetornarStatus200() throws Exception {
        // Given
        when(clienteService.obtenerPorId(1L)).thenReturn(clienteDTO);

        // When & Then
        mockMvc.perform(get("/clientes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clienteId").value(1))
                .andExpect(jsonPath("$.nombre").value("Jose Lema"));
    }

    @Test
    @DisplayName("Test 4: PUT /clientes/{id} - Actualizar cliente")
    void cuandoActualizarCliente_entoncesRetornarStatus200() throws Exception {
        // Given
        when(clienteService.actualizar(eq(1L), any(ClienteDTO.class))).thenReturn(clienteDTO);

        // When & Then
        mockMvc.perform(put("/clientes/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(clienteDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Jose Lema"));
    }

    @Test
    @DisplayName("Test 5: DELETE /clientes/{id} - Eliminar cliente")
    void cuandoEliminarCliente_entoncesRetornarStatus204() throws Exception {
        // When & Then
        mockMvc.perform(delete("/clientes/1"))
                .andExpect(status().isNoContent());
    }
}