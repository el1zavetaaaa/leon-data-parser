package yllbnts.dataparser.leondataparser.client;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import yllbnts.dataparser.leondataparser.dto.EventDetailsDto;
import yllbnts.dataparser.leondataparser.dto.EventDto;
import yllbnts.dataparser.leondataparser.dto.EventsResponse;
import yllbnts.dataparser.leondataparser.dto.SportDto;

import java.net.URI;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * @author yelyzavetalubenets
 **/
@Component
@RequiredArgsConstructor
public class LeonClient {

    private static final String SPORTS_URL = "/sports?ctag=en-US";
    private static final String EVENTS_URL = "/events/all?ctag=en-US&league_id=%s";

    private static final String EVENT_URL = "/event/all?ctag=en-US&eventId=%d";

    private final RestTemplate restTemplate;
    @Value("${leon.base-url}")
    private String baseUrl;

    public List<SportDto> getSports() {
        RequestEntity<Void> req = new RequestEntity<>(HttpMethod.GET, URI.create(baseUrl.concat(SPORTS_URL)));
        SportDto[] arr = restTemplate.exchange(req, SportDto[].class).getBody();
        return arr == null ? List.of() : Arrays.asList(arr);
    }

    public List<EventDto> getEventsByLeague(long leagueId) {
        String url = String.format(baseUrl.concat(EVENTS_URL), leagueId);
        RequestEntity<Void> req = new RequestEntity<>(HttpMethod.GET, URI.create(url));
        ResponseEntity<EventsResponse> resp = restTemplate.exchange(req, EventsResponse.class);
        EventsResponse body = resp.getBody();
        return (body == null || body.getEvents() == null) ? List.of() : body.getEvents();
    }

    public EventDetailsDto getEventDetails(long eventId) {
        String url = String.format(baseUrl.concat(EVENT_URL), eventId);
        RequestEntity<Void> req = new RequestEntity<>(HttpMethod.GET, URI.create(url));
        ResponseEntity<EventDetailsDto> resp = restTemplate.exchange(req, EventDetailsDto.class);
        EventDetailsDto body = resp.getBody();
        return (body == null || body.getMarkets() == null)
                ? new EventDetailsDto(List.of())
                : body;
    }

    public List<EventDto> getEventsByLeagues(List<Long> leagueIds, Executor executor) {
        List<CompletableFuture<List<EventDto>>> futures = leagueIds.stream()
                .map(leagueId -> CompletableFuture.supplyAsync(() -> getEventsByLeague(leagueId), executor))
                .toList();
        CompletableFuture<Void> all = CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));

        return all.thenApply(v -> futures.stream()
                        .map(CompletableFuture::join)
                        .flatMap(List::stream)
                        .filter(Objects::nonNull))
                .join()
                .toList();
    }

}
