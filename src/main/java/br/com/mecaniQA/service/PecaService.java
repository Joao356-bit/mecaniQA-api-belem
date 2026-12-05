package br.com.mecaniQA.service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.mecaniQA.dto.PecaDTO;
import br.com.mecaniQA.exception.CodigoBarrasDuplicadoException;
import br.com.mecaniQA.exception.DadosInvalidosException;
import br.com.mecaniQA.exception.PecaNaoEncontradaException;
import br.com.mecaniQA.exception.RecursoEmUsoException;
import br.com.mecaniQA.mapper.PecaMapper;
import br.com.mecaniQA.model.CategoriaPeca;
import br.com.mecaniQA.model.Peca;
import br.com.mecaniQA.repository.OrdemServicoRepository;
import br.com.mecaniQA.repository.PecaRepository;
import br.com.mecaniQA.repository.PedidoPecasRepository;
import br.com.mecaniQA.request.PecaRequest;

/**
 * Regras de negocio de Peca. Leituras em transacao somente leitura; escritas com @Transactional.
 */
@Service
@Transactional(readOnly = true)
public class PecaService {

    private final PecaRepository pecaRepository;
    private final OrdemServicoRepository ordemServicoRepository;
    private final PedidoPecasRepository pedidoPecasRepository;
    private final PecaMapper mapper;

    public PecaService(PecaRepository pecaRepository, OrdemServicoRepository ordemServicoRepository,
                       PedidoPecasRepository pedidoPecasRepository, PecaMapper mapper) {
        this.pecaRepository = pecaRepository;
        this.ordemServicoRepository = ordemServicoRepository;
        this.pedidoPecasRepository = pedidoPecasRepository;
        this.mapper = mapper;
    }

    @Transactional
    public PecaDTO cadastrar(PecaRequest request) {
        validarCadastro(request);
        if (pecaRepository.existsByCodigoBarras(request.getCodigoBarras().trim())) {
            throw new CodigoBarrasDuplicadoException(
                    "Já existe uma peça com o código de barras " + request.getCodigoBarras());
        }
        Peca peca = mapper.toEntity(request);
        LocalDateTime agora = agora();
        peca.setDataCadastro(agora);
        peca.setUltimaAtualizacao(agora);
        return mapper.toDTO(pecaRepository.save(peca));
    }

    public List<PecaDTO> listar(CategoriaPeca categoria) {
        List<Peca> pecas = categoria == null
                ? pecaRepository.findAllByOrderByCodigoAsc()
                : pecaRepository.findByCategoriaOrderByCodigoAsc(categoria);
        return pecas.stream().map(mapper::toDTO).toList();
    }

    public PecaDTO buscarPorCodigo(Long codigo) {
        return mapper.toDTO(buscarEntidade(codigo));
    }

    /** Atualiza preco de custo, preco de venda e estoque (mesmo contrato da OAT 2). */
    @Transactional
    public PecaDTO atualizar(Long codigo, PecaRequest request) {
        Peca peca = buscarEntidade(codigo);
        if (request == null) {
            throw new DadosInvalidosException("O corpo da requisição é obrigatório");
        }
        validarValores(request.getQuantidadeEstoque(), request.getPrecoCusto(), request.getPrecoVenda());
        peca.setPrecoCusto(request.getPrecoCusto());
        peca.setPrecoVenda(request.getPrecoVenda());
        peca.setQuantidadeEstoque(request.getQuantidadeEstoque());
        peca.setUltimaAtualizacao(agora());
        return mapper.toDTO(pecaRepository.save(peca));
    }

    @Transactional
    public void excluir(Long codigo) {
        Peca peca = buscarEntidade(codigo);
        if (ordemServicoRepository.existsByPecas_Codigo(codigo)
                || pedidoPecasRepository.existeItemComPeca(codigo)) {
            throw new RecursoEmUsoException(
                    "A peça " + codigo + " está vinculada a uma ordem de serviço ou pedido e não pode ser excluída");
        }
        pecaRepository.delete(peca);
    }

    /** Usado pelos services de Ordem de Servico e Pedido para montar os relacionamentos. */
    public Peca buscarEntidade(Long codigo) {
        if (codigo == null) {
            throw new DadosInvalidosException("O código da peça é obrigatório");
        }
        return pecaRepository.findById(codigo)
                .orElseThrow(() -> new PecaNaoEncontradaException("Peça com código " + codigo + " não encontrada"));
    }

    private void validarCadastro(PecaRequest r) {
        if (r == null) {
            throw new DadosInvalidosException("O corpo da requisição é obrigatório");
        }
        if (vazio(r.getCodigoBarras()) || !r.getCodigoBarras().trim().matches("\\d{8,14}")) {
            throw new DadosInvalidosException("O código de barras deve ter de 8 a 14 dígitos numéricos");
        }
        if (vazio(r.getFornecedor())) {
            throw new DadosInvalidosException("O fornecedor é obrigatório");
        }
        if (r.getCategoria() == null) {
            throw new DadosInvalidosException("A categoria é obrigatória");
        }
        validarValores(r.getQuantidadeEstoque(), r.getPrecoCusto(), r.getPrecoVenda());
    }

    private void validarValores(Integer estoque, Double precoCusto, Double precoVenda) {
        if (estoque == null || estoque < 0) {
            throw new DadosInvalidosException("A quantidade em estoque deve ser zero ou maior");
        }
        if (precoCusto == null || precoCusto <= 0) {
            throw new DadosInvalidosException("O preço de custo deve ser maior que zero");
        }
        if (precoVenda == null || precoVenda < precoCusto) {
            throw new DadosInvalidosException("O preço de venda não pode ser menor que o preço de custo");
        }
    }

    private static LocalDateTime agora() {
        return LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
    }

    private static boolean vazio(String texto) {
        return texto == null || texto.isBlank();
    }
}
