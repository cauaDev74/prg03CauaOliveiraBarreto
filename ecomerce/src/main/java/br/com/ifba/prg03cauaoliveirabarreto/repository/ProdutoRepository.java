package br.com.ifba.prg03cauaoliveirabarreto.repository;

import br.com.ifba.prg03cauaoliveirabarreto.entity.Produto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

//Repositório do Spring Data: o CRUD (save, findById, deleteById...) já vem pronto do JpaRepository
public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    //Busca por parte do nome; categoria vazia ("") significa "todas". Ordenado por nome.
    @Query("SELECT p FROM Produto p "
            + "WHERE LOWER(p.nome) LIKE LOWER(CONCAT('%', :nome, '%')) "
            + "AND (:categoria = '' OR p.categoria = :categoria) "
            + "ORDER BY p.nome")
    List<Produto> buscar(@Param("nome") String nome, @Param("categoria") String categoria);

    //Categorias já usadas, para o filtro do catálogo
    @Query("SELECT DISTINCT p.categoria FROM Produto p ORDER BY p.categoria")
    List<String> listarCategorias();

    //Dá baixa só se houver estoque suficiente (devolve 0 linhas alteradas se não houver).
    //A checagem e a baixa são um único UPDATE: dois pedidos ao mesmo tempo não vendem o mesmo estoque.
    @Modifying(flushAutomatically = true)
    @Query("UPDATE Produto p SET p.estoque = p.estoque - :qtd WHERE p.id = :id AND p.estoque >= :qtd")
    int baixarEstoque(@Param("id") Long id, @Param("qtd") int qtd);

    //Devolve ao estoque a quantidade de um item (usado ao cancelar um pedido)
    @Modifying(flushAutomatically = true)
    @Query("UPDATE Produto p SET p.estoque = p.estoque + :qtd WHERE p.id = :id")
    int devolverEstoque(@Param("id") Long id, @Param("qtd") int qtd);
}
