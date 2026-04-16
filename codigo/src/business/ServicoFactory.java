package business;
public class ServicoFactory {
    private static ServicoFactory singleton = null;

    public ServicoFactory(){

    }
    public static ServicoFactory getInstance() {
        if (ServicoFactory.singleton == null) {
            ServicoFactory.singleton = new ServicoFactory();
        }
        return ServicoFactory.singleton;
    }

    public Servico newServico(Veiculo v, String nomeServico, String tipoServico,int servicoCount,int idPosto){
        Servico ser = null;
        if(tipoServico.equals("business.SGasoleo")){
            ser = new SGasoleo(servicoCount,v.getMatricula(),nomeServico,Estado.Pendente,idPosto);
        }
        else if(tipoServico.equals("business.SGasolina")){
            ser = new SGasolina(servicoCount,v.getMatricula(),nomeServico,Estado.Pendente,idPosto);
        }
        else if(tipoServico.equals("business.SCombustao")){
            ser = new SCombustao(servicoCount,v.getMatricula(),nomeServico,Estado.Pendente,idPosto);
        }
        else if(tipoServico.equals("business.SEletrico")){
            ser = new SEletrico(servicoCount,v.getMatricula(),nomeServico,Estado.Pendente,idPosto);
        }
        else if(tipoServico.equals("business.SUniversal")){
            ser = new SUniversal(servicoCount,v.getMatricula(),nomeServico,Estado.Pendente,idPosto);
        }
            return ser;
    }
}
