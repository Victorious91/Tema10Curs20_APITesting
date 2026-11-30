package com.hapifyme.api.utils;

import io.restassured.response.Response;
import org.awaitility.Awaitility;
import org.awaitility.core.ConditionTimeoutException;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Wrapper peste Awaitility: repeta un request pana cand raspunsul indeplineste o conditie
 * sau expira timeout-ul. Inlocuieste Thread.sleep() si face testele stabile la intarzieri.
 *
 * Daca ai deja ApiPoller-ul tau din Capitolul 3, il poti pune in locul acestei clase,
 * cu conditia sa pastrezi metoda pollUntil(...) folosita in test.
 */
public final class ApiPoller {

    private static final Duration DEFAULT_TIMEOUT =
            Duration.ofSeconds(ConfigManager.getLong("poller.timeout.seconds"));
    private static final Duration DEFAULT_INTERVAL =
            Duration.ofMillis(ConfigManager.getLong("poller.interval.millis"));

    private ApiPoller() {
    }

    /**
     * Executa request-ul repetat pana cand condition intoarce true.
     *
     * @param description text afisat in log si in eroare la timeout
     * @param request     request-ul de repetat (ex: () -> client.retrieveToken(apiKey))
     * @param condition   cand raspunsul e considerat "gata"
     * @return ultimul raspuns, cel care a indeplinit conditia
     */
    public static Response pollUntil(String description,
                                     Supplier<Response> request,
                                     Predicate<Response> condition) {
        return pollUntil(description, request, condition, DEFAULT_TIMEOUT, DEFAULT_INTERVAL);
    }

    public static Response pollUntil(String description,
                                     Supplier<Response> request,
                                     Predicate<Response> condition,
                                     Duration timeout,
                                     Duration interval) {
        AtomicReference<Response> last = new AtomicReference<>();
        try {
            Awaitility.await(description)
                    .atMost(timeout)
                    .pollDelay(Duration.ZERO)
                    .pollInterval(interval)
                    .ignoreExceptions()
                    .until(() -> {
                        Response response = request.get();
                        last.set(response);
                        return condition.test(response);
                    });
        } catch (ConditionTimeoutException e) {
            String body = last.get() == null ? "<niciun raspuns>" : last.get().asString();
            throw new AssertionError("Timeout dupa " + timeout.toSeconds() + "s asteptand: "
                    + description + ". Ultimul raspuns: " + body, e);
        }
        return last.get();
    }
}
