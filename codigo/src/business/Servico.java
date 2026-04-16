package business;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public abstract class Servico {
    private int id;
    private int duracaoMin;
    private LocalDateTime dataInicio;
    private String descricao;
    private String motivoDeFalha;
    private String matricula;
    private int idPosto;
    private Estado estado;

    private List<String> servicosPossiveis = new ArrayList<>();

    @Override
    public String toString() {
        return "Servico:" +
                " duracaoMin=" + duracaoMin +
                //", dataInicio=" + dataInicio.getHour() +":" + dataInicio.getMinute()+"h"+
                ", descricao='" + descricao + '\'' +
                ", matricula='" + matricula + '\'' +
                ", estado=" + estado;
    }


    public Servico(int id, LocalDateTime dataInicio, String descricao, String motivoDeFalha, String matricula, String estado,int idPosto) {
        this.id = id;
        this.duracaoMin = 5;
        this.dataInicio = dataInicio;
        this.descricao = descricao;
        this.motivoDeFalha = motivoDeFalha;
        this.matricula = matricula;
        this.estado = Estado.valueOf(estado);
        this.idPosto = idPosto;
    }
    public Servico(int id,String matricula,String descricao, Estado estado,int idPosto) {
        this.id = id;
        this.duracaoMin = 5;
        this.matricula = matricula;
        this.descricao = descricao;
        this.estado = estado;
        this.dataInicio = null;
        this.id = id;
        this.motivoDeFalha = null;
        this.idPosto = idPosto;
    }

    public Servico(){

    }

    public void setDataInicio(LocalDateTime dataInicio) {
        this.dataInicio = dataInicio;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public void setMotivoDeFalha(String motivoDeFalha) {
        this.motivoDeFalha = motivoDeFalha;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    public int getDuracaoMin() {
        return duracaoMin;
    }

    public int getId() {
        return id;
    }

    public LocalDateTime getDataInicio() {
        return dataInicio;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getMotivoDeFalha() {
        return motivoDeFalha;
    }

    public String getMatricula() {
        return matricula;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setIdPosto(int idPosto) {
        this.idPosto = idPosto;
    }

    public int getIdPosto() {
        return idPosto;
    }
    public List<String> getServicosPossiveis(){
        return this.servicosPossiveis;
    }

    public void addServicosPossiveis(List<String> servicosPossiveis){
        this.servicosPossiveis.addAll(servicosPossiveis);
    }
    public void removeIdPosto(){
        this.idPosto = 0;
    }
}
