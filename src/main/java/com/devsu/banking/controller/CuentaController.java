package com.devsu.banking.controller;

import com.devsu.banking.dto.CuentaDTO;
import com.devsu.banking.service.CuentaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/cuentas")
@RequiredArgsConstructor
public class CuentaController {
    
    private final CuentaService cuentaService;
    
    @GetMapping
    public ResponseEntity<List<CuentaDTO>> obtenerTodas() {
        List<CuentaDTO> cuentas = cuentaService.obtenerTodas();
        return ResponseEntity.ok(cuentas);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<CuentaDTO> obtenerPorId(@PathVariable Long id) {
        CuentaDTO cuenta = cuentaService.obtenerPorId(id);
        return ResponseEntity.ok(cuenta);
    }
    
    @GetMapping("/numero/{numeroCuenta}")
    public ResponseEntity<CuentaDTO> obtenerPorNumeroCuenta(@PathVariable String numeroCuenta) {
        CuentaDTO cuenta = cuentaService.obtenerPorNumeroCuenta(numeroCuenta);
        return ResponseEntity.ok(cuenta);
    }
    
    @PostMapping
    public ResponseEntity<CuentaDTO> crear(@Valid @RequestBody CuentaDTO cuentaDTO) {
        CuentaDTO cuentaCreada = cuentaService.crear(cuentaDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(cuentaCreada);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<CuentaDTO> actualizar(@PathVariable Long id, @Valid @RequestBody CuentaDTO cuentaDTO) {
        CuentaDTO cuentaActualizada = cuentaService.actualizar(id, cuentaDTO);
        return ResponseEntity.ok(cuentaActualizada);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        cuentaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}