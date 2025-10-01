package com.customercare.service;

import com.customercare.model.Document;
import com.customercare.model.QueryResponse;
import com.theokanning.openai.completion.chat.ChatCompletionRequest;
import com.theokanning.openai.completion.chat.ChatMessage;
import com.theokanning.openai.service.OpenAiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RAGService {

    private static final Logger logger = LoggerFactory.getLogger(RAGService.class);

    @Autowired
    private VectorStoreService vectorStoreService;

    @Autowired
    private OpenAiService openAiService;

    @Autowired
    private IntentService intentService;

    @Autowired
    private OrderStatusService orderStatusService;

    @Value("${openai.model}")
    private String model;

    @Value("${openai.max.tokens}")
    private int maxTokens;

    @Value("${openai.temperature}")
    private double temperature;

    public QueryResponse processQuery(String query) {
        long startTime = System.currentTimeMillis();

        // Detect intent
        String intent = intentService.detectIntent(query);
        logger.info("Detected intent: {} for query: {}", intent, query);

        QueryResponse response;

        if ("ORDER_STATUS".equals(intent)) {
            response = handleOrderStatus(query);
        } else {
            response = handleFAQQuery(query, intent);
        }

        long latency = System.currentTimeMillis() - startTime;
        response.setLatencyMs(latency);
        response.setIntent(intent);

        logger.info("Query processed in {}ms", latency);
        return response;
    }

    private QueryResponse handleOrderStatus(String query) {
        String orderId = orderStatusService.extractOrderId(query);
        var orderStatus = orderStatusService.getOrderStatus(orderId);

        String answer = String.format(
                "Your order %s is currently %s. It's at %s. " +
                        "The estimated delivery date is %s. Your tracking number is %s.",
                orderStatus.getOrderId(),
                orderStatus.getStatus(),
                orderStatus.getCurrentLocation(),
                orderStatus.getEstimatedDelivery(),
                orderStatus.getTrackingNumber()
        );

        return QueryResponse.builder()
                .answer(answer)
                .citation("(from Order Tracking System)")
                .sources(List.of("Order Tracking API"))
                .build();
    }

    private QueryResponse handleFAQQuery(String query, String intent) {
        // Retrieve relevant documents
        List<Document> relevantDocs;
        try {
            relevantDocs = vectorStoreService.searchSimilar(query);
        } catch (Exception e) {
            logger.warn("Failed to search documents: {}. Returning helpful message.", e.getMessage());
            return QueryResponse.builder()
                    .answer("I apologize, but the FAQ search is currently unavailable. " +
                            "This requires a valid OpenAI API key. " +
                            "For order tracking, please ask 'Where is my order [order number]?' " +
                            "For other assistance, please contact our support team.")
                    .citation("(FAQ system requires OpenAI API key)")
                    .sources(List.of())
                    .build();
        }

        if (relevantDocs.isEmpty()) {
            return QueryResponse.builder()
                    .answer("I apologize, but the FAQ knowledge base is currently empty. " +
                            "This requires a valid OpenAI API key to load documents. " +
                            "However, I can help you with order tracking! " +
                            "Try asking: 'Where is my order [number]?'")
                    .citation("(Knowledge base not loaded - needs OpenAI API key)")
                    .sources(List.of())
                    .build();
        }

        // Build context from retrieved documents
        String context = relevantDocs.stream()
                .map(doc -> String.format("Source: %s\n%s", doc.getSource(), doc.getContent()))
                .collect(Collectors.joining("\n\n"));

        // Generate answer using LLM
        String systemPrompt = "You are a helpful customer care assistant. " +
                "Answer the customer's question based on the provided context. " +
                "Be concise, friendly, and professional. " +
                "If the answer is not in the context, say you don't have that information.";

        String userPrompt = String.format(
                "Context:\n%s\n\nQuestion: %s\n\nProvide a clear and concise answer.",
                context, query
        );

        List<ChatMessage> messages = new ArrayList<>();
        messages.add(new ChatMessage("system", systemPrompt));
        messages.add(new ChatMessage("user", userPrompt));

        ChatCompletionRequest completionRequest = ChatCompletionRequest.builder()
                .model(model)
                .messages(messages)
                .maxTokens(maxTokens)
                .temperature(temperature)
                .build();

        String answer = openAiService.createChatCompletion(completionRequest)
                .getChoices()
                .get(0)
                .getMessage()
                .getContent();

        List<String> sources = relevantDocs.stream()
                .map(Document::getSource)
                .distinct()
                .collect(Collectors.toList());

        String citation = String.format("(from %s)", sources.get(0));

        return QueryResponse.builder()
                .answer(answer)
                .citation(citation)
                .sources(sources)
                .build();
    }
}

