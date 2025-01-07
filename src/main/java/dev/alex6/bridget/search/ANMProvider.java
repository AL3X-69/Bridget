package dev.alex6.bridget.search;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.jetbrains.annotations.NotNull;
import org.jsoup.Jsoup;

import java.util.List;

public class ANMProvider implements SearchProvider {

    @NotNull
    private static String removeHTML(String html) {
        return Jsoup.parse(html).text();
    }

    @Override
    public List<SearchResult> search(String q) {
        return List.of();
    }

    @Override
    public String getProviderName() {
        return "Dictionnaire de l'Académie Nationale de Médecine";
    }

    @Override
    public String getProviderId() {
        return "anm";
    }

//    @Override
//    public void onSlashCommandInteraction(@NotNull SlashCommandInteractionEvent event) {
//        if (event.getName().equals("ref")) {
//            String q;
//            OptionMapping mapping = event.getOption("q");
//            if (mapping == null) {
//                event.reply(":x: query required").setEphemeral(true).queue();
//                return;
//            }
//            InteractionHook hook = event.deferReply().complete();
//            q = mapping.getAsString();
//
//            Request request = new Request.Builder()
//                    .url("http://51.68.80.15:8000/api/elastic/search/?titre=" + q)
//                    .build();
//            try (Response response = client.newCall(request).execute()) {
//                ResponseBody body = response.body();
//                if (body == null) {
//                    hook.editOriginal(":x: Aucun résultat").queue();
//                    // TODO pass to larousse
//                    return;
//                }
//                ArrayNode results = (ArrayNode) mapper.readTree(body.string());
//                if (results.size() == 0) {
//                    hook.editOriginal(":x: Aucun résultat").queue();
//                    // TODO pass to larousse
//                    return;
//                }
//
//                EmbedBuilder builder = new EmbedBuilder()
//                        .setTitle("Résultats de recherche dans le dictionnaire de l'académie nationale de médecine")
//                        .setColor(Color.MAGENTA)
//                        .setFooter("Hippocrate V1");
//                StringBuilder description = builder.getDescriptionBuilder();
//                List<Button> buttons = new LinkedList<>();
//                for (JsonNode result : results) {
//                    String titre = removeHTML(result.get("titre").asText());
//                    description.append("> **").append(removeHTML(titre)).append("**\n");
//                    String id = result.get("id").asText();
//                    buttons.add(Button.primary("ref_lookup_" + id, titre).withDisabled(id.equals("0")));
//                }
//
//                List<ActionRow> rows = chunkButton(buttons);
//
//                hook.editOriginalEmbeds(builder.build()).setComponents(rows).queue();
//            } catch (IOException e) {
//                e.printStackTrace();
//                hook.editOriginal(":x: " + e.getMessage()).queue();
//            }
//        }
//    }
//
//    @Override
//    public void onButtonInteraction(@NotNull ButtonInteractionEvent event) {
//        if (event.getComponentId().startsWith("ref_lookup_")) {
//            String id = event.getComponentId().replace("ref_lookup_", "");
//            Request request = new Request.Builder()
//                    .url("http://51.68.80.15:8000/api/elastic/search/?id=" + id)
//                    .build();
//            InteractionHook hook = event.deferEdit().complete();
//            try (Response response = client.newCall(request).execute()) {
//                ResponseBody body = response.body();
//                if (body == null) {
//                    // TODO pass to larousse
//                    return;
//                }
//                JsonNode result = mapper.readTree(body.string()).get(0);
//                ArrayNode defNode = (ArrayNode) result.get("definition");
//
//                String title = removeHTML(result.get("titre").asText());
//                String def = defNode.size() > 0 ? removeHTML(defNode.get(0).get("definition").asText()) : "Aucune Définition";
//                String comHtml = defNode.size() > 0 ? defNode.get(0).get("commentaire").asText() : "";
//                String enTranslation = result.get("traduction_en").asText();
//                String etymology = removeHTML(result.get("etymologie").asText());
//                String domains = result.get("domaines").asText();
//                String edition = result.get("edition").asText();
//                ArrayNode authors = (ArrayNode) result.get("auteurs");
//                ArrayNode similarDefs = (ArrayNode) result.get("voir");
//
//                EmbedBuilder builder = new EmbedBuilder()
//                        .setTitle(String.format("%s (*%s*)", title, result.get("s_cat").asText()))
//                        .setColor(Color.GREEN)
//                        .setFooter("Hippocrate V1");
//                StringBuilder description = builder.getDescriptionBuilder().append(def).append("\n\n");
//                if (!comHtml.equals("")) {
//                    description.append("> *").append(removeHTML(comHtml)).append("*\n");
//                }
//                if (!enTranslation.equals("")) {
//                    description.insert(0, String.format(":flag_gb: ***%s***\n\n", enTranslation));
//                }
//                if (!etymology.equals("")) {
//                    builder.addField("Etymologie", etymology, true);
//                }
//                if (!domains.equals("")) {
//                    builder.addField("Domaines", domains.replaceAll("\\[]", ""), true);
//                }
//                if (!edition.equals("")) {
//                    builder.addField("Edition", edition, true);
//                }
//                if (authors != null && authors.size() > 0) {
//                    StringBuilder authorsString = new StringBuilder();
//                    for (JsonNode author : authors) {
//                        authorsString.append("__").append(author.get("nom").asText()).append("__\n> ")
//                                .append(author.get("description").asText()).append("\n");
//                    }
//                    builder.addField("Auteurs", authorsString.toString(), true);
//                }
//                List<Button> buttons = new LinkedList<>();
//                if (similarDefs.size() > 0) {
//                    description.append("__Sujets en lien:__ ");
//                    for (JsonNode similarDef : similarDefs) {
//                        String titre = similarDef.get("titre").asText();
//                        description.append("*").append(titre).append("* ");
//                        String defId = similarDef.get("id").asText();
//
//                        buttons.add(Button.secondary("ref_lookup_" + defId, titre).withDisabled(defId.equals("0")));
//                    }
//                }
//
//                System.out.println(buttons);
//                List<ActionRow> rows = chunkButton(buttons);
//                System.out.println(rows);
//
//                hook.editOriginalEmbeds(builder.build()).setComponents(rows).queue();
//            } catch (IOException e) {
//                e.printStackTrace();
//                hook.editOriginal(":x: " + e.getMessage()).queue();
//            }
//
//        }
//    }
//
//    @NotNull
//    private List<ActionRow> chunkButton(@NotNull List<Button> buttons) {
//        List<List<Button>> chunkedButtons = new LinkedList<>();
//        int offset = buttons.size() % 5 == 0 ? 0 : 1;
//        for (int i = 0; i < buttons.size() / 5 + offset; i++) {
//            chunkedButtons.add(buttons.subList(i * 5, Math.min((i + 1) * 5, buttons.size())));
//        }
//
//        List<ActionRow> rows = new LinkedList<>();
//        for (List<Button> buttonList : chunkedButtons) {
//            rows.add(ActionRow.of(buttonList));
//        }
//        return rows;
//    }
}
