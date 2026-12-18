package br.com.ifba.prg03cauaoliveirabarreto.repository;

import br.com.ifba.prg03cauaoliveirabarreto.entity.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

//Repositório do Spring Data para pedidos (o save do JpaRepository já grava os itens, por causa do cascade)
public interface PedidoRepository extends JpaRepository<Pedido, Long> {
}
