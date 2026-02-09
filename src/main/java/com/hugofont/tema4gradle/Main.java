package com.hugofont.tema4gradle;

import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.data.message.*;

import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        // Configuración común (Ollama en local)
        final String BASE_URL = "http://localhost:11434/v1";
        final String TOKEN = "ollama"; // En local no importa

        // IA A → hace preguntas
        OpenAiChatModel iaPregunta = OpenAiChatModel.builder()
                .baseUrl(BASE_URL)
                .apiKey(TOKEN)
                .modelName("gemma:2b")
                .build();

        // IA B → responde
        OpenAiChatModel iaRespuesta = OpenAiChatModel.builder()
                .baseUrl(BASE_URL)
                .apiKey(TOKEN)
                .modelName("llama3.1:8b")
                .build();

        /* -------------------------------
           HISTORIAL IA A (pregunta)
         -------------------------------- */
        List<ChatMessage> historyA = new ArrayList<>();
        historyA.add(SystemMessage.from(
                "Eres una IA curiosa y crítica que hace preguntas claras sobre inteligencia artificial."
        ));

        historyA.add(UserMessage.from(
                "Haz UNA sola pregunta breve sobre los riesgos éticos de la inteligencia artificial."
        ));

        AiMessage pregunta1 = iaPregunta.chat(historyA).aiMessage();
        historyA.add(pregunta1);

        /* -------------------------------
           HISTORIAL IA B (respuesta)
         -------------------------------- */
        List<ChatMessage> historyB = new ArrayList<>();
        historyB.add(SystemMessage.from(
                "Eres una IA experta que responde de forma clara, educativa y con ejemplos sencillos."
        ));

        historyB.add(UserMessage.from(pregunta1.text()));
        AiMessage respuesta1 = iaRespuesta.chat(historyB).aiMessage();
        historyB.add(respuesta1);

        /* -------------------------------
           SEGUNDA RONDA (repregunta)
         -------------------------------- */
        historyA.add(UserMessage.from(
                "Haz una repregunta breve basándote en esta respuesta: " + respuesta1.text()
        ));

        AiMessage pregunta2 = iaPregunta.chat(historyA).aiMessage();
        historyA.add(pregunta2);

        historyB.add(UserMessage.from(pregunta2.text()));
        AiMessage respuesta2 = iaRespuesta.chat(historyB).aiMessage();
        historyB.add(respuesta2);

        /* -------------------------------
           SALIDA POR CONSOLA
         -------------------------------- */
        System.out.println("=== DEBATE ENTRE IAs ===\n");

        System.out.println("IA A (gemma:2b) pregunta:");
        System.out.println(pregunta1.text());

        System.out.println("\nIA B (llama3.1:8b) responde:");
        System.out.println(respuesta1.text());

        System.out.println("\nIA A (gemma:2b) repregunta:");
        System.out.println(pregunta2.text());

        System.out.println("\nIA B (llama3.1:8b) responde:");
        System.out.println(respuesta2.text());
    }
}