package business;

import java.util.Arrays;
import java.util.List;

public class VGasolina extends VCombustao{
    public VGasolina(String matricula,Cliente cl,List<Integer> idServicos){
        super(matricula, cl,idServicos);

    }
    public boolean validaTipo(String tipoServico){
        return tipoServico.equals("business.SGasolina") || tipoServico.equals("business.SUniversal");
    }

}
