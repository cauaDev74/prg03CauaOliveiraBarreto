package br.com.ifba.prg03cauaoliveirabarreto.service;

import br.com.ifba.infrastructure.exception.NegocioException;
import br.com.ifba.prg03cauaoliveirabarreto.entity.Produto;
import br.com.ifba.prg03cauaoliveirabarreto.repository.ProdutoRepository;
import java.math.BigDecimal;
import java.util.List;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Regras de negócio de produto. */
@Service
@RequiredArgsConstructor
@Slf4j
public class ProdutoService implements ProdutoIService {

    @NonNull
    private final ProdutoRepository repository;

    @Override
    public Produto save(Produto produto) {
        validar(produto);
        limpar(produto);
        log.info("Cadastrando produto: {}", produto.getNome());
        return repository.save(produto);
    }

    //Carrega o produto do banco e copia só os campos editáveis: assim a edição
    //não sobrescreve um estoque que mudou (por pedido) depois da tela abrir.
    @Override
    @Transactional
    public Produto update(Produto produto) {
        validar(produto);
        limpar(produto);
        Produto atual = buscarPorId(produto.getId());
        atual.setNome(produto.getNome());
        atual.setDescricao(produto.getDescricao());
        atual.setPreco(produto.getPreco());
        atual.setCategoria(produto.getCategoria());
        return repository.save(atual);
    }

    @Override
    public void delete(Produto produto) {
        try {
            repository.deleteById(produto.getId());
        } catch (DataIntegrityViolationException e) {
            //a chave estrangeira de itens_pedido impede apagar produto já vendido
            throw new NegocioException("Este produto já aparece em pedidos e não pode ser removido.");
        }
    }

    @Override
    public List<Produto> buscar(String nome, String categoria) {
        return repository.buscar(nome == null ? "" : nome.trim(), categoria == null ? "" : categoria.trim());
    }

    @Override
    public List<String> categorias() {
        return repository.listarCategorias();
    }

    @Override
    @Transactional
    public Produto ajustarEstoque(Long id, int novoEstoque) {
        if (novoEstoque < 0) {
            throw new NegocioException("O estoque não pode ser negativo.");
        }
        Produto produto = buscarPorId(id);
        produto.setEstoque(novoEstoque);
        log.info("Estoque do produto {} ajustado para {}", produto.getNome(), novoEstoque);
        return repository.save(produto);
    }

    private Produto buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NegocioException("Produto não encontrado. Ele pode ter sido removido."));
    }

    //Campos obrigatórios, preço positivo e estoque não negativo
    private void validar(Produto p) {
        if (p == null || vazio(p.getNome()) || vazio(p.getCategoria())) {
            throw new NegocioException("Preencha nome e categoria.");
        }
        if (p.getPreco() == null || p.getPreco().compareTo(BigDecimal.ZERO) <= 0) {
            throw new NegocioException("O preço deve ser maior que zero.");
        }
        if (p.getEstoque() < 0) {
            throw new NegocioException("O estoque não pode ser negativo.");
        }
    }

    private void limpar(Produto p) {
        p.setNome(p.getNome().trim());
        p.setCategoria(p.getCategoria().trim());
        //2 casas decimais, como a coluna numeric(10,2)
        p.setPreco(p.getPreco().setScale(2, java.math.RoundingMode.HALF_UP));
    }

    private boolean vazio(String s) {
        return s == null || s.isBlank();
    }
}
