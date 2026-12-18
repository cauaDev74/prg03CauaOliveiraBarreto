package br.com.ifba.prg03cauaoliveirabarreto.repository;

import br.com.ifba.prg03cauaoliveirabarreto.entity.Pedido;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

//Repositório do Spring Data para pedidos (o save do JpaRepository já grava os itens, por causa do cascade)
//@EntityGraph (tipo LOAD) traz os itens junto e mantém o EAGER de usuário e produto: a tela lê tudo fora da transação.
public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    //Histórico do cliente: do mais recente para o mais antigo
    @EntityGraph(attributePaths = "itens", type = EntityGraph.EntityGraphType.LOAD)
    List<Pedido> findByUsuarioIdOrderByDataDesc(Long usuarioId);

    //Todos os pedidos (admin), do mais recente para o mais antigo
    @EntityGraph(attributePaths = "itens", type = EntityGraph.EntityGraphType.LOAD)
    List<Pedido> findAllByOrderByDataDesc();

    @EntityGraph(attributePaths = "itens", type = EntityGraph.EntityGraphType.LOAD)
    Optional<Pedido> findWithItensById(Long id);
}
