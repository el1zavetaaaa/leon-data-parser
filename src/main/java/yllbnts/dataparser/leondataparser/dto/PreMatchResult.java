package yllbnts.dataparser.leondataparser.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * @author yelyzavetalubenets
 **/
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PreMatchResult {
    private String sport;
    private String leagueName;
    private String matchName;
    private String startDate;
    private Long matchId;
    private List<MarketDto> markets;

    @Override
    public String toString() {
        final StringBuffer result = new StringBuffer();
        result.append(sport + ", " + leagueName + "\n"
                + "\t" + matchName + ", " + startDate + ", " + matchId + "\n");
        if (markets != null) {
            for (MarketDto market : markets) {
                result.append("\t\t" + market.getName() + "\n");
                if (market.getRunners() != null) {
                    for (RunnerDto runner : market.getRunners()) {
                        result.append("\t\t\t" + runner.getName() + ", " + runner.getPrice() + ", " + runner.getId() + "\n");
                    }
                }
            }
        }

        return result.toString();
    }
}
