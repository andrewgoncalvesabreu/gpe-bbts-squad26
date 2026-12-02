package br.com.bbts.gpe.gpe_backend.service;

import br.com.bbts.gpe.gpe_backend.domain.model.Auditoria;
import br.com.bbts.gpe.gpe_backend.domain.repository.AuditoriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuditoriaService {

    private final AuditoriaRepository auditoriaRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public Auditoria registrar(
            String operacao,
            String entidade,
            UUID entidadeId,
            Object conteudoAnterior,
            Object conteudoNovo,
            String ipOrigem) {
        Auditoria auditoria = Auditoria.builder()
                .usuario(usuarioAtual())
                .operacao(operacao)
                .entidade(entidade)
                .entidadeId(entidadeId)
                .dataHora(LocalDateTime.now())
                .conteudoAnterior(serializar(conteudoAnterior))
                .conteudoNovo(serializar(conteudoNovo))
                .ipOrigem(ipOrigem)
                .build();

        return auditoriaRepository.save(auditoria);
    }

    @Transactional(readOnly = true)
    public List<Auditoria> consultar(
            String usuario,
            String operacao,
            String entidade,
            LocalDateTime inicio,
            LocalDateTime fim) {
        return auditoriaRepository.consultar(usuario, operacao, entidade, inicio, fim);
    }

    @Transactional(readOnly = true)
    public byte[] exportarCsv(
            String usuario,
            String operacao,
            String entidade,
            LocalDateTime inicio,
            LocalDateTime fim) {
        StringBuilder csv = new StringBuilder("\uFEFFusuario;operacao;entidade;entidade_id;data_hora;conteudo_anterior;conteudo_novo;ip_origem\n");
        consultar(usuario, operacao, entidade, inicio, fim).forEach(auditoria -> csv
                .append(csv(auditoria.getUsuario())).append(';')
                .append(csv(auditoria.getOperacao())).append(';')
                .append(csv(auditoria.getEntidade())).append(';')
                .append(csv(auditoria.getEntidadeId())).append(';')
                .append(csv(auditoria.getDataHora())).append(';')
                .append(csv(auditoria.getConteudoAnterior())).append(';')
                .append(csv(auditoria.getConteudoNovo())).append(';')
                .append(csv(auditoria.getIpOrigem())).append('\n'));
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    private String csv(Object value) {
        if (value == null) {
            return "";
        }
        return "\"" + value.toString().replace("\"", "\"\"") + "\"";
    }

    private String usuarioAtual() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return "sistema";
        }
        return authentication.getName();
    }

    private String serializar(Object conteudo) {
        if (conteudo == null) {
            return null;
        }
        if (conteudo instanceof String texto) {
            return texto;
        }
        try {
            return objectMapper.writeValueAsString(conteudo);
        } catch (JacksonException exception) {
            return "{\"erro\":\"falha ao serializar snapshot de auditoria\"}";
        }
    }
}
