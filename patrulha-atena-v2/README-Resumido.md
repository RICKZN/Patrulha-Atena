Patrulha Atena — mapa e entidades principais

O mapa do Patrulha Atena mostra assistidas, agressores cadastrados, viaturas e áreas de proteção. Ele usa Leaflet com mapas do OpenStreetMap e recebe os dados exibidos pelas telas dos módulos Polícia e Mulher.

## Mapa: posição ao vivo e demonstração

- **Assistida:** no módulo da Mulher, ela pode ativar o GPS do próprio aparelho. O navegador pede autorização e, enquanto o recurso estiver ligado, as coordenadas do telefone atualizam o marcador e são sincronizadas periodicamente.
- **Viatura Honda:** no módulo da Polícia, a equipe seleciona uma viatura cadastrada e inicia o GPS no aparelho que acompanha aquela viatura. O marcador é atualizado com as coordenadas desse aparelho; o mapa do módulo policial busca os dados novamente a cada 5 segundos.
- **Agressor:** o marcador usa o endereço de referência informado no cadastro, convertido em coordenadas por geocodificação. Esse ponto não é uma localização GPS ao vivo do agressor. No mapa em modo real, a proximidade é comparada com essa posição cadastrada.
- **Área de proteção:** é vinculada à medida protetiva ativa da assistida. O mapa usa o raio configurado na medida; na demonstração, o raio fica vermelho quando a simulação coloca um agressor dentro dele.
- **Modo demonstração:** anima os cadastros existentes — assistidas, agressores e viaturas — com posições sintéticas. A simulação deixa os movimentos e alertas visíveis, mas não representa o GPS real dos indivíduos ou veículos.

Para compartilhar GPS, o navegador precisa oferecer geolocalização, a pessoa deve permitir o acesso e a página deve estar em HTTPS ou localhost.

## Entidades principais

### Assistida — Usuario

Não há uma classe Vitima separada no backend. A assistida é representada pela classe Usuario com o perfil VITIMA. Seus dados incluem nome, CPF, e-mail, telefone e endereço; a última latitude e longitude recebidas são usadas para posicioná-la no mapa.

O cadastro feito pela equipe cria um usuário com perfil de vítima. Quando a própria assistida ativa o GPS, o sistema atualiza a posição associada à conta dela.

### Agressor — Agressor

O cadastro reúne nome, CPF, endereço, latitude e longitude e fica vinculado a uma assistida. No formulário, o endereço é pesquisado no OpenStreetMap para obter as coordenadas que posicionam o marcador.

A localização resultante representa o endereço cadastrado. O projeto não coleta GPS do agressor nem o rastreia por e-mail, telefone ou outro identificador.

### Viatura Honda — Viatura

A classe do backend é Viatura; “Honda” não é uma classe separada nem um campo de marca no modelo atual. O cadastro contém prefixo, placa, equipe responsável, área de cobertura, estado de ronda e coordenadas atuais.

Para aparecer em movimento real, o aparelho da equipe precisa acompanhar o veículo, a viatura deve ser selecionada e o compartilhamento de GPS deve estar ativo. Sem isso, o mapa pode mostrar a última posição cadastrada. Na demonstração, o marcador se move por simulação.

### Medida protetiva e raio

A medida protetiva guarda o vínculo com a assistida, o nome do agressor associado e o raio de restrição em metros. O mapa desenha a área em torno da posição da assistida. O estado de alerta e a cor vermelha indicam proximidade segundo as posições disponíveis; quando a posição do agressor veio do endereço cadastrado, o alerta não confirma a localização atual dele.

## Fluxo de cadastro e visualização

1. A equipe cadastra a assistida e, quando aplicável, a medida protetiva com seu raio.
2. A equipe cadastra o agressor, informa o endereço e o vincula à assistida. O endereço geocodificado gera o marcador de referência.
3. A equipe cadastra a viatura com identificação e coordenadas iniciais.
4. Os registros são carregados nos módulos e aparecem no mapa quando possuem coordenadas válidas.
5. Para posições ao vivo, a assistida ou a equipe inicia o compartilhamento do GPS do próprio aparelho. Para demonstrações, o modo simulado anima os mesmos registros sem alterar o significado dos cadastros.

## Estrutura resumida de pastas

~~~text
Patrulha-Atena-main/
├── Dockerfile
└── patrulha-atena-v2/
    ├── patrulha-atena-app-main/       # Frontend Vue 3
    │   └── src/
    │       ├── componentes/           # Mapa e componentes de interface
    │       ├── views/                 # Login e módulos Polícia/Mulher
    │       ├── router/                # Rotas da aplicação
    │       ├── services/              # Comunicação entre telas e backend
    │       └── utils/                 # Funções auxiliares da demonstração
    ├── geo-ref-api-main/              # Backend Spring Boot
    │   └── src/main/java/com/ifba/atena/
    │       ├── model/                 # Usuario, Agressor, Viatura e demais entidades
    │       ├── controller/            # Entrada das requisições do sistema
    │       ├── service/               # Regras operacionais
    │       ├── repository/            # Acesso aos registros
    │       ├── config/                # Segurança, autenticação e inicialização
    │       └── dto/                   # Estruturas de dados de entrada
    └── docker-compose.yml
~~~

## Arquivos mais relacionados ao mapa

- Frontend: src/componentes/MapaOcorrencias.vue desenha os marcadores, círculos de proteção e alertas do módulo policial.
- Frontend: src/views/ModuloMulher.vue controla o mapa da assistida, o GPS dela e as viaturas/agressores exibidos nessa tela.
- Frontend: src/views/ModuloPolicia.vue contém os cadastros e o compartilhamento de localização da viatura selecionada.
- Frontend: src/utils/simulacaoDemo.js calcula os deslocamentos usados no modo de demonstração.
- Backend: model/Usuario.java, model/Agressor.java, model/Viatura.java e model/MedidaProtetiva.java descrevem os registros usados pelo mapa.
