package business;

import java.util.List;

public class VGasoleo extends VCombustao{
    public VGasoleo(String matricula, Cliente cl, List<Integer> idsServicos) {
        super(matricula,cl,idsServicos);
    }
    public boolean validaTipo(String tipoServico){
        return tipoServico.equals("business.SGasoleo") || tipoServico.equals("business.SUniversal");
    }
}
