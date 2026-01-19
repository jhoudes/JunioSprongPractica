package com.devsu.banking.controller;

import com.devsu.banking.dto.MovimientoDTO;
import com.devsu.banking.service.MovimientoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/movimientos")
@RequiredArgsConstructor
public class MovimientoController {
    
    private final MovimientoService movimientoService;
    
    @GetMapping
    public ResponseEntity<List<MovimientoDTO>> obtenerTodos() {
        List<MovimientoDTO> movimientos = movimientoService.obtenerTodos();
        return ResponseEntity.ok(movimientos);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<MovimientoDTO> obtenerPorId(@PathVariable Long id) {
        MovimientoDTO movimiento = movimientoService.obtenerPorId(id);
        return ResponseEntity.ok(movimiento);
    }
    
    @GetMapping("/cuenta/{cuentaId}")
    public ResponseEntity<List<MovimientoDTO>> obtenerPorCuenta(@PathVariable Long cuentaId) {
        List<MovimientoDTO> movimientos = movimientoService.obtenerPorCuenta(cuentaId);
        return ResponseEntity.ok(movimientos);
    }
    
    @PostMapping
    public ResponseEntity<MovimientoDTO> crear(@Valid @RequestBody MovimientoDTO movimientoDTO) {
        MovimientoDTO movimientoCreado = movimientoService.crear(movimientoDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(movimientoCreado);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<MovimientoDTO> actualizar(@PathVariable Long id, @Valid @RequestBody MovimientoDTO movimientoDTO) {
        MovimientoDTO movimientoActualizado = movimientoService.actualizar(id, movimientoDTO);
        return ResponseEntity.ok(movimientoActualizado);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        movimientoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}