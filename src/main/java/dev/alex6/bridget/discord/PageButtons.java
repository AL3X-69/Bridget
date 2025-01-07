package dev.alex6.bridget.discord;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.alex6.bridget.configuration.BridgetConfiguration;
import dev.alex6.bridget.mongo.Course;
import dev.alex6.bridget.mongo.CourseRepository;
import dev.alex6.bridget.notion.NotionPageRequests;
import dev.alex6.bridget.notion.entities.Page;
import dev.alex6.bridget.notion.entities.PageProperty;
import dev.alex6.bridget.notion.entities.Parent;
import dev.alex6.bridget.notion.entities.blocks.RichText;
import discord4j.core.event.domain.interaction.ButtonInteractionEvent;
import discord4j.core.event.domain.interaction.ModalSubmitInteractionEvent;
import discord4j.core.object.component.ActionRow;
import discord4j.core.object.component.TextInput;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.text.Collator;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;

@Component
public class PageButtons implements ButtonListener, ModalListener {
    private static final Logger log = LoggerFactory.getLogger(PageButtons.class);
    private final WebClient notionWebClient;
    private final BridgetConfiguration bridgetConfiguration;
    private final CourseRepository courseRepository;
    private final ObjectMapper jacksonObjectMapper;
    private final ReactiveMongoTemplate reactiveMongoTemplate;


    public PageButtons(WebClient notionWebClient, BridgetConfiguration bridgetConfiguration,
                       CourseRepository courseRepository, ObjectMapper jacksonObjectMapper,
                       ReactiveMongoTemplate reactiveMongoTemplate) {
        this.notionWebClient = notionWebClient;
        this.bridgetConfiguration = bridgetConfiguration;
        this.courseRepository = courseRepository;
        this.jacksonObjectMapper = jacksonObjectMapper;
        this.reactiveMongoTemplate = reactiveMongoTemplate;
    }

    @Override
    public boolean buttonMatches(String id) {
        return id.startsWith("page_");
    }

    private @NotNull Parent getParent(Course course) {
        Collator collator = Collator.getInstance();
        collator.setStrength(Collator.PRIMARY);
        return Parent.page(bridgetConfiguration.getNotion().getCourses().entrySet().stream().filter(e ->
                collator.compare(e.getKey(), course.getCourse()) == 0).findFirst().orElseThrow().getValue());
    }

    @Override
    public Mono<Void> handle(ButtonInteractionEvent event) {
        // TODO: state protection
        String action = event.getCustomId().split("_")[1];
        String id = event.getCustomId().split("_")[2];
        NotionPageRequests pageRequests = new NotionPageRequests(notionWebClient);
        return switch (action) {
            case "create" -> event.deferReply()
                    .withEphemeral(true)
                    .then(courseRepository.findById(id)).flatMap(course -> {
                        Page page = new Page();
                        page.setParent(getParent(course));
                        PageProperty titleProperty = new PageProperty();
                        titleProperty.setTitle(RichText.createSimple(course.getName()));
                        page.setProperties(Collections.singletonMap("title", titleProperty));
                        Query query = new Query(Criteria.where("id").is(course.getId()));
                        return pageRequests.createPage(page)
                                .flatMap(createdPage -> reactiveMongoTemplate.updateFirst(query, new Update()
                                                .set("page", createdPage.getId().replaceAll("-", "")), Course.class)
                                        .then(event.editReply("Done! " + createdPage.getUrl())));
                    }).then();
            case "link" -> event.presentModal()
                    .withTitle("Liaison de page")
                    .withCustomId("page_link_" + id)
                    .withComponents(ActionRow.of(TextInput.small("page_id", "Id de la page")));
            case "finish" -> event.deferEdit()
                    .then(courseRepository.findById(id).flatMap(course -> pageRequests
                            .getPage(course.getPage())
                            .flatMap(page -> {
                                course.setWrittenOn(LocalDateTime.now());
                                course.setWritten(true);
                                course.setName(page.getParent().getType() == Parent.ParentType.PAGE_ID ?
                                        page.getProperties().get("title").getTitle().getFirst().getPlainText()
                                        : page.getProperties().get("Nom").getTitle().getFirst().getPlainText());
                                course.setReviews(Collections.singletonList(new Course.Review(
                                        LocalDate.now().plusDays(1),
                                        1,
                                        true,
                                        true,
                                        -1,
                                        false
                                )));
                                return reactiveMongoTemplate.replace(new Query().addCriteria(Criteria.where("id")
                                        .is(course.getId())), course).then(event.editReply()
                                        .withEmbeds(CourseDetailButton.buildCourseDetailEmbed(course)).withComponents()
                                );
                            }))
                    ).then();
            case "disable" -> event.deferReply()
                    .withEphemeral(true)
                    .then(reactiveMongoTemplate.updateFirst(new Query().addCriteria(Criteria.where("id").is(id)),
                            new Update().set("page", "NONE"), Course.class))
                    .then(event.editReply().withContentOrNull("ok"))
                    .then();
            case "remove" -> courseRepository.deleteById(id).then(
                    event.reply()
                            .withContent("done")
                            .withEphemeral(true)
            );
            default -> Mono.empty();
        };
    }

    @Override
    public boolean modalMatches(@NotNull String id) {
        return id.startsWith("page_link_");
    }

    @Override
    public Mono<Void> handle(@NotNull ModalSubmitInteractionEvent event) {
        String id = event.getCustomId().split("_")[2];
        String page = event.getComponents(TextInput.class).getFirst().getValue().orElse(null);
        Query query = new Query(Criteria.where("id").is(id));
        System.out.println(page);
        return reactiveMongoTemplate.updateFirst(query, new Update()
                        .set("page", page), Course.class)
                .then(event.reply("Done!").withEphemeral(true));
    }
}
