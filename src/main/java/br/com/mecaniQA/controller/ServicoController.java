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

import br.com.mecaniQA.dto.ServicoDTO;
import br.com.mecaniQA.request.ServicoRequest;
import br.com.mecaniQA.service.ServicoService;

/**
 * Endpoints REST de Servico. Conversa apenas com o ServicoService (via DTOs);
 * os erros sao tratados pelo GlobalExceptionHandler.
 */
@RestController
@RequestMapping("/api/servicos")
public class ServicoController {

    private final ServicoService service;

    public ServicoController(ServicoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ServicoDTO> cadastrar(@RequestBody ServicoRequest request) {
        ServicoDTO criado = service.cadastrar(request);
        return ResponseEntity.created(URI.create("/api/servicos/" + criado.getCodigo())).body(criado);
    }

    @GetMapping
    public ResponseEntity<List<ServicoDTO>> listar(@RequestParam(required = false) String nome) {
        return ResponseEntity.ok(service.listar(nome));
    }

    @GetMapping("/{codigo}")
    public ResponseEntity<ServicoDTO> buscarPorCodigo(@PathVariable Long codigo) {
        return ResponseEntity.ok(service.buscarPorCodigo(codigo));
    }

    @PutMapping("/{codigo}")
    public ResponseEntity<ServicoDTO> atualizar(@PathVariable Long codigo, @RequestBody ServicoRequest request) {
        return ResponseEntity.ok(service.atualizar(codigo, request));
    }

    @DeleteMapping("/{codigo}")
    public ResponseEntity<Void> excluir(@PathVariable Long codigo) {
        service.excluir(codigo);
        return ResponseEntity.noContent().build();
    }
}
