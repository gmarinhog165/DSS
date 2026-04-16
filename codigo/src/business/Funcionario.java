package business;

import data.RegistoDAO;

import java.time.LocalDateTime;
import java.util.List;

public class Funcionario{
    private RegistoDAO registos;
    private int id;
    private List<String> competencias;

    private List<Integer> idsRegistos;


    public Integer getId() {
        return this.id;
    }

    public Funcionario(int id, List<String> competencias,List<Integer> registos) {
        this.id = id;
        this.competencias = competencias;
        this.registos = RegistoDAO.getInstance();
        this.idsRegistos = registos;
    }

    public List<String> getCompetencias() {
        return competencias;
    }

    public boolean updateEntrada(int registoCount){
        boolean b = false;
        if(!idsRegistos.isEmpty()){
            int idlast = idsRegistos.getLast();
            Registo last = registos.get(idlast);

            if(last.getDataFim()!=null){
                b = true;
            }
        }
        if(idsRegistos.isEmpty() || b){
            Registo r = new Registo(registoCount,this.id);
            r.setDataInicio(LocalDateTime.now());
            registos.put(registoCount,r);
            b = true;
        }

        return b;
    }

    public boolean updateSaida(){
        boolean suc = false;
        if(!idsRegistos.isEmpty()){
            int idReg = idsRegistos.getFirst();
            Registo reg = registos.get(idReg);

            if(reg.getDataFim()==null){
                reg.setDataFim(LocalDateTime.now());
                registos.put(reg.getId(),reg);
                suc = true;
            }
        }
        return suc;
    }

    public boolean validaCompetencias(String ts){
        boolean b = this.competencias.contains(ts);
        return b;
    }

}
