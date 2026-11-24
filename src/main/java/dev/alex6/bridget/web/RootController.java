package dev.alex6.bridget.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api")
@PropertySource(value = "classpath:git.properties", ignoreResourceNotFound = true)
public class RootController {
    @Value("${spring.application.version}")
    private String version;
    @Value("${git.branch:unknown}")
    private String branch;
    @Value("${git.commit.id:unknown}")
    private String commitId;
    @Value("${git.commit.id.abbrev:unknown}")
    private String commitIdAbbrev;
    @Value("${git.commit.time:#{null}}")
    private String commitTime;
    @Value("${git.commit.user.name:unknown}")
    private String commitAuthor;
    @Value("${git.commit.message.short:unknown}")
    private String commitMessage;

    @GetMapping
    public Mono<ApiInfo> getApiInfo() {
        return Mono.just(new ApiInfo(
                version,
                commitId,
                commitIdAbbrev,
                branch,
                commitTime,
                commitAuthor,
                commitMessage
        ));
    }

    public record ApiInfo(
            String version,
            String commit,
            String commitAbbrev,
            String branch,
            String commitTime,
            String commitAuthor,
            String commitMessage
    ) {
    }
}
