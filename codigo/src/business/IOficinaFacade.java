package business;

import java.time.LocalDateTime;
import java.util.List;

public interface IOficinaFacade{
    boolean existePosto(int numPosto);
    boolean existeFunc(int idFunc);
    boolean adicionaServico(int numPosto,List<String> nomeServ,String matricula);
    boolean existeVeiculo(String matricula);
    List<String> getServicosPossiveis(int idPosto);
    boolean validaVeiculoPosto(String matricula, int numPosto);
    void writeServicoCount();
    void writeRegistoCount();

    boolean efetuarSaida(int idPosto);

    boolean efetuaEntrada(int idPosto, int idFunc);

    List<String> consultarServicos(int idPosto);
    String iniciaServico(int idPosto);
    boolean terminarServico(int idPosto,String motivo);
}

