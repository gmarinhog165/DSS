package business;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

public class SGasolina extends SCombustao{
    private String tVeiculo;

    public SGasolina(int id, LocalDateTime dataInicio, String descricao, String motivoDeFalha, String matricula, String estado , int idPosto){
        super(id, dataInicio, descricao, motivoDeFalha, matricula, estado,idPosto);
        super.addServicosPossiveis(Arrays.asList("substituição da válvula do acelerador (borboleta)","substituição das velas de ignição"));
    }

    public SGasolina(int id,String matricula,String nomeServico, Estado estado,int idPosto){
        super(id,matricula,nomeServico,estado,idPosto);
        super.addServicosPossiveis(Arrays.asList("substituição da válvula do acelerador (borboleta)","substituição das velas de ignição"));
    }
    public SGasolina(){
        super();
        super.addServicosPossiveis(Arrays.asList("substituição da válvula do acelerador (borboleta)","substituição das velas de ignição"));
    }
    @Override
    public List<String> getServicosPossiveis(){
        return super.getServicosPossiveis();
    }
}
