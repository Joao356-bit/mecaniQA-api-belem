package br.com.mecaniQA.mapper;

import org.springframework.stereotype.Component;

import br.com.mecaniQA.dto.OrdemServicoDTO;
import br.com.mecaniQA.model.OrdemServico;
import br.com.mecaniQA.model.Peca;
import br.com.mecaniQA.model.Servico;

/**
 * Converte OrdemServico em DTO (pecas e servicos viram listas de codigos).
 * A montagem da entidade a partir dos codigos fica no OrdemServicoService, que acessa os repositorios.
 */
@Component
public class OrdemServicoMapper {

    public OrdemServicoDTO toDTO(OrdemServico ordemServico) {
        OrdemServicoDTO dto = new OrdemServicoDTO();
        dto.setCodigo(ordemServico.getCodigo());
        dto.setStatus(ordemServico.getStatus());
        dto.setPecas(ordemServico.getPecas().stream().map(Peca::getCodigo).toList());
        dto.setServicos(ordemServico.getServicos().stream().map(Servico::getCodigo).toList());
        return dto;
    }
}
