package br.com.ifba.prg03cauaoliveirabarreto.repository;

import br.com.ifba.infrastructure.exception.PersistenciaException;
import br.com.ifba.prg03cauaoliveirabarreto.dao.UsuarioIDao;
import br.com.ifba.prg03cauaoliveirabarreto.entity.Usuario;
import br.com.ifba.prg03cauaoliveirabarreto.exception.UsuarioNaoEncontradoException;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DataAccessException;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

//Repositório do Spring Data: ninguém escreve a classe que implementa esta interface.
//Ao subir a aplicação, o Spring gera um proxy que cumpre todos os métodos abaixo.
//
//Por que Repository e não JpaRepository (como no slide)?
//O JpaRepository tem "Optional<Usuario> findById(Long)" e o UsuarioIDao tem
//"Usuario findById(Long)": mesma assinatura com retornos diferentes não compila.
//Repository é a interface-base do Spring Data (não tem nenhum método), então
//só existe aqui o que o Service usa (I do SOLID) e o FakeUsuarioDao continua igual.
public interface UsuarioRepository extends Repository<Usuario, Long>, UsuarioIDao {

    // ---------- métodos que o Spring Data já sabe fazer (CRUD pronto) ----------

    //grava e já manda para o banco (assim o erro de campo único aparece aqui mesmo)
    <S extends Usuario> S saveAndFlush(S usuario);

    //confere se o id existe, sem trazer o objeto
    boolean existsById(Long id);

    //remove pelo id
    void deleteById(Long id);

    // ---------- consultas derivadas do nome do método ----------

    //SELECT u FROM Usuario u WHERE u.login = :login (pode não achar, por isso Optional)
    Optional<Usuario> findUsuarioByLogin(String login);

    //Task 04 — o Spring Data escreve sozinho as duas consultas abaixo (exists não traz o objeto):
    //SELECT COUNT(u) > 0 FROM Usuario u WHERE u.login = :login
    @Override
    boolean existsByLogin(String login);

    //SELECT COUNT(u) > 0 FROM Usuario u WHERE u.login = :login AND u.id <> :id
    @Override
    boolean existsByLoginAndIdNot(String login, Long id);

    // ---------- consultas escritas com @Query (JPQL) ----------

    //Task 05: pelo nome derivado seria
    //findByTelefoneIsNotNullAndTelefoneNotAndNomeContainingIgnoreCaseOrderByNomeAsc(...)
    //— compila, mas ninguém lê. Com @Query a consulta fica escrita às claras.
    @Override
    @Query("SELECT u FROM Usuario u "
            + "WHERE u.telefone IS NOT NULL AND u.telefone <> '' "
            + "AND LOWER(u.nome) LIKE LOWER(CONCAT('%', :trecho, '%')) "
            + "ORDER BY u.nome")
    List<Usuario> buscarContatosComTelefone(@Param("trecho") String trecho);

    //Parte do nome, sem diferenciar maiúsculas, ordenado por nome.
    //O nome derivado não faz "contém ignorando maiúsculas e ordenado" com este nome, então vai JPQL.
    @Override
    @Query("SELECT u FROM Usuario u "
            + "WHERE LOWER(u.nome) LIKE LOWER(CONCAT('%', :termo, '%')) "
            + "ORDER BY u.nome")
    List<Usuario> findByNome(@Param("termo") String termo);

    // ---------- o contrato do UsuarioIDao que o Spring Data não cobre sozinho ----------
    //Métodos default: o proxy executa o corpo escrito aqui, que só chama os métodos acima.

    //Salva e troca qualquer erro de banco do Spring (duplicado, banco fora do ar...)
    //por PersistenciaException, que a tela já sabe mostrar
    @Override
    default Usuario save(Usuario usuario) {
        try {
            return saveAndFlush(usuario);
        } catch (DataAccessException e) {
            throw new PersistenciaException(
                    "Não foi possível salvar o registro. Verifique se há dados duplicados "
                    + "(campo único) e se o banco está disponível.", e);
        }
    }

    //"update" não é um nome que o Spring Data reconhece, então o corpo é escrito aqui.
    //Confere antes se o registro existe: sem isso, o save inseriria um registro novo.
    @Override
    default Usuario update(Usuario usuario) {
        if (usuario.getId() == null || !existsById(usuario.getId())) {
            throw registroNaoEncontrado(usuario.getId());
        }
        try {
            return saveAndFlush(usuario);
        } catch (DataAccessException e) {
            throw new PersistenciaException(
                    "Não foi possível atualizar o registro. Verifique se há dados duplicados "
                    + "(campo único) e se o banco está disponível.", e);
        }
    }

    //O delete do Spring Data ignora registro inexistente; o contrato pede erro
    @Override
    default void delete(Usuario usuario) {
        if (usuario.getId() == null || !existsById(usuario.getId())) {
            throw registroNaoEncontrado(usuario.getId());
        }
        deleteById(usuario.getId());
    }

    //O contrato pede exceção quando o login não existe (e não null)
    @Override
    default Usuario findByLogin(String login) {
        return findUsuarioByLogin(login)
                .orElseThrow(() -> new UsuarioNaoEncontradoException(login));
    }

    //Mesma mensagem que o GenericDao usava
    private static PersistenciaException registroNaoEncontrado(Long id) {
        return new PersistenciaException(
                "Registro não encontrado (id " + id + "). Ele pode ter sido removido por outra tela.");
    }
}
