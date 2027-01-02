package com.vinicius.ecommerce.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.vinicius.ecommerce.entity.Categoria;
import com.vinicius.ecommerce.entity.Produto;
import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import lombok.AllArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootTest
class ProdutoRepositoryConcurrencyTest {

//    Precisa ser Autowired para nao dar: No ParameterResolver registered.

    @Autowired
    private ProdutoRepository produtoRepository;
    @Autowired
    private CategoriaRepository categoriaRepository;
    @Autowired
    private PlatformTransactionManager transactionManager;

    @Test
    void baixaEstoqueConcorrenteNaoPermiteVenderMaisQueDisponivel() throws Exception {
        Categoria categoria = new Categoria();
        categoria.setNome("concorrencia-" + UUID.randomUUID());
        categoria = categoriaRepository.saveAndFlush(categoria);

        Produto produto = new Produto();
        produto.setNome("produto-concorrente");
        produto.setPreco(new BigDecimal("1.00"));
        produto.setEstoque(5);
        produto.setAtivo(true);
        produto.setCategoria(categoria);
        produto = produtoRepository.saveAndFlush(produto);
        Long produtoId = produto.getId();
        Long categoriaId = categoria.getId();

        var executor = Executors.newFixedThreadPool(2);
        CountDownLatch prontos = new CountDownLatch(2);
        CountDownLatch iniciar = new CountDownLatch(1);
        TransactionTemplate transacao = new TransactionTemplate(transactionManager);
        try {
            var primeira = executor.submit(() -> baixar(transacao, produtoId, prontos, iniciar));
            var segunda = executor.submit(() -> baixar(transacao, produtoId, prontos, iniciar));
            prontos.await(5, TimeUnit.SECONDS);
            iniciar.countDown();

            int resultadoUm = primeira.get(10, TimeUnit.SECONDS);
            int resultadoDois = segunda.get(10, TimeUnit.SECONDS);

            assertEquals(1, resultadoUm + resultadoDois);
            assertEquals(1, produtoRepository.findById(produtoId).orElseThrow().getEstoque());
        } finally {
            executor.shutdownNow();
            produtoRepository.deleteById(produtoId);
            categoriaRepository.deleteById(categoriaId);
        }
    }

    private int baixar(TransactionTemplate transacao, Long produtoId,
                       CountDownLatch prontos, CountDownLatch iniciar) {
        prontos.countDown();
        try {
            if (!iniciar.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("Barreira expirou");
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(ex);
        }
        return transacao.execute(status -> produtoRepository.baixarEstoque(produtoId, 4));
    }
}
