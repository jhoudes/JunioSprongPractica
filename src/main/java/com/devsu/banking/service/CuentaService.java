package com.devsu.banking.service;

import com.devsu.banking.dto.CuentaDTO;
import com.devsu.banking.entity.Cliente;
import com.devsu.banking.entity.Cuenta;
import com.devsu.banking.exception.BusinessException;
import com.devsu.banking.exception.ResourceNotFoundException;
import com.devsu.banking.repository.ClienteRepository;
import com.devsu.banking.repository.CuentaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CuentaService {
    
    private final CuentaRepository cuentaRepository;
    private final ClienteRepository clienteRepository;
    
    @Transactional(readOnly = true)
    public List<CuentaDTO> obtenerTodas() {
        return cuentaRepository.findAll().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public CuentaDTO obtenerPorId(Long id) {
        Cuenta cuenta = cuentaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada con ID: " + id));
        return convertirADTO(cuenta);
    }
    
    @Transactional(readOnly = true)
    public CuentaDTO obtenerPorNumeroCuenta(String numeroCuenta) {
        Cuenta cuenta = cuentaRepository.findByNumeroCuenta(numeroCuenta)
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada con número: " + numeroCuenta));
        return convertirADTO(cuenta);
    }
    
    @Transactional
    public CuentaDTO crear(CuentaDTO cuentaDTO) {
        if (cuentaRepository.existsByNumeroCuenta(cuentaDTO.getNumeroCuenta())) {
            throw new BusinessException("Ya existe una cuenta con el número: " + cuentaDTO.getNumeroCuenta());
        }
        
        Cliente cliente = clienteRepository.findById(cuentaDTO.getClienteId())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con ID: " + cuentaDTO.getClienteId()));
        
        Cuenta cuenta = convertirAEntidad(cuentaDTO, cliente);
        cuenta.setSaldoDisponible(cuentaDTO.getSaldoInicial()); // El saldo disponible inicial es igual al saldo inicial
        
        Cuenta cuentaGuardada = cuentaRepository.save(cuenta);
        return convertirADTO(cuentaGuardada);
    }
    
    @Transactional
    public CuentaDTO actualizar(Long id, CuentaDTO cuentaDTO) {
        Cuenta cuentaExistente = cuentaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada con ID: " + id));
        
        // Verificar si el número de cuenta ya existe en otra cuenta
        if (!cuentaExistente.getNumeroCuenta().equals(cuentaDTO.getNumeroCuenta()) &&
            cuentaRepository.existsByNumeroCuenta(cuentaDTO.getNumeroCuenta())) {
            throw new BusinessException("Ya existe una cuenta con el número: " + cuentaDTO.getNumeroCuenta());
        }
        
        Cliente cliente = clienteRepository.findById(cuentaDTO.getClienteId())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con ID: " + cuentaDTO.getClienteId()));
        
        cuentaExistente.setNumeroCuenta(cuentaDTO.getNumeroCuenta());
        cuentaExistente.setTipoCuenta(cuentaDTO.getTipoCuenta());
        cuentaExistente.setSaldoInicial(cuentaDTO.getSaldoInicial());
        cuentaExistente.setEstado(cuentaDTO.getEstado());
        cuentaExistente.setCliente(cliente);
        
        Cuenta cuentaActualizada = cuentaRepository.save(cuentaExistente);
        return convertirADTO(cuentaActualizada);
    }
    
    @Transactional
    public void eliminar(Long id) {
        if (!cuentaRepository.existsById(id)) {
            throw new ResourceNotFoundException("Cuenta no encontrada con ID: " + id);
        }
        cuentaRepository.deleteById(id);
    }
    
    private CuentaDTO convertirADTO(Cuenta cuenta) {
        CuentaDTO dto = new CuentaDTO();
        dto.setId(cuenta.getId());
        dto.setNumeroCuenta(cuenta.getNumeroCuenta());
        dto.setTipoCuenta(cuenta.getTipoCuenta());
        dto.setSaldoInicial(cuenta.getSaldoInicial());
        dto.setSaldoDisponible(cuenta.getSaldoDisponible());
        dto.setEstado(cuenta.getEstado());
        dto.setClienteId(cuenta.getCliente().getClienteId());
        dto.setNombreCliente(cuenta.getCliente().getNombre());
        return dto;
    }
    
    private Cuenta convertirAEntidad(CuentaDTO dto, Cliente cliente) {
        Cuenta cuenta = new Cuenta();
        cuenta.setNumeroCuenta(dto.getNumeroCuenta());
        cuenta.setTipoCuenta(dto.getTipoCuenta());
        cuenta.setSaldoInicial(dto.getSaldoInicial());
        cuenta.setEstado(dto.getEstado());
        cuenta.setCliente(cliente);
        return cuenta;
    }
}