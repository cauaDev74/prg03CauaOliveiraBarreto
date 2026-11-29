package br.com.ifba.infrastructure.dao;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import br.com.ifba.infrastructure.exception.PersistenciaException;
import br.com.ifba.infrastructure.util.JPAUtil;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.function.Supplier;

//Único lugar do projeto que abre EntityManager, controla transação e trata
//erro de persistência. Escrito uma vez, serve para todas as entidades
//(inclusive as que ainda nem existem).
public class GenericDao<Entity extends PersistenceEntity> implements GenericIDao<Entity> {

    //Quem instancia diz com qual entidade o DAO trabalha
    private final Class<Entity> tipo;

    //De onde vêm os EntityManagers (cada operação usa um novo e o fecha no finally)
    private final Supplier<EntityManager> fabrica;

    public GenericDao(Class<Entity> tipo) {
        this(tipo, JPAUtil::getEntityManager);
    }

    //Permite entregar outra fonte de EntityManager (usado nos testes, sem banco)
    public GenericDao(Class<Entity> tipo, Supplier<EntityManager> fabrica) {
        this.tipo = tipo;
        this.fabrica = fabrica;
    }

    //Exposto às subclasses (DAOs específicos), que também precisam consultar
    protected EntityManager novoEntityManager() {
        return fabrica.get();
    }

    protected Class<Entity> getTipo() {
        return tipo;
    }

    @Override
    public Entity save(Entity entity) {
        EntityManager em = fabrica.get();
        try {
            em.getTransaction().begin();
            em.persist(entity);
            em.getTransaction().commit();
            return entity;
        } catch (Exception e) {
            rollbackSeAtiva(em);
            throw new PersistenciaException(
                    "Não foi possível salvar o registro. Verifique se há dados duplicados "
                    + "(campo único) e se o banco está disponível.", e);
        } finally {
            em.close();
        }
    }

    @Override
    public Entity update(Entity entity) {
        EntityManager em = fabrica.get();
        try {
            em.getTransaction().begin();

            //O registro pode ter sido removido depois que a tela carregou.
            //Sem esta checagem, o merge inseriria um registro novo em vez de atualizar.
            if (em.find(tipo, entity.getId()) == null) {
                throw naoEncontrado(entity.getId());
            }

            //merge: o objeto veio de outra sessão (está "solto"), então o merge
            //copia o estado dele para o registro existente
            Entity atualizada = em.merge(entity);
            em.getTransaction().commit();
            return atualizada;
        } catch (PersistenciaException e) {
            rollbackSeAtiva(em);
            throw e;
        } catch (Exception e) {
            rollbackSeAtiva(em);
            throw new PersistenciaException(
                    "Não foi possível atualizar o registro. Verifique se há dados duplicados "
                    + "(campo único) e se o banco está disponível.", e);
        } finally {
            em.close();
        }
    }

    @Override
    public void delete(Entity entity) {
        EntityManager em = fabrica.get();
        try {
            em.getTransaction().begin();

            //remove() só aceita objeto gerenciado por este EntityManager,
            //então busca antes (e o registro pode já ter sido apagado)
            Entity encontrada = em.find(tipo, entity.getId());
            if (encontrada == null) {
                throw naoEncontrado(entity.getId());
            }
            em.remove(encontrada);

            em.getTransaction().commit();
        } catch (PersistenciaException e) {
            rollbackSeAtiva(em);
            throw e;
        } catch (Exception e) {
            rollbackSeAtiva(em);
            throw new PersistenciaException("Não foi possível remover o registro.", e);
        } finally {
            em.close();
        }
    }

    //Leituras não precisam de transação
    @Override
    public Entity findById(Long id) {
        EntityManager em = fabrica.get();
        try {
            return em.find(tipo, id);
        } catch (Exception e) {
            throw new PersistenciaException("Não foi possível consultar o registro.", e);
        } finally {
            em.close();
        }
    }

    @Override
    public List<Entity> findAll() {
        EntityManager em = fabrica.get();
        try {
            //o nome da classe vem do tipo, nunca do usuário
            String jpql = "SELECT e FROM " + tipo.getSimpleName() + " e";
            return em.createQuery(jpql, tipo).getResultList();
        } catch (Exception e) {
            throw new PersistenciaException("Não foi possível consultar os registros.", e);
        } finally {
            em.close();
        }
    }

    //Desfaz o que estava em andamento, mas só se a transação ainda estiver aberta
    //(chamar rollback() numa transação já encerrada lançaria outro erro por cima do original)
    private static void rollbackSeAtiva(EntityManager em) {
        if (em.getTransaction().isActive()) {
            em.getTransaction().rollback();
        }
    }

    private static PersistenciaException naoEncontrado(Long id) {
        return new PersistenciaException(
                "Registro não encontrado (id " + id + "). Ele pode ter sido removido por outra tela.");
    }
}
