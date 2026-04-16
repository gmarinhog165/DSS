package business;

public class Cliente {
    private String nif;
    private long nrTelefone;
    private String email;
    private String morada;
    private String nome;

    // TODO: 02/01/2024  
    public void enviaMensagem(){
        System.out.println("Mensagem enviada para o cliente: " + nome + " no número de telefone: " + nrTelefone);
    }

    public Cliente(String nif, long nrTelefone, String email, String morada, String nome) {
        this.nif = nif;
        this.nrTelefone = nrTelefone;
        this.email = email;
        this.morada = morada;
        this.nome = nome;
    }

    @Override
    public String toString() {
        return "Cliente{" +
                "nif='" + nif + '\'' +
                ", nrTelefone=" + nrTelefone +
                ", email='" + email + '\'' +
                ", morada='" + morada + '\'' +
                ", nome='" + nome + '\'' +
                '}';
    }

    public String getNif() {
        return nif;
    }
}
