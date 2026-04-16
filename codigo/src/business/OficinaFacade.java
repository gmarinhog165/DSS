package business;

import data.FuncionarioDAO;
import data.PostoTrabalhoDAO;
import data.VeiculoDAO;

import java.io.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

import java.util.*;

public class OficinaFacade implements IOficinaFacade{

    private final Map<Integer,PostoTrabalho> postos;
    private final Map<String,Veiculo> veiculos;

    private final Map<Integer,Funcionario> funcionarios;


    private int servicoCount;
    private int registoCount;

    public OficinaFacade() {
        this.postos = PostoTrabalhoDAO.getInstance();
        this.veiculos = VeiculoDAO.getInstance();
        this.funcionarios = FuncionarioDAO.getInstance();
        this.servicoCount = readServicoCount();
        this.registoCount = readRegistoCount();
    }

    public boolean existePosto(int numPosto){
        return postos.containsKey(numPosto);
    }
    public boolean existeFunc(int idFunc){
        return funcionarios.containsKey(idFunc);
    }


    public boolean adicionaServico(int numPosto, List<String> nomeServ, String matricula){

        PostoTrabalho posto = postos.get(numPosto);

        Veiculo v = veiculos.get(matricula);

        boolean sucess = posto.newServicoManager(v,nomeServ,servicoCount);

        if(sucess){
            servicoCount += nomeServ.size();
            return true;
        }
        else{
            --servicoCount;
            return false;
        }
    }
    public boolean existeVeiculo(String matricula){
        return veiculos.containsKey(matricula);
    }
    public List<String> getServicosPossiveis(int idPosto){
        PostoTrabalho posto = postos.get(idPosto);
        Servico instanceOfMyClass=null;
        try {
            String className = posto.getTipoServico();
            Class<?> myClass = Class.forName(className);

            // Get the default (parameterless) constructor
            Constructor<?> constructor = myClass.getDeclaredConstructor();


            // Create an instance of the class using the constructor
            instanceOfMyClass = (Servico) constructor.newInstance();

            return instanceOfMyClass.getServicosPossiveis();
        } catch (ClassNotFoundException | NoSuchMethodException | IllegalAccessException | InstantiationException | InvocationTargetException e) {
            // Handle exceptions appropriately
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public boolean validaVeiculoPosto(String matricula, int numPosto) {
        Veiculo v = veiculos.get(matricula);
        PostoTrabalho p = postos.get(numPosto);
        return v.validaTipo(p.getTipoServico());
    }

    private int readServicoCount(){
        int count = 0; // Default value if reading fails or file is empty

        try (Scanner scanner = new Scanner(new File("src/numServs.txt"))) {
            if (scanner.hasNextInt()) {
                count = scanner.nextInt();
            } else {
                System.out.println("File is empty or does not contain an integer.");
            }
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
        return count;
    }
    private int readRegistoCount(){
        int count = 0; // Default value if reading fails or file is empty

        try (Scanner scanner = new Scanner(new File("src/numRegs.txt"))) {
            if (scanner.hasNextInt()) {
                count = scanner.nextInt();
            } else {
                System.out.println("File is empty or does not contain an integer.");
            }
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
        return count;
    }

    public void writeRegistoCount(){
        try (PrintWriter writer = new PrintWriter(new FileWriter("src/numRegs.txt"))) {
            writer.print(this.registoCount);
        } catch (IOException e) {
            throw new RuntimeException("Error writing to file: " + e.getMessage(), e);
        }
    }


    public void writeServicoCount() {
        try (PrintWriter writer = new PrintWriter(new FileWriter("src/numServs.txt"))) {
            writer.print(this.servicoCount);
        } catch (IOException e) {
            throw new RuntimeException("Error writing to file: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean efetuarSaida(int idPosto) {
        PostoTrabalho p = postos.get(idPosto);

        boolean ret = p.efetuarSaida();
        p.setIdFuncionario(0);
        this.postos.put(p.getId(),p);//para atualizar o funcionário que tem dentro
        return ret;
    }
    @Override
    public boolean efetuaEntrada(int idPosto, int idFunc) {
        PostoTrabalho p = postos.get(idPosto);
        Funcionario f = funcionarios.get(idFunc);
        String ts = p.getTipoServico();
        boolean b = f.validaCompetencias(ts);
        if(b){
            boolean ret = p.efetuarEntrada(f,++registoCount);

            if(ret){
                postos.put(p.getId(),p);
            }
            else{
                --registoCount;
                b = false;
            }
        }
        return b;
    }

    @Override
    public List<String> consultarServicos(int idPosto){
        PostoTrabalho p = this.postos.get(idPosto);
        if(p.buscaServicos()==null){
            return new ArrayList<>();
        }
        else return p.buscaServicos();
    }


    @Override
    public String iniciaServico(int idPosto){
        PostoTrabalho posto = postos.get(idPosto);

        return posto.comecaServico();
    }
    @Override
    public boolean terminarServico(int idPosto, String motivo) {
        boolean b = false;
        PostoTrabalho posto = postos.get(idPosto);

        Servico s = posto.atualizaERemoveServico(motivo);

        if(s!=null){
            String matricula = s.getMatricula();
            Veiculo v = this.veiculos.get(matricula);
            v.notificaCliente();
            b = true;
        }
        return b;
    }
}
