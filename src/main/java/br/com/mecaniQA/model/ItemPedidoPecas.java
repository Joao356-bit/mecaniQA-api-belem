package br.com.mecaniQA.model;

import jakarta.persistence.*;

@Entity
@Table(name = "item_pedido_pecas")
public class ItemPedidoPecas {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codigo")
    private Long codigo;

    /** Pedido ao qual o item pertence (N:1, lado dono da FK pedido_codigo). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_codigo", nullable = false,
            foreignKey = @ForeignKey(name = "fk_item_pedido_pedido"))
    private PedidoPecas pedido;

    /** Peca pedida (N:1). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "peca_codigo", nullable = false,
            foreignKey = @ForeignKey(name = "fk_item_pedido_peca"))
    private Peca peca;
    @Column(name = "quantidade", nullable = false)
    private Integer quantidade;

    public ItemPedidoPecas() {
    }

    public ItemPedidoPecas(Peca peca, Integer quantidade) {
        this.peca = peca;
        this.quantidade = quantidade;
    }

    public Peca getPeca() {
        return peca;
    }

    public void setPeca(Peca peca) {
        this.peca = peca;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }

    public Long getCodigo() {
        return codigo;
    }

    public PedidoPecas getPedido() {
        return pedido;
    }

    public void setPedido(PedidoPecas pedido) {
        this.pedido = pedido;
    }
}
