package br.com.mecaniQA.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedido_pecas")
public class PedidoPecas {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codigo")
    private Long codigo;
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private StatusPedidoPecas status;
    /** Itens do pedido (1:N). O pedido e dono do ciclo de vida dos itens. */
    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("codigo ASC")
    private List<ItemPedidoPecas> itens;

    public PedidoPecas() {
        this.itens = new ArrayList<>();
    }

    public PedidoPecas(Long codigo,
                       StatusPedidoPecas status,
                       List<ItemPedidoPecas> itens) {

        this.codigo = codigo;
        this.status = status;
        this.itens = new ArrayList<>();
        setItens(itens);
    }

    public Long getCodigo() {
        return codigo;
    }

    public void setCodigo(Long codigo) {
        this.codigo = codigo;
    }

    public StatusPedidoPecas getStatus() {
        return status;
    }

    public void setStatus(StatusPedidoPecas status) {
        this.status = status;
    }

    public List<ItemPedidoPecas> getItens() {
        return itens;
    }

    public void setItens(List<ItemPedidoPecas> itens) {
        this.itens.clear();
        if (itens != null) {
            itens.forEach(this::adicionarItem);
        }
    }

    public void adicionarItem(ItemPedidoPecas item) {
        item.setPedido(this);
        itens.add(item);
    }
}