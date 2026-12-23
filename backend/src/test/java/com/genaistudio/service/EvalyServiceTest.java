package com.genaistudio.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.genaistudio.entity.EvaluationRun;
import com.genaistudio.repository.EvaluationRunRepository;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class EvalyServiceTest {
    @Test
    void recordsEffectivePromptAndWordRecallAgainstReference() {
        LlmService llmService = mock(LlmService.class);
        EvaluationRunRepository repository = mock(EvaluationRunRepository.class);
        when(llmService.complete("Be concise.", "Explain alpha beta.", Map.of("temperature", 0.2)))
                .thenReturn("Alpha is a concept.");
        when(repository.save(any(EvaluationRun.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        EvalyService service = new EvalyService(llmService, repository, new ObjectMapper());

        EvalyService.RecordedCompletion result = service.completeAndRecord(
                "text-generation", "Be concise.", "Explain alpha beta.",
                Map.of("temperature", 0.2), "Alpha beta gamma delta"
        );

        assertEquals(0.25, result.score());
        assertEquals("Alpha is a concept.", result.output());
        verify(repository).save(argThat(run ->
                run.getPrompt().equals("SYSTEM:\nBe concise.\n\nUSER:\nExplain alpha beta.")
                        && run.getSettings().contains("\"temperature\":0.2")
                        && run.getTokenCount() > 0
        ));
    }
}
