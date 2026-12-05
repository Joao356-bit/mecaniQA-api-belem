package br.com.mecaniQA.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.mecaniQA.dto.OrdemServicoDTO;
import br.com.mecaniQA.exception.DadosInvalidosException;
import br.com.mecaniQA.exception.OrdemServicoNaoEncontradaException;
import br.com.mecaniQA.mapper.OrdemServicoMapper;
import br.com.mecaniQA.model.OrdemServico;
import br.com.mecaniQA.model.Peca;
import br.com.mecaniQA.model.Servico;
import br.com.mecaniQA.model.StatusOrdemServico;
import br.com.mecaniQA.repository.OrdemServicoRepository;

/**
 * Regras de negocio de Ordem de Servico. Monta os relacionamentos N:N com pecas e servicos
 * dentro da mesma transacao: se um codigo nao existir, nada e gravado.
 */
@Service
@Transactional(readOnly = true)
public class OrdemServicoService {

    private final OrdemServicoRepository repository;
    private final PecaService pecaService;
    private final ServicoService servicoService;
    private final OrdemServicoMapper mapper;

    public OrdemServicoService(OrdemServicoRepository repository, PecaService pecaService,
                               ServicoService servicoService, OrdemServicoMapper mapper) {
        this.repository = repository;
        this.pecaService = pecaService;
        this.servicoService = servicoService;
        this.mapper = mapper;
    }

    @Transactional
    public OrdemServicoDTO cadastrar(OrdemServicoDTO dto) {
        if (dto == null) {
            throw new DadosInvalidosException("O corpo da requisição é obrigatório");
        }
        List<Peca> pecas = dto.getPecas() == null ? List.of()
                : dto.getPecas().stream().map(pecaService::buscarEntidade).toList();
        List<Servico> servicos = dto.getServicos() == null ? List.of()
                : dto.getServicos().stream().map(servicoService::buscarEntidade).toList();
        if (pecas.isEmpty() && servicos.isEmpty()) {
            throw new DadosInvalidosException("A ordem de serviço deve ter ao menos uma peça ou um serviço");
        }
        OrdemServico ordemServico = OrdemServico.builder()
                .status(dto.getStatus() == null ? StatusOrdemServico.ABERTO : dto.getStatus())
                .pecas(new ArrayList<>(pecas))
                .servicos(new ArrayList<>(servicos))
                .build();
        return mapper.toDTO(repository.save(ordemServico));
    }

    public List<OrdemServicoDTO> listar(StatusOrdemServico status) {
        List<OrdemServico> ordens = status == null
                ? repository.findAllByOrderByCodigoAsc()
                : repository.findByStatusOrderByCodigoAsc(status);
        return ordens.stream().map(mapper::toDTO).toList();
    }

    public OrdemServicoDTO buscarPorCodigo(Long codigo) {
        return mapper.toDTO(buscarEntidade(codigo));
    }

    @Transactional
    public OrdemServicoDTO atualizarStatus(Long codigo, StatusOrdemServico status) {
        OrdemServico ordemServico = buscarEntidade(codigo);
        ordemServico.setStatus(status);
        return mapper.toDTO(repository.save(ordemServico));
    }

    @Transactional
    public void excluir(Long codigo) {
        repository.delete(buscarEntidade(codigo));
    }

    private OrdemServico buscarEntidade(Long codigo) {
        return repository.findById(codigo)
                .orElseThrow(() -> new OrdemServicoNaoEncontradaException(
                        "Ordem de serviço com código " + codigo + " não encontrada"));
    }
}
