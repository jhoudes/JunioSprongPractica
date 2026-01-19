package com.devsu.banking.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "cuentas")
public class Cuenta {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true, length = 20)
    private String numeroCuenta;
    
    @Column(nullable = false, length = 20)
    private String tipoCuenta;
    
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal saldoInicial;
    
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal saldoDisponible;
    
    @Column(nullable = false)
    private Boolean estado;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;
}