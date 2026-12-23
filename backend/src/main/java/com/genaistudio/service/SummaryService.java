package com.genaistudio.service;

import com.genaistudio.dto.SummaryResponse;
import com.genaistudio.entity.Document;
import com.genaistudio.entity.StudySummary;
import com.genaistudio.repository.SummaryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class SummaryService {
    private static final Pattern POINT = Pattern.compile("^\\s*(?:[-*]|\\d+[.)])\\s*(.+)$");
    private final DocumentService documentService;
    private final SummaryRepository summaries;
    private final EvalyService evalyService;

    public SummaryService(DocumentService documentService, SummaryRepository summaries, EvalyService evalyService) {
        this.documentService = documentService;
        this.summaries = summaries;
        this.evalyService = evalyService;
    }

    @Transactional
    public SummaryResponse summarize(Long documentId) {
        Document document = documentService.get(documentId);
        String prompt = "Summarize the following study material, then list exactly five key points.\n\n"
                + "Use this format:\nSUMMARY:\n<summary>\nKEY POINTS:\n1. <point>\n"
                + "2. <point>\n3. <point>\n4. <point>\n5. <point>\n\nMATERIAL:\n"
                + document.getContent();
        EvalyService.RecordedCompletion result = evalyService.completeAndRecord(
                "summary", "You are an expert study assistant. Summarize the text into clear notes, then list the 5 most important key points.",
                prompt, TextGenerationService.settings(0.3, 900), null
        );
        ParsedSummary parsed = parse(result.output());
        StudySummary saved = summaries.save(new StudySummary(
                documentId, parsed.summary(), String.join("\n", parsed.keyPoints())
        ));
        return new SummaryResponse(saved.getId(), documentId, parsed.summary(), parsed.keyPoints());
    }

    private ParsedSummary parse(String output) {
        String summary = output.trim();
        List<String> keyPoints = new ArrayList<>();
        int pointsMarker = output.toLowerCase().indexOf("key points:");
        if (pointsMarker >= 0) {
            String before = output.substring(0, pointsMarker).trim();
            int summaryMarker = before.toLowerCase().indexOf("summary:");
            summary = summaryMarker >= 0
                    ? before.substring(summaryMarker + "summary:".length()).trim()
                    : before;
            String pointsText = output.substring(pointsMarker + "key points:".length());
            for (String line : pointsText.split("\\R")) {
                Matcher matcher = POINT.matcher(line);
                if (matcher.matches() && keyPoints.size() < 5) keyPoints.add(matcher.group(1).trim());
            }
        }
        return new ParsedSummary(summary, keyPoints);
    }

    private record ParsedSummary(String summary, List<String> keyPoints) {}
}
