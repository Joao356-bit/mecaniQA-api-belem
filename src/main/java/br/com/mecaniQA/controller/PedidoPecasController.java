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

import br.com.mecaniQA.dto.ItemPedidoPecasDTO;
import br.com.mecaniQA.dto.PedidoPecasDTO;
import br.com.mecaniQA.model.StatusPedidoPecas;
import br.com.mecaniQA.service.PedidoPecasService;

/**
 * Endpoints REST de Pedido de Pecas. Conversa apenas com o PedidoPecasService (via DTOs);
 * os erros sao tratados pelo GlobalExceptionHandler.
 */
@RestController
@RequestMapping("/api/pedidos-pecas")
public class PedidoPecasController {

    private final PedidoPecasService service;

    public PedidoPecasController(PedidoPecasService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<PedidoPecasDTO> cadastrar(@RequestBody PedidoPecasDTO dto) {
        PedidoPecasDTO criado = service.cadastrar(dto);
        return ResponseEntity.created(URI.create("/api/pedidos-pecas/" + criado.getCodigo())).body(criado);
    }

    @GetMapping
    public ResponseEntity<List<PedidoPecasDTO>> listar(@RequestParam(required = false) StatusPedidoPecas status) {
        return ResponseEntity.ok(service.listar(status));
    }

    @GetMapping("/{codigo}")
    public ResponseEntity<PedidoPecasDTO> buscarPorCodigo(@PathVariable Long codigo) {
        return ResponseEntity.ok(service.buscarPorCodigo(codigo));
    }

    @PutMapping("/{codigo}/status")
    public ResponseEntity<PedidoPecasDTO> atualizarStatus(@PathVariable Long codigo,
                                                          @RequestParam StatusPedidoPecas status) {
        return ResponseEntity.ok(service.atualizarStatus(codigo, status));
    }

    @PostMapping("/{codigo}/itens")
    public ResponseEntity<PedidoPecasDTO> adicionarItem(@PathVariable Long codigo,
                                                        @RequestBody ItemPedidoPecasDTO dto) {
        return ResponseEntity.ok(service.adicionarItem(codigo, dto));
    }

    @DeleteMapping("/{codigo}")
    public ResponseEntity<Void> excluir(@PathVariable Long codigo) {
        service.excluir(codigo);
        return ResponseEntity.noContent().build();
    }
}
