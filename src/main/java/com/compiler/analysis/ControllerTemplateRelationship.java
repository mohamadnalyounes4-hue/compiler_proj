package com.compiler.analysis;

import java.nio.file.Path;
import java.util.List;

/** Describes one mapped controller method and the template it returns. */
public final class ControllerTemplateRelationship {

    private final String controllerName;
    private final String methodName;
    private final String mappingAnnotation;
    private final String mappingPath;
    private final String templateName;
    private final Path templateFile;
    private final boolean templateExists;
    private final List<String> modelAttributes;
    private final List<String> templateVariables;
    private final List<String> missingModelAttributes;

    public ControllerTemplateRelationship(
            String controllerName,
            String methodName,
            String mappingAnnotation,
            String mappingPath,
            String templateName,
            Path templateFile,
            boolean templateExists,
            List<String> modelAttributes,
            List<String> templateVariables,
            List<String> missingModelAttributes) {

        this.controllerName = controllerName;
        this.methodName = methodName;
        this.mappingAnnotation = mappingAnnotation;
        this.mappingPath = mappingPath;
        this.templateName = templateName;
        this.templateFile = templateFile;
        this.templateExists = templateExists;
        this.modelAttributes = List.copyOf(modelAttributes);
        this.templateVariables = List.copyOf(templateVariables);
        this.missingModelAttributes = List.copyOf(missingModelAttributes);
    }

    public String getControllerName() {
        return controllerName;
    }

    public String getMethodName() {
        return methodName;
    }

    public String getMappingAnnotation() {
        return mappingAnnotation;
    }

    public String getMappingPath() {
        return mappingPath;
    }

    public String getTemplateName() {
        return templateName;
    }

    public Path getTemplateFile() {
        return templateFile;
    }

    public boolean isTemplateExists() {
        return templateExists;
    }

    public List<String> getModelAttributes() {
        return modelAttributes;
    }

    public List<String> getTemplateVariables() {
        return templateVariables;
    }

    public List<String> getMissingModelAttributes() {
        return missingModelAttributes;
    }

    @Override
    public String toString() {
        return controllerName + "." + methodName
                + " " + mappingPath + " -> " + templateName;
    }
}
