package br.com.mecaniQA.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.mecaniQA.dto.ItemPedidoPecasDTO;
import br.com.mecaniQA.dto.PedidoPecasDTO;
import br.com.mecaniQA.exception.DadosInvalidosException;
import br.com.mecaniQA.exception.PedidoPecasNaoEncontradoException;
import br.com.mecaniQA.mapper.PedidoPecasMapper;
import br.com.mecaniQA.model.ItemPedidoPecas;
import br.com.mecaniQA.model.PedidoPecas;
import br.com.mecaniQA.model.StatusPedidoPecas;
import br.com.mecaniQA.repository.PedidoPecasRepository;

/**
 * Regras de negocio de Pedido de Pecas. Os itens sao gravados em cascata com o pedido (1:N).
 */
@Service
@Transactional(readOnly = true)
public class PedidoPecasService {

    private final PedidoPecasRepository repository;
    private final PecaService pecaService;
    private final PedidoPecasMapper mapper;

    public PedidoPecasService(PedidoPecasRepository repository, PecaService pecaService,
                              PedidoPecasMapper mapper) {
        this.repository = repository;
        this.pecaService = pecaService;
        this.mapper = mapper;
    }

    @Transactional
    public PedidoPecasDTO cadastrar(PedidoPecasDTO dto) {
        if (dto == null) {
            throw new DadosInvalidosException("O corpo da requisição é obrigatório");
        }
        PedidoPecas pedido = new PedidoPecas();
        pedido.setStatus(dto.getStatus() == null ? StatusPedidoPecas.ORCANDO : dto.getStatus());
        if (dto.getItens() != null) {
            dto.getItens().forEach(itemDto -> pedido.adicionarItem(criarItem(itemDto)));
        }
        return mapper.toDTO(repository.save(pedido));
    }

    public List<PedidoPecasDTO> listar(StatusPedidoPecas status) {
        List<PedidoPecas> pedidos = status == null
                ? repository.findAllByOrderByCodigoAsc()
                : repository.findByStatusOrderByCodigoAsc(status);
        return pedidos.stream().map(mapper::toDTO).toList();
    }

    public PedidoPecasDTO buscarPorCodigo(Long codigo) {
        return mapper.toDTO(buscarEntidade(codigo));
    }

    @Transactional
    public PedidoPecasDTO atualizarStatus(Long codigo, StatusPedidoPecas status) {
        PedidoPecas pedido = buscarEntidade(codigo);
        pedido.setStatus(status);
        return mapper.toDTO(repository.save(pedido));
    }

    @Transactional
    public PedidoPecasDTO adicionarItem(Long codigo, ItemPedidoPecasDTO itemDto) {
        PedidoPecas pedido = buscarEntidade(codigo);
        pedido.adicionarItem(criarItem(itemDto));
        return mapper.toDTO(repository.save(pedido));
    }

    @Transactional
    public void excluir(Long codigo) {
        repository.delete(buscarEntidade(codigo));
    }

    private ItemPedidoPecas criarItem(ItemPedidoPecasDTO dto) {
        if (dto == null) {
            throw new DadosInvalidosException("O item do pedido é obrigatório");
        }
        if (dto.getQuantidade() == null || dto.getQuantidade() <= 0) {
            throw new DadosInvalidosException("A quantidade do item deve ser maior que zero");
        }
        return mapper.toEntity(pecaService.buscarEntidade(dto.getCodigoPeca()), dto.getQuantidade());
    }

    private PedidoPecas buscarEntidade(Long codigo) {
        return repository.findById(codigo)
                .orElseThrow(() -> new PedidoPecasNaoEncontradoException(
                        "Pedido de peças com código " + codigo + " não encontrado"));
    }
}
