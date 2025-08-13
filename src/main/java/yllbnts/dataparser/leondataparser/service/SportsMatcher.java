package yllbnts.dataparser.leondataparser.service;

import org.springframework.stereotype.Service;
import yllbnts.dataparser.leondataparser.dto.EventDto;
import yllbnts.dataparser.leondataparser.dto.LeagueDto;
import yllbnts.dataparser.leondataparser.dto.SportDto;

import java.util.Set;
import java.util.function.Predicate;

/**
 * @author yelyzavetalubenets
 **/
@Service
public class SportsMatcher {
    public static final Set<String> NEEDED_SPORTS = Set.of("Football", "Tennis", "Ice Hockey", "Volleyball");
    public static final String PREMATCH = "prematch";

    public Predicate<SportDto> sportFilter() {
        return s -> NEEDED_SPORTS.contains(s.getName());
    }

    public Predicate<LeagueDto> leagueFilter() {
        return LeagueDto::isTop;
    }

    public Predicate<EventDto> eventFilter() {
        return e -> PREMATCH.equalsIgnoreCase(e.getBetline());
    }

}
