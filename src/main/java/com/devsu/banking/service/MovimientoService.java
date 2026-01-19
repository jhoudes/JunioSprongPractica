package com.devsu.banking.service;

import com.devsu.banking.dto.MovimientoDTO;
import com.devsu.banking.entity.Cuenta;
import com.devsu.banking.entity.Movimiento;
import com.devsu.banking.exception.BusinessException;
import com.devsu.banking.exception.ResourceNotFoundException;
import com.devsu.banking.repository.CuentaRepository;
import com.devsu.banking.repository.MovimientoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MovimientoService {
    
    private final MovimientoRepository movimientoRepository;
    private final CuentaRepository cuentaRepository;
    
    @Transactional(readOnly = true)
    public List<MovimientoDTO> obtenerTodos() {
        return movimientoRepository.findAll().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public MovimientoDTO obtenerPorId(Long id) {
        Movimiento movimiento = movimientoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movimiento no encontrado con ID: " + id));
        return convertirADTO(movimiento);
    }
    
    @Transactional(readOnly = true)
    public List<MovimientoDTO> obtenerPorCuenta(Long cuentaId) {
        return movimientoRepository.findByCuentaIdOrderByFechaDesc(cuentaId).stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public MovimientoDTO crear(MovimientoDTO movimientoDTO) {
        // Buscar la cuenta
        Cuenta cuenta = cuentaRepository.findByNumeroCuenta(movimientoDTO.getNumeroCuenta())
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada con número: " + movimientoDTO.getNumeroCuenta()));
        
        // Validar que la cuenta esté activa
        if (!cuenta.getEstado()) {
            throw new BusinessException("La cuenta está inactiva");
        }
        
        // Calcular el nuevo saldo
        BigDecimal nuevoSaldo = cuenta.getSaldoDisponible().add(movimientoDTO.getValor());
        
        // Validar saldo disponible (F3)
        if (nuevoSaldo.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Saldo no disponible");
        }
        
        // Actualizar el saldo de la cuenta
        cuenta.setSaldoDisponible(nuevoSaldo);
        cuentaRepository.save(cuenta);
        
        // Crear el movimiento
        Movimiento movimiento = new Movimiento();
        movimiento.setFecha(LocalDateTime.now());
        movimiento.setTipoMovimiento(movimientoDTO.getTipoMovimiento());
        movimiento.setValor(movimientoDTO.getValor());
        movimiento.setSaldo(nuevoSaldo);
        movimiento.setCuenta(cuenta);
        
        Movimiento movimientoGuardado = movimientoRepository.save(movimiento);
        return convertirADTO(movimientoGuardado);
    }
    
    @Transactional
    public MovimientoDTO actualizar(Long id, MovimientoDTO movimientoDTO) {
        Movimiento movimientoExistente = movimientoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movimiento no encontrado con ID: " + id));
        
        // Revertir el movimiento anterior
        Cuenta cuenta = movimientoExistente.getCuenta();
        BigDecimal saldoAnterior = cuenta.getSaldoDisponible().subtract(movimientoExistente.getValor());
        
        // Aplicar el nuevo movimiento
        BigDecimal nuevoSaldo = saldoAnterior.add(movimientoDTO.getValor());
        
        // Validar saldo disponible
        if (nuevoSaldo.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Saldo no disponible");
        }
        
        // Actualizar cuenta
        cuenta.setSaldoDisponible(nuevoSaldo);
        cuentaRepository.save(cuenta);
        
        // Actualizar movimiento
        movimientoExistente.setTipoMovimiento(movimientoDTO.getTipoMovimiento());
        movimientoExistente.setValor(movimientoDTO.getValor());
        movimientoExistente.setSaldo(nuevoSaldo);
        
        Movimiento movimientoActualizado = movimientoRepository.save(movimientoExistente);
        return convertirADTO(movimientoActualizado);
    }
    
    @Transactional
    public void eliminar(Long id) {
        Movimiento movimiento = movimientoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movimiento no encontrado con ID: " + id));
        
        // Revertir el saldo en la cuenta
        Cuenta cuenta = movimiento.getCuenta();
        cuenta.setSaldoDisponible(cuenta.getSaldoDisponible().subtract(movimiento.getValor()));
        cuentaRepository.save(cuenta);
        
        movimientoRepository.deleteById(id);
    }
    
    private MovimientoDTO convertirADTO(Movimiento movimiento) {
        MovimientoDTO dto = new MovimientoDTO();
        dto.setId(movimiento.getId());
        dto.setFecha(movimiento.getFecha());
        dto.setTipoMovimiento(movimiento.getTipoMovimiento());
        dto.setValor(movimiento.getValor());
        dto.setSaldo(movimiento.getSaldo());
        dto.setNumeroCuenta(movimiento.getCuenta().getNumeroCuenta());
        return dto;
    }
}