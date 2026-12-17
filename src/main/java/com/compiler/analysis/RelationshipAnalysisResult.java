package com.compiler.analysis;

import java.util.ArrayList;
import java.util.List;

/** Immutable result returned by RelationshipAnalyzer. */
public final class RelationshipAnalysisResult {

    private final List<ControllerTemplateRelationship> relationships;
    private final List<Diagnostic> diagnostics;

    public RelationshipAnalysisResult(
            List<ControllerTemplateRelationship> relationships,
            List<Diagnostic> diagnostics) {

        this.relationships = List.copyOf(relationships);
        this.diagnostics = List.copyOf(diagnostics);
    }

    public List<ControllerTemplateRelationship> getRelationships() {
        return relationships;
    }

    public List<Diagnostic> getDiagnostics() {
        return diagnostics;
    }

    public boolean isValid() {
        return diagnostics.stream()
                .noneMatch(diagnostic -> diagnostic.getSeverity() == Diagnostic.Severity.ERROR);
    }

    public List<String> formatLines() {
        List<String> lines = new ArrayList<>();

        for (ControllerTemplateRelationship relationship : relationships) {
            lines.add("RELATION " + relationship);
        }

        for (Diagnostic diagnostic : diagnostics) {
            lines.add(diagnostic.toString());
        }

        return List.copyOf(lines);
    }
}
