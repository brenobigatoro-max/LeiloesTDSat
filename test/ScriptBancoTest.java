import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.ArrayList;

public class ScriptBancoTest {
    static ArrayList<String> registros(Connection conn) throws Exception {
        ArrayList<String> rows=new ArrayList<>();
        try(Statement query=conn.createStatement();ResultSet result=query.executeQuery("SELECT id, nome, valor, status FROM produtos ORDER BY id")) {
            while(result.next()) rows.add(result.getLong("id")+"|"+result.getString("nome")+"|"+result.getObject("valor")+"|"+result.getString("status"));
        }
        return rows;
    }
    public static void main(String[] args) throws Exception {
        String sql=Files.readString(Path.of("sql/uc11.sql"),StandardCharsets.UTF_8);
        StringBuilder comandos=new StringBuilder();
        for(String line:sql.split("\\R")) {
            if(!line.stripLeading().startsWith("--")) comandos.append(line).append('\n');
        }
        try(Connection conn=new conectaDAO().connectDB()) {
            ArrayList<String> antes=registros(conn);
            for(String comando:comandos.toString().split(";")) {
                if(!comando.isBlank()) try(Statement statement=conn.createStatement()) { statement.execute(comando); }
            }
            if(!antes.equals(registros(conn))) throw new AssertionError("Importacao alterou os dados existentes");
            System.out.println("PASSOU: script SQL executado sem erros; dados existentes preservados: "+antes.size()+" produtos.");
        }
    }
}
