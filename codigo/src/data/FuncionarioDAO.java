package data;
import business.*;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.*;
import java.time.LocalDateTime;

import java.sql.*;
import java.util.Collection;
import java.util.Map;
import java.util.Set;

import static java.util.stream.Collectors.toList;

public class FuncionarioDAO implements Map<Integer, Funcionario> {
    private static FuncionarioDAO singleton = null;

    private FuncionarioDAO() {
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement()) {
            String sql = "CREATE TABLE IF NOT EXISTS Funcionario(" +
                    "id INT NOT NULL," +
                    "PRIMARY KEY (id)" +
                    ");";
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
    public static FuncionarioDAO getInstance() {
        if (FuncionarioDAO.singleton == null) {
            FuncionarioDAO.singleton = new FuncionarioDAO();
        }
        return FuncionarioDAO.singleton;
    }


    @Override
    public int size() {
        int i = 0;
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement();
             ResultSet rs = stm.executeQuery("SELECT count(*) FROM Funcionario")) {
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

    @Override
    public boolean isEmpty() {
        return this.size() == 0;
    }

    @Override
    public boolean containsKey(Object key) {
        boolean r;
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement();
             ResultSet rs =
                     stm.executeQuery("SELECT id FROM Funcionario WHERE id='"+key.toString()+"'")) {
            r = rs.next();
        } catch (SQLException e) {
            // Database error!
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return r;
    }

    @Override
    public boolean containsValue(Object value) {
        Funcionario t = (Funcionario) value;
        return this.containsKey(t.getId());
    }

    @Override
    public Funcionario get(Object key) {
        Funcionario p = null;
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement();
             ResultSet rs = stm.executeQuery("SELECT * FROM Funcionario WHERE id='" + key + "'")) {

            if (rs.next()) {  // A chave existe na tabela
                int id = rs.getInt("id");

                List<String> competencias = getCompetenciasFunc(key, stm);
                List<Integer> registos = getRegistosFunc(key,stm);
                p = new Funcionario(id,competencias,registos);
            }
            return p;
            // No need to explicitly close the ResultSet, as it's handled by try-with-resources

        } catch (SQLException e) {
            // Database error!
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }

    }

    private List<String> getCompetenciasFunc(Object key, Statement stm) throws SQLException {
        List<String> competencias = new ArrayList<>();
        try (ResultSet rsa = stm.executeQuery("SELECT * FROM Competencia WHERE idFunc='" + key + "'")){
            while (rsa.next()) {
                competencias.add(rsa.getString("tipoServico"));
            }
        } // exceção é enviada a quem chama o método - este try serve para fechar o ResultSet automaticamente
        return competencias;
    }
    private List<Integer> getRegistosFunc(Object key, Statement stm) throws SQLException {
        List<Integer> registos = new ArrayList<>();
        try (ResultSet rsa = stm.executeQuery("SELECT * FROM Registo WHERE idFunc='" + key + "' ORDER BY num DESC")){
            while (rsa.next()) {
                registos.add(rsa.getInt("num"));
            }
        } // exceção é enviada a quem chama o método - este try serve para fechar o ResultSet automaticamente
        return registos;
    }


    @Override
    public Funcionario put(Integer key, Funcionario p) {
        Funcionario res = null;

        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement()) {

            // Actualizar o posto
            stm.executeUpdate(
                    "INSERT INTO Funcionario (id) VALUES ('" + p.getId() + "')"

            );
        } catch (SQLException e) {
            // Database error!
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return res;
    }



    @Override
    public Funcionario remove(Object key) {
        Funcionario t = this.get(key);
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement();) {
            // apagar a turma
            stm.executeUpdate("DELETE FROM Funcionario WHERE id='"+key+"'");
        } catch (Exception e) {
            // Database error!
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return t;
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends Funcionario> m) {
        for(Funcionario t : m.values()) {
            this.put(t.getId(), t);
        }
    }

    @Override
    public void clear() {
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement()) {
            stm.executeUpdate("TRUNCATE Funcionario");
        } catch (SQLException e) {
            // Database error!
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
    }

    @Override
    public Set<Integer> keySet() {
        Set<Integer> servicos = new HashSet<>();
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement();
             ResultSet rs = stm.executeQuery("SELECT id FROM Funcionario")) {
            while (rs.next()) {
                servicos.add(rs.getInt("id"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return servicos;
    }

    @Override
    public Collection<Funcionario> values() {
        Collection<Funcionario> res = new HashSet<>();
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement();
             ResultSet rs = stm.executeQuery("SELECT id FROM Funcionario")) { // ResultSet com os ids de todas os serviços
            while (rs.next()) {
                String idt = rs.getString("id"); // Obtemos um id de turma do ResultSet
                Funcionario t = this.get(idt);                    // Utilizamos o get para construir as turmas uma a uma
                res.add(t);                                 // Adiciona a turma ao resultado.
            }
        } catch (Exception e) {
            // Database error!
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return res;
    }

    @Override
    public Set<Entry<Integer, Funcionario>> entrySet() {
        Map.Entry<Integer, Funcionario> entry;
        HashSet<Map.Entry<Integer, Funcionario>> col = new HashSet<>();
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement();
             ResultSet rs = stm.executeQuery("SELECT id FROM Funcionario")) {
            while (rs.next()) {
                entry =  new AbstractMap.SimpleEntry<>(rs.getInt("id"),this.get(rs.getInt("id")));
                col.add(entry);
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return col;
    }
}
