package com.compiler.ast;

public class ParameterNode extends ASTNode {

    private String parameterName;
    private String parameterType;

    public ParameterNode(
            String parameterName,
            String parameterType,
            int lineNumber) {

        super("Parameter", lineNumber);

        this.parameterName = parameterName;
        this.parameterType = parameterType;
    }

    public String getParameterName() {
        return parameterName;
    }

    public String getParameterType() {
        return parameterType;
    }

    @Override
    public String getNodeInfo() {
        return "Parameter: " + parameterType + " " + parameterName;
    }
}
