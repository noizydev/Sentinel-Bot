package id.gobot.sentinel.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import id.gobot.sentinel.entity.FilterConfig;
import id.gobot.sentinel.exception.FilterValidationException;
import id.gobot.sentinel.interfaces.FilterStrategy;
import id.gobot.sentinel.repository.FilterConfigRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class FilterService {

    @Autowired
    private FilterConfigRepository filterConfigRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public FilterStrategy.FilterResult evaluateMessage(
            String content, String userId, String guildId) {
        FilterConfig config = filterConfigRepository.findByServerId(guildId)
            .orElse(new FilterConfig(guildId));

        if (!config.isEnabled()) return FilterStrategy.FilterResult.pass();

        List<FilterStrategy> filters = buildFilters(config);
        for (FilterStrategy filter : filters) {
            FilterStrategy.FilterResult result = filter.evaluate(content, userId, guildId);
            if (result.isViolation()) return result;
        }
        return FilterStrategy.FilterResult.pass();
    }

    private List<FilterStrategy> buildFilters(FilterConfig config) {
        try {
            List<String> badwords = objectMapper.readValue(
                config.getBadwords(), new TypeReference<>() {});
            List<String> whitelistUsers = objectMapper.readValue(
                config.getWhitelistUsers(), new TypeReference<>() {});

            return Arrays.asList(
                new WhitelistFilter(new HashSet<>(whitelistUsers)),
                new BadwordsFilter(new HashSet<>(badwords))
            );
        } catch (Exception e) {
            throw new FilterValidationException("Failed to parse filter config: " + e.getMessage());
        }
    }

    public void updateBadwords(String serverId, List<String> badwords) {
        FilterConfig config = filterConfigRepository.findByServerId(serverId)
            .orElse(new FilterConfig(serverId));
        try {
            config.setBadwords(objectMapper.writeValueAsString(badwords));
            filterConfigRepository.save(config);
        } catch (Exception e) {
            throw new FilterValidationException("Invalid badwords format");
        }
    }

    public void updateWhitelist(String serverId, List<String> roleIds, List<String> userIds) {
        FilterConfig config = filterConfigRepository.findByServerId(serverId)
            .orElse(new FilterConfig(serverId));
        try {
            config.setWhitelistRoles(objectMapper.writeValueAsString(roleIds));
            config.setWhitelistUsers(objectMapper.writeValueAsString(userIds));
            filterConfigRepository.save(config);
        } catch (Exception e) {
            throw new FilterValidationException("Invalid whitelist format");
        }
    }

    // Inner classes implementing FilterStrategy (polymorphism demonstration)
    static class BadwordsFilter implements FilterStrategy {
        private final Set<String> badwords;

        BadwordsFilter(Set<String> badwords) {
            this.badwords = badwords;
        }

        @Override
        public FilterResult evaluate(String content, String userId, String guildId) {
            String lower = content.toLowerCase();
            for (String word : badwords) {
                if (lower.contains(word.toLowerCase())) {
                    return FilterResult.violation(1, "Message contains banned word: " + word);
                }
            }
            return FilterResult.pass();
        }
    }

    static class WhitelistFilter implements FilterStrategy {
        private final Set<String> whitelistedUsers;

        WhitelistFilter(Set<String> users) {
            this.whitelistedUsers = users;
        }

        @Override
        public FilterResult evaluate(String content, String userId, String guildId) {
            if (whitelistedUsers.contains(userId)) {
                return FilterResult.pass();
            }
            return FilterResult.pass();
        }
    }
}
