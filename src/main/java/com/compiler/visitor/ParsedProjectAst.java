package com.compiler.visitor;

import com.compiler.ast.ASTNode;
import com.compiler.ast.CssDocumentNode;
import com.compiler.ast.HtmlDocumentNode;
import com.compiler.ast.ProgramNode;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** File paths are relative to the source directory passed to AstParsers.parseProject. */
public record ParsedProjectAst(
        Map<Path, ProgramNode> javaFiles,
        Map<Path, HtmlDocumentNode> htmlFiles,
        Map<Path, CssDocumentNode> cssFiles) {

    public ParsedProjectAst {
        javaFiles = Collections.unmodifiableMap(new LinkedHashMap<>(javaFiles));
        htmlFiles = Collections.unmodifiableMap(new LinkedHashMap<>(htmlFiles));
        cssFiles = Collections.unmodifiableMap(new LinkedHashMap<>(cssFiles));
    }

    public List<ASTNode> allRoots() {
        List<ASTNode> roots = new ArrayList<>();
        roots.addAll(javaFiles.values());
        roots.addAll(htmlFiles.values());
        roots.addAll(cssFiles.values());
        return List.copyOf(roots);
    }
}
