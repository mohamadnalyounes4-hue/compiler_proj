package com.compiler.ast;

public class AnnotationNode extends ASTNode {

    private String annotationName;
    private String arguments;

    public AnnotationNode(
            String annotationName,
            String arguments,
            int lineNumber) {

        super("Annotation", lineNumber);

        this.annotationName = annotationName;
        this.arguments = arguments;
    }

    public String getAnnotationName() {
        return annotationName;
    }

    public String getArguments() {
        return arguments;
    }

    @Override
    public String getNodeInfo() {
        return "Annotation: " + annotationName
                + (arguments == null ? "" : " " + arguments);
    }
}
