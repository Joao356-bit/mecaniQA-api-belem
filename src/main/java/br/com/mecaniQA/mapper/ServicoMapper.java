package br.com.mecaniQA.mapper;

import org.springframework.stereotype.Component;

import br.com.mecaniQA.dto.ServicoDTO;
import br.com.mecaniQA.model.Servico;
import br.com.mecaniQA.request.ServicoRequest;

/**
 * Converte entre Servico e seus DTOs. Bean gerenciado pelo Spring.
 */
@Component
public class ServicoMapper {

    public ServicoDTO toDTO(Servico servico) {
        ServicoDTO dto = new ServicoDTO();
        dto.setCodigo(servico.getCodigo());
        dto.setNome(servico.getNome());
        dto.setTempoEstimadoMinutos(servico.getTempoEstimadoMinutos());
        dto.setCusto(servico.getCusto());
        return dto;
    }

    public Servico toEntity(ServicoRequest request) {
        Servico servico = new Servico();
        servico.setNome(request.getNome().trim());
        servico.setTempoEstimadoMinutos(request.getTempoEstimadoMinutos());
        servico.setCusto(request.getCusto());
        return servico;
    }
}
