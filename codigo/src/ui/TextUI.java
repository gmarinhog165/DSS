/*
 *  DISCLAIMER: Este código foi criado para discussão e edição durante as aulas práticas de DSS, representando
 *  uma solução em construção. Como tal, não deverá ser visto como uma solução canónica, ou mesmo acabada.
 *  É disponibilizado para auxiliar o processo de estudo. Os alunos são encorajados a testar adequadamente o
 *  código fornecido e a procurar soluções alternativas, à medida que forem adquirindo mais conhecimentos.
 */
package ui;

import business.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

/**
 * Exemplo de interface em modo texto.
 *
 * @author DSS
 * @version 20230915
 */
public class TextUI {
    // O model tem a 'lógica de negócio'.
    private final IOficinaFacade model;

    // Scanner para leitura
    private final Scanner scin;

    /**
     * Construtor.
     *
     * Cria os menus e a camada de negócio.
     */
    public TextUI() {

        this.model = new OficinaFacade();
        scin = new Scanner(System.in);
    }

    /**
     * Executa o menu principal e invoca o método correspondente à opção seleccionada.
     */
    public void run() {
        System.out.println("Bem vindo à E.S.Ideal!");
        this.menuPrincipal();
        this.model.writeServicoCount();
        this.model.writeRegistoCount();
        System.out.println("Até breve...");
    }

    // Métodos auxiliares - Estados da UI

    /**
     * Estado - Menu Principal
     */
    private void menuPrincipal() {
        Menu menu = new Menu(new String[]{
                "Receção",
                "Mecânicos"
        });

        // Registar pré-condições das transições
        //menu.setPreCondition(3, ()->this.model.haAlunos() && this.model.haTurmas());
        //menu.setPreCondition(4, ()->this.model.haTurmasComAlunos());

        // Registar os handlers das transições
        menu.setHandler(1, this::rececao);
        menu.setHandler(2, this::mecanicos);
        menu.run();
    }

    /**
     *  Estado - Gestão de Alunos
     */
    private void rececao() {
        Menu menu = new Menu("Receção", new String[]{
                "Adicionar Serviços"
        });
        // Registar os handlers
        menu.setHandler(1,this::adicionarPackServico);
        menu.run();
    }


    private void adicionarPackServico() {
        try {
            System.out.println("Número do posto: ");
            String numPosto = scin.nextLine();
            List<String> servicosACriar = new ArrayList<>();

            if (this.model.existePosto(Integer.parseInt(numPosto))){
                System.out.println("Matricula do veiculo: ");
                String matricula = scin.nextLine();

                //este método verifica se o veiculo existe
                boolean valMatr = this.model.existeVeiculo(matricula);

                if(valMatr){
                    if(this.model.validaVeiculoPosto(matricula,Integer.parseInt(numPosto))){

                        List<String> servicos = this.model.getServicosPossiveis(Integer.parseInt(numPosto));

                        while (true){
                            for(int i=0;i<servicos.size();i++){
                                System.out.println(i+1 + "- " + servicos.get(i));
                            }
                            System.out.println("Número do serviço: (pressione 0 para terminar de adicionar)");

                            String numServ = scin.nextLine();
                            if(Integer.parseInt(numServ)==0){
                                break;
                            }
                            else{
                                servicosACriar.add(servicos.get(Integer.parseInt(numServ)-1));
                            }

                        }
                        if(!servicosACriar.isEmpty()){
                            boolean ret = this.model.adicionaServico(Integer.parseInt(numPosto),servicosACriar,matricula);

                            if(ret) System.out.println("Serviços adicionados!");
                            else System.out.println("Não é possível adicionar esses serviço!");
                        }
                        else{
                            System.out.println("Nenhum serviço adicionado");
                        }



                    }
                    else{
                        System.out.println("Veiculo não é compativel com este posto!");
                    }

                }
                else{
                    System.out.println("Veiculo não existe ou não é compatível com este posto!");
                }
            } else {
                System.out.println("Esse posto não existe!");
            }
        }
        catch (NullPointerException e) {
            System.out.println(e.getMessage());
        }
    }

    private void mecanicos() {
        Menu menu = new Menu("Mecânicos", new String[]{
                "Efetuar entrada",
                "Efetuar saida",
                "Consultar serviços",
                "Iniciar serviço",
                "Terminar serviço",
                "Terminar serviço com falha"
        });
        // Registar os handlers
        menu.setHandler(1, this::efetuarEntrada);
        menu.setHandler(2, this::efetuarSaida);
        menu.setHandler(3, this::consultarServicos);
        menu.setHandler(4, this::iniciarServico);
        menu.setHandler(5, this::terminarServico);
        menu.setHandler(6,this::terminarServicoErro);

        menu.run();
    }

    public void efetuarEntrada(){
        System.out.println("Número do posto: ");
        String numPosto = scin.nextLine();
        if (this.model.existePosto(Integer.parseInt(numPosto))){
            System.out.println("Introduza o seu id de funcionário:");
            String idFunc = scin.nextLine();
            if (this.model.existeFunc(Integer.parseInt(idFunc))){

                boolean ret = this.model.efetuaEntrada(Integer.parseInt(numPosto),Integer.parseInt(idFunc));

                if(ret) System.out.println("Entrada registada com sucesso!");
                else{
                    System.out.println("Entrada falhou!");
                }
            }
            else{
                System.out.println("O id de funcionário dado não existe!");
            }


        }
        else{
            System.out.println("Esse posto não existe!");
        }
    }
    public void efetuarSaida(){
        System.out.println("Número do posto: ");
        String numPosto = scin.nextLine();
        if (this.model.existePosto(Integer.parseInt(numPosto))){
            boolean ret = this.model.efetuarSaida(Integer.parseInt(numPosto));
            if(ret) System.out.println("Saida efetuada com sucesso!");
            else System.out.println("Não é possível efetuar saida!");
        }
        else
            System.out.println("Esse posto não existe!");
    }
    public void consultarServicos(){
        System.out.println("Número do posto: ");
        String numPosto = scin.nextLine();
        if (this.model.existePosto(Integer.parseInt(numPosto))){
            List<String> servs = this.model.consultarServicos(Integer.parseInt(numPosto));
            if(!servs.isEmpty()){
                for(int i=0;i<servs.size();i++){
                    System.out.println(servs.get(i).toString());
                }
            }
            else System.out.println("Não há serviços pendentes!");

        }
        else{
            System.out.println("Esse posto não existe!");
        }

    }
    public void iniciarServico(){
        System.out.println("Número do posto: ");
        String numPosto = scin.nextLine();
        if (this.model.existePosto(Integer.parseInt(numPosto))){
            String ret = this.model.iniciaServico(Integer.parseInt(numPosto));

            if(ret == null){
                System.out.println("Não é possível iniciar servico no posto.");
            }
            else{
                System.out.println(ret);
            }
        }
        else{
            System.out.println("Esse posto não existe!");
        }

    }
    public void terminarServico(){
        System.out.println("Número do posto: ");
        String numPosto = scin.nextLine();

        if (this.model.existePosto(Integer.parseInt(numPosto))){
            boolean ret = this.model.terminarServico(Integer.parseInt(numPosto),null);
            if(ret) System.out.println("Serviço terminado com sucesso!");
            else System.out.println("Não foi possível terminar serviço!");
        }
    }
    public void terminarServicoErro(){
        System.out.println("Número do posto: ");
        String numPosto = scin.nextLine();

        if (this.model.existePosto(Integer.parseInt(numPosto))){
            System.out.println("Insira o motivo da falha no serviço: ");
            String motivo = scin.nextLine();
            boolean ret = this.model.terminarServico(Integer.parseInt(numPosto),motivo);
            if(ret) System.out.println("Serviço terminado com sucesso!");
            else System.out.println("Não foi possível terminar serviço!");
        }
    }

}
