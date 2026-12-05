package support;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/** Gera massa de teste única por execução, para os cenários não dependerem de dados fixos. */
public final class TestData {

    private TestData() {
    }

    public static String username() {
        return "qa_" + UUID.randomUUID().toString().replace("-", "").substring(0, 10);
    }

    /** Senha que atende à política da API: maiúscula, minúscula, dígito, caractere especial e 8+ caracteres. */
    public static String validPassword() {
        int digits = ThreadLocalRandom.current().nextInt(1000, 10000);
        return "Qa@" + digits + "xy";
    }
}
