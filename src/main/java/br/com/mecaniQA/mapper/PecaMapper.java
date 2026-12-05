package br.com.mecaniQA.mapper;

import org.springframework.stereotype.Component;

import br.com.mecaniQA.dto.PecaDTO;
import br.com.mecaniQA.model.Peca;
import br.com.mecaniQA.request.PecaRequest;

/**
 * Converte entre Peca e seus DTOs. Bean gerenciado pelo Spring.
 */
@Component
public class PecaMapper {

    public PecaDTO toDTO(Peca peca) {
        PecaDTO dto = new PecaDTO();
        dto.setCodigo(peca.getCodigo());
        dto.setCodigoBarras(peca.getCodigoBarras());
        dto.setFornecedor(peca.getFornecedor());
        dto.setQuantidadeEstoque(peca.getQuantidadeEstoque());
        dto.setPrecoCusto(peca.getPrecoCusto());
        dto.setPrecoVenda(peca.getPrecoVenda());
        dto.setTamanho(peca.getTamanho());
        dto.setCor(peca.getCor());
        dto.setCategoria(peca.getCategoria());
        return dto;
    }

    public Peca toEntity(PecaRequest request) {
        Peca peca = new Peca();
        peca.setCodigoBarras(request.getCodigoBarras().trim());
        peca.setFornecedor(request.getFornecedor().trim());
        peca.setQuantidadeEstoque(request.getQuantidadeEstoque());
        peca.setPrecoCusto(request.getPrecoCusto());
        peca.setPrecoVenda(request.getPrecoVenda());
        peca.setTamanho(request.getTamanho());
        peca.setCor(request.getCor());
        peca.setCategoria(request.getCategoria());
        return peca;
    }
}
