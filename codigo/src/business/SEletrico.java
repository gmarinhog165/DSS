package business;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

public class SEletrico extends Servico{
    private String tVeiculo;

    public SEletrico(int id, LocalDateTime dataInicio, String descricao, String motivoDeFalha, String matricula, String estado,int idPosto){
        super(id, dataInicio, descricao, motivoDeFalha, matricula, estado,idPosto);
        super.addServicosPossiveis(Arrays.asList("avaliação do desempenho da bateria", "substituição da bateria"));
    }
    public SEletrico(int id,String matricula,String nomeServico, Estado estado,int idPosto){
        super(id,matricula,nomeServico,estado,idPosto);
        super.addServicosPossiveis(Arrays.asList("avaliação do desempenho da bateria", "substituição da bateria"));
    }

    public SEletrico(){
        super();
        super.addServicosPossiveis(Arrays.asList("avaliação do desempenho da bateria", "substituição da bateria"));

    }
    @Override
    public List<String> getServicosPossiveis(){
        return super.getServicosPossiveis();
    }
}
