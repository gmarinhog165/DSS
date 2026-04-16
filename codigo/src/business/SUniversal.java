package business;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

public class SUniversal extends Servico{
    private String tVeiculo;

    public SUniversal(int id, LocalDateTime dataInicio, String descricao, String motivoDeFalha, String matricula, String estado,int idPosto){
        super(id, dataInicio, descricao, motivoDeFalha, matricula, estado,idPosto);
        super.addServicosPossiveis(Arrays.asList("substituição dos pneus","calibragem das rodas","alinhamento da direção" ,"substituição dos injetores"
                ,"substituição dos calços dos travões","mudança do óleo dos travões","limpeza do interior","limpeza do exterior","substituição do filtro de ar da cabine"));

    }
    public SUniversal(int id,String matricula,String nomeServico, Estado estado,int idPosto){
        super(id,matricula,nomeServico,estado,idPosto);
        super.addServicosPossiveis(Arrays.asList("substituição dos pneus","calibragem das rodas","alinhamento da direção" ,"substituição dos injetores"
                ,"substituição dos calços dos travões","mudança do óleo dos travões","limpeza do interior","limpeza do exterior","substituição do filtro de ar da cabine"));
    }

    public SUniversal(){
        super();
        super.addServicosPossiveis(Arrays.asList("substituição dos pneus","calibragem das rodas","alinhamento da direção" ,"substituição dos injetores"
                ,"substituição dos calços dos travões","mudança do óleo dos travões","limpeza do interior","limpeza do exterior","substituição do filtro de ar da cabine"));
    }
    @Override
    public List<String> getServicosPossiveis(){
        return super.getServicosPossiveis();
    }
}
