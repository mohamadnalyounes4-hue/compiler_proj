
package com.compiler.ast;

import java.util.ArrayList;
import java.util.List;

public class ForNode extends ASTNode {

    private LocalVariableDeclarationNode initialization;
    private ExpressionNode condition;
    private List<ExpressionNode> updates;
    private ASTNode body;

    public ForNode(int lineNumber) {
        super("For", lineNumber);

        this.initialization = null;
        this.condition = null;
        this.updates = new ArrayList<>();
        this.body = null;
    }

    public LocalVariableDeclarationNode getInitialization() {
        return initialization;
    }

    public void setInitialization(
            LocalVariableDeclarationNode initialization) {

        if (initialization == null) {
            return;
        }

        if (this.initialization != null) {
            throw new IllegalStateException(
                    "For already has an initialization"
            );
        }

        addChild(initialization);
        this.initialization = initialization;
    }

    public ExpressionNode getCondition() {
        return condition;
    }

    public void setCondition(ExpressionNode condition) {

        if (condition == null) {
            return;
        }

        if (this.condition != null) {
            throw new IllegalStateException(
                    "For already has a condition"
            );
        }

        addChild(condition);
        this.condition = condition;
    }

    public void addUpdate(ExpressionNode update) {

        if (update == null || updates.contains(update)) {
            return;
        }

        addChild(update);
        updates.add(update);
    }

    public List<ExpressionNode> getUpdates() {
        return List.copyOf(updates);
    }

    public ASTNode getBody() {
        return body;
    }

    public void setBody(ASTNode body) {

        if (body == null) {
            return;
        }

        if (this.body != null) {
            throw new IllegalStateException(
                    "For already has a body"
            );
        }

        addChild(body);
        this.body = body;
    }

    @Override
    public String getNodeInfo() {
        return "For";
    }
}
