package business;

import java.time.LocalDateTime;

public class Registo {
    private LocalDateTime dataInicio;
    private LocalDateTime dataFim;
    private int id;
    private int idFuncionario;

    public Registo(LocalDateTime dataInicio, LocalDateTime dataFim, int id, int idFuncionario) {
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
        this.id = id;
        this.idFuncionario = idFuncionario;
    }

    public LocalDateTime getDataInicio() {
        return dataInicio;
    }

    public LocalDateTime getDataFim() {
        return dataFim;
    }

    public void setDataInicio(LocalDateTime dataInicio) {
        this.dataInicio = dataInicio;
    }

    public Registo(int id, int idFuncionario) {
        this.id = id;
        this.idFuncionario = idFuncionario;
        this.dataFim=null;
        this.dataInicio=null;
    }

    public void setDataFim(LocalDateTime dataFim) {
        this.dataFim = dataFim;
    }

    public int getId() {
        return id;
    }

    public int getIdFuncionario() {
        return idFuncionario;
    }
}
