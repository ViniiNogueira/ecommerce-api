package com.vinicius.ecommerce.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "pedidos")
@Getter
@NoArgsConstructor
public class Pedido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "entregador_id")
    private Funcionario entregador;

    @Column(nullable = false)
    private Instant dataHora;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Setter
    private StatusPedido status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FormaPagamento formaPagamento;

    private String cep;
    private String nomeDestinatario;
    private String logradouro;
    private String numero;
    private String complemento;
    private String bairro;
    private String cidade;
    private String uf;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemPedido> itens = new ArrayList<>();

    public void preparar(Usuario usuario, FormaPagamento formaPagamento, String cep, String numero,
                         String complemento) {
        this.usuario = usuario;
        this.formaPagamento = formaPagamento;
        this.cep = cep;
        this.numero = numero;
        this.complemento = complemento;
        this.status = StatusPedido.AGUARDANDO_PAGAMENTO;
        this.dataHora = Instant.now();
    }

    public void adicionarItem(Produto produto, int quantidade, BigDecimal precoUnitario) {
        itens.add(ItemPedido.criar(this, produto, quantidade, precoUnitario));
    }

    public void copiarEndereco(Endereco endereco) {
        nomeDestinatario = endereco.getNomeDestinatario();
        cep = endereco.getCep();
        logradouro = endereco.getLogradouro();
        numero = endereco.getNumero();
        complemento = endereco.getComplemento();
        bairro = endereco.getBairro();
        cidade = endereco.getCidade();
        uf = endereco.getUf();
    }

    public void atribuirEntregador(Funcionario entregador) {
        this.entregador = entregador;
    }

    public BigDecimal calcularTotal() {
        return itens.stream().map(ItemPedido::calcularSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @PrePersist
    private void antesDePersistir() {
        if (dataHora == null) dataHora = Instant.now();
        if (status == null) status = StatusPedido.AGUARDANDO_PAGAMENTO;
    }
}
