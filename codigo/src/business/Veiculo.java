package business;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public abstract class Veiculo{
    private String matricula;
    private Cliente dono;

    private List<Integer> idsServicos;

    public Veiculo(String matricula,Cliente cl,List<Integer> idsServicos) {
        this.matricula=matricula;
        this.dono = cl;
        this.idsServicos = idsServicos;
    }

    public String getMatricula() {
        return matricula;
    }

    public abstract boolean validaTipo(String tipoServico);

    @Override
    public String toString() {
        return "Veiculo{" +
                "matricula='" + matricula + '\'' +
                ", dono=" + dono.toString() +
                '}';
    }

    public Cliente getDono() {
        return dono;
    }

    public void notificaCliente(){
        this.dono.enviaMensagem();
    }

}
