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

public class ServicoDAO implements Map<Integer, Servico> {
    private static ServicoDAO singleton = null;

    private ServicoDAO() {
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement()) {
            String sql = "CREATE TABLE IF NOT EXISTS Servico(" +
                    "id INT NOT NULL," +
                    "data_inicio DATETIME DEFAULT NULL," +
                    "estado ENUM('Iniciado', 'Pendente', 'Terminado', 'Falhado') NOT NULL," +
                    "descricao VARCHAR(100) NOT NULL," +
                    "motivo_falha VARCHAR(200) DEFAULT NULL," +
                    "matricula VARCHAR(8) NOT NULL," +
                    "idPosto INT NULL," +
                    "tipoServico ENUM('SGasoleo','SGasolina','SCombustao','SEletrico','SUniversal') NOT NULL," +
                    "PRIMARY KEY (id)," +
                    "FOREIGN KEY (matricula) REFERENCES esideal.Veiculo(matricula)," +
                    "FOREIGN KEY (idPosto) REFERENCES esideal.PostoTrabalho(idPosto)" +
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
    public static ServicoDAO getInstance() {
        if (ServicoDAO.singleton == null) {
            ServicoDAO.singleton = new ServicoDAO();
        }
        return ServicoDAO.singleton;
    }


    @Override
    public int size() {
        int i = 0;
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement();
             ResultSet rs = stm.executeQuery("SELECT count(*) FROM Servico")) {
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
                     stm.executeQuery("SELECT id FROM Servico WHERE id='"+key.toString()+"'")) {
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
        Servico t = (Servico) value;
        return this.containsKey(t.getId());
    }

    @Override
    public Servico get(Object key) {
        Servico t = null;
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement();
             ResultSet rs = stm.executeQuery("SELECT * FROM Servico WHERE Id='"+key+"'")) {
            if (rs.next()) {
                // Extract data from the result set
                int id = rs.getInt("id");

                // Check for null value before converting to LocalDateTime
                LocalDateTime dataInicio = (rs.getTimestamp("data_inicio") != null) ? rs.getTimestamp("data_inicio").toLocalDateTime() : null;

                String estado = rs.getString("estado");
                String descricao = rs.getString("descricao");
                String motivoFalha = rs.getString("motivo_falha");
                String matricula = rs.getString("matricula");
                int idPosto = rs.getInt("idPosto");
                String tipoServico = rs.getString("tipoServico");

                if(tipoServico.equals("business.SGasoleo"))
                    t = new SGasoleo(id, dataInicio, descricao, motivoFalha, matricula, estado,idPosto);
                else if(tipoServico.equals("business.SGasolina"))
                    t = new SGasolina(id, dataInicio, descricao, motivoFalha, matricula, estado,idPosto);
                else if(tipoServico.equals("business.SCombustao"))
                    t = new SCombustao(id, dataInicio, descricao, motivoFalha, matricula, estado,idPosto);
                else if(tipoServico.equals("business.SEletrico"))
                    t = new SEletrico(id, dataInicio, descricao, motivoFalha, matricula, estado,idPosto);
                else if(tipoServico.equals("business.SUniversal"))
                    t = new SUniversal(id, dataInicio, descricao, motivoFalha, matricula, estado,idPosto);
            }
        } catch (SQLException e) {
            // Database error!
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return t;
    }



    @Override
    public Servico put(Integer key, Servico t) {
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             PreparedStatement stm = conn.prepareStatement(
                     "INSERT INTO Servico " +
                             "(id, data_inicio, estado, descricao, motivo_falha, matricula, idPosto, tipoServico) " +
                             "VALUES (?, ?, ?, ?, ?, ?, ?, ?) " +
                             "ON DUPLICATE KEY UPDATE " +
                             "data_inicio = VALUES(data_inicio), " +
                             "estado = VALUES(estado), " +
                             "descricao = VALUES(descricao), " +
                             "motivo_falha = VALUES(motivo_falha), " +
                             "matricula = VALUES(matricula), " +
                             "idPosto = VALUES(idPosto)," +
                             "tipoServico = VALUES(tipoServico)"
             )) {

            // Set parameters
            stm.setInt(1, key);
            stm.setObject(2, t.getDataInicio());  // Use setObject to handle null values
            stm.setString(3, t.getEstado().name());
            stm.setString(4, t.getDescricao());
            stm.setObject(5, t.getMotivoDeFalha());  // Use setObject to handle null values
            stm.setString(6, t.getMatricula());

            // Check if getIdPosto() returns 0 and set NULL accordingly
            if (t.getIdPosto() != 0) {
                stm.setInt(7, t.getIdPosto());
            } else {
                stm.setNull(7, Types.NULL);
            }
            stm.setString(8, t.getClass().getName());

            // Execute the query
            stm.executeUpdate();

        } catch (SQLException e) {
            // Database error!
            e.printStackTrace();
            throw new RuntimeException("Error updating Servico: " + e.getMessage(), e);
        }

        return t;
    }



    @Override
    public Servico remove(Object key) {
        Servico t = this.get(key);
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement();) {
            // apagar a turma
            stm.executeUpdate("DELETE FROM Servico WHERE Id='"+key+"'");
        } catch (Exception e) {
            // Database error!
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return t;
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends Servico> m) {
        for(Servico t : m.values()) {
            this.put(t.getId(), t);
        }
    }

    @Override
    public void clear() {
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement()) {
            stm.executeUpdate("TRUNCATE Servico");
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
             ResultSet rs = stm.executeQuery("SELECT id FROM Servico")) {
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
    public Collection<Servico> values() {
        Collection<Servico> res = new HashSet<>();
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement();
             ResultSet rs = stm.executeQuery("SELECT id FROM Servico")) { // ResultSet com os ids de todas os serviços
            while (rs.next()) {
                String idt = rs.getString("id"); // Obtemos um id de turma do ResultSet
                Servico t = this.get(idt);                    // Utilizamos o get para construir as turmas uma a uma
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
    public Set<Entry<Integer, Servico>> entrySet() {
        Map.Entry<Integer, Servico> entry;
        HashSet<Map.Entry<Integer, Servico>> col = new HashSet<>();
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement();
             ResultSet rs = stm.executeQuery("SELECT id FROM Servico")) {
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
