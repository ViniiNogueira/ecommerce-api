package com.vinicius.ecommerce.service;

import com.vinicius.ecommerce.dto.request.PedidoRequest;
import com.vinicius.ecommerce.dto.response.PedidoResponse;
import com.vinicius.ecommerce.dto.response.PedidoResumoResponse;
import com.vinicius.ecommerce.dto.response.ProdutoMaisVendidoResponse;
import com.vinicius.ecommerce.entity.Carrinho;
import com.vinicius.ecommerce.entity.Endereco;
import com.vinicius.ecommerce.entity.Funcionario;
import com.vinicius.ecommerce.entity.ItemCarrinho;
import com.vinicius.ecommerce.entity.ItemPedido;
import com.vinicius.ecommerce.entity.Pedido;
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
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PedidoService {
    private static final List<StatusPedido> PEDIDOS_EM_ANDAMENTO = List.of(
            StatusPedido.AGUARDANDO_PAGAMENTO, StatusPedido.PREPARANDO, StatusPedido.EM_ENTREGA);

    private final PedidoRepository pedidoRepository;
    private final ItemPedidoRepository itemPedidoRepository;
    private final CarrinhoRepository carrinhoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProdutoRepository produtoRepository;
    private final EnderecoRepository enderecoRepository;
    private final FuncionarioRepository funcionarioRepository;

    @Transactional
    public PedidoResponse checkout(Long usuarioId, PedidoRequest request) {
        carrinhoRepository.buscarParaCheckout(usuarioId)
                .orElseThrow(() -> new BusinessException("Carrinho não possui itens selecionados"));
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .filter(Usuario::isAtivo)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado: " + usuarioId));
        Endereco endereco = enderecoRepository
                .findByIdAndUsuarioIdAndAtivoTrue(request.enderecoId(), usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Endereço não encontrado: " + request.enderecoId()));
        Carrinho carrinho = carrinhoRepository.buscarComItensEProdutosPorUsuarioId(usuarioId)
                .orElseThrow(() -> new BusinessException("Carrinho não possui itens selecionados"));
        List<ItemCarrinho> selecionados = carrinho.getItens().stream()
                .filter(ItemCarrinho::isSelecionado)
                .sorted(Comparator.comparing(item -> item.getProduto().getId()))
                .toList();
        if (selecionados.isEmpty()) throw new BusinessException("Carrinho não possui itens selecionados");

        Pedido pedido = new Pedido();
        pedido.preparar(usuario, request.formaPagamento(), null, null, null);
        pedido.copiarEndereco(endereco);
        for (ItemCarrinho item : selecionados) {
            var produto = item.getProduto();
            if (!produto.isAtivo()) throw new BusinessException("Produto inativo: " + produto.getId());
            if (produtoRepository.baixarEstoque(produto.getId(), item.getQuantidade()) == 0) {
                throw new BusinessException("Estoque insuficiente para o produto: " + produto.getNome());
            }
            pedido.adicionarItem(produto, item.getQuantidade(), produto.getPreco());
        }

        Pedido salvo = pedidoRepository.save(pedido);
        carrinho.getItens().removeIf(ItemCarrinho::isSelecionado);
        carrinhoRepository.save(carrinho);
        return PedidoResponse.from(salvo);
    }

    public Page<PedidoResumoResponse> listarDoUsuario(Long usuarioId, Pageable pageable) {
        validarUsuarioAtivo(usuarioId);
        return pedidoRepository.buscarResumosDoUsuario(usuarioId, pageable);
    }

    public PedidoResponse buscarDoUsuario(Long usuarioId, Long pedidoId) {
        return pedidoRepository.buscarDetalhadoDoUsuario(usuarioId, pedidoId)
                .map(PedidoResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado: " + pedidoId));
    }

    @Transactional
    public void cancelarDoUsuario(Long usuarioId, Long pedidoId) {
        Pedido pedido = pedidoRepository.buscarDetalhadoDoUsuario(usuarioId, pedidoId)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado: " + pedidoId));
        cancelar(pedido);
    }

    public Page<PedidoResumoResponse> listarTodos(Pageable pageable) {
        return pedidoRepository.buscarTodosResumos(pageable);
    }

    @Transactional
    public void atualizarStatusGerente(Long pedidoId, StatusPedido novoStatus) {
        Pedido pedido = pedidoRepository.buscarDetalhadoPorId(pedidoId)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado: " + pedidoId));
        StatusPedido atual = pedido.getStatus();
        if (atual == StatusPedido.AGUARDANDO_PAGAMENTO && novoStatus == StatusPedido.CANCELADO) {
            cancelar(pedido);
            return;
        }
        boolean transicaoPermitida = (atual == StatusPedido.AGUARDANDO_PAGAMENTO
                && novoStatus == StatusPedido.PREPARANDO)
                || (atual == StatusPedido.PREPARANDO && novoStatus == StatusPedido.EM_ENTREGA)
                || (atual == StatusPedido.EM_ENTREGA && novoStatus == StatusPedido.CONCLUIDO);
        if (!transicaoPermitida) throw new BusinessException("Transição de status não permitida");
        if (atual == StatusPedido.PREPARANDO && novoStatus == StatusPedido.EM_ENTREGA
                && !entregadorValido(pedido.getEntregador())) {
            throw new BusinessException("Pedido precisa de entregador ativo para sair para entrega");
        }
        if (pedidoRepository.atualizarStatusSeAtual(pedidoId, atual, novoStatus) == 0) {
            throw new BusinessException("Status do pedido foi alterado por outra operação");
        }
    }

    public List<ProdutoMaisVendidoResponse> maisVendidos(int limite) {
        if (limite < 1) return List.of();
        return itemPedidoRepository.maisVendidos(StatusPedido.CANCELADO, PageRequest.of(0, limite));
    }

    @Transactional
    public void atribuirEntregador(Long pedidoId, Long funcionarioId) {
        Pedido pedido = pedidoRepository.buscarDetalhadoPorId(pedidoId)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado: " + pedidoId));
        if (pedido.getStatus() != StatusPedido.PREPARANDO) {
            throw new BusinessException("Entregador só pode ser atribuído a pedido em preparação");
        }
        Funcionario funcionario = funcionarioRepository.findWithUsuarioAndCargoById(funcionarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Funcionário não encontrado: " + funcionarioId));
        if (!entregadorValido(funcionario)) {
            throw new BusinessException("Funcionário não é um entregador ativo válido");
        }
        pedido.atribuirEntregador(funcionario);
        pedidoRepository.save(pedido);
    }

    private void cancelar(Pedido pedido) {
        if (pedido.getStatus() != StatusPedido.AGUARDANDO_PAGAMENTO) {
            throw new BusinessException("Somente pedidos aguardando pagamento podem ser cancelados");
        }
        Long pedidoId = pedido.getId();
        if (pedidoRepository.atualizarStatusSeAtual(pedidoId,
                StatusPedido.AGUARDANDO_PAGAMENTO, StatusPedido.CANCELADO) == 0) {
            throw new BusinessException("Pedido já foi cancelado ou teve status alterado");
        }
        List<ItemPedido> itens = pedido.getItens().stream()
                .sorted(Comparator.comparing(item -> item.getProduto().getId()))
                .toList();
        for (ItemPedido item : itens) {
            if (produtoRepository.devolverEstoque(item.getProduto().getId(), item.getQuantidade()) == 0) {
                throw new BusinessException("Não foi possível devolver estoque do produto: "
                        + item.getProduto().getId());
            }
        }
    }

    private Usuario validarUsuarioAtivo(Long usuarioId) {
        return usuarioRepository.findById(usuarioId)
                .filter(Usuario::isAtivo)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado: " + usuarioId));
    }

    private boolean entregadorValido(Funcionario funcionario) {
        return funcionario != null && Boolean.TRUE.equals(funcionario.getAtivo())
                && funcionario.getUsuario() != null && funcionario.getUsuario().isAtivo()
                && funcionario.getUsuario().getRole() == com.vinicius.ecommerce.entity.Role.ENTREGADOR;
    }
}
