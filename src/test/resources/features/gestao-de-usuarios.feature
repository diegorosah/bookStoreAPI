# language: pt
@usuarios
Funcionalidade: Gestão de usuários da API BookStore
  Como cliente da API BookStore
  Quero cadastrar e autenticar usuários
  Para acessar os recursos protegidos da conta

  @smoke @contrato
  Cenário: Criar usuário com credenciais válidas
    Quando crio um usuário com credenciais válidas
    Então a resposta deve ter status 201
    E a resposta deve seguir o contrato "usuario-criado.json"
    E o usuário retornado deve ter o nome informado

  @negativo
  Cenário: Não permitir usuário duplicado
    Dado que existe um usuário cadastrado
    Quando tento criar outro usuário com o mesmo nome
    Então a resposta deve ter status 406
    E a mensagem de erro deve ser "User exists!"

  @negativo
  Esquema do Cenário: Recusar cadastro com dados inválidos (<caso>)
    Quando tento criar um usuário com nome "<nome>" e senha "<senha>"
    Então a resposta deve ter status 400
    E a mensagem de erro deve conter "<mensagem>"

    Exemplos:
      | caso                | nome      | senha     | mensagem                        |
      | senha curta         | aleatorio | 123       | Passwords must have             |
      | senha sem dígito    | aleatorio | Teste@abc | Passwords must have             |
      | senha sem especial  | aleatorio | Teste1234 | Passwords must have             |
      | nome e senha vazios |           |           | UserName and Password required. |

  @smoke @contrato
  Cenário: Gerar token com credenciais válidas
    Dado que existe um usuário cadastrado
    Quando gero um token com as credenciais do usuário
    Então a resposta deve ter status 200
    E a resposta deve seguir o contrato "token.json"
    E o status da autenticação deve ser "Success"

  @negativo
  Cenário: Recusar token com senha errada
    # A API responde 200 mesmo quando a autenticação falha (ver "Achados" no README)
    Dado que existe um usuário cadastrado
    Quando gero um token com a senha "Errada@999"
    Então a resposta deve ter status 200
    E o status da autenticação deve ser "Failed"
    E nenhum token deve ser retornado

  @smoke
  Cenário: Consultar os dados do usuário autenticado
    Dado que existe um usuário autenticado
    Quando consulto os dados do usuário
    Então a resposta deve ter status 200
    E os dados devem ser do usuário cadastrado

  @negativo @seguranca
  Cenário: Bloquear consulta sem token
    Dado que existe um usuário cadastrado
    Quando consulto os dados do usuário sem token
    Então a resposta deve ter status 401
    E a mensagem de erro deve ser "User not authorized!"

  Cenário: Excluir usuário
    Dado que existe um usuário autenticado
    Quando excluo o usuário
    Então a resposta deve ter status 204
    E o usuário não deve mais ser encontrado
