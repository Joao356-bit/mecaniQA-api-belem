package br.com.mecaniQA.service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.mecaniQA.dto.ServicoDTO;
import br.com.mecaniQA.exception.DadosInvalidosException;
import br.com.mecaniQA.exception.RecursoEmUsoException;
import br.com.mecaniQA.exception.ServicoNaoEncontradoException;
import br.com.mecaniQA.mapper.ServicoMapper;
import br.com.mecaniQA.model.Servico;
import br.com.mecaniQA.repository.OrdemServicoRepository;
import br.com.mecaniQA.repository.ServicoRepository;
import br.com.mecaniQA.request.ServicoRequest;

/**
 * Regras de negocio de Servico. Leituras em transacao somente leitura; escritas com @Transactional.
 */
@Service
@Transactional(readOnly = true)
public class ServicoService {

    private final ServicoRepository servicoRepository;
    private final OrdemServicoRepository ordemServicoRepository;
    private final ServicoMapper mapper;

    public ServicoService(ServicoRepository servicoRepository, OrdemServicoRepository ordemServicoRepository,
                          ServicoMapper mapper) {
        this.servicoRepository = servicoRepository;
        this.ordemServicoRepository = ordemServicoRepository;
        this.mapper = mapper;
    }

    @Transactional
    public ServicoDTO cadastrar(ServicoRequest request) {
        if (request == null) {
            throw new DadosInvalidosException("O corpo da requisição é obrigatório");
        }
        if (request.getNome() == null || request.getNome().trim().length() < 3
                || request.getNome().trim().length() > 100) {
            throw new DadosInvalidosException("O nome do serviço deve ter entre 3 e 100 caracteres");
        }
        validarValores(request.getTempoEstimadoMinutos(), request.getCusto());
        Servico servico = mapper.toEntity(request);
        LocalDateTime agora = agora();
        servico.setDataCriacao(agora);
        servico.setUltimaAtualizacao(agora);
        return mapper.toDTO(servicoRepository.save(servico));
    }

    public List<ServicoDTO> listar(String nome) {
        List<Servico> servicos = nome == null || nome.isBlank()
                ? servicoRepository.findAllByOrderByCodigoAsc()
                : servicoRepository.findByNomeContainingIgnoreCaseOrderByCodigoAsc(nome.trim());
        return servicos.stream().map(mapper::toDTO).toList();
    }

    public ServicoDTO buscarPorCodigo(Long codigo) {
        return mapper.toDTO(buscarEntidade(codigo));
    }

    /** Atualiza tempo estimado e custo (mesmo contrato da OAT 2). */
    @Transactional
    public ServicoDTO atualizar(Long codigo, ServicoRequest request) {
        Servico servico = buscarEntidade(codigo);
        if (request == null) {
            throw new DadosInvalidosException("O corpo da requisição é obrigatório");
        }
        validarValores(request.getTempoEstimadoMinutos(), request.getCusto());
        servico.setTempoEstimadoMinutos(request.getTempoEstimadoMinutos());
        servico.setCusto(request.getCusto());
        servico.setUltimaAtualizacao(agora());
        return mapper.toDTO(servicoRepository.save(servico));
    }

    @Transactional
    public void excluir(Long codigo) {
        Servico servico = buscarEntidade(codigo);
        if (ordemServicoRepository.existsByServicos_Codigo(codigo)) {
            throw new RecursoEmUsoException(
                    "O serviço " + codigo + " está vinculado a uma ordem de serviço e não pode ser excluído");
        }
        servicoRepository.delete(servico);
    }

    /** Usado pelo OrdemServicoService para montar o relacionamento. */
    public Servico buscarEntidade(Long codigo) {
        if (codigo == null) {
            throw new DadosInvalidosException("O código do serviço é obrigatório");
        }
        return servicoRepository.findById(codigo)
                .orElseThrow(() -> new ServicoNaoEncontradoException("Serviço com código " + codigo + " não encontrado"));
    }

    private void validarValores(Integer tempo, Double custo) {
        if (tempo == null || tempo <= 0) {
            throw new DadosInvalidosException("O tempo estimado deve ser maior que zero minuto");
        }
        if (custo == null || custo < 0) {
            throw new DadosInvalidosException("O custo deve ser zero ou maior");
        }
    }

    private static LocalDateTime agora() {
        return LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
    }
}
