package br.com.mecaniQA.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.mecaniQA.dto.OrdemServicoDTO;
import br.com.mecaniQA.model.StatusOrdemServico;
import br.com.mecaniQA.service.OrdemServicoService;

/**
 * Endpoints REST de Ordem de Servico. Conversa apenas com o OrdemServicoService (via DTOs);
 * os erros sao tratados pelo GlobalExceptionHandler.
 */
@RestController
@RequestMapping("/api/ordens-servico")
public class OrdemServicoController {

    private final OrdemServicoService service;

    public OrdemServicoController(OrdemServicoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<OrdemServicoDTO> cadastrar(@RequestBody OrdemServicoDTO dto) {
        OrdemServicoDTO criada = service.cadastrar(dto);
        return ResponseEntity.created(URI.create("/api/ordens-servico/" + criada.getCodigo())).body(criada);
    }

    @GetMapping
    public ResponseEntity<List<OrdemServicoDTO>> listar(@RequestParam(required = false) StatusOrdemServico status) {
        return ResponseEntity.ok(service.listar(status));
    }

    @GetMapping("/{codigo}")
    public ResponseEntity<OrdemServicoDTO> buscarPorCodigo(@PathVariable Long codigo) {
        return ResponseEntity.ok(service.buscarPorCodigo(codigo));
    }

    @PutMapping("/{codigo}/status")
    public ResponseEntity<OrdemServicoDTO> atualizarStatus(@PathVariable Long codigo,
                                                           @RequestParam StatusOrdemServico status) {
        return ResponseEntity.ok(service.atualizarStatus(codigo, status));
    }

    @DeleteMapping("/{codigo}")
    public ResponseEntity<Void> excluir(@PathVariable Long codigo) {
        service.excluir(codigo);
        return ResponseEntity.noContent().build();
    }
}
