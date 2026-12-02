package com.ifba.atena.config;

import com.ifba.atena.model.*;
import com.ifba.atena.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UsuarioRepository usuarioRepo;
    private final MedidaProtetivaRepository medidaRepo;
    private final ViaturaRepository viaturaRepo;
    private final OcorrenciaRepository ocorrenciaRepo;
    private final MensagemComunicacaoRepository mensagemRepo;
    private final NotificacaoInternaRepository notificacaoRepo;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (usuarioRepo.count() > 0) return;

        // 1. Agente da Ronda Maria da Penha (Brumado-BA)
        Usuario agente = new Usuario();
        agente.setNome("Cb. Helena Souza (RMP)");
        agente.setEmail("agente@patrulhaatena.ba.gov.br");
        agente.setSenha(passwordEncoder.encode("123456"));
        agente.setTelefone("(77) 99999-0001");
        agente.setEndereco("24 CIPM - Brumado/BA");
        agente.setPerfil(Usuario.Perfil.AGENTE);
        agente = usuarioRepo.save(agente);

        // 2. Vitimas ficticias (conforme Suposicoes do Documento de Visao)
        Usuario maria = new Usuario();
        maria.setNome("Maria Oliveira (Ficticia)");
        maria.setEmail("maria@exemplo.com");
        maria.setSenha(passwordEncoder.encode("123456"));
        maria.setCpf("111.222.333-44");
        maria.setTelefone("(77) 98888-1122");
        maria.setEndereco("Rua da Esperanca, Bairro Sao Felix - Brumado/BA");
        maria.setUltimaLatitude(-14.2072);
        maria.setUltimaLongitude(-41.6691);
        maria.setPerfil(Usuario.Perfil.VITIMA);
        maria = usuarioRepo.save(maria);

        Usuario ana = new Usuario();
        ana.setNome("Ana Pereira (Ficticia)");
        ana.setEmail("ana@exemplo.com");
        ana.setSenha(passwordEncoder.encode("123456"));
        ana.setCpf("555.666.777-88");
        ana.setTelefone("(77) 98877-3344");
        ana.setEndereco("Av. Centenario, Centro - Brumado/BA");
        ana.setUltimaLatitude(-14.2018);
        ana.setUltimaLongitude(-41.6625);
        ana.setPerfil(Usuario.Perfil.VITIMA);
        ana = usuarioRepo.save(ana);

        // 3. Medida Protetiva Ativa
        MedidaProtetiva mp = new MedidaProtetiva();
        mp.setNumeroProcesso("8001452-20.2026.8.05.0032");
        mp.setNomeAgressor("Carlos Santos (Ficticio)");
        mp.setCpfAgressor("999.888.777-66");
        mp.setRaioRestricaoMetros(500.0);
        mp.setDataEmissao(LocalDate.now().minusDays(30));
        mp.setDataValidade(LocalDate.now().plusMonths(6));
        mp.setObservacoes("Proibicao de aproximacao a menos de 500m e contato por qualquer meio.");
        mp.setAtiva(true);
        mp.setVitima(maria);
        medidaRepo.save(mp);

        // 4. Viaturas da Ronda Maria da Penha em Brumado-BA
        Viatura v1 = new Viatura();
        v1.setPrefixo("RMP-01");
        v1.setPlaca("PMB-2026");
        v1.setPoliciaisResponsaveis("Cb. Helena / Sd. Andrade");
        v1.setAreaCobertura("Centro / Sao Felix");
        v1.setLatitudeAtual(-14.2039);
        v1.setLongitudeAtual(-41.6653);
        v1.setEmRonda(true);
        viaturaRepo.save(v1);

        Viatura v2 = new Viatura();
        v2.setPrefixo("RMP-02");
        v2.setPlaca("PMB-2027");
        v2.setPoliciaisResponsaveis("Sgt. Ribeiro / Sd. Costa");
        v2.setAreaCobertura("Baraunas / Mercado / Malhada Branca");
        v2.setLatitudeAtual(-14.2115);
        v2.setLongitudeAtual(-41.6590);
        v2.setEmRonda(true);
        viaturaRepo.save(v2);

        // 5. Ocorrencia inicial
        Ocorrencia oc = new Ocorrencia();
        oc.setTitulo("Descumprimento de Medida Protetiva");
        oc.setDescricao("Agressor avistado proximo a residencia da assistida.");
        oc.setBairro("Sao Felix");
        oc.setNivelRisco("CRITICO");
        oc.setStatus("ABERTA");
        oc.setCoordenadas(new Ocorrencia.CoordenadasGeo(-14.2072, -41.6691));
        oc.setPossuiMedidaProtetivaAtiva(true);
        oc.setVitima(maria);
        oc.setAgenteResponsavel(agente);
        ocorrenciaRepo.save(oc);

        // 6. Notificacao Interna
        NotificacaoInterna n = new NotificacaoInterna();
        n.setTipo("ALERTA_MEDIDA");
        n.setTitulo("ALERTA CRITICO: Medida Protetiva Ativa");
        n.setMensagem("Ocorrencia #1 aberta no Bairro Sao Felix - Maria Oliveira possui medida vigente.");
        notificacaoRepo.save(n);

        // 7. Mensagem inicial no canal de comunicacao
        MensagemComunicacao m = new MensagemComunicacao();
        m.setRemetente(agente);
        m.setVitima(maria);
        m.setConteudo("Ola Maria, somos da Ronda Maria da Penha. Nossa viatura RMP-01 esta em ronda na sua regiao hoje.");
        mensagemRepo.save(m);
    }
}
