package dev.alex6.bridget.ade;

import dev.alex6.bridget.configuration.BridgetConfiguration;
import net.fortuna.ical4j.data.CalendarBuilder;
import net.fortuna.ical4j.data.ParserException;
import net.fortuna.ical4j.model.Calendar;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.io.StringReader;

@Service
public class ADEService {
    private final BridgetConfiguration configuration;
    private final WebClient client = WebClient.create();

    public ADEService(BridgetConfiguration configuration) {
        this.configuration = configuration;
    }

    public Mono<String> getICalString() {
        return client
                .get()
                .uri(configuration.getAdeUrl())
                .retrieve()
                .bodyToMono(String.class);
    }

    public Mono<Calendar> getCalendar() {
        return getICalString()
                .map(StringReader::new)
                .flatMap(stringReader -> {
                    CalendarBuilder builder = new CalendarBuilder();
                    try {
                        return Mono.just(builder.build(stringReader));
                    } catch (IOException | ParserException e) {
                        return Mono.error(e);
                  }
                });
    }
}
