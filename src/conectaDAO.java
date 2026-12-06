import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Abre conexoes JDBC com configuracao local, sem publicar senhas no codigo. */
public class conectaDAO {

    public Connection connectDB() throws SQLException {
        Properties config = new Properties();
        Path arquivo = Path.of("db.properties");
        if (Files.exists(arquivo)) {
            try (Reader reader = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
                config.load(reader);
            } catch (IOException erro) {
                throw new SQLException("Nao foi possivel ler db.properties.", erro);
            }
        }
        String url = configurar("LEILOES_DB_URL", config, "url", "jdbc:mysql://localhost:3306/uc11");
        String usuario = configurar("LEILOES_DB_USER", config, "user", "root");
        String senha = configurar("LEILOES_DB_PASSWORD", config, "password", "");
        DriverManager.setLoginTimeout(5);
        return DriverManager.getConnection(url, usuario, senha);
    }

    private String configurar(String ambiente, Properties config, String chave, String padrao) {
        String valor = System.getenv(ambiente);
        return valor != null ? valor : config.getProperty(chave, padrao);
    }
}
