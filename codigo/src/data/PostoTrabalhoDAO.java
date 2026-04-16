/*
 *  DISCLAIMER: Este código foi criado para discussão e edição durante as aulas práticas de DSS, representando
 *  uma solução em construção. Como tal, não deverá ser visto como uma solução canónica, ou mesmo acabada.
 *  É disponibilizado para auxiliar o processo de estudo. Os alunos são encorajados a testar adequadamente o
 *  código fornecido e a procurar soluções alternativas, à medida que forem adquirindo mais conhecimentos.
 */
package data;

import business.PostoTrabalho;
import business.Servico;

import java.sql.*;
import java.util.*;
//import static java.util.stream.Collectors.*;


/**
 * Versão incompleta de um DAO para Turmas
 *
 * Tabelas a criar na BD: ver método getInstance
 *
 * @author DSS
 * @version 202309151
 */
public class PostoTrabalhoDAO implements Map<Integer, PostoTrabalho> {
    private static PostoTrabalhoDAO singleton = null;

    private PostoTrabalhoDAO() {
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement()) {
            String sql = "CREATE TABLE IF NOT EXISTS PostoTrabalho (" +
                    "idPosto INT NOT NULL," +
                    "tipoServico ENUM('SGasoleo','SGasolina','SCombustao','SEletrico','SUniversal') NOT NULL," +
                    "idFunc VARCHAR(10) NOT NULL," +
                    "PRIMARY KEY(idPosto))";
            stm.executeUpdate(sql);
            sql = "CREATE TABLE IF NOT EXISTS Veiculo (" +
                    "matricula VARCHAR(8)," +
                    "dono VARCHAR(10)," +
                    "tipoVeiculo VARCHAR(30) NOT NULL," +
                    "PRIMARY KEY (matricula)," +
                    "FOREIGN KEY (dono) REFERENCES Cliente(nif))";

            stm.executeUpdate(sql);
            sql = "CREATE TABLE IF NOT EXISTS Servico (" +
                    "id INT NOT NULL," +
                    "data_inicio DATETIME DEFAULT Null," +
                    "estado VARCHAR(15) NOT NULL," +
                    "descricao VARCHAR(100) NOT NULL," +
                    "motivo_falha VARCHAR(200) DEFAULT NULL," +
                    "matricula VARCHAR(8) NOT NULL," +
                    "idPosto INT NULL," +
                    "tipoServico VARCHAR(200) NOT NULL," +
                    "PRIMARY KEY (id)," +
                    "FOREIGN KEY (matricula) REFERENCES esideal.Veiculo(matricula)," +
                    "FOREIGN key (idPosto) REFERENCES esideal.PostoTrabalho(idPosto))";
            stm.executeUpdate(sql);
        } catch (SQLException e) {
            // Erro a criar tabela...
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
    }

    /**
     * Implementação do padrão Singleton
     *
     * @return devolve a instância única desta classe
     */
    public static data.PostoTrabalhoDAO getInstance() {
        if (data.PostoTrabalhoDAO.singleton == null) {
            data.PostoTrabalhoDAO.singleton = new data.PostoTrabalhoDAO();
        }
        return data.PostoTrabalhoDAO.singleton;
    }

    /**
     * @return número de postos na base de dados
     */
    @Override
    public int size() {
        int i = 0;
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement();
             ResultSet rs = stm.executeQuery("SELECT count(*) FROM PostoTrabalho")) {
            if(rs.next()) {
                i = rs.getInt(1);
            }
        }
        catch (Exception e) {
            // Erro a criar tabela...
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return i;
    }

    /**
     * Método que verifica se existem turmas
     *
     * @return true se existirem 0 turmas
     */
    @Override
    public boolean isEmpty() {
        return this.size() == 0;
    }

    /**
     * Método que cerifica se um id de turma existe na base de dados
     *
     * @param key id da turma
     * @return true se a turma existe
     * @throws NullPointerException Em caso de erro - deveriam ser criadas exepções do projecto
     */
    @Override
    public boolean containsKey(Object key) {
        boolean r;
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement();
             ResultSet rs =
                     stm.executeQuery("SELECT idPosto FROM PostoTrabalho WHERE idPosto='"+key.toString()+"'")) {
            r = rs.next();
        } catch (SQLException e) {
            // Database error!
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return r;
    }

    /**
     * Verifica se uma turma existe na base de dados
     *
     * Esta implementação é provisória. Devia testar o objecto e não apenas a chave.
     *
     * @param value ...
     * @return ...
     * @throws NullPointerException Em caso de erro - deveriam ser criadas exepções do projecto
     */
    @Override
    public boolean containsValue(Object value) {
        PostoTrabalho p = (PostoTrabalho) value;
        return this.containsKey(p.getId());
    }

    /**
     * Obter uma turma, dado o seu id
     *
     * @param key id do posto
     * @return o posto caso exista (null noutro caso)
     * @throws NullPointerException Em caso de erro - deveriam ser criadas exepções do projecto
     */
    @Override
    public PostoTrabalho get(Object key) {
        PostoTrabalho p = null;
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement();
             ResultSet rs = stm.executeQuery("SELECT * FROM PostoTrabalho WHERE idPosto='" + key + "'")) {

            if (rs.next()) {  // A chave existe na tabela
                // Reconstruir a coleção de serviços do posto


                int idPosto = rs.getInt("idPosto");
                String tipoServico = rs.getString("tipoServico");
                int idFunc = rs.getInt("idFunc");

                List<Integer> servicos = getServicosPosto(key, stm);
                p = new PostoTrabalho(idPosto,tipoServico,idFunc,servicos);
            }

            // No need to explicitly close the ResultSet, as it's handled by try-with-resources

        } catch (SQLException e) {
            // Database error!
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return p;
    }





    /**
     * Método auxiliar que obtem a lista de servicos do posto
     *
     * @param key o id do posto
     * @return a lista de servicos do posto
     */
    private List<Integer> getServicosPosto(Object key, Statement stm) throws SQLException {
        List<Integer> servicos = new ArrayList<>();
        try (ResultSet rsa = stm.executeQuery("SELECT * FROM Servico WHERE idPosto='" + key + "' AND estado IN ('Iniciado', 'Pendente') ORDER BY id")){
            while (rsa.next()) {
                servicos.add(rsa.getInt("id"));
            }
        } // exceção é enviada a quem chama o método - este try serve para fechar o ResultSet automaticamente
        return servicos;
    }


    /**
     * Insere uma turma na base de dados
     *
     * ATENÇÂO: Esta implementação é provisória.
     * Falta devolver o valor existente (caso exista um)
     * Falta remover a sala anterior, caso esteja a ser alterada
     * Deveria utilizar transacções...
     *
     * @param key o id do posto
     * @param p o posto
     * @return para já retorna sempre null (deverá devolver o valor existente, caso exista um)
     * @throws NullPointerException Em caso de erro - deveriam ser criadas exepções do projecto
     */


    @Override
    public PostoTrabalho put(Integer key, PostoTrabalho p) {
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             PreparedStatement stm = conn.prepareStatement(
                     "INSERT INTO PostoTrabalho " +
                             "(idPosto, tipoServico, idFunc) " +
                             "VALUES (?, ?, ?) " +
                             "ON DUPLICATE KEY UPDATE " +
                             "tipoServico = VALUES(tipoServico), " +
                             "idFunc = VALUES(idFunc)"
             )) {

            // Set parameters
            stm.setInt(1, p.getId());
            stm.setString(2, p.getTipoServico());

            // Check if getIdFuncionario() returns 0 and set NULL accordingly
            if (p.getIdFuncionario() != 0) {
                stm.setInt(3, p.getIdFuncionario());
            } else {
                stm.setNull(3, Types.INTEGER);
            }

            // Execute the query
            stm.executeUpdate();

        } catch (SQLException e) {
            // Database error!
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }

        return p;
    }



@Override
public PostoTrabalho remove(Object key) {
        PostoTrabalho ret = get(key);
    try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
         Statement stm = conn.createStatement();
         ResultSet rs = stm.executeQuery("SELECT * FROM PostoTrabalho WHERE idPosto='"+key+"'");
         PreparedStatement pstm = conn.prepareStatement("UPDATE Servico SET idPosto=NULL WHERE idPosto=?")) {

        // Check if the PostoTrabalho exists
        if (!rs.next()) {
            // Handle the case where the PostoTrabalho doesn't exist
            return null;
        }
        // Set idPosto to NULL in Servico table
        pstm.setInt(1, (int) key);  // Assuming key is of type Integer
        pstm.executeUpdate();
        // Delete the PostoTrabalho
        stm.executeUpdate("DELETE FROM PostoTrabalho WHERE idPosto='"+key+"'");
    } catch (Exception e) {
        e.printStackTrace();
        throw new NullPointerException(e.getMessage());
    }

    return ret;
}

    /**
     * Adicionar um conjunto de postos à base de dados
     *
     * @param postos os postos a adicionar
     * @throws NullPointerException Em caso de erro - deveriam ser criadas exepções do projecto
     */
    @Override
    public void putAll(Map<? extends Integer, ? extends PostoTrabalho> postos) {
        for(PostoTrabalho p : postos.values()) {
            this.put(p.getId(), p);
        }
    }

    /**
     * Apagar todas os postos
     *
     * @throws NullPointerException Em caso de erro - deveriam ser criadas exepções do projecto
     */
    @Override
    public void clear() {
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement()) {
            stm.executeUpdate("TRUNCATE PostoTrabalho");
        } catch (SQLException e) {
            // Database error!
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
    }

    /**
     * NÃO IMPLEMENTADO!
     *
     * @return ainda nada!
     */
    @Override
    public Set<Integer> keySet() {
        throw new NullPointerException("Not implemented!");
    }

    /**
     * @return Todos os postos da base de dados
     */
    @Override
    public Collection<PostoTrabalho> values() {
        Collection<PostoTrabalho> res = new HashSet<>();
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement();
             ResultSet rs = stm.executeQuery("SELECT idPosto FROM PostoTrabalho")) {
            while (rs.next()) {
                Integer idt = rs.getInt("idPosto");
                PostoTrabalho p = this.get(idt);
                res.add(p);
            }
        } catch (Exception e) {
            // Database error!
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return res;
    }

    /**
     * NÃO IMPLEMENTADO!
     *
     * @return ainda nada!
     */
    @Override
    public Set<Entry<Integer, PostoTrabalho>> entrySet() {
        throw new NullPointerException("public Set<Map.Entry<int,PostoTrabalho>> entrySet() not implemented!");
    }

}
