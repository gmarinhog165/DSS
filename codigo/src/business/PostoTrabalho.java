package business;

import data.FuncionarioDAO;
import data.PostoTrabalhoDAO;
import data.ServicoDAO;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class PostoTrabalho {
    private FuncionarioDAO funcionarios;
    private ServicoDAO servicos;
    private int HORADEFECHO = 21;
    private ServicoFactory factory = ServicoFactory.getInstance();
    private int idPosto;
    private String tipoServico;
    private int idFuncionario;
    private List<Integer> idsServicos;

    public int getId(){
        return idPosto;
    }

    public String getTipoServico() {
        return tipoServico;
    }

    public int getIdFuncionario() {
        return idFuncionario;
    }

    public List<Integer> getIdsServicos() {
        return idsServicos;
    }

    public PostoTrabalho(int idPosto, String tipoServico, int idFuncionario, List<Integer> idsServicos) {
        this.idPosto = idPosto;
        this.tipoServico = tipoServico;
        this.idFuncionario = idFuncionario;
        this.idsServicos = idsServicos;
        this.funcionarios = FuncionarioDAO.getInstance();
        this.servicos = ServicoDAO.getInstance();
    }

    public void setIdFuncionario(int id){
        this.idFuncionario = id;

    }

    //returns new servico id

    public boolean newServicoManager(Veiculo v,List<String> nomeServico,int servicoCount){
        List<Servico> novo = new ArrayList<>();

        boolean b = false;

        if(v.validaTipo(this.tipoServico)){

            for(String nser : nomeServico){
                novo.add(factory.newServico(v,nser,this.tipoServico,++servicoCount,this.idPosto));
            }

            LocalDateTime previsto = analisaServicos(novo);

            if(previsto != null){
                System.out.println("Hora de fim prevista é: " + previsto.getHour() + ":" + previsto.getMinute() + "h");

                for(Servico s : novo){
                    s.setIdPosto(this.idPosto);
                    servicos.put(s.getId(),s);
                }
                b = true;
            }
        }
        return b;
    }


    @Override
    public String toString() {
        return "PostoTrabalho{" +
                "factory=" + factory +
                ", idPosto=" + idPosto +
                ", tipoServico='" + tipoServico + '\'' +
                ", idFuncionario='" + idFuncionario + '\'' +
                ", idsServicos=" + idsServicos +
                '}';
    }

    public boolean efetuarEntrada(Funcionario f,int registoCount){
        boolean b = false;
        if(this.idFuncionario==0){
            setIdFuncionario(f.getId());
            b = f.updateEntrada(registoCount);
        }
        return b;
    }

    public boolean efetuarSaida(){
        boolean suc = false;
        if(this.idFuncionario!=0){
            Funcionario f = this.funcionarios.get(idFuncionario);
            suc = f.updateSaida();
        }
        return suc;
    }

    public LocalDateTime analisaServicos(List<Servico> serv){

        int packTime = 0;
        for(Servico s : serv){
            packTime += s.getDuracaoMin();
        }

        LocalDateTime dataAtual = LocalDateTime.now();
        int tot = 0;
        Servico ser = null;

        for (int i=0;i<idsServicos.size();i++){
            ser = servicos.get(idsServicos.get(i));
            if (ser.getEstado() == Estado.Pendente) {
                tot += ser.getDuracaoMin();
            } else {
                //O chrono devolve um valor negativo
                long temp = Math.max(0, packTime + ChronoUnit.MINUTES.between(dataAtual, ser.getDataInicio()));
            }
        }
        LocalDateTime limiteHorario = LocalDateTime.of(dataAtual.getYear(), dataAtual.getMonth(), dataAtual.getDayOfMonth(), HORADEFECHO, 0);

        if (dataAtual.plusMinutes(tot+packTime).isBefore(limiteHorario)) {
            return dataAtual.plusMinutes(tot + packTime);
        }
        else
            return null;
    }

    public List<String> buscaServicos(){
        if(!idsServicos.isEmpty()){
            List<String> ret = new ArrayList<>();
            for(int i=0;i<idsServicos.size();i++){
                ret.add(servicos.get(idsServicos.get(i)).toString());
            }
            return ret;
        }
        else return null;
    }

    public String comecaServico(){
        String ret = null;
        if(!idsServicos.isEmpty()){
            int s = idsServicos.getFirst();

            Servico first = servicos.get(s);

            if(first.getEstado() == Estado.Pendente){
                first.setEstado(Estado.Iniciado);
                first.setDataInicio(LocalDateTime.now());
                servicos.put(first.getId(),first);
                ret = first.toString();
            }
        }
        return ret;
    }

    public Servico atualizaERemoveServico(String motivo){
        Servico ret = null;
        if(!idsServicos.isEmpty()){
            int s = idsServicos.remove(0);
            ret = servicos.get(s);

            if(ret.getEstado() == Estado.Iniciado){
                if(motivo==null){
                    ret.setEstado(Estado.Terminado);
                }
                else{
                    ret.setEstado(Estado.Falhado);
                    ret.setMotivoDeFalha(motivo);
                }
                ret.removeIdPosto();
                servicos.put(ret.getId(),ret);
            }
            else{
                ret = null;
            }
        }
        return ret;
    }

}
