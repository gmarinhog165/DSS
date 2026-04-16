import ui.TextUI;
public class Main {

    public static void main(String[] args){
        try {
            new ui.TextUI().run();
        }
        catch (Exception e) {
            e.printStackTrace();
            System.out.println("Erro fatal: "+e.getMessage()+" ["+ e +"]");
        }
    }
}