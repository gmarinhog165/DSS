package business;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

public class SGasoleo extends SCombustao{
    private String tVeiculo;

    public SGasoleo(int id, LocalDateTime dataInicio, String descricao, String motivoDeFalha, String matricula, String estado, int idPosto){
        super(id, dataInicio, descricao, motivoDeFalha, matricula, estado,idPosto);
        super.addServicosPossiveis(Arrays.asList("substituição das velas de incandescência","regeneração do filtro de partículas","substituição do filtro de partículas"));
    }

    public SGasoleo(int id,String matricula,String descricao ,Estado estado,int idPosto){

        super(id,matricula,descricao,estado,idPosto);
        super.addServicosPossiveis(Arrays.asList("substituição das velas de incandescência","regeneração do filtro de partículas","substituição do filtro de partículas"));
    }

    public SGasoleo(){
        super();
        super.addServicosPossiveis(Arrays.asList("substituição das velas de incandescência","regeneração do filtro de partículas","substituição do filtro de partículas"));
    }
    @Override
    public List<String> getServicosPossiveis(){
        return super.getServicosPossiveis();
    }

}
