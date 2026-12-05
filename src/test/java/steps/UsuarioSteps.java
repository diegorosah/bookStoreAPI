package steps;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;

import client.AccountClient;
import io.cucumber.java.After;
import io.cucumber.java.Scenario;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;
import io.restassured.response.Response;
import support.TestData;

public class UsuarioSteps {

    private final AccountClient client = new AccountClient();

    private Response response;
    private String userName;
    private String password;
    private String userId;
    private String token;
    private boolean userDeleted;

    // ---------- Pré-condições ----------

    @Dado("que existe um usuário cadastrado")
    public void queExisteUmUsuarioCadastrado() {
        crioUmUsuarioComCredenciaisValidas();
        assertThat("Pré-condição: criar usuário. Corpo: " + response.asString(), response.statusCode(), is(201));
    }

    @Dado("que existe um usuário autenticado")
    public void queExisteUmUsuarioAutenticado() {
        queExisteUmUsuarioCadastrado();
        token = client.generateToken(userName, password).jsonPath().getString("token");
        assertThat("Pré-condição: gerar token", token, not(emptyOrNullString()));
    }

    // ---------- Ações ----------

    @Quando("crio um usuário com credenciais válidas")
    public void crioUmUsuarioComCredenciaisValidas() {
        userName = TestData.username();
        password = TestData.validPassword();
        response = client.createUser(userName, password);
        userId = response.jsonPath().getString("userID");
    }

    @Quando("tento criar outro usuário com o mesmo nome")
    public void tentoCriarOutroUsuarioComOMesmoNome() {
        response = client.createUser(userName, password);
    }

    @Quando("tento criar um usuário com nome {string} e senha {string}")
    public void tentoCriarUmUsuarioComNomeESenha(String nome, String senha) {
        String nomeUsado = "aleatorio".equals(nome) ? TestData.username() : nome;
        response = client.createUser(nomeUsado, senha);
        if (response.statusCode() == 201) {
            // A API aceitou dados que deveria recusar: guarda o usuário para a limpeza.
            userName = nomeUsado;
            password = senha;
            userId = response.jsonPath().getString("userID");
        }
    }

    @Quando("gero um token com as credenciais do usuário")
    public void geroUmTokenComAsCredenciaisDoUsuario() {
        response = client.generateToken(userName, password);
        token = response.jsonPath().getString("token");
    }

    @Quando("gero um token com a senha {string}")
    public void geroUmTokenComASenha(String senha) {
        response = client.generateToken(userName, senha);
    }

    @Quando("consulto os dados do usuário")
    public void consultoOsDadosDoUsuario() {
        response = client.getUser(userId, token);
    }

    @Quando("consulto os dados do usuário sem token")
    public void consultoOsDadosDoUsuarioSemToken() {
        response = client.getUser(userId, null);
    }

    @Quando("excluo o usuário")
    public void excluoOUsuario() {
        response = client.deleteUser(userId, token);
        userDeleted = response.statusCode() == 204;
    }

    // ---------- Validações ----------

    @Entao("a resposta deve ter status {int}")
    public void aRespostaDeveTerStatus(int statusEsperado) {
        assertThat("Status HTTP. Corpo: " + response.asString(), response.statusCode(), is(statusEsperado));
    }

    @Entao("a resposta deve seguir o contrato {string}")
    public void aRespostaDeveSeguirOContrato(String schema) {
        response.then().body(matchesJsonSchemaInClasspath("schemas/" + schema));
    }

    @Entao("o usuário retornado deve ter o nome informado")
    public void oUsuarioRetornadoDeveTerONomeInformado() {
        assertThat(response.jsonPath().getString("username"), equalTo(userName));
    }

    @Entao("a mensagem de erro deve ser {string}")
    public void aMensagemDeErroDeveSer(String mensagem) {
        assertThat(response.jsonPath().getString("message"), equalTo(mensagem));
    }

    @Entao("a mensagem de erro deve conter {string}")
    public void aMensagemDeErroDeveConter(String trecho) {
        assertThat(response.jsonPath().getString("message"), containsString(trecho));
    }

    @Entao("o status da autenticação deve ser {string}")
    public void oStatusDaAutenticacaoDeveSer(String status) {
        assertThat(response.jsonPath().getString("status"), equalTo(status));
    }

    @Entao("nenhum token deve ser retornado")
    public void nenhumTokenDeveSerRetornado() {
        assertThat(response.jsonPath().getString("token"), is(nullValue()));
    }

    @Entao("os dados devem ser do usuário cadastrado")
    public void osDadosDevemSerDoUsuarioCadastrado() {
        assertThat(response.jsonPath().getString("userId"), equalTo(userId));
        assertThat(response.jsonPath().getString("username"), equalTo(userName));
    }

    @Entao("o usuário não deve mais ser encontrado")
    public void oUsuarioNaoDeveMaisSerEncontrado() {
        Response consulta = client.getUser(userId, token);
        assertThat(consulta.statusCode(), is(401));
        assertThat(consulta.jsonPath().getString("message"), equalTo("User not found!"));
    }

    // ---------- Limpeza ----------

    @After
    public void removerUsuarioCriado(Scenario scenario) {
        if (userId == null || userDeleted) {
            return;
        }
        try {
            String tokenLimpeza = token != null
                    ? token
                    : client.generateToken(userName, password).jsonPath().getString("token");
            int status = client.deleteUser(userId, tokenLimpeza).statusCode();
            if (status != 204) {
                scenario.log("Limpeza: usuário " + userName + " não foi removido (HTTP " + status + ")");
            }
        } catch (RuntimeException e) {
            scenario.log("Limpeza falhou para " + userName + ": " + e.getMessage());
        }
    }
}
