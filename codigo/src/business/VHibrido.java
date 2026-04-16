package business;

import java.util.List;

public class VHibrido extends VEletrico implements ICombustao{
    private VCombustao vCombustao;

    public VHibrido(String matricula,Cliente cl,List<Integer> idServicos) {
        super(matricula,cl,idServicos);
        vCombustao = new VCombustao(matricula,cl,idServicos);
    }

    public boolean validaTipo(String tipoServico){
        return vCombustao.validaTipo(tipoServico) || super.validaTipo(tipoServico);
    }
}
