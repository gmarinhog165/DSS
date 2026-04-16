package business;

import java.util.Arrays;
import java.util.List;

public class VCombustao extends Veiculo implements ICombustao{
    public VCombustao(String matricula, Cliente cl,List<Integer> idServicos){
        super(matricula,cl,idServicos);

    }

    @Override
    public boolean validaTipo(String tipoServico) {
        return tipoServico.equals("business.SCombustao") || tipoServico.equals("business.SGasolina") || tipoServico.equals("business.SGasoleo");
    }

}
