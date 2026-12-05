package br.com.mecaniQA.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ordem_servico")
public class OrdemServico {

    /** Construtor padrao exigido pelo JPA (a aplicacao usa o Builder). */
    protected OrdemServico() {
        this.pecas = new ArrayList<>();
        this.servicos = new ArrayList<>();
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codigo")
    private Long codigo;
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private StatusOrdemServico status;
    /** Pecas utilizadas na ordem de servico (N:N). */
    @ManyToMany
    @JoinTable(name = "ordem_servico_peca",
            joinColumns = @JoinColumn(name = "ordem_servico_codigo", foreignKey = @ForeignKey(name = "fk_os_peca_ordem")),
            inverseJoinColumns = @JoinColumn(name = "peca_codigo", foreignKey = @ForeignKey(name = "fk_os_peca_peca")))
    private List<Peca> pecas;
    /** Servicos executados na ordem de servico (N:N). */
    @ManyToMany
    @JoinTable(name = "ordem_servico_servico",
            joinColumns = @JoinColumn(name = "ordem_servico_codigo", foreignKey = @ForeignKey(name = "fk_os_servico_ordem")),
            inverseJoinColumns = @JoinColumn(name = "servico_codigo", foreignKey = @ForeignKey(name = "fk_os_servico_servico")))
    private List<Servico> servicos;

    private OrdemServico(Builder builder) {
        this.codigo = builder.codigo;
        this.status = builder.status;
        this.pecas = builder.pecas;
        this.servicos = builder.servicos;
    }

    public static Builder builder() {
        return new Builder();
    }

    public Long getCodigo() {
        return codigo;
    }

    public void setCodigo(Long codigo) {
        this.codigo = codigo;
    }

    public StatusOrdemServico getStatus() {
        return status;
    }

    public void setStatus(StatusOrdemServico status) {
        this.status = status;
    }

    public List<Peca> getPecas() {
        return pecas;
    }

    public void setPecas(List<Peca> pecas) {
        this.pecas = pecas;
    }

    public List<Servico> getServicos() {
        return servicos;
    }

    public void setServicos(List<Servico> servicos) {
        this.servicos = servicos;
    }

    public static class Builder {

        private Long codigo;
        private StatusOrdemServico status;
        private List<Peca> pecas = new ArrayList<>();
        private List<Servico> servicos = new ArrayList<>();

        public Builder codigo(Long codigo) {
            this.codigo = codigo;
            return this;
        }

        public Builder status(StatusOrdemServico status) {
            this.status = status;
            return this;
        }

        public Builder pecas(List<Peca> pecas) {
            this.pecas = pecas;
            return this;
        }

        public Builder servicos(List<Servico> servicos) {
            this.servicos = servicos;
            return this;
        }

        public OrdemServico build() {
            return new OrdemServico(this);
        }
    }
}