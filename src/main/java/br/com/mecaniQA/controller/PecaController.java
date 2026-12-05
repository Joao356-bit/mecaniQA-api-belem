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

import br.com.mecaniQA.dto.PecaDTO;
import br.com.mecaniQA.model.CategoriaPeca;
import br.com.mecaniQA.request.PecaRequest;
import br.com.mecaniQA.service.PecaService;

/**
 * Endpoints REST de Peca. Conversa apenas com o PecaService (via DTOs);
 * os erros sao tratados pelo GlobalExceptionHandler.
 */
@RestController
@RequestMapping("/api/pecas")
public class PecaController {

    private final PecaService service;

    public PecaController(PecaService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<PecaDTO> cadastrar(@RequestBody PecaRequest request) {
        PecaDTO criada = service.cadastrar(request);
        return ResponseEntity.created(URI.create("/api/pecas/" + criada.getCodigo())).body(criada);
    }

    @GetMapping
    public ResponseEntity<List<PecaDTO>> listar(@RequestParam(required = false) CategoriaPeca categoria) {
        return ResponseEntity.ok(service.listar(categoria));
    }

    @GetMapping("/{codigo}")
    public ResponseEntity<PecaDTO> buscarPorCodigo(@PathVariable Long codigo) {
        return ResponseEntity.ok(service.buscarPorCodigo(codigo));
    }

    @PutMapping("/{codigo}")
    public ResponseEntity<PecaDTO> atualizar(@PathVariable Long codigo, @RequestBody PecaRequest request) {
        return ResponseEntity.ok(service.atualizar(codigo, request));
    }

    @DeleteMapping("/{codigo}")
    public ResponseEntity<Void> excluir(@PathVariable Long codigo) {
        service.excluir(codigo);
        return ResponseEntity.noContent().build();
    }
}
