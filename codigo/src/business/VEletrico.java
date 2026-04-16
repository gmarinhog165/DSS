package business;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class VEletrico extends Veiculo{
    public VEletrico(String matricula,Cliente cl,List<Integer> idServicos){
        super(matricula,cl,idServicos);

    }
    @Override
    public boolean validaTipo(String tipoServico){
        return tipoServico.equals("business.SEletrico") || tipoServico.equals("business.SUniversal");
    }

}
