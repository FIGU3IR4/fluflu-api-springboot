package com.fluflu.pet.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "pagamento")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Pagamento {

    public enum MetodoPagamento { PIX, CARTAO_CREDITO, CARTAO_DEBITO, DINHEIRO, BOLETO }
    public enum StatusPagamento { PENDENTE, APROVADO, RECUSADO, ESTORNADO }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private MetodoPagamento metodoPagamento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusPagamento statusPagamento;

    private LocalDateTime dataPagamento;

    // ID retornado pelo gateway externo (ex: Stripe, Mercado Pago)
    private String gatewayId;

    // Nullable: o pagamento pode ser de um pedido OU de uma consulta
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pedido_id", unique = true)
    private Pedido pedido;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agendamento_id", unique = true)
    private Agendamento agendamento;
}
