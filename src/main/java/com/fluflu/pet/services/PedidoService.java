package com.fluflu.pet.services;

import com.fluflu.pet.dtos.request.CriarPedidoRequest;
import com.fluflu.pet.dtos.request.ItemPedidoRequest;
import com.fluflu.pet.dtos.response.PedidoResponse;
import com.fluflu.pet.entities.*;
import com.fluflu.pet.repositories.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Service de Pedido.
 * Responsabilidades:
 *  - Buscar e validar todos os produtos solicitados
 *  - Verificar estoque disponível
 *  - Calcular o valor_total somando (preço × quantidade) de cada item
 *  - Persistir Pedido e ItemPedido em uma única transação (atomicidade)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final DonoPetRepository donoPetRepository;
    private final ClinicaVeterinariaRepository clinicaRepository;
    private final ProdutoRepository produtoRepository;

    /**
     * Cria um pedido de compra de produtos.
     *
     * Toda a operação ocorre em uma única transação (@Transactional),
     * garantindo que ou TUDO é salvo, ou nada é — sem pedidos parciais no banco.
     */
    @Transactional
    public PedidoResponse criarPedido(CriarPedidoRequest request) {
        log.info("Criando pedido para dono={}, clinica={}, itens={}",
                request.donoPetId(), request.clinicaId(), request.itens().size());

        // 1. Busca o dono e a clínica
        DonoPet dono = donoPetRepository.findById(request.donoPetId())
                .orElseThrow(() -> new EntityNotFoundException("Dono não encontrado: " + request.donoPetId()));

        ClinicaVeterinaria clinica = clinicaRepository.findById(request.clinicaId())
                .orElseThrow(() -> new EntityNotFoundException("Clínica não encontrada: " + request.clinicaId()));

        // 2. Processa cada item: busca o produto, valida estoque e cria o ItemPedido
        List<ItemPedido> itens = new ArrayList<>();
        BigDecimal valorTotal = BigDecimal.ZERO;

        for (ItemPedidoRequest itemReq : request.itens()) {
            Produto produto = produtoRepository.findById(itemReq.produtoId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Produto não encontrado: " + itemReq.produtoId()));

            // Verifica se o produto pertence à clínica do pedido
            if (!produto.getClinica().getId().equals(clinica.getId())) {
                throw new IllegalArgumentException(
                    "Produto '" + produto.getNome() + "' não pertence à clínica informada.");
            }

            // Verifica estoque disponível
            if (produto.getQuantidadeEst() != null && produto.getQuantidadeEst() < itemReq.quantidade()) {
                throw new IllegalArgumentException(
                    "Estoque insuficiente para o produto '" + produto.getNome() +
                    "'. Disponível: " + produto.getQuantidadeEst() +
                    ", solicitado: " + itemReq.quantidade());
            }

            // Snapshot do preço atual — garante que alterações futuras no preço não afetam pedidos passados
            BigDecimal precoUnitario = produto.getPreco();
            BigDecimal subtotal = precoUnitario.multiply(new BigDecimal(itemReq.quantidade()));
            valorTotal = valorTotal.add(subtotal);

            // Deduz do estoque
            if (produto.getQuantidadeEst() != null) {
                produto.setQuantidadeEst(produto.getQuantidadeEst() - itemReq.quantidade());
                produtoRepository.save(produto);
            }

            ItemPedido item = ItemPedido.builder()
                    .produto(produto)
                    .quantidade(itemReq.quantidade())
                    .precoUnitario(precoUnitario) // Snapshot do preço
                    .build();

            itens.add(item);
        }

        // 3. Monta o Pedido — valor_total já foi calculado item a item
        Pedido pedido = Pedido.builder()
                .dataPedido(LocalDateTime.now())
                .valorTotal(valorTotal)
                .donoPet(dono)
                .clinica(clinica)
                .itens(itens)
                .build();

        // 4. Ajusta a referência inversa (necessário para o cascade funcionar)
        itens.forEach(item -> item.setPedido(pedido));

        Pedido salvo = pedidoRepository.save(pedido); // Cascade salva os itens automaticamente
        log.info("Pedido criado com id={}, valorTotal={}", salvo.getId(), salvo.getValorTotal());

        return PedidoResponse.from(salvo);
    }

    /** Lista todos os pedidos de um dono. */
    @Transactional(readOnly = true)
    public List<PedidoResponse> listarPorDono(Long donoId) {
        return pedidoRepository.findByDonoPetId(donoId)
                .stream()
                .map(PedidoResponse::from)
                .toList();
    }

    /** Busca pedido por ID. */
    @Transactional(readOnly = true)
    public PedidoResponse buscarPorId(Long id) {
        return pedidoRepository.findById(id)
                .map(PedidoResponse::from)
                .orElseThrow(() -> new EntityNotFoundException("Pedido não encontrado: " + id));
    }
}
