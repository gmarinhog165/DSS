package data;

import business.*;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public class RegistoDAO implements Map<Integer, Registo> {

    private static RegistoDAO singleton = null;

    public static RegistoDAO getInstance() {
        if (RegistoDAO.singleton == null) {
            RegistoDAO.singleton = new RegistoDAO();
        }
        return RegistoDAO.singleton;
    }

    private RegistoDAO() {
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement()) {
            String sql = "CREATE TABLE IF NOT EXISTS Registo(" +
                    "num INT NOT NULL," +
                    "entrada DATETIME NULL," +
                    "saida DATETIME NULL," +
                    "idFunc VARCHAR(10)," +
                    "PRIMARY KEY (num)," +
                    "FOREIGN KEY (idFunc) REFERENCES esideal.Funcionario(id)" +
                    ");";
            stm.executeUpdate(sql);
        } catch (SQLException e) {
            // Error creating the table...
            e.printStackTrace();
            throw new RuntimeException("Error creating Registo table: " + e.getMessage(), e);
        }
    }

    @Override
    public int size() {
        int i = 0;
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement();
             ResultSet rs = stm.executeQuery("SELECT count(*) FROM Registo")) {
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
                     stm.executeQuery("SELECT id FROM Registo WHERE Id='"+key.toString()+"'")) {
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
        Registo t = (Registo) value;
        return this.containsKey(t.getId());
    }

    @Override
    public Registo get(Object key) {
        Registo t = null;
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement();
             ResultSet rs = stm.executeQuery("SELECT * FROM Registo WHERE num='"+key+"'")) {
            if (rs.next()) {

                int num = rs.getInt("num");

                LocalDateTime entrada = (rs.getTimestamp("entrada") != null) ? rs.getTimestamp("entrada").toLocalDateTime() : null;
                LocalDateTime saida = (rs.getTimestamp("saida") != null) ? rs.getTimestamp("saida").toLocalDateTime() : null;

                int idFunc = rs.getInt("idFunc");
                t = new Registo(entrada,saida,num,idFunc);
            }
        } catch (SQLException e) {
            // Database error!
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return t;
    }

    @Override
    public Registo put(Integer key, Registo registo) {
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             PreparedStatement stm = conn.prepareStatement(
                     "INSERT INTO Registo " +
                             "(num, entrada, saida, idFunc) " +
                             "VALUES (?, ?, ?, ?) " +
                             "ON DUPLICATE KEY UPDATE " +
                             "entrada = VALUES(entrada), " +
                             "saida = VALUES(saida), " +
                             "idFunc = VALUES(idFunc)"
             )) {

            // Set parameters
            stm.setInt(1, key);
            stm.setObject(2, registo.getDataInicio());  // Use setObject to handle null values
            stm.setObject(3, registo.getDataFim());    // Use setObject to handle null values
            stm.setInt(4, registo.getIdFuncionario());

            // Execute the query
            stm.executeUpdate();

        } catch (SQLException e) {
            // Database error!
            e.printStackTrace();
            throw new RuntimeException("Error updating Registo: " + e.getMessage(), e);
        }

        return registo;
    }


    @Override
    public Registo remove(Object key) {
        Registo t = this.get(key);
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement();) {
            // apagar a turma
            stm.executeUpdate("DELETE FROM Registo WHERE Id='"+key+"'");
        } catch (Exception e) {
            // Database error!
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return t;
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends Registo> m) {
        for(Registo t : m.values()) {
            this.put(t.getId(), t);
        }
    }

    @Override
    public void clear() {
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement()) {
            stm.executeUpdate("TRUNCATE Registo");
        } catch (SQLException e) {
            // Database error!
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
    }

    @Override
    public Set<Integer> keySet() {
        Set<Integer> registos = new HashSet<>();
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement();
             ResultSet rs = stm.executeQuery("SELECT num FROM Registo")) {
            while (rs.next()) {
                registos.add(rs.getInt("id"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return registos;
    }

    @Override
    public Collection<Registo> values() {
        Collection<Registo> res = new HashSet<>();
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement();
             ResultSet rs = stm.executeQuery("SELECT num FROM Registo")) { // ResultSet com os ids de todas os serviços
            while (rs.next()) {
                String idt = rs.getString("id"); // Obtemos um id de turma do ResultSet
                Registo t = this.get(idt);                    // Utilizamos o get para construir as turmas uma a uma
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
    public Set<Entry<Integer, Registo>> entrySet() {
        Map.Entry<Integer, Registo> entry;
        HashSet<Map.Entry<Integer, Registo>> col = new HashSet<>();
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement();
             ResultSet rs = stm.executeQuery("SELECT num FROM Registo")) {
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
