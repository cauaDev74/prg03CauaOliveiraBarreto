package br.com.ifba.infrastructure.dao;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import java.util.List;

//O contrato: o que todo DAO precisa saber fazer (e nada sobre como).
//Genérica: vale para qualquer entidade que herde de PersistenceEntity.
public interface GenericIDao<Entity extends PersistenceEntity> {

    Entity save(Entity entity);       // grava um novo

    Entity update(Entity entity);     // atualiza um existente

    void delete(Entity entity);       // remove

    Entity findById(Long id);         // busca por id (null se não existir)

    List<Entity> findAll();           // lista todos
}
