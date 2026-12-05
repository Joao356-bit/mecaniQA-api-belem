package br.com.mecaniQA.mapper;

import org.springframework.stereotype.Component;

import br.com.mecaniQA.dto.ItemPedidoPecasDTO;
import br.com.mecaniQA.dto.PedidoPecasDTO;
import br.com.mecaniQA.model.ItemPedidoPecas;
import br.com.mecaniQA.model.Peca;
import br.com.mecaniQA.model.PedidoPecas;

/**
 * Converte PedidoPecas e seus itens em DTOs. Bean gerenciado pelo Spring.
 */
@Component
public class PedidoPecasMapper {

    public PedidoPecasDTO toDTO(PedidoPecas pedido) {
        PedidoPecasDTO dto = new PedidoPecasDTO();
        dto.setCodigo(pedido.getCodigo());
        dto.setStatus(pedido.getStatus());
        dto.setItens(pedido.getItens().stream().map(this::toDTO).toList());
        return dto;
    }

    public ItemPedidoPecasDTO toDTO(ItemPedidoPecas item) {
        ItemPedidoPecasDTO dto = new ItemPedidoPecasDTO();
        dto.setCodigoPeca(item.getPeca().getCodigo());
        dto.setQuantidade(item.getQuantidade());
        return dto;
    }

    public ItemPedidoPecas toEntity(Peca peca, Integer quantidade) {
        return new ItemPedidoPecas(peca, quantidade);
    }
}
