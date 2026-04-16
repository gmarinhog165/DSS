package data;

import business.*;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public class VeiculoDAO implements Map<String,Veiculo> {

    private static VeiculoDAO singleton = null;

    public static data.VeiculoDAO getInstance() {
        if (data.VeiculoDAO.singleton == null) {
            data.VeiculoDAO.singleton = new data.VeiculoDAO();
        }
        return data.VeiculoDAO.singleton;
    }

    private void VeiculoDAO() {
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement()) {
            String sql = "CREATE TABLE IF NOT EXISTS Veiculo(" +
                    "matricula VARCHAR(8) NOT NULL," +
                    "dono VARCHAR(10) NOT NULL," +
                    "tipoVeiculo VARCHAR(15) NOT NULL," +
                    "PRIMARY KEY (matricula)," +
                    "FOREIGN KEY (dono) REFERENCES esideal.Cliente(nif)" +
                    ");";
            stm.executeUpdate(sql);
        } catch (SQLException e) {
            // Erro a criar tabela...
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
    }
    @Override
    public int size() {
        int i = 0;
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement();
             ResultSet rs = stm.executeQuery("SELECT count(*) FROM Veiculo")) {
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
                     stm.executeQuery("SELECT matricula FROM Veiculo WHERE matricula='"+key.toString()+"'")) {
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
        Veiculo t = (Veiculo) value;
        return this.containsKey(t.getMatricula());
    }

    @Override
    public Veiculo get(Object key) {
        Veiculo t = null;
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement();
             ResultSet rs = stm.executeQuery("SELECT * FROM Veiculo WHERE matricula='" + key + "'")) {
            if (rs.next()) {
                // Extract data from the result set
                String matricula = rs.getString("matricula");
                String dono = rs.getString("dono");
                String tipoVeiculo = rs.getString("tipoVeiculo");

                Cliente cl = getClienteByNIF(dono);
                List<Integer> idsServicos = getServicosVeiculo(key, stm);

                if ("business.VGasoleo".equals(tipoVeiculo)) {
                    t = new VGasoleo(matricula,cl,idsServicos);
                } else if ("business.VGasolina".equals(tipoVeiculo)) {
                    t = new VGasolina(matricula,cl,idsServicos);
                } else if ("business.VCombustao".equals(tipoVeiculo)) {
                    t = new VCombustao(matricula,cl,idsServicos);
                } else if ("business.VEletrico".equals(tipoVeiculo)) {
                    t = new VEletrico(matricula,cl,idsServicos);
                } else if ("business.VHibrido".equals(tipoVeiculo)) {
                    t = new VHibrido(matricula,cl,idsServicos);
                } else {
                    // Handle unknown tipoVeiculo, or throw an exception
                }
            }
        } catch (SQLException e) {
            // Database error!
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return t;
    }

    @Override
    public Veiculo put(String key, Veiculo veiculo) {
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             PreparedStatement stm = conn.prepareStatement(
                     "INSERT INTO Veiculo " +
                             "(matricula, dono, tipoVeiculo) " +
                             "VALUES (?, ?, ?) " +
                             "ON DUPLICATE KEY UPDATE " +
                             "dono = VALUES(dono), " +
                             "tipoVeiculo = VALUES(tipoVeiculo)"
             )) {

            // Set parameters
            stm.setString(1, veiculo.getMatricula());
            stm.setString(2, veiculo.getDono().getNif());  // Assuming dono is a Cliente instance
            stm.setString(3, veiculo.getClass().getName());
            // Execute the query
            stm.executeUpdate();

        } catch (SQLException e) {
            // Database error!
            e.printStackTrace();
            throw new RuntimeException("Error updating Veiculo: " + e.getMessage(), e);
        }

        return veiculo;
    }


    @Override
    public Veiculo remove(Object key) {
        Veiculo t = this.get(key);
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement();) {
            // apagar a turma
            stm.executeUpdate("DELETE FROM Veiculo WHERE matricula='"+key+"'");
        } catch (Exception e) {
            // Database error!
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return t;
    }
    @Override
    public void putAll(Map<? extends String, ? extends Veiculo> m) {
        for(Veiculo t : m.values()) {
            this.put(t.getMatricula(), t);
        }
    }

    @Override
    public void clear() {
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement()) {
            stm.executeUpdate("TRUNCATE Veiculo");
        } catch (SQLException e) {
            // Database error!
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
    }

    @Override
    public Set<String> keySet() {
        Set<String> servicos = new HashSet<>();
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement();
             ResultSet rs = stm.executeQuery("SELECT matricula FROM Veiculo")) {
            while (rs.next()) {
                servicos.add(rs.getString("matricula"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return servicos;
    }
    @Override
    public Collection<Veiculo> values() {
        Collection<Veiculo> res = new HashSet<>();
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement();
             ResultSet rs = stm.executeQuery("SELECT matricula FROM Veiculo")) { // ResultSet com os ids de todas os serviços
            while (rs.next()) {
                String idt = rs.getString("matricula"); // Obtemos um id de turma do ResultSet
                Veiculo t = this.get(idt);                    // Utilizamos o get para construir as turmas uma a uma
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
    public Set<Entry<String, Veiculo>> entrySet() {
        Map.Entry<String, Veiculo> entry;
        HashSet<Map.Entry<String, Veiculo>> col = new HashSet<>();
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement();
             ResultSet rs = stm.executeQuery("SELECT matricula FROM veiculo")) {
            while (rs.next()) {
                entry =  new AbstractMap.SimpleEntry<>(rs.getString("matricula"),this.get(rs.getString("matricula")));
                col.add(entry);
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new NullPointerException(e.getMessage());
        }
        return col;
    }

    private Cliente getClienteByNIF(String nif) {
        Cliente cliente = null;
        try (Connection conn = DriverManager.getConnection(DAOconfig.URL, DAOconfig.USERNAME, DAOconfig.PASSWORD);
             Statement stm = conn.createStatement();
             ResultSet rs = stm.executeQuery("SELECT * FROM Cliente WHERE nif='" + nif + "'")) {
            if (rs.next()) {
                // Extract data from the result set
                String nome = rs.getString("nome");
                long nrTelefone = rs.getLong("n_telemovel");
                String email = rs.getString("email");
                String morada = rs.getString("morada");
                // Add more fields as needed
                // Create Cliente instance
                cliente = new Cliente(nif,nrTelefone,email,morada,nome);

            }
        } catch (SQLException e) {
            // Handle the exception or log an error
            e.printStackTrace();
        }
        return cliente;
    }

    private List<Integer> getServicosVeiculo(Object key, Statement stm) throws SQLException {
        List<Integer> servicos = new ArrayList<>();
        try (ResultSet rsa = stm.executeQuery("SELECT * FROM Servico WHERE matricula='"+key+"'")) {
            while(rsa.next()) {
                servicos.add(rsa.getInt("id"));
            }
        } // execepção é enviada a quem chama o método - este try serve para fechar o ResultSet automaticamente
        return servicos;
    }
}
