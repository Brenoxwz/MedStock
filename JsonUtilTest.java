package br.edu.unifan.medstock;

import br.edu.unifan.medstock.model.PerfilUsuario;
import br.edu.unifan.medstock.server.JsonUtil;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitários para serialização e parsing JSON em {@link JsonUtil}.
 */
class JsonUtilTest {

    @Test
    void deveSerializarEFazerParseDeEstruturasComplexas() {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("nome", "Linha \"A\"\nTeste\\OK\t1");
        payload.put("quantidade", 42);
        payload.put("decimal", 3.14);
        payload.put("ativo", true);
        payload.put("inativo", false);
        payload.put("nulo", null);
        payload.put("perfil", PerfilUsuario.ADMIN_FARMACIA);
        payload.put("itens", List.of("item1", 2, true));

        String json = JsonUtil.stringify(payload);
        Map<String, Object> parsed = JsonUtil.parseObject(json);

        assertEquals("Linha \"A\"\nTeste\\OK\t1", parsed.get("nome"));
        assertEquals(42, ((Number) parsed.get("quantidade")).intValue());
        assertEquals(3.14, ((Number) parsed.get("decimal")).doubleValue(), 0.001);
        assertEquals(Boolean.TRUE, parsed.get("ativo"));
        assertEquals(Boolean.FALSE, parsed.get("inativo"));
        assertNull(parsed.get("nulo"));
        assertEquals("ADMIN_FARMACIA", parsed.get("perfil"));
        assertEquals(3, ((List<?>) parsed.get("itens")).size());
    }

    @Test
    void deveLancarExcecaoParaJsonInvalido() {
        assertTrue(JsonUtil.parseObject("   ").isEmpty());
        assertThrows(IllegalArgumentException.class, () -> JsonUtil.parseObject("[1, 2, 3]"));
        assertThrows(IllegalArgumentException.class, () -> JsonUtil.parse("{\"a\": }"));
        assertThrows(IllegalArgumentException.class, () -> JsonUtil.parse("{\"a\": \"sem fim"));
    }
}

