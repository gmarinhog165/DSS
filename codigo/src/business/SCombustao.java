package business;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

public class SCombustao extends Servico{
    private String tVeiculo;

    public SCombustao(int id, LocalDateTime dataInicio, String descricao, String motivoDeFalha, String matricula, String estado,int idPosto){
        super(id, dataInicio, descricao, motivoDeFalha, matricula, estado,idPosto);
        super.addServicosPossiveis(Arrays.asList("mudança de óleo do motor","substituição do filtros de óleo","substituição do filtro de combustível","substituição do filtro ar do motor","substituição do conversor catalítico","substituição da bateria de arranque"));
    }
    public SCombustao(int id,String matricula,String nomeServico, Estado estado,int idPosto){
        super(id,matricula,nomeServico,estado,idPosto);
        super.addServicosPossiveis(Arrays.asList("mudança de óleo do motor","substituição do filtros de óleo","substituição do filtro de combustível","substituição do filtro ar do motor","substituição do conversor catalítico","substituição da bateria de arranque"));
    }
    public SCombustao(){
        super();
        super.addServicosPossiveis(Arrays.asList("mudança de óleo do motor","substituição do filtros de óleo","substituição do filtro de combustível","substituição do filtro ar do motor","substituição do conversor catalítico","substituição da bateria de arranque"));
    }
    @Override
    public List<String> getServicosPossiveis(){
        return super.getServicosPossiveis();
    }
}
