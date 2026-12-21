package com.vinicius.ecommerce.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.vinicius.ecommerce.dto.request.PedidoRequest;
import com.vinicius.ecommerce.dto.response.PedidoResumoResponse;
import com.vinicius.ecommerce.dto.response.ProdutoMaisVendidoResponse;
import com.vinicius.ecommerce.entity.Carrinho;
import com.vinicius.ecommerce.entity.Endereco;
import com.vinicius.ecommerce.entity.Funcionario;
import com.vinicius.ecommerce.entity.Cargo;
import com.vinicius.ecommerce.entity.FormaPagamento;
import com.vinicius.ecommerce.entity.ItemCarrinho;
import com.vinicius.ecommerce.entity.Pedido;
import com.vinicius.ecommerce.entity.Produto;
import com.vinicius.ecommerce.entity.Role;
import com.vinicius.ecommerce.entity.StatusPedido;
import com.vinicius.ecommerce.entity.Usuario;
import com.vinicius.ecommerce.exception.BusinessException;
import com.vinicius.ecommerce.exception.ResourceNotFoundException;
import com.vinicius.ecommerce.repository.CarrinhoRepository;
import com.vinicius.ecommerce.repository.EnderecoRepository;
import com.vinicius.ecommerce.repository.FuncionarioRepository;
import com.vinicius.ecommerce.repository.ItemPedidoRepository;
import com.vinicius.ecommerce.repository.PedidoRepository;
import com.vinicius.ecommerce.repository.ProdutoRepository;
import com.vinicius.ecommerce.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {
    @Mock private PedidoRepository pedidoRepository;
    @Mock private ItemPedidoRepository itemPedidoRepository;
    @Mock private CarrinhoRepository carrinhoRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private ProdutoRepository produtoRepository;
    @Mock private EnderecoRepository enderecoRepository;
    @Mock private FuncionarioRepository funcionarioRepository;
    @InjectMocks private PedidoService pedidoService;

    @Test
    void checkoutOrdenaProdutosUsaSnapshotERemoveSomenteSelecionados() {
        Usuario usuario = usuario(1L);
        Carrinho carrinho = new Carrinho();
        carrinho.setUsuario(usuario);
        Produto maiorId = produto(20L, "12.50");
        Produto menorId = produto(10L, "3.25");
        Produto naoSelecionado = produto(15L, "99.00");
        carrinho.adicionar(maiorId, 2);
        carrinho.adicionar(naoSelecionado, 1);
        carrinho.adicionar(menorId, 3);
        ItemCarrinho mantido = carrinho.getItens().get(1);
        mantido.setSelecionado(false);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(enderecoRepository.findByIdAndUsuarioIdAndAtivoTrue(5L, 1L))
                .thenReturn(Optional.of(endereco(usuario)));
        when(carrinhoRepository.buscarComItensEProdutosPorUsuarioId(1L)).thenReturn(Optional.of(carrinho));
        when(produtoRepository.baixarEstoque(10L, 3)).thenReturn(1);
        when(produtoRepository.baixarEstoque(20L, 2)).thenReturn(1);
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(invocation -> {
            Pedido pedido = invocation.getArgument(0);
            pedido.setId(100L);
            return pedido;
        });
        when(carrinhoRepository.save(carrinho)).thenReturn(carrinho);

        var response = pedidoService.checkout(1L, pedidoRequest());

        assertEquals(100L, response.id());
        assertEquals(StatusPedido.AGUARDANDO_PAGAMENTO, response.status());
        assertEquals(List.of(10L, 20L), response.itens().stream().map(i -> i.produtoId()).toList());
        assertEquals(new BigDecimal("3.25"), response.itens().getFirst().precoUnitario());
        assertEquals(new BigDecimal("34.75"), response.total());
        assertEquals("01000000", response.cep());
        assertEquals("Praça da Sé", response.logradouro());
        assertEquals("42", response.numero());
        assertEquals("apto 3", response.complemento());
        assertEquals(List.of(mantido), carrinho.getItens());
        InOrder ordem = inOrder(produtoRepository);
        ordem.verify(produtoRepository).baixarEstoque(10L, 3);
        ordem.verify(produtoRepository).baixarEstoque(20L, 2);
        verify(carrinhoRepository).save(carrinho);
    }

    @Test
    void checkoutSemItemSelecionadoLanca409() {
        Usuario usuario = usuario(1L);
        Carrinho carrinho = new Carrinho();
        carrinho.setUsuario(usuario);
        carrinho.adicionar(produto(10L, "5.00"), 1);
        carrinho.getItens().getFirst().setSelecionado(false);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(enderecoRepository.findByIdAndUsuarioIdAndAtivoTrue(5L, 1L))
                .thenReturn(Optional.of(endereco(usuario)));
        when(carrinhoRepository.buscarComItensEProdutosPorUsuarioId(1L)).thenReturn(Optional.of(carrinho));

        assertThrows(BusinessException.class, () -> pedidoService.checkout(1L, pedidoRequest()));
        verify(produtoRepository, never()).baixarEstoque(anyLong(), anyInt());
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void checkoutEstoqueInsuficienteLanca409() {
        Usuario usuario = usuario(1L);
        Carrinho carrinho = new Carrinho();
        carrinho.setUsuario(usuario);
        carrinho.adicionar(produto(10L, "5.00"), 1);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(enderecoRepository.findByIdAndUsuarioIdAndAtivoTrue(5L, 1L))
                .thenReturn(Optional.of(endereco(usuario)));
        when(carrinhoRepository.buscarComItensEProdutosPorUsuarioId(1L)).thenReturn(Optional.of(carrinho));
        when(produtoRepository.baixarEstoque(10L, 1)).thenReturn(0);

        assertThrows(BusinessException.class, () -> pedidoService.checkout(1L, pedidoRequest()));
        verify(pedidoRepository, never()).save(any());
        verify(carrinhoRepository, never()).save(any());
    }

    @Test
    void checkoutEnderecoInexistenteRetorna404AntesDeLerCarrinho() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario(1L)));
        when(enderecoRepository.findByIdAndUsuarioIdAndAtivoTrue(5L, 1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> pedidoService.checkout(1L, pedidoRequest()));

        verify(carrinhoRepository, never()).buscarComItensEProdutosPorUsuarioId(1L);
    }

    @Test
    void listaPedidosPaginadosDoUsuario() {
        Usuario usuario = usuario(1L);
        PageRequest pagina = PageRequest.of(0, 10);
        PedidoResumoResponse resumo = new PedidoResumoResponse(100L, 1L, "Ana", java.time.Instant.now(),
                StatusPedido.PREPARANDO, FormaPagamento.PIX, null, null, new BigDecimal("8.00"));
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(pedidoRepository.buscarResumosDoUsuario(1L, pagina))
                .thenReturn(new PageImpl<>(List.of(resumo), pagina, 1));

        var resultado = pedidoService.listarDoUsuario(1L, pagina);

        assertEquals(1, resultado.getTotalElements());
        assertEquals(new BigDecimal("8.00"), resultado.getContent().getFirst().total());
    }

    @Test
    void detalhaPedidoEEscondePedidoDeOutroUsuario() {
        Usuario usuario = usuario(1L);
        Pedido pedido = pedido(usuario, 100L, StatusPedido.AGUARDANDO_PAGAMENTO,
                produto(10L, "5.00"), 2, new BigDecimal("4.00"));
        when(pedidoRepository.buscarDetalhadoDoUsuario(1L, 100L)).thenReturn(Optional.of(pedido));

        assertEquals(new BigDecimal("8.00"), pedidoService.buscarDoUsuario(1L, 100L).total());
        when(pedidoRepository.buscarDetalhadoDoUsuario(2L, 100L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> pedidoService.buscarDoUsuario(2L, 100L));
    }

    @Test
    void cancelaPedidoEDevolveEstoqueEmOrdemDeProduto() {
        Usuario usuario = usuario(1L);
        Pedido pedido = new Pedido();
        pedido.setId(100L);
        pedido.preparar(usuario, FormaPagamento.PIX, "01000000", "1", null);
        pedido.adicionarItem(produto(20L, "4.00"), 2, new BigDecimal("4.00"));
        pedido.adicionarItem(produto(10L, "3.00"), 1, new BigDecimal("3.00"));
        when(pedidoRepository.buscarDetalhadoDoUsuario(1L, 100L)).thenReturn(Optional.of(pedido));
        when(pedidoRepository.atualizarStatusSeAtual(100L,
                StatusPedido.AGUARDANDO_PAGAMENTO, StatusPedido.CANCELADO)).thenReturn(1);
        when(produtoRepository.devolverEstoque(10L, 1)).thenReturn(1);
        when(produtoRepository.devolverEstoque(20L, 2)).thenReturn(1);

        pedidoService.cancelarDoUsuario(1L, 100L);

        InOrder ordem = inOrder(pedidoRepository, produtoRepository);
        ordem.verify(pedidoRepository).atualizarStatusSeAtual(100L,
                StatusPedido.AGUARDANDO_PAGAMENTO, StatusPedido.CANCELADO);
        ordem.verify(produtoRepository).devolverEstoque(10L, 1);
        ordem.verify(produtoRepository).devolverEstoque(20L, 2);
    }

    @Test
    void rejeitaCancelamentoForaDoStatusInicial() {
        Pedido pedido = pedido(usuario(1L), 100L, StatusPedido.EM_ENTREGA,
                produto(10L, "5.00"), 1, new BigDecimal("5.00"));
        when(pedidoRepository.buscarDetalhadoDoUsuario(1L, 100L)).thenReturn(Optional.of(pedido));

        assertThrows(BusinessException.class, () -> pedidoService.cancelarDoUsuario(1L, 100L));
        verify(pedidoRepository, never()).atualizarStatusSeAtual(any(), any(), any());
        verify(produtoRepository, never()).devolverEstoque(anyLong(), anyInt());
    }

    @Test
    void gerenteAvancaStatusPermitidoERejeitaTransicaoInvalida() {
        Pedido aguardando = pedido(usuario(1L), 100L, StatusPedido.AGUARDANDO_PAGAMENTO,
                produto(10L, "5.00"), 1, new BigDecimal("5.00"));
        when(pedidoRepository.buscarDetalhadoPorId(100L)).thenReturn(Optional.of(aguardando));
        when(pedidoRepository.atualizarStatusSeAtual(100L,
                StatusPedido.AGUARDANDO_PAGAMENTO, StatusPedido.PREPARANDO)).thenReturn(1);

        pedidoService.atualizarStatusGerente(100L, StatusPedido.PREPARANDO);

        Pedido concluidoDireto = pedido(usuario(1L), 101L, StatusPedido.AGUARDANDO_PAGAMENTO,
                produto(11L, "2.00"), 1, new BigDecimal("2.00"));
        when(pedidoRepository.buscarDetalhadoPorId(101L)).thenReturn(Optional.of(concluidoDireto));
        assertThrows(BusinessException.class,
                () -> pedidoService.atualizarStatusGerente(101L, StatusPedido.CONCLUIDO));
    }

    @Test
    void relatorioMaisVendidosUsaLimiteSolicitado() {
        PageRequest limite = PageRequest.of(0, 5);
        List<ProdutoMaisVendidoResponse> esperados = List.of(
                new ProdutoMaisVendidoResponse(10L, "Livro", 12L, new BigDecimal("90.00")));
        when(itemPedidoRepository.maisVendidos(StatusPedido.CANCELADO, limite)).thenReturn(esperados);

        assertEquals(esperados, pedidoService.maisVendidos(5));
        verify(itemPedidoRepository).maisVendidos(StatusPedido.CANCELADO, limite);
    }

    @Test
    void atribuiEntregadorValidoEPermiteSubstituicaoDurantePreparacao() {
        Pedido pedido = pedido(usuario(1L), 200L, StatusPedido.PREPARANDO,
                produto(10L, "5.00"), 1, new BigDecimal("5.00"));
        Funcionario primeiro = funcionario(7L, Role.ENTREGADOR, true, true);
        Funcionario substituto = funcionario(8L, Role.ENTREGADOR, true, true);
        when(pedidoRepository.buscarDetalhadoPorId(200L)).thenReturn(Optional.of(pedido));
        when(funcionarioRepository.findWithUsuarioAndCargoById(7L)).thenReturn(Optional.of(primeiro));
        when(funcionarioRepository.findWithUsuarioAndCargoById(8L)).thenReturn(Optional.of(substituto));
        when(pedidoRepository.save(pedido)).thenReturn(pedido);

        pedidoService.atribuirEntregador(200L, 7L);
        pedidoService.atribuirEntregador(200L, 8L);

        assertEquals(8L, pedido.getEntregador().getId());
        verify(pedidoRepository, org.mockito.Mockito.times(2)).save(pedido);
    }

    @Test
    void funcionarioInexistenteRetorna404() {
        Pedido pedido = pedido(usuario(1L), 200L, StatusPedido.PREPARANDO,
                produto(10L, "5.00"), 1, new BigDecimal("5.00"));
        when(pedidoRepository.buscarDetalhadoPorId(200L)).thenReturn(Optional.of(pedido));
        when(funcionarioRepository.findWithUsuarioAndCargoById(7L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> pedidoService.atribuirEntregador(200L, 7L));
    }

    @Test
    void rejeitaUsuarioDoEntregadorInativo() {
        Pedido pedido = pedido(usuario(1L), 200L, StatusPedido.PREPARANDO,
                produto(10L, "5.00"), 1, new BigDecimal("5.00"));
        when(pedidoRepository.buscarDetalhadoPorId(200L)).thenReturn(Optional.of(pedido));
        when(funcionarioRepository.findWithUsuarioAndCargoById(7L))
                .thenReturn(Optional.of(funcionario(7L, Role.ENTREGADOR, true, false)));
        assertThrows(BusinessException.class, () -> pedidoService.atribuirEntregador(200L, 7L));
    }

    @Test
    void rejeitaAtribuicaoForaDePreparacao() {
        Pedido pedido = pedido(usuario(1L), 200L, StatusPedido.AGUARDANDO_PAGAMENTO,
                produto(10L, "5.00"), 1, new BigDecimal("5.00"));
        when(pedidoRepository.buscarDetalhadoPorId(200L)).thenReturn(Optional.of(pedido));
        assertThrows(BusinessException.class, () -> pedidoService.atribuirEntregador(200L, 7L));
        verify(funcionarioRepository, never()).findWithUsuarioAndCargoById(any());
    }

    @Test
    void bloqueiaEmEntregaQuandoEntregadorNaoEstaAtivo() {
        Pedido pedido = pedido(usuario(1L), 200L, StatusPedido.PREPARANDO,
                produto(10L, "5.00"), 1, new BigDecimal("5.00"));
        pedido.atribuirEntregador(funcionario(7L, Role.ENTREGADOR, false, true));
        when(pedidoRepository.buscarDetalhadoPorId(200L)).thenReturn(Optional.of(pedido));

        assertThrows(BusinessException.class,
                () -> pedidoService.atualizarStatusGerente(200L, StatusPedido.EM_ENTREGA));
        verify(pedidoRepository, never()).atualizarStatusSeAtual(any(), any(), any());
    }

    private PedidoRequest pedidoRequest() {
        return new PedidoRequest(FormaPagamento.PIX, 5L);
    }

    private Endereco endereco(Usuario usuario) {
        Endereco endereco = new Endereco();
        endereco.setId(5L);
        endereco.setUsuario(usuario);
        endereco.setNomeDestinatario("Ana");
        endereco.setCep("01000000");
        endereco.setLogradouro("Praça da Sé");
        endereco.setNumero("42");
        endereco.setComplemento("apto 3");
        endereco.setBairro("Sé");
        endereco.setCidade("São Paulo");
        endereco.setUf("SP");
        endereco.setAtivo(true);
        endereco.setPrincipal(true);
        return endereco;
    }

    private Funcionario funcionario(Long id, Role role, boolean ativo, boolean usuarioAtivo) {
        Usuario usuario = usuario(1L);
        usuario.setRole(role);
        usuario.setAtivo(usuarioAtivo);
        Cargo cargo = new Cargo();
        cargo.setId(3L);
        cargo.setNome("Entregador");
        cargo.setSalarioBase(new BigDecimal("3000.00"));
        Funcionario funcionario = new Funcionario();
        funcionario.setId(id);
        funcionario.setUsuario(usuario);
        funcionario.setCargo(cargo);
        funcionario.setAtivo(ativo);
        return funcionario;
    }

    private Usuario usuario(Long id) {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setCpf("12345678901");
        usuario.setNome("Ana");
        usuario.setEmail("ana@example.com");
        usuario.setSenha("hash");
        usuario.setDataNascimento(LocalDate.of(1990, 1, 1));
        usuario.setRole(Role.CLIENTE);
        usuario.setAtivo(true);
        return usuario;
    }

    private Produto produto(Long id, String preco) {
        Produto produto = new Produto();
        produto.setId(id);
        produto.setNome("Produto " + id);
        produto.setPreco(new BigDecimal(preco));
        produto.setEstoque(20);
        produto.setAtivo(true);
        return produto;
    }

    private Pedido pedido(Usuario usuario, Long id, StatusPedido status, Produto produto,
                          int quantidade, BigDecimal precoSnapshot) {
        Pedido pedido = new Pedido();
        pedido.setId(id);
        pedido.preparar(usuario, FormaPagamento.PIX, "01000000", "42", null);
        pedido.setStatus(status);
        pedido.adicionarItem(produto, quantidade, precoSnapshot);
        return pedido;
    }
}
