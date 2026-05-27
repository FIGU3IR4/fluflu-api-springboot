package com.fluflu.pet.services;

import com.fluflu.pet.dtos.request.*;
import com.fluflu.pet.entities.*;
import com.fluflu.pet.repositories.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClinicaService {

    private final ClinicaVeterinariaRepository clinicaRepository;
    private final VeterinarioRepository veterinarioRepository;
    private final ServicoRepository servicoRepository;
    private final ProdutoRepository produtoRepository;
    private final PasswordEncoder passwordEncoder;

    /** Cadastra nova clínica com validação de email e CNPJ únicos. */
    @Transactional
    public ClinicaVeterinaria cadastrarClinica(CadastroClinicaRequest request) {
        if (clinicaRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email já cadastrado para outra clínica.");
        }
        if (clinicaRepository.existsByCnpj(request.cnpj())) {
            throw new IllegalArgumentException("CNPJ já cadastrado.");
        }

        ClinicaVeterinaria clinica = ClinicaVeterinaria.builder()
                .nome(request.nome())
                .cnpj(request.cnpj())
                .contato(request.contato())
                .endereco(request.endereco())
                .email(request.email())
                .senha(passwordEncoder.encode(request.senha()))
                .build();

        return clinicaRepository.save(clinica);
    }

    /** Adiciona um veterinário a uma clínica existente. */
    @Transactional
    public Veterinario adicionarVeterinario(CadastroVeterinarioRequest request) {
        ClinicaVeterinaria clinica = buscarClinicaOuLancarErro(request.clinicaId());

        Veterinario vet = Veterinario.builder()
                .nome(request.nome())
                .cpf(request.cpf())
                .especialidade(request.especialidade())
                .clinica(clinica)
                .build();

        return veterinarioRepository.save(vet);
    }

    /** Adiciona um serviço ao catálogo da clínica. */
    @Transactional
    public Servico adicionarServico(CadastroServicoRequest request) {
        ClinicaVeterinaria clinica = buscarClinicaOuLancarErro(request.clinicaId());

        Servico servico = Servico.builder()
                .nome(request.nome())
                .descricao(request.descricao())
                .preco(request.preco())
                .duracaoEstimada(request.duracaoEstimada())
                .clinica(clinica)
                .build();

        return servicoRepository.save(servico);
    }

    /** Adiciona um produto ao estoque/catálogo da clínica. */
    @Transactional
    public Produto adicionarProduto(CadastroProdutoRequest request) {
        ClinicaVeterinaria clinica = buscarClinicaOuLancarErro(request.clinicaId());

        Produto produto = Produto.builder()
                .nome(request.nome())
                .preco(request.preco())
                .quantidadeEst(request.quantidadeEst())
                .clinica(clinica)
                .build();

        return produtoRepository.save(produto);
    }

    public List<Veterinario> listarVeterinarios(Long clinicaId) {
        buscarClinicaOuLancarErro(clinicaId);
        return veterinarioRepository.findByClinicaId(clinicaId);
    }

    public List<Servico> listarServicos(Long clinicaId) {
        buscarClinicaOuLancarErro(clinicaId);
        return servicoRepository.findByClinicaId(clinicaId);
    }

    public List<Produto> listarProdutos(Long clinicaId) {
        buscarClinicaOuLancarErro(clinicaId);
        return produtoRepository.findByClinicaId(clinicaId);
    }

    // Utilitário privado para evitar repetição de código
    private ClinicaVeterinaria buscarClinicaOuLancarErro(Long id) {
        return clinicaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Clínica não encontrada com id: " + id));
    }
}
